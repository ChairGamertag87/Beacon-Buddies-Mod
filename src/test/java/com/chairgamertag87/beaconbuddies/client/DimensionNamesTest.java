package com.chairgamertag87.beaconbuddies.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DimensionNamesTest {
	@Test
	void moddedIdsBecomeReadable() {
		assertEquals("Twilight Forest", DimensionNames.readable("twilightforest:twilight_forest"));
		assertEquals("Mining", DimensionNames.readable("pack:worlds/mining"));
	}

	@Test
	void oddIdsDoNotFail() {
		assertEquals("", DimensionNames.readable(""));
		assertEquals("", DimensionNames.readable("mod:"));
		assertEquals("Moon", DimensionNames.readable("moon"));
	}

	@Test
	void longNamesAreCut() {
		String name = DimensionNames.readable("mod:" + "a".repeat(200));
		assertEquals(24, name.length());
	}
}
