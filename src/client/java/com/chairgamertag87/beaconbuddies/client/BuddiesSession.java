package com.chairgamertag87.beaconbuddies.client;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.chairgamertag87.beaconbuddies.client.link.GroupCodes;
import com.chairgamertag87.beaconbuddies.client.link.LinkStatus;
import com.chairgamertag87.beaconbuddies.client.link.RelayLink;
import com.chairgamertag87.beaconbuddies.client.link.ServerLink;
import com.chairgamertag87.beaconbuddies.client.relay.Buddy;
import com.chairgamertag87.beaconbuddies.network.ChatPayload;
import com.chairgamertag87.beaconbuddies.network.DeathPayload;
import com.chairgamertag87.beaconbuddies.network.GroupActionPayload;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;
import com.chairgamertag87.beaconbuddies.network.PolicyPayload;
import com.chairgamertag87.beaconbuddies.network.SyncPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class BuddiesSession {
	private static final int POLICY_WAIT_TICKS = 60;
	private static final int MAX_CHAT_LENGTH = 256;

	public enum Source {
		NONE, SERVER, RELAY
	}

	private static final ServerLink SERVER = new ServerLink();
	private static final RelayLink RELAY = new RelayLink(new RelayEvents());

	private static boolean joined;
	private static int ticksSinceJoin;
	private static String relayAddress;
	private static LinkStatus status = LinkStatus.SOLO;
	private static boolean announceRelay;

	private BuddiesSession() {
	}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(PolicyPayload.TYPE, (payload, player, sender) -> onPolicy(payload));
		ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, player, sender) -> SERVER.onSync(payload));
		ClientPlayNetworking.registerGlobalReceiver(DeathPayload.TYPE, (payload, player, sender) -> SERVER.onDeath(payload));
		ClientPlayNetworking.registerGlobalReceiver(GroupPayload.TYPE, (payload, player, sender) -> onGroup(payload));
		ClientPlayNetworking.registerGlobalReceiver(ChatPayload.TYPE, (payload, player, sender) -> {
			if (source() == Source.SERVER && isEnabled()) {
				showChat(payload.name(), payload.text());
			}
		});
	}

	public static void onJoin(Minecraft client) {
		reset();
		joined = true;
		relayAddress = findRelayAddress(client);
		refresh(client);
	}

	public static void onDisconnect() {
		reset();
	}

	private static void reset() {
		joined = false;
		ticksSinceJoin = 0;
		relayAddress = null;
		status = LinkStatus.SOLO;
		announceRelay = false;
		SERVER.reset();
		RELAY.close();
	}

	public static void tick(Minecraft client) {
		if (!joined || client.player == null) {
			return;
		}
		ticksSinceJoin++;
		refresh(client);
		SERVER.tick(BuddiesConfig.get().enabled);
		RELAY.tick(client);
	}

	private static void refresh(Minecraft client) {
		if (!joined || client.player == null) {
			return;
		}
		BuddiesConfig config = BuddiesConfig.get();
		String code = savedCode();
		status = LinkStatus.resolve(new LinkStatus.Context(isSolo(client), SERVER.policy(), SERVER.isServerModded(),
				ticksSinceJoin >= POLICY_WAIT_TICKS, relayAddress != null, config.relayEnabled, code != null, config.enabled));
		if (status == LinkStatus.RELAY) {
			RELAY.open(config.relayUrl, client.player.getUUID(), client.getUser().getName(), GroupCodes.room(relayAddress, code));
		} else {
			RELAY.close();
		}
	}

	private static boolean isSolo(Minecraft client) {
		IntegratedServer server = client.getSingleplayerServer();
		return server != null && !server.isPublished();
	}

	private static String findRelayAddress(Minecraft client) {
		ServerData server = client.getCurrentServer();
		if (server == null || server.isLan() || client.isLocalServer()) {
			return null;
		}
		String address = normalizeAddress(server.ip);
		if (!GroupCodes.fits(address)) {
			BeaconBuddies.LOGGER.warn("Server address is too long for a relay group");
			return null;
		}
		return address;
	}

	private static String savedCode() {
		return relayAddress == null ? null : GroupCodes.normalize(BuddiesConfig.get().relayGroups.get(relayAddress));
	}

	public static void request(boolean on) {
		Minecraft client = Minecraft.getInstance();
		BuddiesConfig config = BuddiesConfig.get();
		config.enabled = on;
		BuddiesConfig.save();
		if (on && RELAY.isStopped()) {
			RELAY.close();
		}
		refresh(client);
		announceRelay = on && status == LinkStatus.RELAY && !RELAY.isActive();
		if (!on) {
			message(client, Component.translatable("beaconbuddies.message.disabled"));
		} else if (isEnabled()) {
			message(client, Component.translatable("beaconbuddies.message.enabled"));
		} else {
			message(client, statusText());
		}
	}

	public static void toggle() {
		request(!BuddiesConfig.get().enabled);
	}

	public static boolean isInGame() {
		return joined && status != LinkStatus.SOLO;
	}

	public static boolean isEnabled() {
		return switch (source()) {
			case SERVER -> BuddiesConfig.get().enabled;
			case RELAY -> RELAY.isActive();
			case NONE -> false;
		};
	}

	public static Source source() {
		return switch (status) {
			case SERVER -> Source.SERVER;
			case RELAY -> Source.RELAY;
			default -> Source.NONE;
		};
	}

	public static LinkStatus status() {
		return status;
	}

	public static Component statusText() {
		return Component.translatable(statusKey());
	}

	private static String statusKey() {
		if (!isInGame()) {
			return "beaconbuddies.status.unavailable";
		}
		if (status == LinkStatus.BLOCKED || status == LinkStatus.INCOMPATIBLE) {
			return "beaconbuddies.status." + status.name().toLowerCase(Locale.ROOT);
		}
		if (!BuddiesConfig.get().enabled) {
			return "beaconbuddies.status.disabled";
		}
		if (isEnabled()) {
			return "beaconbuddies.status.enabled";
		}
		if (status == LinkStatus.RELAY) {
			if (RELAY.isRejected()) {
				return "beaconbuddies.message.auth_failed";
			}
			if (RELAY.isUrlInvalid()) {
				return "beaconbuddies.status.bad_relay_url";
			}
			return RELAY.isDown() ? "beaconbuddies.message.offline" : "beaconbuddies.message.connecting";
		}
		return "beaconbuddies.status." + status.name().toLowerCase(Locale.ROOT);
	}

	public static boolean isRelayRejected() {
		return source() == Source.RELAY && RELAY.isRejected();
	}

	public static boolean isRelayUrlInvalid() {
		return source() == Source.RELAY && RELAY.isUrlInvalid();
	}

	public static boolean isRelayDown() {
		return source() == Source.RELAY && RELAY.isDown();
	}

	public static boolean isChatAvailable() {
		return isEnabled() && (source() == Source.SERVER ? SERVER.canChat() : RELAY.canChat());
	}

	public static void sendChat(String text) {
		String clean = clean(text);
		if (clean.isEmpty() || !isChatAvailable()) {
			return;
		}
		if (clean.length() > MAX_CHAT_LENGTH) {
			clean = clean.substring(0, MAX_CHAT_LENGTH);
		}
		if (source() == Source.SERVER) {
			SERVER.sendChat(clean);
		} else {
			RELAY.sendChat(clean);
		}
	}

	public static Map<UUID, Buddy> getBuddies() {
		if (!isEnabled()) {
			return Map.of();
		}
		return source() == Source.SERVER ? SERVER.buddies() : RELAY.buddies();
	}

	public static Map<UUID, DeathMarker> getDeaths() {
		return source() == Source.SERVER && isEnabled() ? SERVER.deaths() : Map.of();
	}

	public static boolean isGlowAllowed() {
		return source() == Source.SERVER && SERVER.isGlowAllowed();
	}

	public static GroupPayload group() {
		return source() == Source.SERVER ? SERVER.group() : null;
	}

	public static boolean sendGroupAction(GroupActionPayload.Action action, String player) {
		return source() == Source.SERVER && SERVER.sendGroupAction(action, player);
	}

	public static String relayGroupCode() {
		return status.allowsRelayGroup() || status == LinkStatus.RELAY_OFF ? savedCode() : null;
	}

	public static String createRelayGroup() {
		String code = GroupCodes.generate();
		return joinRelayGroup(code) ? code : null;
	}

	public static boolean joinRelayGroup(String input) {
		String code = GroupCodes.normalize(input);
		if (code == null || !status.allowsRelayGroup()) {
			return false;
		}
		BuddiesConfig.get().relayGroups.put(relayAddress, code);
		BuddiesConfig.save();
		if (RELAY.isStopped()) {
			RELAY.close();
		}
		refresh(Minecraft.getInstance());
		announceRelay = status == LinkStatus.RELAY && !RELAY.isActive();
		return true;
	}

	public static boolean leaveRelayGroup() {
		if (relayGroupCode() == null) {
			return false;
		}
		BuddiesConfig.get().relayGroups.remove(relayAddress);
		BuddiesConfig.save();
		refresh(Minecraft.getInstance());
		return true;
	}

	private static void onPolicy(PolicyPayload payload) {
		LinkStatus before = status;
		SERVER.onPolicy(payload);
		SERVER.tick(BuddiesConfig.get().enabled);
		refresh(Minecraft.getInstance());
		if (status == LinkStatus.BLOCKED && before != LinkStatus.BLOCKED && BuddiesConfig.get().enabled) {
			showSystem(statusText());
		}
	}

	private static void onGroup(GroupPayload payload) {
		for (String name : SERVER.onGroup(payload)) {
			if (isEnabled()) {
				showInvite(name);
			}
		}
	}

	private static void showInvite(String name) {
		Component accept = Component.translatable("beaconbuddies.group.invite.accept").withStyle(style -> style
				.withColor(ChatFormatting.GREEN)
				.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/buddies accept " + name)));
		showSystem(Component.translatable("beaconbuddies.group.invite.received", name).append(" ").append(accept));
	}

	static String normalizeAddress(String ip) {
		ServerAddress address = ServerAddress.parseString(ip.trim());
		String host = address.getHost().toLowerCase(Locale.ROOT);
		if (host.endsWith(".")) {
			host = host.substring(0, host.length() - 1);
		}
		return host + ":" + address.getPort();
	}

	private static String clean(String text) {
		return text.replaceAll("[\\p{Cntrl}\u00A7]", "").trim();
	}

	private static void showChat(String name, String text) {
		showSystem(Component.translatable("beaconbuddies.chat.message",
				Component.literal(clean(name)).withStyle(style -> style.withColor(BuddiesHud.ACCENT & 0xFFFFFF)), clean(text)));
	}

	private static void showSystem(Component text) {
		Minecraft.getInstance().gui.getChat().addMessage(text);
	}

	private static void message(Minecraft client, Component text) {
		if (client.player != null) {
			client.player.displayClientMessage(text, true);
		}
	}

	private static final class RelayEvents implements RelayLink.Events {
		@Override
		public void onActive() {
			if (announceRelay) {
				announceRelay = false;
				message(Minecraft.getInstance(), Component.translatable("beaconbuddies.message.enabled"));
			}
		}

		@Override
		public void onRejected() {
			showSystem(Component.translatable("beaconbuddies.message.auth_failed"));
		}

		@Override
		public void onChat(String name, String text) {
			showChat(name, text);
		}
	}
}
