package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

final class ServerConfig {
	static final String FILE_NAME = BeaconBuddies.MOD_ID + "-server.json";

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	boolean enabled = true;
	boolean everyoneTogether = true;
	boolean allowGlow = false;
	boolean deathMarkers = true;

	static ServerConfig load(Path path) {
		if (!Files.exists(path)) {
			ServerConfig defaults = new ServerConfig();
			defaults.create(path);
			return defaults;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			ServerConfig loaded = GSON.fromJson(reader, ServerConfig.class);
			if (loaded != null) {
				return loaded;
			}
			BeaconBuddies.LOGGER.warn("Server config {} is empty, mod disabled on this server", path);
		} catch (IOException | JsonParseException e) {
			BeaconBuddies.LOGGER.warn("Could not read server config {}, mod disabled on this server: {}", path, e.getMessage());
		}
		ServerConfig disabled = new ServerConfig();
		disabled.enabled = false;
		return disabled;
	}

	private void create(Path path) {
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(this));
		} catch (IOException e) {
			BeaconBuddies.LOGGER.warn("Could not create server config {}: {}", path, e.getMessage());
		}
	}
}
