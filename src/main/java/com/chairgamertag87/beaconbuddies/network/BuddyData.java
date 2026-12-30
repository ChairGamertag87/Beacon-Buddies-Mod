package com.chairgamertag87.beaconbuddies.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

public record BuddyData(UUID uuid, String name, double x, double y, double z, String dimension) {
	BuddyData(FriendlyByteBuf buf) {
		this(buf.readUUID(), buf.readUtf(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readUtf());
	}

	static void write(FriendlyByteBuf buf, BuddyData data) {
		buf.writeUUID(data.uuid);
		buf.writeUtf(data.name);
		buf.writeDouble(data.x);
		buf.writeDouble(data.y);
		buf.writeDouble(data.z);
		buf.writeUtf(data.dimension);
	}
}
