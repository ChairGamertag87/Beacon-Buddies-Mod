package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record DeathPayload(BuddyData where, int secondsLeft) implements CustomPacketPayload {
	public static final Type<DeathPayload> TYPE = new Type<>(BeaconBuddies.id("death"));
	public static final StreamCodec<FriendlyByteBuf, DeathPayload> CODEC = CustomPacketPayload.codec(DeathPayload::write, DeathPayload::new);

	private DeathPayload(FriendlyByteBuf buf) {
		this(new BuddyData(buf), buf.readVarInt());
	}

	private void write(FriendlyByteBuf buf) {
		BuddyData.write(buf, where);
		buf.writeVarInt(secondsLeft);
	}

	@Override
	public Type<DeathPayload> type() {
		return TYPE;
	}
}
