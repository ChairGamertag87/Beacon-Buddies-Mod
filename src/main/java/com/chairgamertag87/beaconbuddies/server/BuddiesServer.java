package com.chairgamertag87.beaconbuddies.server;

import com.chairgamertag87.beaconbuddies.network.ChatSendPayload;
import com.chairgamertag87.beaconbuddies.network.GroupActionPayload;
import com.chairgamertag87.beaconbuddies.network.VisibilityPayload;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;
import java.util.function.Consumer;

public final class BuddiesServer {
	private static ServerLink link;

	private BuddiesServer() {
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> link = new ServerLink(server,
				ServerConfig.load(FabricLoader.getInstance().getConfigDir().resolve(ServerConfig.FILE_NAME))));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> with(server, active -> link = null));
		ServerTickEvents.END_SERVER_TICK.register(server -> with(server, ServerLink::tick));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				with(server, active -> active.join(handler.player)));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID player = handler.player.getUUID();
			server.execute(() -> with(server, active -> active.quit(player, handler)));
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player) {
				with(player.level().getServer(), active -> active.die(player));
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(VisibilityPayload.TYPE, (payload, player, sender) ->
				with(player.level().getServer(), active -> active.setVisible(player, payload.visible())));
		ServerPlayNetworking.registerGlobalReceiver(GroupActionPayload.TYPE, (payload, player, sender) ->
				with(player.level().getServer(), active -> active.act(player, payload)));
		ServerPlayNetworking.registerGlobalReceiver(ChatSendPayload.TYPE, (payload, player, sender) ->
				with(player.level().getServer(), active -> active.chat(player, payload.text())));
	}

	private static void with(MinecraftServer server, Consumer<ServerLink> action) {
		if (link != null && link.isFor(server)) {
			action.accept(link);
		}
	}
}
