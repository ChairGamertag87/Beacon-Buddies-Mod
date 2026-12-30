package com.chairgamertag87.beaconbuddies.client.link;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.chairgamertag87.beaconbuddies.client.DeathMarker;
import com.chairgamertag87.beaconbuddies.client.relay.Buddy;
import com.chairgamertag87.beaconbuddies.network.BuddyData;
import com.chairgamertag87.beaconbuddies.network.ChatSendPayload;
import com.chairgamertag87.beaconbuddies.network.DeathPayload;
import com.chairgamertag87.beaconbuddies.network.GroupActionPayload;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;
import com.chairgamertag87.beaconbuddies.network.PolicyPayload;
import com.chairgamertag87.beaconbuddies.network.SyncPayload;
import com.chairgamertag87.beaconbuddies.network.VisibilityPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ServerLink {
	private LinkStatus.Policy policy = LinkStatus.Policy.NONE;
	private boolean glowAllowed;
	private Boolean sentVisibility;
	private GroupPayload group;
	private Map<UUID, Buddy> buddies = Map.of();
	private Map<UUID, DeathMarker> deaths = Map.of();

	public void reset() {
		policy = LinkStatus.Policy.NONE;
		glowAllowed = false;
		clearData();
	}

	private void clearData() {
		sentVisibility = null;
		group = null;
		buddies = Map.of();
		deaths = Map.of();
	}

	public LinkStatus.Policy policy() {
		return policy;
	}

	public boolean isAccepted() {
		return policy == LinkStatus.Policy.ACCEPTED;
	}

	public boolean isServerModded() {
		return ClientPlayNetworking.canSend(VisibilityPayload.TYPE);
	}

	public void onPolicy(PolicyPayload payload) {
		policy = LinkStatus.Policy.of(payload.protocol(), PolicyPayload.PROTOCOL, payload.enabled());
		glowAllowed = isAccepted() && payload.glowAllowed();
		if (policy == LinkStatus.Policy.INCOMPATIBLE) {
			BeaconBuddies.LOGGER.warn("Server uses Beacon Buddies protocol {}, this client supports {}", payload.protocol(), PolicyPayload.PROTOCOL);
		}
		if (!isAccepted()) {
			clearData();
		}
	}

	public void onSync(SyncPayload payload) {
		if (isAccepted()) {
			buddies = payload.buddies().stream()
					.map(data -> new Buddy(data.uuid(), data.name(), data.x(), data.y(), data.z(), data.dimension()))
					.filter(Buddy::isValid)
					.collect(Collectors.toUnmodifiableMap(Buddy::uuid, buddy -> buddy, (a, b) -> b));
		}
	}

	public void onDeath(DeathPayload payload) {
		if (!isAccepted()) {
			return;
		}
		BuddyData where = payload.where();
		if (!Double.isFinite(where.x()) || !Double.isFinite(where.y()) || !Double.isFinite(where.z())) {
			return;
		}
		Map<UUID, DeathMarker> updated = new HashMap<>(deaths);
		if (payload.secondsLeft() <= 0) {
			updated.remove(where.uuid());
		} else {
			updated.put(where.uuid(), new DeathMarker(where.uuid(), where.name(), where.x(), where.y(), where.z(), where.dimension(),
					System.currentTimeMillis() + payload.secondsLeft() * 1000L));
		}
		deaths = Map.copyOf(updated);
	}

	public List<String> onGroup(GroupPayload payload) {
		if (!isAccepted()) {
			return List.of();
		}
		List<String> known = group == null ? List.of() : group.invites();
		group = payload;
		return payload.invites().stream().filter(name -> !known.contains(name)).toList();
	}

	public void tick(boolean visible) {
		if (!isAccepted()) {
			return;
		}
		long now = System.currentTimeMillis();
		if (deaths.values().stream().anyMatch(marker -> marker.expiresAtMs() <= now)) {
			deaths = deaths.entrySet().stream()
					.filter(entry -> entry.getValue().expiresAtMs() > now)
					.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
		}
		if ((sentVisibility == null || sentVisibility != visible) && ClientPlayNetworking.canSend(VisibilityPayload.TYPE)) {
			sentVisibility = visible;
			if (!visible) {
				buddies = Map.of();
			}
			ClientPlayNetworking.send(new VisibilityPayload(visible));
		}
	}

	public boolean canChat() {
		return isAccepted() && ClientPlayNetworking.canSend(ChatSendPayload.TYPE);
	}

	public void sendChat(String text) {
		ClientPlayNetworking.send(new ChatSendPayload(text));
	}

	public boolean sendGroupAction(GroupActionPayload.Action action, String player) {
		if (!isAccepted() || !ClientPlayNetworking.canSend(GroupActionPayload.TYPE)) {
			return false;
		}
		ClientPlayNetworking.send(new GroupActionPayload(action, player));
		return true;
	}

	public boolean isGlowAllowed() {
		return glowAllowed;
	}

	public GroupPayload group() {
		return group;
	}

	public Map<UUID, Buddy> buddies() {
		return buddies;
	}

	public Map<UUID, DeathMarker> deaths() {
		return deaths;
	}
}
