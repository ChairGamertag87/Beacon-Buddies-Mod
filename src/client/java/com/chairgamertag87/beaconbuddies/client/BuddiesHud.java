package com.chairgamertag87.beaconbuddies.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.List;
import java.util.UUID;

public class BuddiesHud implements HudElement {
	public static final int ACCENT = 0xFF7FF5E8;
	public static final int TITLE_BG = 0xF0105E5A;
	public static final int TITLE_HIGHLIGHT = 0xFF2BB5A8;
	public static final int BORDER = 0xFF2C3438;
	public static final int TEXT = 0xFFFFFFFF;
	public static final int MUTED = 0xFF8A9499;
	public static final int TITLE_HEIGHT = 13;

	private static final int MARGIN = 4;
	private static final int EFFECT_ROW_HEIGHT = 26;
	private static final int PADDING = 5;
	private static final int ROW_HEIGHT = 11;
	private static final int EDGE_WIDTH = 2;
	private static final int HEAD_SIZE = 8;
	private static final int DETAIL_GAP = 8;

	private static final int LIST_BG = 0xA0101315;
	private static final int ELSEWHERE = 0xFFD5DCDF;
	private static final int NEAR = 0xFF5BD873;
	private static final int MID = 0xFFE9C54A;
	private static final int FAR = 0xFFE5574E;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		BuddiesConfig config = BuddiesConfig.get();
		if (client.gui.hud.isHidden() || !config.hudVisible || !BuddiesSession.isEnabled()) {
			return;
		}
		int top = config.hudPosition == BuddiesConfig.HudPosition.TOP_RIGHT ? topBelowEffects(client) : MARGIN;
		drawList(graphics, client.font, HudTable.rows(client), MARGIN, graphics.guiWidth() - MARGIN, top, config);
	}

	public static void drawList(GuiGraphicsExtractor graphics, Font font, List<HudTable.Row> rows, int areaLeft, int areaRight, int top, BuddiesConfig config) {
		if (rows.isEmpty()) {
			return;
		}
		List<HudTable.Row> shown = rows.subList(0, Math.min(rows.size(), config.maxRows));
		int hidden = rows.size() - shown.size();
		Component more = Component.translatable("beaconbuddies.hud.more", hidden);

		int nameOffset = EDGE_WIDTH + 3 + (config.showHeads ? HEAD_SIZE + 3 : 0);
		int width = hidden > 0 ? nameOffset + font.width(more) + PADDING : 0;
		for (HudTable.Row row : shown) {
			width = Math.max(width, nameOffset + font.width(row.name()) + DETAIL_GAP + font.width(row.detail()) + PADDING);
		}
		int left = switch (config.hudPosition) {
			case TOP_LEFT -> areaLeft;
			case TOP_CENTER -> (areaLeft + areaRight - width) / 2;
			case TOP_RIGHT -> areaRight - width;
		};
		int right = left + width;
		graphics.fill(left, top, right, top + (shown.size() + (hidden > 0 ? 1 : 0)) * ROW_HEIGHT, LIST_BG);

		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		int textOffset = (ROW_HEIGHT - font.lineHeight) / 2 + 1;
		int y = top;
		for (HudTable.Row row : shown) {
			graphics.fill(left, y, left + EDGE_WIDTH, y + ROW_HEIGHT, 0xFF000000 | BuddyColors.of(row.uuid()));
			if (config.showHeads) {
				PlayerFaceExtractor.extractRenderState(graphics, skinOf(connection, row.uuid()), left + EDGE_WIDTH + 3, y + (ROW_HEIGHT - HEAD_SIZE) / 2, HEAD_SIZE);
			}
			graphics.text(font, row.name(), left + nameOffset, y + textOffset, TEXT, true);
			graphics.text(font, row.detail(), right - PADDING - font.width(row.detail()), y + textOffset, detailColor(row, config), true);
			y += ROW_HEIGHT;
		}
		if (hidden > 0) {
			graphics.text(font, more, left + nameOffset, y + textOffset, ELSEWHERE, true);
		}
	}

	public static void drawTitleBar(GuiGraphicsExtractor graphics, Font font, int left, int right, int top, Component title, Component trailing) {
		graphics.fill(left, top, right, top + TITLE_HEIGHT, TITLE_BG);
		graphics.horizontalLine(left, right - 1, top, TITLE_HIGHLIGHT);
		int textY = top + (TITLE_HEIGHT - font.lineHeight) / 2 + 1;
		drawDiamond(graphics, left + PADDING + 2, top + TITLE_HEIGHT / 2);
		graphics.text(font, title, left + PADDING + 8, textY, TEXT, true);
		graphics.text(font, trailing, right - PADDING - font.width(trailing), textY, ACCENT, true);
	}

	private static int topBelowEffects(Minecraft client) {
		boolean beneficial = false;
		boolean harmful = false;
		if (client.player != null) {
			for (MobEffectInstance effect : client.player.getActiveEffects()) {
				if (!effect.showIcon()) {
					continue;
				}
				if (effect.getEffect().value().isBeneficial()) {
					beneficial = true;
				} else {
					harmful = true;
				}
			}
		}
		if (harmful) {
			return EFFECT_ROW_HEIGHT * 2 + MARGIN;
		}
		return beneficial ? EFFECT_ROW_HEIGHT + MARGIN : MARGIN;
	}

	private static int detailColor(HudTable.Row row, BuddiesConfig config) {
		if (row.otherDimension()) {
			return ELSEWHERE;
		}
		if (!config.distanceColors) {
			return TEXT;
		}
		if (row.distance() < 50) {
			return NEAR;
		}
		return row.distance() < 200 ? MID : FAR;
	}

	private static PlayerSkin skinOf(ClientPacketListener connection, UUID uuid) {
		PlayerInfo info = connection != null ? connection.getPlayerInfo(uuid) : null;
		return info != null ? info.getSkin() : DefaultPlayerSkin.get(uuid);
	}

	private static void drawDiamond(GuiGraphicsExtractor graphics, int cx, int cy) {
		graphics.fill(cx, cy - 2, cx + 1, cy + 3, ACCENT);
		graphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, ACCENT);
		graphics.fill(cx - 2, cy, cx + 3, cy + 1, ACCENT);
	}
}
