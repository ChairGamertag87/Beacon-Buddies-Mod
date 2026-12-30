package com.chairgamertag87.beaconbuddies.server;

import java.util.ArrayDeque;
import java.util.Deque;

final class RateLimiter {
	private final int limit;
	private final long windowMillis;
	private final Deque<Long> accepted = new ArrayDeque<>();

	RateLimiter(int limit, long windowMillis) {
		this.limit = limit;
		this.windowMillis = windowMillis;
	}

	boolean allow(long now) {
		while (!accepted.isEmpty() && now - accepted.peekFirst() >= windowMillis) {
			accepted.removeFirst();
		}
		if (accepted.size() >= limit) {
			return false;
		}
		accepted.addLast(now);
		return true;
	}
}
