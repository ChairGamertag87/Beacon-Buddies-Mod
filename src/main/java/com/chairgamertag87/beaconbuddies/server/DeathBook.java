package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.BuddyData;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

final class DeathBook {
	static final long LIFETIME_MILLIS = 300_000L;
	private static final double REACH = 4;

	private final Map<UUID, Death> deaths = new HashMap<>();

	record Death(BuddyData where, long expiresAt) {
		int secondsLeft(long now) {
			return (int) Math.max(1, -Math.floorDiv(now - expiresAt, 1000L));
		}
	}

	void add(BuddyData where, long now) {
		deaths.put(where.uuid(), new Death(where, now + LIFETIME_MILLIS));
	}

	void remove(UUID owner) {
		deaths.remove(owner);
	}

	void expire(long now) {
		deaths.values().removeIf(death -> now >= death.expiresAt);
	}

	void removeIfReached(BuddyData player) {
		Death death = deaths.get(player.uuid());
		if (death != null && death.where.dimension().equals(player.dimension())
				&& BuddyChanges.isWithin(death.where, player, REACH)) {
			deaths.remove(player.uuid());
		}
	}

	void sync(Map<UUID, Death> shown, Predicate<UUID> canSee, Consumer<Death> show, Consumer<Death> hide) {
		Iterator<Death> iterator = shown.values().iterator();
		while (iterator.hasNext()) {
			Death death = iterator.next();
			UUID owner = death.where.uuid();
			if (!deaths.containsKey(owner) || !canSee.test(owner)) {
				iterator.remove();
				hide.accept(death);
			}
		}
		for (Map.Entry<UUID, Death> entry : deaths.entrySet()) {
			Death death = entry.getValue();
			if (shown.get(entry.getKey()) != death && canSee.test(entry.getKey())) {
				shown.put(entry.getKey(), death);
				show.accept(death);
			}
		}
	}
}
