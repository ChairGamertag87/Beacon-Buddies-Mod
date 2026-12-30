package com.chairgamertag87.beaconbuddies.client;

public record PortalRoute(int x, int z) {
	public static final double OVERWORLD_SCALE = 1;
	public static final double NETHER_SCALE = 8;

	public static PortalRoute convert(double x, double z, double fromScale, double toScale) {
		double ratio = fromScale / toScale;
		return new PortalRoute((int) Math.floor(x * ratio), (int) Math.floor(z * ratio));
	}
}
