package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record ChatPayload(UUID uuid, String name, String text) implements CustomPacketPayload {
	public static final Type<ChatPayload> TYPE = new Type<>(BeaconBuddies.id("chat"));
	public static final StreamCodec<FriendlyByteBuf, ChatPayload> CODEC = CustomPacketPayload.codec(ChatPayload::write, ChatPayload::new);

	private ChatPayload(FriendlyByteBuf buf) {
		this(buf.readUUID(), buf.readUtf(), buf.readUtf());
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeUUID(uuid);
		buf.writeUtf(name);
		buf.writeUtf(text);
	}

	@Override
	public Type<ChatPayload> type() {
		return TYPE;
	}
}
