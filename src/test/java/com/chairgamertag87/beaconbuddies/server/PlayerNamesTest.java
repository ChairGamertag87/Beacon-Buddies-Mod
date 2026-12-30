package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlayerNamesTest {
	@Test
	void ignoresCaseButPrefersTheExactName() {
		UUID lower = new UUID(0, 1);
		UUID upper = new UUID(0, 2);
		Map<UUID, String> names = new LinkedHashMap<>();
		names.put(lower, "bob");
		names.put(upper, "Bob");
		assertEquals(upper, PlayerNames.find(names, "Bob"));
		assertEquals(lower, PlayerNames.find(names, "BOB"));
		assertNull(PlayerNames.find(names, "Bobby"));
	}
}
