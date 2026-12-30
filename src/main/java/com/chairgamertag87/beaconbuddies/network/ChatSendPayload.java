package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

public record ChatSendPayload(String text) implements FabricPacket {
	public static final PacketType<ChatSendPayload> TYPE = PacketType.create(BeaconBuddies.id("chat_send"), ChatSendPayload::new);

	private ChatSendPayload(FriendlyByteBuf buf) {
		this(buf.readUtf(256));
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeUtf(text, 256);
	}

	@Override
	public PacketType<ChatSendPayload> getType() {
		return TYPE;
	}
}
