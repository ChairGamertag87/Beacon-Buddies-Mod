package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.BuddyData;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class PlayerSession {
	private static final int REQUESTS = 5;
	private static final long WINDOW_MILLIS = 5_000L;
	private static final long VISIBILITY_GRACE_MILLIS = 1_000L;

	final Object connection;
	final RateLimiter actions = new RateLimiter(REQUESTS, WINDOW_MILLIS);
	final RateLimiter chat = new RateLimiter(REQUESTS, WINDOW_MILLIS);
	final Map<UUID, DeathBook.Death> shownDeaths = new HashMap<>();
	List<BuddyData> sentBuddies = List.of();
	GroupPayload sentGroup;
	private boolean welcomed;
	private boolean visible = true;
	private long activeFrom;

	PlayerSession(Object connection) {
		this.connection = connection;
	}

	void welcome(long now) {
		welcomed = true;
		activeFrom = now + VISIBILITY_GRACE_MILLIS;
	}

	void setVisible(boolean visible, long now) {
		this.visible = visible;
		activeFrom = now;
	}

	boolean isWelcomed() {
		return welcomed;
	}

	boolean isVisible() {
		return welcomed && visible;
	}

	boolean isActive(long now) {
		return isVisible() && now >= activeFrom;
	}
}
