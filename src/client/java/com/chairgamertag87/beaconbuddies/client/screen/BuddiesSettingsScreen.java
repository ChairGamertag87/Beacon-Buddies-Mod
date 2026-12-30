package com.chairgamertag87.beaconbuddies.client.screen;

import com.chairgamertag87.beaconbuddies.client.BuddiesConfig;
import com.chairgamertag87.beaconbuddies.client.BuddiesHud;
import com.chairgamertag87.beaconbuddies.client.BuddiesSession;
import com.chairgamertag87.beaconbuddies.client.DimensionNames;
import com.chairgamertag87.beaconbuddies.client.HudTable;
import com.chairgamertag87.beaconbuddies.client.PortalRoute;
import com.chairgamertag87.beaconbuddies.client.link.LinkStatus;
import com.chairgamertag87.beaconbuddies.network.GroupPayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;

public class BuddiesSettingsScreen extends Screen {
	private static final int PANEL_BG = 0xE8101315;
	private static final int SECTION_LINE = 0xFF2C3438;

	private static final int PAD = 6;
	private static final int GAP = 14;
	private static final int MAX_COLUMN_WIDTH = 190;
	private static final int ROW_STEP = 18;
	private static final int CONTROL_WIDTH = 76;
	private static final int CONTROL_HEIGHT = 14;
	private static final int SECTION_HEIGHT = 14;
	private static final int STATUS_ROWS = 2;
	private static final int OPTION_ROWS = 5;
	private static final int SCREEN_MARGIN = 4;

	private static final float PREVIEW_SCALE = 0.75f;
	private static final int PREVIEW_HEIGHT = 46;

	private static final List<HudTable.Row> SAMPLE = List.of(
			sample("Alex", 18),
			sample("Steve", 64),
			sample("Luna", 412),
			sample("Kai", HudTable.portalText(DimensionNames.NETHER, new PortalRoute(120, -45))),
			sample("Sam", DimensionNames.of(DimensionNames.END)));

	private record Label(Component text, int x, int y) {
	}

	private final Screen parent;
	private final List<Label> labels = new ArrayList<>();
	private BuddiesToggle glow;
	private int panelLeft;
	private int panelTop;
	private int panelWidth;
	private int panelHeight;
	private int columnWidth;
	private int leftColumn;
	private int rightColumn;
	private int statusTop;
	private int optionsTop;
	private boolean showPreview;

