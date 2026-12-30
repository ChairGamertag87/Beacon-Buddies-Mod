package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record GroupPayload(boolean everyone, List<String> members, List<String> invites) implements CustomPacketPayload {
	public static final Type<GroupPayload> TYPE = new Type<>(BeaconBuddies.id("group"));
	public static final StreamCodec<FriendlyByteBuf, GroupPayload> CODEC = CustomPacketPayload.codec(GroupPayload::write, GroupPayload::new);

	private GroupPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean(), BufLists.read(buf, FriendlyByteBuf::readUtf), BufLists.read(buf, FriendlyByteBuf::readUtf));
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(everyone);
		BufLists.write(buf, members, FriendlyByteBuf::writeUtf);
		BufLists.write(buf, invites, FriendlyByteBuf::writeUtf);
	}

	@Override
	public Type<GroupPayload> type() {
		return TYPE;
	}
}
