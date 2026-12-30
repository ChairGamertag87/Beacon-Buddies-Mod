package com.chairgamertag87.beaconbuddies;

import com.chairgamertag87.beaconbuddies.network.BuddiesPayloads;
import com.chairgamertag87.beaconbuddies.server.BuddiesServer;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BeaconBuddies implements ModInitializer {
	public static final String MOD_ID = "beaconbuddies";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BuddiesPayloads.register();
		BuddiesServer.init();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
