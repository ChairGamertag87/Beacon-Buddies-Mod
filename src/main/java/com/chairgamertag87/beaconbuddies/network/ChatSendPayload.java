package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ChatSendPayload(String text) implements CustomPacketPayload {
	public static final Type<ChatSendPayload> TYPE = new Type<>(BeaconBuddies.id("chat_send"));
	public static final StreamCodec<FriendlyByteBuf, ChatSendPayload> CODEC = CustomPacketPayload.codec(ChatSendPayload::write, ChatSendPayload::new);

	private ChatSendPayload(FriendlyByteBuf buf) {
		this(buf.readUtf(256));
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeUtf(text, 256);
	}

	@Override
	public Type<ChatSendPayload> type() {
		return TYPE;
	}
}
