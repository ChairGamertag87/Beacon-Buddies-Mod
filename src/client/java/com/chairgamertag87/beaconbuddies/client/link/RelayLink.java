package com.chairgamertag87.beaconbuddies.client.link;

import com.chairgamertag87.beaconbuddies.client.relay.Buddy;
import com.chairgamertag87.beaconbuddies.client.relay.RelayClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class RelayLink {
	private static final int POS_INTERVAL_TICKS = 10;
	private static final int POS_KEEPALIVE_TICKS = 100;
	private static final double POS_MIN_MOVE_SQ = 0.0625;

	public interface Events {
		void onActive();

		void onRejected();

		void onChat(String name, String text);
	}

	private final Events events;
	private RelayClient relay;
	private String room;
	private boolean active;
	private boolean paused;
	private Map<UUID, Buddy> buddies = Map.of();
	private int tickCounter;
	private int posIdleTicks;
	private String lastDimension;
	private double lastX;
	private double lastY;
	private double lastZ;

	public RelayLink(Events events) {
		this.events = events;
	}

	public void open(String url, UUID uuid, String name, String room) {
		if (room.equals(this.room)) {
			return;
		}
		close();
		this.room = room;
		Listener listener = new Listener();
		relay = new RelayClient(url, uuid, name, room, listener, RelayLink::joinMojang);
		listener.owner = relay;
		relay.connect();
	}

	public void close() {
		RelayClient previous = relay;
		relay = null;
		room = null;
		deactivate();
		if (previous != null) {
			previous.disconnect();
		}
	}

	private void deactivate() {
		active = false;
		buddies = Map.of();
	}

	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (relay == null || player == null || client.level == null) {
			return;
		}
		boolean hidden = player.isSpectator() || player.isInvisible();
		if (hidden != paused) {
			paused = hidden;
			buddies = Map.of();
			lastDimension = null;
			if (relay.isOpen()) {
				relay.sendState(!hidden);
			}
		}
		if (!active || paused) {
			return;
		}
		String dimension = client.level.dimension().location().toString();
		boolean dimensionChanged = !dimension.equals(lastDimension);
		if (dimensionChanged || ++tickCounter >= POS_INTERVAL_TICKS) {
			tickCounter = 0;
			posIdleTicks += POS_INTERVAL_TICKS;
			if (dimensionChanged || posIdleTicks >= POS_KEEPALIVE_TICKS || player.distanceToSqr(lastX, lastY, lastZ) >= POS_MIN_MOVE_SQ) {
				posIdleTicks = 0;
				lastDimension = dimension;
				lastX = player.getX();
				lastY = player.getY();
				lastZ = player.getZ();
				relay.sendPos(lastX, lastY, lastZ, dimension);
			}
		}
	}

	public boolean isActive() {
		return active;
	}

	public boolean isDown() {
		return relay != null && !relay.isOpen() && relay.hasFailed();
	}

	public boolean isRejected() {
		return relay != null && relay.isRejected();
	}

	public boolean isUrlInvalid() {
		return relay != null && relay.isUrlInvalid();
	}

	public boolean isStopped() {
		return relay != null && !relay.isWanted();
	}

	public boolean canChat() {
		return active && !paused && relay.supportsChat();
	}

	public void sendChat(String text) {
		relay.sendChat(text);
	}

	public Map<UUID, Buddy> buddies() {
		return buddies;
	}

	private static void joinMojang(String serverId) throws Exception {
		Minecraft client = Minecraft.getInstance();
		User user = client.getUser();
		client.getMinecraftSessionService().joinServer(user.getGameProfile(), user.getAccessToken(), serverId);
	}

	private static boolean isOnServer(Minecraft client, UUID uuid, String name) {
		ClientPacketListener connection = client.getConnection();
		return connection != null && (connection.getPlayerInfo(uuid) != null
				|| connection.getOnlinePlayers().stream().anyMatch(info -> info.getProfile().getName().equalsIgnoreCase(name)));
	}

	private final class Listener implements RelayClient.Listener {
		private RelayClient owner;

		private void run(Runnable action) {
			Minecraft.getInstance().execute(() -> {
				if (owner == relay) {
					action.run();
				}
			});
		}

		@Override
		public void onConnected() {
			run(() -> owner.sendState(!paused));
		}

		@Override
		public void onDisconnected() {
			run(RelayLink.this::deactivate);
		}

		@Override
		public void onState(boolean enabled) {
			run(() -> {
				if (!enabled && !paused) {
					deactivate();
					return;
				}
				if (active) {
					return;
				}
				active = true;
				lastDimension = null;
				events.onActive();
			});
		}

		@Override
		public void onRejected() {
			run(events::onRejected);
		}

		@Override
		public void onSync(List<Buddy> list) {
			run(() -> {
				if (active && !paused) {
					buddies = list.stream()
							.filter(buddy -> isOnServer(Minecraft.getInstance(), buddy.uuid(), buddy.name()))
							.collect(Collectors.toUnmodifiableMap(Buddy::uuid, buddy -> buddy, (a, b) -> b));
				}
			});
		}

		@Override
		public void onChat(UUID uuid, String name, String text) {
			run(() -> {
				if (active && isOnServer(Minecraft.getInstance(), uuid, name)) {
					events.onChat(name, text);
				}
			});
		}
	}
}
