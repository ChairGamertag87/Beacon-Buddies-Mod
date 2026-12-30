package com.chairgamertag87.beaconbuddies.client;

import java.util.UUID;

public record DeathMarker(UUID uuid, String name, double x, double y, double z, String dimension, long expiresAtMs) {
	public int secondsLeft() {
		return (int) Math.max(0, (expiresAtMs - System.currentTimeMillis()) / 1000);
	}
}
