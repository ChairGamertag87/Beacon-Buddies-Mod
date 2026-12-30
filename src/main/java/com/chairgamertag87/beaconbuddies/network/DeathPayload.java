package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

public record DeathPayload(BuddyData where, int secondsLeft) implements FabricPacket {
	public static final PacketType<DeathPayload> TYPE = PacketType.create(BeaconBuddies.id("death"), DeathPayload::new);

	private DeathPayload(FriendlyByteBuf buf) {
		this(new BuddyData(buf), buf.readVarInt());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		BuddyData.write(buf, where);
		buf.writeVarInt(secondsLeft);
	}

	@Override
	public PacketType<DeathPayload> getType() {
		return TYPE;
	}
}