	public BuddiesSettingsScreen(Screen parent) {
		super(Component.translatable("beaconbuddies.screen.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		labels.clear();
		BuddiesConfig config = BuddiesConfig.get();
		columnWidth = Math.min(MAX_COLUMN_WIDTH, (width - SCREEN_MARGIN * 2 - PAD * 2 - GAP) / 2);
		panelWidth = columnWidth * 2 + GAP + PAD * 2;
		int baseHeight = BuddiesHud.TITLE_HEIGHT + PAD + ROW_STEP * STATUS_ROWS + SECTION_HEIGHT + ROW_STEP * OPTION_ROWS + PAD + CONTROL_HEIGHT + PAD;
		int previewHeight = SECTION_HEIGHT + PREVIEW_HEIGHT;
		showPreview = height - SCREEN_MARGIN * 2 >= baseHeight + previewHeight;
		panelHeight = baseHeight + (showPreview ? previewHeight : 0);
		panelLeft = (width - panelWidth) / 2;
		panelTop = (height - panelHeight) / 2;
		leftColumn = panelLeft + PAD;
		rightColumn = leftColumn + columnWidth + GAP;
		statusTop = panelTop + BuddiesHud.TITLE_HEIGHT + PAD;
		optionsTop = statusTop + ROW_STEP * STATUS_ROWS + SECTION_HEIGHT;

		addToggle("beaconbuddies.setting.mode", leftColumn, statusTop, () -> config.enabled, () -> setEnabled(!config.enabled));
		addToggle("beaconbuddies.setting.relay", leftColumn, statusTop + ROW_STEP, () -> config.relayEnabled, () -> config.relayEnabled = !config.relayEnabled)
				.setTooltip(Tooltip.create(Component.translatable("beaconbuddies.setting.relay.tooltip")));

		int y = optionsTop;
		addToggle("beaconbuddies.setting.hud_visible", leftColumn, y, () -> config.hudVisible, () -> config.hudVisible = !config.hudVisible);
		y += ROW_STEP;
		addControl("beaconbuddies.setting.hud_position", y, new BuddiesButton(controlLeft(), y, CONTROL_WIDTH, CONTROL_HEIGHT,
				() -> Component.translatable(config.hudPosition.translationKey()), () -> config.hudPosition = config.hudPosition.next()));
		y += ROW_STEP;
		addControl("beaconbuddies.setting.max_rows", y, new BuddiesSlider(controlLeft(), y, CONTROL_WIDTH, CONTROL_HEIGHT,
				BuddiesConfig.MIN_ROWS, BuddiesConfig.MAX_ROWS, () -> config.maxRows, value -> config.maxRows = value,
				value -> Component.translatable("beaconbuddies.setting.rows", value)));
		y += ROW_STEP;
		addToggle("beaconbuddies.setting.show_heads", leftColumn, y, () -> config.showHeads, () -> config.showHeads = !config.showHeads);
		y += ROW_STEP;
		addToggle("beaconbuddies.setting.distance_colors", leftColumn, y, () -> config.distanceColors, () -> config.distanceColors = !config.distanceColors);

		y = optionsTop;
		addToggle("beaconbuddies.setting.beams", rightColumn, y, () -> config.beams, () -> config.beams = !config.beams);
		y += ROW_STEP;
		addToggle("beaconbuddies.setting.beam_labels", rightColumn, y, () -> config.beamLabels, () -> config.beamLabels = !config.beamLabels);
		y += ROW_STEP;
		addToggle("beaconbuddies.setting.death_markers", rightColumn, y, () -> config.deathMarkers, () -> config.deathMarkers = !config.deathMarkers);
		y += ROW_STEP;
		glow = addToggle("beaconbuddies.setting.glow", rightColumn, y, () -> config.glow && BuddiesSession.isGlowAllowed(), () -> config.glow = !config.glow);
		glow.active = BuddiesSession.isGlowAllowed();

		addRenderableWidget(new BuddiesButton(panelLeft + panelWidth - PAD - CONTROL_WIDTH, panelTop + panelHeight - PAD - CONTROL_HEIGHT,
				CONTROL_WIDTH, CONTROL_HEIGHT, () -> CommonComponents.GUI_DONE, this::onClose));
	}

	private int controlLeft() {
		return leftColumn + columnWidth - CONTROL_WIDTH;
	}

	private BuddiesToggle addToggle(String labelKey, int x, int y, BooleanSupplier value, Runnable flip) {
		return addRenderableWidget(new BuddiesToggle(x, y, columnWidth, CONTROL_HEIGHT, Component.translatable(labelKey), value, flip));
	}

	private void addControl(String labelKey, int y, AbstractWidget widget) {
		labels.add(new Label(Component.translatable(labelKey), leftColumn, y));
		addRenderableWidget(widget);
	}

	private static void setEnabled(boolean on) {
		BuddiesConfig.get().enabled = on;
		if (BuddiesSession.isInGame()) {
			BuddiesSession.request(on);
		}
	}

	private Component connectionStatus() {
		if (BuddiesSession.isRelayRejected()) {
			return Component.translatable("beaconbuddies.screen.connection.rejected");
		}
		if (BuddiesSession.isRelayUrlInvalid()) {
			return Component.translatable("beaconbuddies.screen.connection.bad_url");
		}
		if (BuddiesSession.isRelayDown()) {
			return Component.translatable("beaconbuddies.setting.offline");
		}
		return Component.translatable(switch (BuddiesSession.status()) {
			case SOLO -> "beaconbuddies.setting.multiplayer_only";
			case WAITING -> "beaconbuddies.screen.connection.waiting";
			case BLOCKED -> "beaconbuddies.screen.connection.blocked";
			case INCOMPATIBLE -> "beaconbuddies.screen.connection.incompatible";
			case NO_SERVER_MOD, RELAY_OFF, NO_GROUP -> "beaconbuddies.screen.connection.no_server_mod";
			case SERVER -> BuddiesSession.isEnabled() ? "beaconbuddies.screen.connection.server" : "beaconbuddies.screen.connection.inactive";
			case RELAY, OFF -> BuddiesSession.isEnabled() ? "beaconbuddies.screen.connection.relay" : "beaconbuddies.screen.connection.inactive";
		});
	}

	private Component groupStatus() {
		String code = BuddiesSession.relayGroupCode();
		if (code != null) {
			return Component.translatable("beaconbuddies.screen.group.code", code);
		}
		GroupPayload group = BuddiesSession.group();
		if (group == null) {
			return BuddiesSession.status() == LinkStatus.NO_GROUP
					? Component.translatable("beaconbuddies.screen.group.none")
					: Component.empty();
		}
		if (group.everyone()) {
			return Component.translatable("beaconbuddies.screen.group.everyone");
		}
		return group.members().isEmpty()
				? Component.translatable("beaconbuddies.screen.group.none")
				: Component.translatable("beaconbuddies.screen.group.members", group.members().size());
	}

	@Override
	public void tick() {
		glow.active = BuddiesSession.isGlowAllowed();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		int right = panelLeft + panelWidth;
		BuddiesHud.drawTitleBar(graphics, font, panelLeft, right, panelTop, Component.translatable("beaconbuddies.hud.title"), title);
		graphics.fill(panelLeft, panelTop + BuddiesHud.TITLE_HEIGHT, right, panelTop + panelHeight, PANEL_BG);
		graphics.renderOutline(panelLeft - 1, panelTop - 1, panelWidth + 2, panelHeight + 2, BuddiesHud.BORDER);

		drawLabel(graphics, connectionStatus(), rightColumn, statusTop, BuddiesHud.ACCENT);
		drawLabel(graphics, groupStatus(), rightColumn, statusTop + ROW_STEP, BuddiesHud.TEXT);

		int sectionY = optionsTop - SECTION_HEIGHT;
		drawSection(graphics, Component.translatable("beaconbuddies.screen.hud"), leftColumn, leftColumn + columnWidth, sectionY);
		drawSection(graphics, Component.translatable("beaconbuddies.screen.world"), rightColumn, rightColumn + columnWidth, sectionY);
		for (Label label : labels) {
			drawLabel(graphics, label.text(), label.x(), label.y(), BuddiesHud.TEXT);
		}
		if (!glow.active) {
			int y = glow.getY() + glow.getHeight() + 1;
			for (FormattedCharSequence line : font.split(Component.translatable("beaconbuddies.setting.glow.locked"), columnWidth)) {
				graphics.drawString(font, line, rightColumn, y, BuddiesHud.MUTED, true);
				y += font.lineHeight;
			}
		}
		if (showPreview) {
			drawPreview(graphics, optionsTop + ROW_STEP * OPTION_ROWS);
		}
		super.render(graphics, mouseX, mouseY, partialTick);
	}

	private void drawLabel(GuiGraphics graphics, Component text, int x, int y, int color) {
		graphics.drawString(font, text, x, y + (CONTROL_HEIGHT - font.lineHeight) / 2 + 1, color, true);
	}

	private void drawPreview(GuiGraphics graphics, int top) {
		int right = rightColumn + columnWidth;
		drawSection(graphics, Component.translatable("beaconbuddies.screen.preview"), leftColumn, right, top);
		graphics.pose().pushPose();
		graphics.pose().translate(leftColumn, top + SECTION_HEIGHT, 0);
		graphics.pose().scale(PREVIEW_SCALE, PREVIEW_SCALE, 1);
		BuddiesHud.drawList(graphics, font, SAMPLE, 0, Math.round((right - leftColumn) / PREVIEW_SCALE), 0, BuddiesConfig.get());
		graphics.pose().popPose();
	}

	private void drawSection(GuiGraphics graphics, Component label, int left, int right, int y) {
		int labelWidth = font.width(label);
		int center = (left + right) / 2;
		int lineY = y + font.lineHeight / 2;
		graphics.hLine(left, center - labelWidth / 2 - 5, lineY, SECTION_LINE);
		graphics.hLine(center + labelWidth / 2 + 4, right - 1, lineY, SECTION_LINE);
		graphics.drawCenteredString(font, label, center, y, BuddiesHud.MUTED);
	}

	@Override
	public void removed() {
		BuddiesConfig.save();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static HudTable.Row sample(String name, double distance) {
		return new HudTable.Row(sampleId(name), name, distance, HudTable.distanceText(distance));
	}

	private static HudTable.Row sample(String name, Component elsewhere) {
		return new HudTable.Row(sampleId(name), name, Double.POSITIVE_INFINITY, elsewhere);
	}

	private static UUID sampleId(String name) {
		return UUID.nameUUIDFromBytes(("beaconbuddies:" + name).getBytes());
	}
}
