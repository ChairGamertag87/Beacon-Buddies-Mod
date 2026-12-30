package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

final class GroupStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final TypeToken<List<List<GroupBook.Member>>> TYPE = new TypeToken<>() {
	};

	private final Path path;

	GroupStore(Path path) {
		this.path = path;
	}

	List<List<GroupBook.Member>> load() {
		if (!Files.exists(path)) {
			return List.of();
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			List<List<GroupBook.Member>> saved = GSON.fromJson(reader, TYPE);
			if (saved != null) {
				return saved;
			}
		} catch (IOException | JsonParseException e) {
			BeaconBuddies.LOGGER.warn("Could not read {}: {}", path, e.getMessage());
		}
		keepUnreadable();
		return List.of();
	}

	void save(List<List<GroupBook.Member>> groups) {
		Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
		try {
			Files.writeString(temporary, GSON.toJson(groups, TYPE.getType()));
			Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			BeaconBuddies.LOGGER.warn("Could not save {}: {}", path, e.getMessage());
		}
	}

	private void keepUnreadable() {
		Path backup = path.resolveSibling(path.getFileName() + ".unreadable");
		try {
			Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
			BeaconBuddies.LOGGER.warn("Unreadable groups kept in {}", backup);
		} catch (IOException e) {
			BeaconBuddies.LOGGER.warn("Could not back up {}: {}", path, e.getMessage());
		}
	}
}
