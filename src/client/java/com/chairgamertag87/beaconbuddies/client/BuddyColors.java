package com.chairgamertag87.beaconbuddies.client;

import java.util.UUID;

public final class BuddyColors {
	public static final int DEATH = 0xE5322D;

	private static final int[] PALETTE = {0x35E0D2, 0xFFCF3F, 0xFF6FAE, 0x7FD95B, 0x5B9DFF, 0xFF9A3D, 0xB57BFF, 0xF2F5F7,
			0xB8F03A, 0x1FA67A, 0xC98B5E, 0x9FB4FF};

	private BuddyColors() {
	}

	public static int of(UUID uuid) {
		return PALETTE[Math.floorMod(uuid.hashCode(), PALETTE.length)];
	}
}
