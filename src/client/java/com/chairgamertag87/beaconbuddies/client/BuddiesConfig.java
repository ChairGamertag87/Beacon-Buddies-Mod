package com.chairgamertag87.beaconbuddies.client;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class BuddiesConfig {
	public static final int MIN_ROWS = 3;
	public static final int MAX_ROWS = 15;
	public static final String DEFAULT_RELAY_URL = "wss://beaconbuddies.habibiserver.dev/beaconbuddies";

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(BeaconBuddies.MOD_ID + ".json");

	private static BuddiesConfig instance = new BuddiesConfig();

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
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				BuddiesConfig loaded = GSON.fromJson(reader, BuddiesConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (IOException | JsonParseException e) {
				BeaconBuddies.LOGGER.warn("Config illisible, valeurs par défaut utilisées : {}", e.getMessage());
			}
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			BeaconBuddies.LOGGER.warn("Impossible de sauvegarder la config : {}", e.getMessage());
		}
	}

	private void sanitize() {
		if (hudPosition == null) {
			hudPosition = HudPosition.TOP_RIGHT;
		}
		maxRows = Math.clamp(maxRows, MIN_ROWS, MAX_ROWS);
		if (relayUrl == null || relayUrl.isBlank()) {
			relayUrl = DEFAULT_RELAY_URL;
		}
		if (relayGroups == null) {
			relayGroups = new HashMap<>();
		}
	}
}
