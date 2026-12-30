package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.BuddyData;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuddyChangesTest {
	private static BuddyData at(int id, double x, String dimension) {
		return new BuddyData(new UUID(0, id), "p" + id, x, 64, 0, dimension);
	}

	@Test
	void ignoresSmallMovesAndOrder() {
		List<BuddyData> sent = List.of(at(1, 0, "a"), at(2, 5, "a"));
		assertFalse(BuddyChanges.changed(sent, List.of(at(2, 5.2, "a"), at(1, 0, "a"))));
		assertTrue(BuddyChanges.changed(sent, List.of(at(2, 5.25, "a"), at(1, 0, "a"))));
	}

	@Test
	void seesArrivalsDeparturesAndDimensions() {
		List<BuddyData> sent = List.of(at(1, 0, "a"));
		assertFalse(BuddyChanges.changed(List.of(), List.of()));
		assertTrue(BuddyChanges.changed(sent, List.of()));
		assertTrue(BuddyChanges.changed(List.of(), sent));
		assertTrue(BuddyChanges.changed(sent, List.of(at(2, 0, "a"))));
		assertTrue(BuddyChanges.changed(sent, List.of(at(1, 0, "b"))));
	}
}
