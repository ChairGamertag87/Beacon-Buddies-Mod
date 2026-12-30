package com.chairgamertag87.beaconbuddies.client;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class DimensionNames {
	public static final String OVERWORLD = "minecraft:overworld";
	public static final String NETHER = "minecraft:the_nether";
	public static final String END = "minecraft:the_end";

	private static final int MAX_LENGTH = 24;

	private DimensionNames() {
	}

	public static Component of(String dimension) {
		return switch (dimension) {
			case OVERWORLD -> Component.translatable("beaconbuddies.dimension.overworld");
			case NETHER -> Component.translatable("beaconbuddies.dimension.nether");
			case END -> Component.translatable("beaconbuddies.dimension.end");
			default -> Component.literal(readable(dimension));
		};
	}

	static String readable(String dimension) {
		String path = dimension.substring(Math.max(dimension.lastIndexOf(':'), dimension.lastIndexOf('/')) + 1);
		StringBuilder name = new StringBuilder();
		for (String word : path.split("[_\\-. ]+")) {
			if (word.isEmpty()) {
				continue;
			}
			if (!name.isEmpty()) {
				name.append(' ');
			}
			name.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
		}
		return name.length() > MAX_LENGTH ? name.substring(0, MAX_LENGTH - 3) + "..." : name.toString();
	}
}
