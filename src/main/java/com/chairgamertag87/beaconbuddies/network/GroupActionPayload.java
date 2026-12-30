package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

public record GroupActionPayload(Action action, String player) implements FabricPacket {
	public enum Action {
		INVITE, ACCEPT, KICK, LEAVE
	}

	public static final PacketType<GroupActionPayload> TYPE = PacketType.create(BeaconBuddies.id("group_action"), GroupActionPayload::new);

	private GroupActionPayload(FriendlyByteBuf buf) {
		this(buf.readEnum(Action.class), buf.readUtf(16));
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeEnum(action);
		buf.writeUtf(player, 16);
	}

	@Override
	public PacketType<GroupActionPayload> getType() {
		return TYPE;
	}
}
