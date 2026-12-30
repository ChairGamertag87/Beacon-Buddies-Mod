package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.BuddyData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class BuddyChanges {
	private static final double TOLERANCE = 0.25;

	private BuddyChanges() {
	}

	static boolean changed(List<BuddyData> sent, List<BuddyData> current) {
		if (sent.size() != current.size()) {
			return true;
		}
		Map<UUID, BuddyData> byId = new HashMap<>();
		for (BuddyData buddy : sent) {
			byId.put(buddy.uuid(), buddy);
		}
		for (BuddyData buddy : current) {
			BuddyData before = byId.get(buddy.uuid());
			if (before == null || !isSame(before, buddy)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isSame(BuddyData a, BuddyData b) {
		return a.name().equals(b.name())
				&& a.dimension().equals(b.dimension())
				&& isWithin(a, b, TOLERANCE);
	}

	static boolean isWithin(BuddyData a, BuddyData b, double distance) {
		double dx = a.x() - b.x();
		double dy = a.y() - b.y();
		double dz = a.z() - b.z();
		return dx * dx + dy * dy + dz * dz < distance * distance;
	}
}
