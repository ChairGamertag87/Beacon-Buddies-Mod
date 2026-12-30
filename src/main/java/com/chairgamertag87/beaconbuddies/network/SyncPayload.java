package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record SyncPayload(List<BuddyData> buddies) implements CustomPacketPayload {
	public static final Type<SyncPayload> TYPE = new Type<>(BeaconBuddies.id("sync"));
	public static final StreamCodec<FriendlyByteBuf, SyncPayload> CODEC = CustomPacketPayload.codec(SyncPayload::write, SyncPayload::new);

	private SyncPayload(FriendlyByteBuf buf) {
		this(BufLists.read(buf, BuddyData::new));
	}

	private void write(FriendlyByteBuf buf) {
		BufLists.write(buf, buddies, BuddyData::write);
	}

	@Override
	public Type<SyncPayload> type() {
		return TYPE;
	}
}
