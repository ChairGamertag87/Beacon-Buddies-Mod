package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

public record VisibilityPayload(boolean visible) implements FabricPacket {
	public static final PacketType<VisibilityPayload> TYPE = PacketType.create(BeaconBuddies.id("visibility"), VisibilityPayload::new);

	private VisibilityPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(visible);
	}

	@Override
	public PacketType<VisibilityPayload> getType() {
		return TYPE;
	}
}
