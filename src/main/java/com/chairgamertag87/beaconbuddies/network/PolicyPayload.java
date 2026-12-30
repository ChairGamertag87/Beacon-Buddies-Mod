package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PolicyPayload(int protocol, boolean enabled, boolean glowAllowed) implements CustomPacketPayload {
	public static final int PROTOCOL = 1;
	public static final Type<PolicyPayload> TYPE = new Type<>(BeaconBuddies.id("policy"));
	public static final StreamCodec<FriendlyByteBuf, PolicyPayload> CODEC = CustomPacketPayload.codec(PolicyPayload::write, PolicyPayload::new);

	private PolicyPayload(FriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeVarInt(protocol);
		buf.writeBoolean(enabled);
		buf.writeBoolean(glowAllowed);
	}

	@Override
	public Type<PolicyPayload> type() {
		return TYPE;
	}
}
