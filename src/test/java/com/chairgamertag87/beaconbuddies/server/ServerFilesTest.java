package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerFilesTest {
	@TempDir
	private Path dir;

	@Test
	void createsTheConfigWithItsDefaults() {
		Path path = dir.resolve("config").resolve(ServerConfig.FILE_NAME);
		ServerConfig.load(path);
		assertTrue(Files.exists(path));
		assertDefaults(ServerConfig.load(path));
	}

	@Test
	void readsTheConfigAndKeepsDefaultsForMissingKeys() throws IOException {
		Path path = dir.resolve("config.json");
		Files.writeString(path, "{\"everyoneTogether\": false}");
		ServerConfig config = ServerConfig.load(path);
		assertFalse(config.everyoneTogether);
		assertTrue(config.enabled);
		assertTrue(config.deathMarkers);
	}

	@Test
	void leavesAnUnreadableConfigUntouched() throws IOException {
		Path path = dir.resolve("config.json");
		for (String content : List.of("{\"enabled\": fal", "", "[]")) {
			Files.writeString(path, content);
			assertFalse(ServerConfig.load(path).enabled);
			assertEquals(content, Files.readString(path));
		}
	}

	@Test
	void groupsSurviveARestart() {
		GroupStore store = new GroupStore(dir.resolve("groups.json"));
		assertEquals(List.of(), store.load());
		List<List<GroupBook.Member>> groups = List.of(List.of(
				new GroupBook.Member(new UUID(1, 2), "Ann"), new GroupBook.Member(new UUID(3, 4), "Bob")));
		store.save(groups);
		assertEquals(groups, store.load());
	}

	@Test
	void unreadableGroupsAreKeptAside() throws IOException {
		Path path = dir.resolve("groups.json");
		Files.writeString(path, "[[{");
		assertEquals(List.of(), new GroupStore(path).load());
		assertFalse(Files.exists(path));
		assertEquals("[[{", Files.readString(dir.resolve("groups.json.unreadable")));
	}

	private static void assertDefaults(ServerConfig config) {
		assertTrue(config.enabled);
		assertTrue(config.everyoneTogether);
		assertFalse(config.allowGlow);
		assertTrue(config.deathMarkers);
	}
}
