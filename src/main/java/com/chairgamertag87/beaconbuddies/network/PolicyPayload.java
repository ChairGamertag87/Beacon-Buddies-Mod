package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

public record PolicyPayload(int protocol, boolean enabled, boolean glowAllowed) implements FabricPacket {
	public static final int PROTOCOL = 1;
	public static final PacketType<PolicyPayload> TYPE = PacketType.create(BeaconBuddies.id("policy"), PolicyPayload::new);

	private PolicyPayload(FriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(protocol);
		buf.writeBoolean(enabled);
		buf.writeBoolean(glowAllowed);
	}

	@Override
	public PacketType<PolicyPayload> getType() {
		return TYPE;
	}
}
