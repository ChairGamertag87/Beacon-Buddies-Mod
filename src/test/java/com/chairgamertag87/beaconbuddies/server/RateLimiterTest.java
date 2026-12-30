package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterTest {
	@Test
	void refusesAboveTheLimitUntilTheWindowSlides() {
		RateLimiter limiter = new RateLimiter(2, 1000);
		assertTrue(limiter.allow(0));
		assertTrue(limiter.allow(600));
		assertFalse(limiter.allow(999));
		assertTrue(limiter.allow(1000));
		assertFalse(limiter.allow(1500));
		assertTrue(limiter.allow(1600));
	}

	@Test
	void refusedRequestsDoNotExtendTheWait() {
		RateLimiter limiter = new RateLimiter(1, 1000);
		assertTrue(limiter.allow(-500));
		assertFalse(limiter.allow(400));
		assertTrue(limiter.allow(500));
	}
}
