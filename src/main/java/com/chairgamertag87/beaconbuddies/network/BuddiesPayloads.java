package com.chairgamertag87.beaconbuddies.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class BuddiesPayloads {
	private BuddiesPayloads() {
	}

	public static void register() {
		PayloadTypeRegistry.playS2C().register(PolicyPayload.TYPE, PolicyPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DeathPayload.TYPE, DeathPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(GroupPayload.TYPE, GroupPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ChatPayload.TYPE, ChatPayload.CODEC);

		PayloadTypeRegistry.playC2S().register(VisibilityPayload.TYPE, VisibilityPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(GroupActionPayload.TYPE, GroupActionPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ChatSendPayload.TYPE, ChatSendPayload.CODEC);
	}
}
