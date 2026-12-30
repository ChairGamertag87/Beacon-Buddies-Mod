package com.chairgamertag87.beaconbuddies.client.render;

import net.minecraft.world.phys.Vec3;

final class BeamShape {
	private static final double HIDDEN_DISTANCE = 8;
	private static final double FULL_DISTANCE = 24;
	private static final double TEXTURED_DISTANCE = 48;
	private static final double FLAT_DISTANCE = 80;
	private static final double CORE_RADIUS = 0.2;
	private static final double GLOW_RADIUS = 0.25;
	private static final int GLOW_ALPHA = 32;
	private static final double FLAT_CORE_ALPHA = 0.95;
	private static final double FLAT_GLOW_ALPHA = 0.5;
	private static final double FLAT_GLOW_SCALE = 3;
	private static final double FLAT_HEART_SCALE = 0.4;
	private static final double SCREEN_FRACTION = 0.006;
	private static final double MIN_PIXELS = 4;
	private static final double UNLOADED_DEPTH = 0.2;
	private static final double SKY_FADE_START = 0.5;

	private static double reach;
	private static double screenRadius;
	private static double loadedDistance;
	private static float time;

	private BeamShape() {
	}

	static void beginFrame() {
		int renderDistance = RenderAccess.renderDistanceBlocks();
		double farPlane = RenderAccess.farPlane();
		double beyondTerrain = renderDistance * 1.42 + 48;
		loadedDistance = renderDistance;
		reach = Math.min(farPlane * 0.9, Math.max(farPlane * 0.5, beyondTerrain));
		screenRadius = RenderAccess.tanHalfFov() * Math.max(SCREEN_FRACTION, MIN_PIXELS / RenderAccess.screenHeight());
		time = RenderAccess.beaconTime();
	}

	static void shape(BeamTrack track, Vec3 camera) {
		double dx = track.x - camera.x;
		double dy = track.y - camera.y;
		double dz = track.z - camera.z;
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		double above = Math.max(0, dy);
		double fade = smooth((Math.sqrt(horizontal * horizontal + above * above) - HIDDEN_DISTANCE) / (FULL_DISTANCE - HIDDEN_DISTANCE));
		double distance = Math.sqrt(horizontal * horizontal + dy * dy);
		double scale = distance > reach ? reach / distance : 1;
		double flat = smooth((horizontal - TEXTURED_DISTANCE) / (FLAT_DISTANCE - TEXTURED_DISTANCE));
		track.beamX = dx * scale;
		track.beamY = dy * scale;
		track.beamZ = dz * scale;
		track.beamHeight = reach * 1.2;
		track.beamDepth = distance * scale * UNLOADED_DEPTH * smooth((horizontal / loadedDistance - 0.75) * 4);
		track.flatRadius = Math.max(CORE_RADIUS, distance * scale * screenRadius);
		track.texturedAlpha = (float) (fade * Math.min(1, 2 * (1 - flat)));
		track.flatAlpha = (float) (fade * Math.min(1, 2 * flat));
	}

	static boolean uses(BeamTrack track, RenderAccess.Layer layer) {
		return switch (layer) {
			case SOLID -> track.texturedAlpha >= 1;
			case TEXTURED -> track.texturedAlpha > 0;
			case FLAT -> track.flatAlpha > 0;
		};
	}

	static void paint(BeamTrack track, RenderAccess.Layer layer) {
		if (!uses(track, layer)) {
			return;
		}
		double middle = track.beamHeight * SKY_FADE_START;
		switch (layer) {
			case SOLID -> paintCore(track, 0, middle, 1, 1);
			case TEXTURED -> {
				float alpha = track.texturedAlpha;
				if (alpha < 1) {
					paintCore(track, 0, middle, alpha, alpha);
				}
				paintCore(track, middle, track.beamHeight, alpha, 0);
				paintGlow(track, 0, middle, alpha, alpha);
				paintGlow(track, middle, track.beamHeight, alpha, 0);
			}
			case FLAT -> {
				if (track.beamDepth > 0) {
					paintFlat(track, -track.beamDepth, 0, 0, track.flatAlpha);
				}
				paintFlat(track, 0, middle, track.flatAlpha, track.flatAlpha);
				paintFlat(track, middle, track.beamHeight, track.flatAlpha, 0);
			}
		}
	}

	private static void paintCore(BeamTrack track, double bottom, double top, float bottomAlpha, float topAlpha) {
		double angle = Math.toRadians(time * 2.25 - 45);
		double sin = Math.sin(angle) * CORE_RADIUS;
		double cos = Math.cos(angle) * CORE_RADIUS;
		int bottomColor = withAlpha(track.color, bottomAlpha * 255);
		int topColor = withAlpha(track.color, topAlpha * 255);
		double tiling = 0.5 / CORE_RADIUS;
		paintSide(track, sin, cos, cos, -sin, bottom, top, bottomColor, topColor, tiling);
		paintSide(track, cos, -sin, -sin, -cos, bottom, top, bottomColor, topColor, tiling);
		paintSide(track, -sin, -cos, -cos, sin, bottom, top, bottomColor, topColor, tiling);
		paintSide(track, -cos, sin, sin, cos, bottom, top, bottomColor, topColor, tiling);
	}

