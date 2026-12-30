package com.chairgamertag87.beaconbuddies.client.link;

import com.chairgamertag87.beaconbuddies.client.BuddiesConfig;
import com.chairgamertag87.beaconbuddies.client.BuddiesSession;
import com.chairgamertag87.beaconbuddies.client.BuddyList;
import com.chairgamertag87.beaconbuddies.network.GroupActionPayload;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public final class BuddiesCommands {
	private static final int MAX_NAME_LENGTH = 16;

	private BuddiesCommands() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("buddies")
				.executes(BuddiesCommands::status)
				.then(ClientCommands.literal("on").executes(ctx -> run(() -> BuddiesSession.request(true))))
				.then(ClientCommands.literal("off").executes(ctx -> run(() -> BuddiesSession.request(false))))
				.then(ClientCommands.literal("toggle").executes(ctx -> run(BuddiesSession::toggle)))
				.then(ClientCommands.literal("list").executes(BuddiesCommands::list))
				.then(ClientCommands.literal("invite")
						.then(player(BuddiesCommands::invitable).executes(ctx -> invite(ctx, name(ctx)))))
				.then(ClientCommands.literal("accept")
						.executes(ctx -> accept(ctx, null))
						.then(player(BuddiesCommands::invites).executes(ctx -> accept(ctx, name(ctx)))))
				.then(ClientCommands.literal("kick")
						.then(player(BuddiesCommands::kickable).executes(ctx -> kick(ctx, name(ctx)))))
				.then(ClientCommands.literal("leave").executes(BuddiesCommands::leave))
				.then(ClientCommands.literal("create").executes(BuddiesCommands::create))
				.then(ClientCommands.literal("join")
						.then(ClientCommands.argument("code", StringArgumentType.greedyString())
								.executes(ctx -> join(ctx, StringArgumentType.getString(ctx, "code")))))
				.then(ClientCommands.literal("code").executes(BuddiesCommands::code)));

		dispatcher.register(ClientCommands.literal("b")
				.then(ClientCommands.argument("message", StringArgumentType.greedyString())
						.executes(ctx -> chat(ctx, StringArgumentType.getString(ctx, "message")))));
	}

	private static RequiredArgumentBuilder<FabricClientCommandSource, String> player(Supplier<List<String>> names) {
		return ClientCommands.argument("player", StringArgumentType.word()).suggests((ctx, builder) -> {
			String typed = builder.getRemainingLowerCase();
			names.get().stream()
					.filter(name -> name.toLowerCase(Locale.ROOT).startsWith(typed))
					.forEach(builder::suggest);
			return builder.buildFuture();
		});
	}

	private static String name(CommandContext<FabricClientCommandSource> ctx) {
		return StringArgumentType.getString(ctx, "player");
	}

	private static int run(Runnable action) {
		action.run();
		return 1;
	}

	private static int ok(CommandContext<FabricClientCommandSource> ctx, Component text) {
		ctx.getSource().sendFeedback(text);
		return 1;
	}

	private static int ok(CommandContext<FabricClientCommandSource> ctx, String key, Object... args) {
		return ok(ctx, Component.translatable(key, args));
	}

	private static int fail(CommandContext<FabricClientCommandSource> ctx, Component text) {
		ctx.getSource().sendError(text);
		return 0;
	}

	private static int fail(CommandContext<FabricClientCommandSource> ctx, String key, Object... args) {
		return fail(ctx, Component.translatable(key, args));
	}

	private static int status(CommandContext<FabricClientCommandSource> ctx) {
		return ok(ctx, BuddiesSession.statusText());
	}

	private static int list(CommandContext<FabricClientCommandSource> ctx) {
		if (!BuddiesSession.isEnabled()) {
			return status(ctx);
		}
		List<BuddyList.Entry> entries = BuddyList.sorted(Minecraft.getInstance());
		if (entries.isEmpty()) {
			return ok(ctx, "beaconbuddies.list.empty");
		}
		for (BuddyList.Entry entry : entries) {
			String name = entry.buddy().name();
			ok(ctx, entry.otherDimension()
					? Component.translatable("beaconbuddies.list.other_dimension", name)
					: Component.translatable("beaconbuddies.list.entry", name, Math.round(entry.distance())));
		}
		return 1;
	}

	private static int invite(CommandContext<FabricClientCommandSource> ctx, String player) {
		if (!hasServerGroups()) {
			return failServerOnly(ctx);
		}
		if (player.equalsIgnoreCase(selfName())) {
			return fail(ctx, "beaconbuddies.group.self");
		}
		if (contains(members(), player)) {
			return fail(ctx, "beaconbuddies.group.already_member", player);
		}
		return act(ctx, GroupActionPayload.Action.INVITE, player, "beaconbuddies.group.invite.sent");
	}

	private static int accept(CommandContext<FabricClientCommandSource> ctx, String player) {
		if (!hasServerGroups()) {
			return failServerOnly(ctx);
		}
		List<String> invites = invites();
		if (invites.isEmpty()) {
			return fail(ctx, "beaconbuddies.group.invite.none");
		}
		if (player == null && invites.size() > 1) {
			return fail(ctx, "beaconbuddies.group.invite.choose", String.join(", ", invites));
		}
		String from = player == null ? invites.getFirst() : player;
		if (!contains(invites, from)) {
			return fail(ctx, "beaconbuddies.group.invite.unknown", from);
		}
		return act(ctx, GroupActionPayload.Action.ACCEPT, from, "beaconbuddies.group.invite.accepted");
	}

	private static int kick(CommandContext<FabricClientCommandSource> ctx, String player) {
		if (!hasServerGroups()) {
			return failServerOnly(ctx);
		}
		if (player.equalsIgnoreCase(selfName())) {
			return fail(ctx, "beaconbuddies.group.self");
		}
		if (!contains(members(), player)) {
			return fail(ctx, "beaconbuddies.group.not_member", player);
		}
		return act(ctx, GroupActionPayload.Action.KICK, player, "beaconbuddies.group.kick.sent");
	}

	private static int leave(CommandContext<FabricClientCommandSource> ctx) {
		if (BuddiesSession.source() == BuddiesSession.Source.SERVER) {
			if (!hasServerGroups()) {
				return failServerOnly(ctx);
			}
			if (members().isEmpty()) {
				return fail(ctx, "beaconbuddies.group.none");
			}
			return act(ctx, GroupActionPayload.Action.LEAVE, "", "beaconbuddies.group.leave.sent");
		}
		if (BuddiesSession.leaveRelayGroup()) {
			return ok(ctx, "beaconbuddies.group.left");
		}
		return BuddiesSession.status().allowsRelayGroup()
				? fail(ctx, "beaconbuddies.group.none")
				: fail(ctx, unavailable());
	}

	private static int create(CommandContext<FabricClientCommandSource> ctx) {
		if (!BuddiesSession.status().allowsRelayGroup()) {
			return failRelayOnly(ctx);
		}
		if (BuddiesSession.relayGroupCode() != null) {
			return fail(ctx, "beaconbuddies.group.already", codeText(BuddiesSession.relayGroupCode()));
		}
		return joined(ctx, "beaconbuddies.group.created", BuddiesSession.createRelayGroup());
	}

	private static int join(CommandContext<FabricClientCommandSource> ctx, String input) {
		if (!BuddiesSession.status().allowsRelayGroup()) {
			return failRelayOnly(ctx);
		}
		if (!BuddiesSession.joinRelayGroup(input)) {
			return fail(ctx, "beaconbuddies.group.bad_code", GroupCodes.LENGTH);
		}
		return joined(ctx, "beaconbuddies.group.joined", BuddiesSession.relayGroupCode());
	}

	private static int joined(CommandContext<FabricClientCommandSource> ctx, String key, String code) {
		ok(ctx, key, codeText(code));
		if (!BuddiesConfig.get().enabled) {
			status(ctx);
		}
		return 1;
	}

	private static int code(CommandContext<FabricClientCommandSource> ctx) {
		String code = BuddiesSession.relayGroupCode();
		if (code != null) {
			return ok(ctx, "beaconbuddies.group.code", codeText(code));
		}
		return BuddiesSession.status().allowsRelayGroup()
				? fail(ctx, "beaconbuddies.group.none")
				: failRelayOnly(ctx);
	}

	private static int chat(CommandContext<FabricClientCommandSource> ctx, String text) {
		if (!BuddiesSession.isEnabled()) {
			return fail(ctx, unavailable());
		}
		GroupPayload group = BuddiesSession.group();
		if (group != null && !group.everyone() && group.members().isEmpty()) {
			return fail(ctx, "beaconbuddies.group.none");
		}
		if (!BuddiesSession.isChatAvailable()) {
			return fail(ctx, "beaconbuddies.chat.unsupported");
		}
		BuddiesSession.sendChat(text);
		return 1;
	}

	private static int act(CommandContext<FabricClientCommandSource> ctx, GroupActionPayload.Action action, String player, String key) {
		if (player.length() > MAX_NAME_LENGTH) {
			return fail(ctx, "beaconbuddies.group.bad_name", player);
		}
		if (!BuddiesSession.sendGroupAction(action, player)) {
			return fail(ctx, unavailable());
		}
		return ok(ctx, key, player);
	}

	private static boolean hasServerGroups() {
		return BuddiesSession.source() == BuddiesSession.Source.SERVER && !isEveryone();
	}

	private static boolean isEveryone() {
		GroupPayload group = BuddiesSession.group();
		return group != null && group.everyone();
	}

	private static int failServerOnly(CommandContext<FabricClientCommandSource> ctx) {
		if (isEveryone()) {
			return fail(ctx, "beaconbuddies.group.everyone");
		}
		return BuddiesSession.status().allowsRelayGroup()
				? fail(ctx, "beaconbuddies.group.server_only")
				: fail(ctx, unavailable());
	}

	private static int failRelayOnly(CommandContext<FabricClientCommandSource> ctx) {
		if (isEveryone()) {
			return fail(ctx, "beaconbuddies.group.everyone");
		}
		return BuddiesSession.source() == BuddiesSession.Source.SERVER
				? fail(ctx, "beaconbuddies.group.relay_only")
				: fail(ctx, unavailable());
	}

	private static Component unavailable() {
		return BuddiesSession.statusText();
	}

	private static Component codeText(String code) {
		return Component.literal(code).withStyle(style -> style
				.withColor(ChatFormatting.GREEN)
				.withClickEvent(new ClickEvent.CopyToClipboard(code)));
	}

	private static boolean contains(List<String> names, String name) {
		return names.stream().anyMatch(name::equalsIgnoreCase);
	}

	private static String selfName() {
		return Minecraft.getInstance().getUser().getName();
	}

	private static List<String> members() {
		GroupPayload group = BuddiesSession.group();
		return group == null ? List.of() : group.members();
	}

	private static List<String> invites() {
		GroupPayload group = BuddiesSession.group();
		return group == null ? List.of() : group.invites();
	}

	private static List<String> kickable() {
		return members().stream().filter(name -> !name.equalsIgnoreCase(selfName())).toList();
	}

	private static List<String> invitable() {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection == null) {
			return List.of();
		}
		return connection.getOnlinePlayers().stream()
				.map(info -> info.getProfile().name())
				.filter(name -> !name.equalsIgnoreCase(selfName()) && !contains(members(), name))
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
	}
}
