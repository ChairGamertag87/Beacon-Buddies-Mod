package com.chairgamertag87.beaconbuddies.client;

import com.chairgamertag87.beaconbuddies.BeaconBuddies;
import com.chairgamertag87.beaconbuddies.client.link.BuddiesCommands;
import com.chairgamertag87.beaconbuddies.client.render.BuddyBeams;
import com.chairgamertag87.beaconbuddies.client.screen.BuddiesSettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.KeyMapping;

import org.lwjgl.glfw.GLFW;

public class BeaconBuddiesClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(BeaconBuddies.id("main"));

	private static KeyMapping menuKey;

	@Override
	public void onInitializeClient() {
		BuddiesConfig.load();

		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.beaconbuddies.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY));

		BuddiesSession.init();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> BuddiesSession.onJoin(client));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BuddiesSession.onDisconnect());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menuKey.consumeClick()) {
				client.setScreen(new BuddiesSettingsScreen(client.screen));
			}
			BuddiesSession.tick(client);
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> BuddiesCommands.register(dispatcher));

		HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, BeaconBuddies.id("buddies"), new BuddiesHud());
		BuddyBeams.init();
	}
}
