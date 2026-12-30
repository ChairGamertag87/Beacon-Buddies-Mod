package com.chairgamertag87.beaconbuddies.client.screen;

import com.chairgamertag87.beaconbuddies.client.BuddiesHud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class BuddiesToggle extends AbstractWidget {
	private static final int SWITCH_WIDTH = 22;
	private static final int SWITCH_HEIGHT = 10;
	private static final int KNOB_WIDTH = 8;
	private static final int ON_BG = 0xFF2E8B45;
	private static final int OFF_BG = 0xFF3A4246;
	private static final int KNOB = 0xFFF2F5F7;

	private final Component label;
	private final BooleanSupplier value;
	private final Runnable flip;

	public BuddiesToggle(int x, int y, int width, int height, Component label, BooleanSupplier value, Runnable flip) {
		super(x, y, width, height, label);
		this.label = label;
		this.value = value;
		this.flip = flip;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		boolean on = value.getAsBoolean();
		boolean highlighted = active && (isHovered() || isFocused());
		setMessage(CommonComponents.optionNameValue(label, on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF));

		Font font = Minecraft.getInstance().font;
		graphics.text(font, label, getX(), getY() + (height - font.lineHeight) / 2 + 1, active ? BuddiesHud.TEXT : BuddiesHud.MUTED, true);

		int left = getRight() - SWITCH_WIDTH;
		int top = getY() + (height - SWITCH_HEIGHT) / 2;
		int knobLeft = on ? getRight() - KNOB_WIDTH - 1 : left + 1;
		graphics.fill(left, top, getRight(), top + SWITCH_HEIGHT, !active ? BuddiesButton.BG_DISABLED : on ? ON_BG : OFF_BG);
		graphics.fill(knobLeft, top + 1, knobLeft + KNOB_WIDTH, top + SWITCH_HEIGHT - 1, active ? KNOB : OFF_BG);
		graphics.outline(left - 1, top - 1, SWITCH_WIDTH + 2, SWITCH_HEIGHT + 2, highlighted ? BuddiesButton.BORDER_HOVER : BuddiesHud.BORDER);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		flip.run();
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
