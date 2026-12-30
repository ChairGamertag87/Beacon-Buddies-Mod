package com.chairgamertag87.beaconbuddies.client.link;

public enum LinkStatus {
	SOLO,
	WAITING,
	BLOCKED,
	INCOMPATIBLE,
	SERVER,
	NO_SERVER_MOD,
	RELAY_OFF,
	NO_GROUP,
	OFF,
	RELAY;

	public enum Policy {
		NONE, ACCEPTED, BLOCKED, INCOMPATIBLE;

		public static Policy of(int protocol, int supported, boolean enabled) {
			if (!enabled) {
				return BLOCKED;
			}
			return protocol == supported ? ACCEPTED : INCOMPATIBLE;
		}
	}

	public record Context(boolean solo, Policy policy, boolean serverHasMod, boolean waited, boolean relayAddress,
			boolean relayEnabled, boolean group, boolean enabled) {
	}

	public static LinkStatus resolve(Context context) {
		if (context.solo) {
			return SOLO;
		}
		switch (context.policy) {
			case ACCEPTED -> {
				return SERVER;
			}
			case BLOCKED -> {
				return BLOCKED;
			}
			case INCOMPATIBLE -> {
				return INCOMPATIBLE;
			}
			default -> {
			}
		}
		if (context.serverHasMod || !context.waited) {
			return WAITING;
		}
		if (!context.relayAddress) {
			return NO_SERVER_MOD;
		}
		if (!context.relayEnabled) {
			return RELAY_OFF;
		}
		if (!context.group) {
			return NO_GROUP;
		}
		return context.enabled ? RELAY : OFF;
	}

	public boolean allowsRelayGroup() {
		return this == NO_GROUP || this == OFF || this == RELAY;
	}
}
