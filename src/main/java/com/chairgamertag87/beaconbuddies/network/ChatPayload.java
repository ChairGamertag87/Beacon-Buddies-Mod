package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

public record ChatPayload(UUID uuid, String name, String text) implements FabricPacket {
	public static final PacketType<ChatPayload> TYPE = PacketType.create(BeaconBuddies.id("chat"), ChatPayload::new);

	private ChatPayload(FriendlyByteBuf buf) {
		this(buf.readUUID(), buf.readUtf(), buf.readUtf());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeUUID(uuid);
		buf.writeUtf(name);
		buf.writeUtf(text);
	}

	@Override
	public PacketType<ChatPayload> getType() {
		return TYPE;
	}
}
