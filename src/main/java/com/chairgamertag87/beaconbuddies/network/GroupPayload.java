package com.chairgamertag87.beaconbuddies.network;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

public record GroupPayload(boolean everyone, List<String> members, List<String> invites) implements FabricPacket {
	public static final PacketType<GroupPayload> TYPE = PacketType.create(BeaconBuddies.id("group"), GroupPayload::new);

	private GroupPayload(FriendlyByteBuf buf) {
		this(buf.readBoolean(), BufLists.read(buf, FriendlyByteBuf::readUtf), BufLists.read(buf, FriendlyByteBuf::readUtf));
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeBoolean(everyone);
		BufLists.write(buf, members, FriendlyByteBuf::writeUtf);
		BufLists.write(buf, invites, FriendlyByteBuf::writeUtf);
	}

	@Override
	public PacketType<GroupPayload> getType() {
		return TYPE;
	}
}
