package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record GroupActionPayload(Action action, String player) implements CustomPacketPayload {
	public enum Action {
		INVITE, ACCEPT, KICK, LEAVE
	}

	public static final Type<GroupActionPayload> TYPE = new Type<>(BeaconBuddies.id("group_action"));
	public static final StreamCodec<FriendlyByteBuf, GroupActionPayload> CODEC = CustomPacketPayload.codec(GroupActionPayload::write, GroupActionPayload::new);

	private GroupActionPayload(FriendlyByteBuf buf) {
		this(buf.readEnum(Action.class), buf.readUtf(16));
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeEnum(action);
		buf.writeUtf(player, 16);
	}

	@Override
	public Type<GroupActionPayload> type() {
		return TYPE;
	}
}
