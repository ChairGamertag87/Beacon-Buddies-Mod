package com.chairgamertag87.beaconbuddies.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PortalRouteTest {
	@Test
	void netherFriendSeenFromOverworldIsMultipliedByEight() {
		assertEquals(new PortalRoute(120, -45), PortalRoute.convert(15, -5.625, 8, 1));
		assertEquals(new PortalRoute(84, -84), PortalRoute.convert(10.5, -10.5, 8, 1));
	}

	@Test
	void overworldFriendSeenFromNetherIsDividedByEight() {
		assertEquals(new PortalRoute(12, 0), PortalRoute.convert(100, 7.9, 1, 8));
	}

	@Test
	void negativeCoordinatesRoundDown() {
		assertEquals(new PortalRoute(-13, -1), PortalRoute.convert(-100, -0.5, 1, 8));
		assertEquals(new PortalRoute(-2, -1), PortalRoute.convert(-0.2, -0.1, 8, 1));
		assertEquals(new PortalRoute(-1, -2), PortalRoute.convert(-8, -8.01, 1, 8));
	}

	@Test
	void customScalesAreUsed() {
		assertEquals(new PortalRoute(160, -160), PortalRoute.convert(10, -10, 16, 1));
	}
}