	private static void paintGlow(BeamTrack track, double bottom, double top, float bottomAlpha, float topAlpha) {
		int bottomColor = withAlpha(track.color, bottomAlpha * GLOW_ALPHA);
		int topColor = withAlpha(track.color, topAlpha * GLOW_ALPHA);
		double r = GLOW_RADIUS;
		paintSide(track, -r, -r, r, -r, bottom, top, bottomColor, topColor, 1);
		paintSide(track, r, r, -r, r, bottom, top, bottomColor, topColor, 1);
		paintSide(track, r, -r, r, r, bottom, top, bottomColor, topColor, 1);
		paintSide(track, -r, r, -r, -r, bottom, top, bottomColor, topColor, 1);
	}

	private static void paintSide(BeamTrack track, double x0, double z0, double x1, double z1, double bottom, double top, int bottomColor, int topColor, double tiling) {
		double scroll = -time * 0.2 - Math.floor(-time * 0.1);
		double offset = scroll - Math.floor(scroll) - 1;
		float vBottom = (float) (offset + bottom * tiling);
		float vTop = (float) (offset + top * tiling);
		double y0 = track.beamY + bottom;
		double y1 = track.beamY + top;
		RenderAccess.texturedVertex(track.beamX + x0, y1, track.beamZ + z0, topColor, 1, vTop);
		RenderAccess.texturedVertex(track.beamX + x0, y0, track.beamZ + z0, bottomColor, 1, vBottom);
		RenderAccess.texturedVertex(track.beamX + x1, y0, track.beamZ + z1, bottomColor, 0, vBottom);
		RenderAccess.texturedVertex(track.beamX + x1, y1, track.beamZ + z1, topColor, 0, vTop);
	}

	private static void paintFlat(BeamTrack track, double bottom, double top, float bottomAlpha, float topAlpha) {
		double length = Math.sqrt(track.beamX * track.beamX + track.beamZ * track.beamZ);
		double sideX = -track.beamZ / length;
		double sideZ = track.beamX / length;
		double core = track.flatRadius;
		double glow = core * FLAT_GLOW_SCALE;
		double heart = core * FLAT_HEART_SCALE;
		double glowBottom = FLAT_GLOW_ALPHA * bottomAlpha;
		double glowTop = FLAT_GLOW_ALPHA * topAlpha;
		double coreBottom = FLAT_CORE_ALPHA * bottomAlpha;
		double coreTop = FLAT_CORE_ALPHA * topAlpha;
		paintStrip(track, sideX, sideZ, -glow, -core, bottom, top, track.color, 0, 0, glowBottom, glowTop);
		paintStrip(track, sideX, sideZ, -core, -heart, bottom, top, track.color, coreBottom, coreTop, coreBottom, coreTop);
		paintStrip(track, sideX, sideZ, -heart, heart, bottom, top, brighten(track.color), coreBottom, coreTop, coreBottom, coreTop);
		paintStrip(track, sideX, sideZ, heart, core, bottom, top, track.color, coreBottom, coreTop, coreBottom, coreTop);
		paintStrip(track, sideX, sideZ, core, glow, bottom, top, track.color, glowBottom, glowTop, 0, 0);
	}

	private static void paintStrip(BeamTrack track, double sideX, double sideZ, double left, double right, double bottom, double top, int color,
			double leftBottom, double leftTop, double rightBottom, double rightTop) {
		double x0 = track.beamX + sideX * left;
		double z0 = track.beamZ + sideZ * left;
		double x1 = track.beamX + sideX * right;
		double z1 = track.beamZ + sideZ * right;
		double y0 = track.beamY + bottom;
		double y1 = track.beamY + top;
		RenderAccess.flatVertex(x0, y1, z0, withAlpha(color, leftTop * 255));
		RenderAccess.flatVertex(x0, y0, z0, withAlpha(color, leftBottom * 255));
		RenderAccess.flatVertex(x1, y0, z1, withAlpha(color, rightBottom * 255));
		RenderAccess.flatVertex(x1, y1, z1, withAlpha(color, rightTop * 255));
	}

	static int withAlpha(int color, double alpha) {
		return (int) Math.round(alpha) << 24 | color & 0xFFFFFF;
	}

	static double smooth(double t) {
		double clamped = Math.min(1, Math.max(0, t));
		return clamped * clamped * (3 - 2 * clamped);
	}

	private static int brighten(int color) {
		int r = color >> 16 & 0xFF;
		int g = color >> 8 & 0xFF;
		int b = color & 0xFF;
		return r + (255 - r) / 2 << 16 | g + (255 - g) / 2 << 8 | b + (255 - b) / 2;
	}
}
