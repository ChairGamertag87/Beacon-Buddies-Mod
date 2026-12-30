package com.chairgamertag87.beaconbuddies.server;

import java.util.Map;
import java.util.UUID;

final class PlayerNames {
	private PlayerNames() {
	}

	static UUID find(Map<UUID, String> names, String wanted) {
		UUID match = null;
		for (Map.Entry<UUID, String> entry : names.entrySet()) {
			if (entry.getValue().equals(wanted)) {
				return entry.getKey();
			}
			if (match == null && entry.getValue().equalsIgnoreCase(wanted)) {
				match = entry.getKey();
			}
		}
		return match;
	}
}
