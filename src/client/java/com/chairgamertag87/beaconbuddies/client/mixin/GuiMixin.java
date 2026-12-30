package com.chairgamertag87.beaconbuddies.client.mixin;

import com.chairgamertag87.beaconbuddies.client.BuddiesHud;
import com.chairgamertag87.beaconbuddies.client.render.BuddyBeams;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// HudRenderCallback runs last, which would draw over the chat, the scoreboard and the player list.
@Mixin(Gui.class)
public class GuiMixin {
	@Inject(method = "renderCameraOverlays", at = @At("TAIL"))
	private void beaconbuddies$drawBeamLabels(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		BuddyBeams.renderLabels(graphics);
	}

	@Inject(method = "renderSleepOverlay", at = @At("HEAD"))
	private void beaconbuddies$drawBuddies(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		BuddiesHud.render(graphics);
	}
}
