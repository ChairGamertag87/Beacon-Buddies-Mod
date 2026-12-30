package com.chairgamertag87.beaconbuddies.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class BuddiesPayloads {
	private BuddiesPayloads() {
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(PolicyPayload.TYPE, PolicyPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(SyncPayload.TYPE, SyncPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DeathPayload.TYPE, DeathPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(GroupPayload.TYPE, GroupPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ChatPayload.TYPE, ChatPayload.CODEC);

		PayloadTypeRegistry.serverboundPlay().register(VisibilityPayload.TYPE, VisibilityPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(GroupActionPayload.TYPE, GroupActionPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ChatSendPayload.TYPE, ChatSendPayload.CODEC);
	}
}
