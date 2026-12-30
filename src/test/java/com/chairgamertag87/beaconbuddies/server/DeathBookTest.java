package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.BuddyData;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeathBookTest {
	private static final UUID OWNER = new UUID(0, 1);

	private final DeathBook book = new DeathBook();
	private final Map<UUID, DeathBook.Death> shown = new HashMap<>();
	private final List<String> events = new ArrayList<>();

	private static BuddyData at(double x, String dimension) {
		return new BuddyData(OWNER, "p", x, 64, 0, dimension);
	}

	private List<String> sync(boolean canSee) {
		events.clear();
		book.sync(shown, owner -> canSee,
				death -> events.add("show " + (int) death.where().x()),
				death -> events.add("hide " + (int) death.where().x()));
		return List.copyOf(events);
	}

	@Test
	void showsOnceThenHidesOnExpiry() {
		book.add(at(10, "a"), 0);
		assertEquals(List.of("show 10"), sync(true));
		assertEquals(List.of(), sync(true));
		book.expire(DeathBook.LIFETIME_MILLIS - 1);
		assertEquals(List.of(), sync(true));
		book.expire(DeathBook.LIFETIME_MILLIS);
		assertEquals(List.of("hide 10"), sync(true));
		assertEquals(List.of(), sync(true));
	}

	@Test
	void newDeathReplacesTheOldOneWithoutHiding() {
		book.add(at(10, "a"), 0);
		sync(true);
		book.add(at(20, "a"), 5);
		assertEquals(List.of("show 20"), sync(true));
	}

	@Test
	void followsWhoMaySeeIt() {
		book.add(at(10, "a"), 0);
		assertEquals(List.of(), sync(false));
		assertEquals(List.of("show 10"), sync(true));
		assertEquals(List.of("hide 10"), sync(false));
		assertEquals(List.of("show 10"), sync(true));
	}

	@Test
	void isRemovedOnlyWhenReachedInTheSameDimension() {
		book.add(at(10, "a"), 0);
		sync(true);
		book.removeIfReached(at(10, "b"));
		book.removeIfReached(at(14, "a"));
		assertEquals(List.of(), sync(true));
		book.removeIfReached(at(13.9, "a"));
		assertEquals(List.of("hide 10"), sync(true));
	}

	@Test
	void neverSendsZeroSecondsForAnActiveMarker() {
		DeathBook.Death death = new DeathBook.Death(at(0, "a"), 300_000);
		assertEquals(300, death.secondsLeft(0));
		assertEquals(1, death.secondsLeft(299_999));
		assertEquals(1, death.secondsLeft(300_000));
	}
}
