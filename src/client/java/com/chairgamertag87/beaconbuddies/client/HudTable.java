package com.chairgamertag87.beaconbuddies.client;

import com.chairgamertag87.beaconbuddies.client.relay.Buddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class HudTable {
	public record Row(UUID uuid, String name, double distance, Component detail) {
		public boolean otherDimension() {
			return Double.isInfinite(distance);
		}
	}

	private HudTable() {
	}

	public static List<Row> rows(Minecraft client) {
		return BuddyList.sorted(client).stream()
				.map(entry -> new Row(entry.buddy().uuid(), entry.buddy().name(), entry.distance(),
						entry.otherDimension() ? elsewhere(client.level, entry.buddy()) : distanceText(entry.distance())))
				.toList();
	}

	public static Component distanceText(double distance) {
		return Component.translatable("beaconbuddies.hud.distance", formatCount(Math.round(distance)));
	}

	public static Component portalText(String dimension, PortalRoute route) {
		return Component.translatable("beaconbuddies.hud.portal", DimensionNames.of(dimension), route.x(), route.z());
	}

	private static Component elsewhere(ClientLevel level, Buddy buddy) {
		if (!areLinked(level.dimension().identifier().toString(), buddy.dimension())) {
			return DimensionNames.of(buddy.dimension());
		}
		return portalText(buddy.dimension(), PortalRoute.convert(buddy.x(), buddy.z(),
				scaleOf(level, buddy.dimension()), level.dimensionType().coordinateScale()));
	}

	private static boolean areLinked(String here, String there) {
		return here.equals(DimensionNames.OVERWORLD) && there.equals(DimensionNames.NETHER)
				|| here.equals(DimensionNames.NETHER) && there.equals(DimensionNames.OVERWORLD);
	}

	private static double scaleOf(ClientLevel level, String dimension) {
		return level.registryAccess().lookup(Registries.DIMENSION_TYPE)
				.flatMap(types -> types.getOptional(Identifier.parse(dimension)))
				.map(DimensionType::coordinateScale)
				.orElse(dimension.equals(DimensionNames.NETHER) ? PortalRoute.NETHER_SCALE : PortalRoute.OVERWORLD_SCALE);
	}

	public static String formatCount(long count) {
		if (count < 1_000) {
			return String.valueOf(count);
		}
		if (count < 1_000_000) {
			return compact(count, 1_000, "k");
		}
		return compact(count, 1_000_000, "M");
	}

	private static String compact(long count, long unit, String suffix) {
		long scaled = count / unit;
		if (scaled >= 100) {
			return scaled + suffix;
		}
		long tenths = count * 10 / unit % 10;
		return tenths == 0 ? scaled + suffix : String.format(Locale.ROOT, "%d.%d%s", scaled, tenths, suffix);
	}
}
