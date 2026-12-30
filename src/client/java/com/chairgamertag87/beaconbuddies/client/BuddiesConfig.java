package com.chairgamertag87.beaconbuddies.client;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class BuddiesConfig {
	public static final int MIN_ROWS = 3;
	public static final int MAX_ROWS = 15;
	public static final String DEFAULT_RELAY_URL = "wss://beaconbuddies.habibiserver.dev/beaconbuddies";

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static BuddiesConfig instance = new BuddiesConfig();
	private static Path path;
	private static String savedJson;
	private static boolean unreadable;

	public enum HudPosition {
		TOP_RIGHT, TOP_LEFT, TOP_CENTER;

		public HudPosition next() {
			HudPosition[] values = values();
			return values[(ordinal() + 1) % values.length];
		}

		public String translationKey() {
			return "beaconbuddies.position." + name().toLowerCase(Locale.ROOT);
		}
	}

	public boolean hudVisible = true;
	public HudPosition hudPosition = HudPosition.TOP_RIGHT;
	public int maxRows = 8;
	public boolean distanceColors = true;
	public boolean showHeads = true;
	public boolean enabled = true;
	public boolean beams = true;
	public boolean beamLabels = true;
	public boolean deathMarkers = true;
	public boolean glow = true;
	public boolean relayEnabled = true;
	public String relayUrl = DEFAULT_RELAY_URL;
	public Map<String, String> relayGroups = new HashMap<>();

	public static BuddiesConfig get() {
		return instance;
	}

	public static void load() {
		load(FabricLoader.getInstance().getConfigDir());
	}

	static void load(Path configDir) {
		path = configDir.resolve(BeaconBuddies.MOD_ID + ".json");
		boolean firstLaunch = !Files.exists(path);
		Path source = firstLaunch ? configDir.resolve(BeaconBuddies.MOD_ID + "-defaults.json") : path;
		BuddiesConfig loaded = Files.exists(source) ? read(source) : new BuddiesConfig();
		boolean failed = loaded == null;
		instance = failed ? new BuddiesConfig() : loaded;
		instance.sanitize();
		unreadable = failed && !firstLaunch;
		savedJson = null;
		if (firstLaunch && !failed) {
			instance.relayGroups = new HashMap<>();
			save();
		} else {
			savedJson = GSON.toJson(instance);
		}
	}

	private static BuddiesConfig read(Path file) {
		try (Reader reader = Files.newBufferedReader(file)) {
			BuddiesConfig loaded = GSON.fromJson(reader, BuddiesConfig.class);
			if (loaded != null) {
				return loaded;
			}
			BeaconBuddies.LOGGER.warn("{} is empty, using built-in defaults", file.getFileName());
		} catch (IOException | JsonParseException e) {
			BeaconBuddies.LOGGER.warn("Could not read {}, using built-in defaults: {}", file.getFileName(), e.getMessage());
		}
		return null;
	}

	public static void save() {
		String json = GSON.toJson(instance);
		if (json.equals(savedJson)) {
			return;
		}
		try {
			Files.createDirectories(path.getParent());
			if (unreadable) {
				Files.move(path, path.resolveSibling(path.getFileName() + ".invalid"), StandardCopyOption.REPLACE_EXISTING);
				unreadable = false;
			}
			Files.writeString(path, json);
			savedJson = json;
		} catch (IOException e) {
			BeaconBuddies.LOGGER.warn("Could not save the config: {}", e.getMessage());
		}
	}

	private void sanitize() {
		if (hudPosition == null) {
			hudPosition = HudPosition.TOP_RIGHT;
		}
		maxRows = Mth.clamp(maxRows, MIN_ROWS, MAX_ROWS);
		if (relayUrl == null || relayUrl.isBlank()) {
			relayUrl = DEFAULT_RELAY_URL;
		}
		if (relayGroups == null) {
			relayGroups = new HashMap<>();
		}
	}
}
