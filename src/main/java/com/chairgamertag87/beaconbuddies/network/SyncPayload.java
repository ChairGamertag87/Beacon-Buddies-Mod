package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

public record SyncPayload(List<BuddyData> buddies) implements FabricPacket {
	public static final PacketType<SyncPayload> TYPE = PacketType.create(BeaconBuddies.id("sync"), SyncPayload::new);

	private SyncPayload(FriendlyByteBuf buf) {
		this(BufLists.read(buf, BuddyData::new));
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		BufLists.write(buf, buddies, BuddyData::write);
	}

	@Override
	public PacketType<SyncPayload> getType() {
		return TYPE;
	}
}
