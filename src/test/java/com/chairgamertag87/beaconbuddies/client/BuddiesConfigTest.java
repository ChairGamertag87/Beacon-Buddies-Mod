package com.chairgamertag87.beaconbuddies.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class BuddiesConfigTest {
	@TempDir
	Path dir;
	private Path config;
	private Path defaults;

	@BeforeEach
	void setUp() {
		config = dir.resolve("beaconbuddies.json");
		defaults = dir.resolve("beaconbuddies-defaults.json");
	}

	@Test
	void firstLaunchWritesTheConfig() {
		BuddiesConfig.load(dir);
		assertTrue(BuddiesConfig.get().enabled);
		assertTrue(Files.exists(config));
	}

	@Test
	void partialConfigKeepsDefaultsAndIsNotRewritten() throws IOException {
		String shipped = "{\"maxRows\": 5, \"beams\": false, \"somethingElse\": [1, 2]}";
		Files.writeString(config, shipped);
		BuddiesConfig.load(dir);
		assertEquals(5, BuddiesConfig.get().maxRows);
		assertFalse(BuddiesConfig.get().beams);
		assertTrue(BuddiesConfig.get().beamLabels);
		assertEquals(BuddiesConfig.HudPosition.TOP_RIGHT, BuddiesConfig.get().hudPosition);
		BuddiesConfig.save();
		assertEquals(shipped, Files.readString(config));
	}

	@Test
	void outOfRangeAndUnknownValuesFallBack() throws IOException {
		Files.writeString(config, "{\"maxRows\": 99, \"hudPosition\": \"MIDDLE\", \"relayUrl\": \"\", \"relayGroups\": null}");
		BuddiesConfig.load(dir);
		assertEquals(BuddiesConfig.MAX_ROWS, BuddiesConfig.get().maxRows);
		assertEquals(BuddiesConfig.HudPosition.TOP_RIGHT, BuddiesConfig.get().hudPosition);
		assertEquals(BuddiesConfig.DEFAULT_RELAY_URL, BuddiesConfig.get().relayUrl);
		assertTrue(BuddiesConfig.get().relayGroups.isEmpty());
	}

	@Test
	void unreadableConfigIsNeverLost() throws IOException {
		String broken = "{\"maxRows\": 5, oops";
		Files.writeString(config, broken);
		Files.writeString(defaults, "{\"maxRows\": 4}");
		BuddiesConfig.load(dir);
		BuddiesConfig.save();
		assertEquals(8, BuddiesConfig.get().maxRows);
		assertEquals(broken, Files.readString(config));

		BuddiesConfig.get().maxRows = 6;
		BuddiesConfig.save();
		assertEquals(broken, Files.readString(dir.resolve("beaconbuddies.json.invalid")));
		BuddiesConfig.load(dir);
		assertEquals(6, BuddiesConfig.get().maxRows);
	}

	@Test
	void packDefaultsAreReadOnlyOnce() throws IOException {
		Files.writeString(defaults, "{\"maxRows\": 4, \"hudPosition\": \"TOP_LEFT\"}");
		BuddiesConfig.load(dir);
		assertEquals(4, BuddiesConfig.get().maxRows);
		assertEquals(BuddiesConfig.HudPosition.TOP_LEFT, BuddiesConfig.get().hudPosition);
		assertTrue(BuddiesConfig.get().enabled);

		BuddiesConfig.get().maxRows = 10;
		BuddiesConfig.save();
		Files.writeString(defaults, "{\"maxRows\": 3}");
		BuddiesConfig.load(dir);
		assertEquals(10, BuddiesConfig.get().maxRows);
	}

	@Test
	void unreadablePackDefaultsCanBeFixedLater() throws IOException {
		Files.writeString(defaults, "{\"maxRows\": ");
		BuddiesConfig.load(dir);
		assertEquals(8, BuddiesConfig.get().maxRows);
		assertFalse(Files.exists(config));

		Files.writeString(defaults, "{\"maxRows\": 4}");
		BuddiesConfig.load(dir);
		assertEquals(4, BuddiesConfig.get().maxRows);
	}

	@Test
	void packDefaultsCannotJoinARelayGroup() throws IOException {
		Files.writeString(defaults, "{\"relayGroups\": {\"play.example.net:25565\": \"ABC\"}}");
		BuddiesConfig.load(dir);
		assertTrue(BuddiesConfig.get().relayGroups.isEmpty());
	}
}
