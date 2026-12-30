package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record VisibilityPayload(boolean visible) implements CustomPacketPayload {
	public static final Type<VisibilityPayload> TYPE = new Type<>(BeaconBuddies.id("visibility"));
	public static final StreamCodec<FriendlyByteBuf, VisibilityPayload> CODEC = CustomPacketPayload.codec(VisibilityPayload::write, VisibilityPayload::new);

	private VisibilityPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean());
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(visible);
	}

	@Override
	public Type<VisibilityPayload> type() {
		return TYPE;
	}
}
