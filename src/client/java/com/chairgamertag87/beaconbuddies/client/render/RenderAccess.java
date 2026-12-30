package com.chairgamertag87.beaconbuddies.client.render;

import com.chairgamertag87.beaconbuddies.client.mixin.GameRendererAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.UUID;

final class RenderAccess {
	enum Layer {
		SOLID, TEXTURED, FLAT
	}

	interface Client {
		void tick();

		boolean prepareBeams();

		boolean uses(Layer layer);

		void paint(Layer layer);

		void drawLabels();
	}

	private static final int FULL_BRIGHT = 0xF000F0;
	private static final Layer[] LAYERS = Layer.values();

	private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
	private static final Quaternionf VIEW_ROTATION = new Quaternionf();

	private static Client client;
	private static PoseStack.Pose pose;
	private static VertexConsumer buffer;
	private static GuiGraphics graphics;

	private RenderAccess() {
	}

	static void register(Client target) {
		client = target;
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> client.tick());
		WorldRenderEvents.AFTER_ENTITIES.register(RenderAccess::drawBeams);
	}

	private static void drawBeams(WorldRenderContext context) {
		if (isHudHidden() || isBlinded() || !client.prepareBeams()) {
			return;
		}
		pose = context.matrixStack().last();
		for (Layer layer : LAYERS) {
			if (client.uses(layer)) {
				buffer = context.consumers().getBuffer(renderType(layer));
				client.paint(layer);
			}
		}
		pose = null;
		buffer = null;
	}

	static void drawLabels(GuiGraphics current) {
		if (isHudHidden() || isBlinded()) {
			return;
		}
		graphics = current;
		client.drawLabels();
		graphics = null;
	}

	private static RenderType renderType(Layer layer) {
		return switch (layer) {
			case SOLID -> RenderType.beaconBeam(BeaconRenderer.BEAM_LOCATION, false);
			case TEXTURED -> RenderType.beaconBeam(BeaconRenderer.BEAM_LOCATION, true);
			case FLAT -> RenderType.debugQuads();
		};
	}

	static void texturedVertex(double x, double y, double z, int color, float u, float v) {
		buffer.vertex(pose.pose(), (float) x, (float) y, (float) z).color(color).uv(u, v)
				.overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
	}

	static void flatVertex(double x, double y, double z, int color) {
		buffer.vertex(pose.pose(), (float) x, (float) y, (float) z).color(color).endVertex();
	}

	private static boolean isHudHidden() {
		return Minecraft.getInstance().options.hideGui;
	}

	private static boolean isBlinded() {
		Player player = Minecraft.getInstance().player;
		return player == null || player.hasEffect(MobEffects.BLINDNESS) || player.hasEffect(MobEffects.DARKNESS);
	}

	static boolean hasWorld() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level != null && minecraft.player != null;
	}

	static String dimension() {
		return Minecraft.getInstance().level.dimension().location().toString();
	}

	static Player findPlayer(UUID uuid) {
		return Minecraft.getInstance().level.getPlayerByUUID(uuid);
	}

	static double distanceToSelf(double x, double y, double z) {
		return Math.sqrt(Minecraft.getInstance().player.distanceToSqr(x, y, z));
	}

	static float partialTick() {
		return Minecraft.getInstance().getFrameTime();
	}

	static float beaconTime() {
		return Math.floorMod(Minecraft.getInstance().level.getGameTime(), 40) + partialTick();
	}

	static Vec3 cameraPosition() {
		return camera().getPosition();
	}

	static double tanHalfFov() {
		return Math.tan(Math.toRadians(fov()) * 0.5);
	}

	static int renderDistanceBlocks() {
		return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
	}

	static double farPlane() {
		return renderDistanceBlocks() * 4;
	}

	static int screenHeight() {
		return Minecraft.getInstance().getWindow().getHeight();
	}

	static Matrix4f viewProjection() {
		GameRenderer renderer = Minecraft.getInstance().gameRenderer;
		VIEW_ROTATION.rotationX((float) Math.toRadians(camera().getXRot())).rotateY((float) Math.toRadians(camera().getYRot() + 180));
		return VIEW_PROJECTION.set(renderer.getProjectionMatrix(fov())).rotate(VIEW_ROTATION);
	}

	private static double fov() {
		Minecraft minecraft = Minecraft.getInstance();
		return ((GameRendererAccessor) minecraft.gameRenderer).beaconbuddies$getFov(camera(), minecraft.getFrameTime(), true);
	}

	private static Camera camera() {
		return Minecraft.getInstance().gameRenderer.getMainCamera();
	}

	static int guiWidth() {
		return graphics.guiWidth();
	}

	static int guiHeight() {
		return graphics.guiHeight();
	}

	static float guiScale() {
		return (float) Minecraft.getInstance().getWindow().getGuiScale();
	}

	static void pushOffset(float x, float y) {
		graphics.pose().pushPose();
		graphics.pose().translate(x, y, 0);
	}

	static void popOffset() {
		graphics.pose().popPose();
	}

	static void fill(int x0, int y0, int x1, int y1, int color) {
		graphics.fill(x0, y0, x1, y1, color);
	}

	static void text(String text, int x, int y, int color) {
		graphics.drawString(Minecraft.getInstance().font, text, x, y, color, true);
	}

	static int textWidth(String text) {
		return Minecraft.getInstance().font.width(text);
	}

	static void head(UUID uuid, int x, int y, int size, int color) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		PlayerInfo info = connection != null ? connection.getPlayerInfo(uuid) : null;
		ResourceLocation skin = info != null ? info.getSkinLocation() : DefaultPlayerSkin.getDefaultSkin(uuid);
		RenderSystem.enableBlend();
		graphics.setColor(1.0F, 1.0F, 1.0F, (color >>> 24) / 255.0F);
		PlayerFaceRenderer.draw(graphics, skin, x, y, size);
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
