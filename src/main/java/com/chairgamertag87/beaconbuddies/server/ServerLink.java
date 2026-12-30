package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.chairgamertag87.beaconbuddies.network.BuddyData;
import com.chairgamertag87.beaconbuddies.network.ChatPayload;
import com.chairgamertag87.beaconbuddies.network.DeathPayload;
import com.chairgamertag87.beaconbuddies.network.GroupActionPayload;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;
import com.chairgamertag87.beaconbuddies.network.PolicyPayload;
import com.chairgamertag87.beaconbuddies.network.SyncPayload;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class ServerLink {
	private static final int SYNC_TICKS = 10;
	private static final String GROUPS_FILE = BeaconBuddies.MOD_ID + "-groups.json";

	private final MinecraftServer server;
	private final ServerConfig config;
	private final GroupStore store;
	private final GroupBook groups = new GroupBook();
	private final DeathBook deaths = new DeathBook();
	private final Map<UUID, PlayerSession> sessions = new HashMap<>();
	private int ticks;
	private boolean syncNow;

	ServerLink(MinecraftServer server, ServerConfig config) {
		this.server = server;
		this.config = config;
		this.store = new GroupStore(server.getWorldPath(LevelResource.ROOT).resolve(GROUPS_FILE));
		if (hasGroups()) {
			groups.restore(store.load());
		}
	}

	boolean isFor(MinecraftServer server) {
		return this.server == server;
	}

	void join(ServerPlayer player) {
		PlayerSession session = new PlayerSession(player.connection);
		sessions.put(player.getUUID(), session);
		welcome(player, session);
	}

	void quit(UUID player, Object connection) {
		PlayerSession session = sessions.get(player);
		if (session != null && session.connection == connection) {
			sessions.remove(player);
			groups.dropInvitesFrom(player);
		}
	}

	void tick() {
		if (++ticks % SYNC_TICKS == 0 || syncNow) {
			syncNow = false;
			sync();
		}
	}

	void setVisible(ServerPlayer player, boolean visible) {
		PlayerSession session = sessions.get(player.getUUID());
		if (session == null) {
			return;
		}
		long now = now();
		session.setVisible(visible);
		if (!visible) {
			deaths.remove(player.getUUID());
			sendBuddies(player, session, List.of());
			sendDeaths(player, session, now);
		}
	}

	void act(ServerPlayer player, GroupActionPayload request) {
		PlayerSession session = sessions.get(player.getUUID());
		long now = now();
		if (!hasGroups() || session == null || !session.isWelcomed()) {
			return;
		}
		if (!session.actions.allow(now)) {
			tell(player, "too_fast");
			return;
		}
		boolean groupChanged = switch (request.action()) {
			case INVITE -> {
				UUID target = findWelcomed(request.player());
				if (target == null) {
					tell(player, "not_found", request.player());
				} else if (groups.invite(player.getUUID(), player.getScoreboardName(), target, now)) {
					tell(player, "invited", request.player());
				} else {
					tell(player, "already_together", request.player());
				}
				yield false;
			}
			case ACCEPT -> {
				UUID inviter = findWelcomed(request.player());
				boolean accepted = inviter != null && groups.accept(player.getUUID(), player.getScoreboardName(), inviter, now);
				tell(player, accepted ? "invite.accepted" : "no_invite", request.player());
				yield accepted;
			}
			case KICK -> tellIfFailed(player, groups.kick(player.getUUID(), request.player()), "cannot_kick", request.player());
			case LEAVE -> tellIfFailed(player, groups.leave(player.getUUID()), "no_group");
		};
		if (groupChanged) {
			store.save(groups.export());
		}
		for (ServerPlayer other : server.getPlayerList().getPlayers()) {
			sendGroup(other, sessions.get(other.getUUID()));
		}
	}

	void chat(ServerPlayer sender, String rawText) {
		PlayerSession session = sessions.get(sender.getUUID());
		if (!config.enabled || session == null || !session.isVisible()
				|| hasGroups() && !groups.isInGroup(sender.getUUID())) {
			return;
		}
		if (!session.chat.allow(now())) {
			tell(sender, "too_fast");
			return;
		}
		String text = ChatCleaner.clean(rawText);
		if (text.isEmpty()) {
			return;
		}
		String name = sender.getScoreboardName();
		BeaconBuddies.LOGGER.info("[Group chat] <{}> {}", name, text);
		ChatPayload payload = new ChatPayload(sender.getUUID(), name, text);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerSession other = sessions.get(player.getUUID());
			if (other != null && other.isVisible() && areTogether(sender.getUUID(), player.getUUID())) {
				send(player, payload);
			}
		}
	}

	void die(ServerPlayer player) {
		PlayerSession session = sessions.get(player.getUUID());
		if (!config.enabled || !config.deathMarkers || session == null || !isShared(player, session)
				|| player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}
		deaths.add(locate(player), now());
		syncNow = true;
	}

	private void sync() {
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		for (ServerPlayer player : players) {
			PlayerSession session = sessions.get(player.getUUID());
			if (session != null) {
				welcome(player, session);
			}
		}
		if (!config.enabled) {
			return;
		}
		long now = now();
		groups.expireInvites(now);
		deaths.expire(now);
		List<BuddyData> shared = new ArrayList<>();
		for (ServerPlayer player : players) {
			PlayerSession session = sessions.get(player.getUUID());
			if (session == null) {
				continue;
			}
			BuddyData where = locate(player);
			if (isShared(player, session)) {
				shared.add(where);
			}
			if (player.isAlive()) {
				deaths.removeIfReached(where);
			}
		}
		for (ServerPlayer player : players) {
			PlayerSession session = sessions.get(player.getUUID());
			if (session != null && session.isWelcomed()) {
				sendGroup(player, session);
				sendBuddies(player, session, shared);
				sendDeaths(player, session, now);
			}
		}
	}

	private void welcome(ServerPlayer player, PlayerSession session) {
		if (session.isWelcomed() || !ServerPlayNetworking.canSend(player, PolicyPayload.TYPE)) {
			return;
		}
		session.welcome();
		send(player, new PolicyPayload(PolicyPayload.PROTOCOL, config.enabled, config.allowGlow));
		if (hasGroups() && groups.rename(player.getUUID(), player.getScoreboardName())) {
			store.save(groups.export());
		}
		sendGroup(player, session);
	}

	private void sendGroup(ServerPlayer player, PlayerSession session) {
		if (!config.enabled || session == null || !session.isWelcomed()) {
			return;
		}
		UUID uuid = player.getUUID();
		GroupPayload payload = config.everyoneTogether
				? new GroupPayload(true, List.of(), List.of())
				: new GroupPayload(false, groups.memberNames(uuid), groups.inviteNames(uuid));
		if (!payload.equals(session.sentGroup)) {
			session.sentGroup = payload;
			send(player, payload);
		}
	}

	private void sendBuddies(ServerPlayer player, PlayerSession session, List<BuddyData> shared) {
		List<BuddyData> buddies = new ArrayList<>();
		if (isShared(player, session)) {
			for (BuddyData buddy : shared) {
				if (!buddy.uuid().equals(player.getUUID()) && areTogether(player.getUUID(), buddy.uuid())) {
					buddies.add(buddy);
				}
			}
		}
		if (BuddyChanges.changed(session.sentBuddies, buddies)) {
			session.sentBuddies = List.copyOf(buddies);
			send(player, new SyncPayload(session.sentBuddies));
		}
	}

	private void sendDeaths(ServerPlayer player, PlayerSession session, long now) {
		boolean active = isShared(player, session);
		deaths.sync(session.shownDeaths, owner -> active && areTogether(player.getUUID(), owner),
				death -> send(player, new DeathPayload(death.where(), death.secondsLeft(now))),
				death -> send(player, new DeathPayload(death.where(), 0)));
	}

	private boolean isShared(ServerPlayer player, PlayerSession session) {
		return session.takesPart(player.isSpectator() || player.isInvisible());
	}

	private boolean areTogether(UUID a, UUID b) {
		return a.equals(b) || config.everyoneTogether || groups.areTogether(a, b);
	}

	private boolean hasGroups() {
		return config.enabled && !config.everyoneTogether;
	}

	private UUID findWelcomed(String name) {
		Map<UUID, String> names = new LinkedHashMap<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerSession session = sessions.get(player.getUUID());
			if (session != null && session.isWelcomed()) {
				names.put(player.getUUID(), player.getScoreboardName());
			}
		}
		return PlayerNames.find(names, name);
	}

	private static BuddyData locate(ServerPlayer player) {
		return new BuddyData(player.getUUID(), player.getScoreboardName(), player.getX(), player.getY(), player.getZ(),
				player.level().dimension().identifier().toString());
	}

	private static boolean tellIfFailed(ServerPlayer player, boolean done, String key, Object... args) {
		if (!done) {
			tell(player, key, args);
		}
		return done;
	}

	private static void tell(ServerPlayer player, String key, Object... args) {
		player.sendSystemMessage(Component.translatable("beaconbuddies.group." + key, args));
	}

	private static void send(ServerPlayer player, CustomPacketPayload payload) {
		if (ServerPlayNetworking.canSend(player, payload.type())) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	private static long now() {
		return System.nanoTime() / 1_000_000L;
	}
}
