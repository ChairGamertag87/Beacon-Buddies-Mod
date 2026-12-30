package com.chairgamertag87.beaconbuddies.client.render;

import com.chairgamertag87.beaconbuddies.client.HudTable;

import net.minecraft.world.entity.player.Player;

import java.util.UUID;

final class BeamTrack {
	private static final double GLIDE_NANOS = 550_000_000.0;
	private static final double BLEND_NANOS = 400_000_000.0;
	private static final double TELEPORT_SQ = 64.0 * 64.0;

	final UUID uuid;
	final String name;
	final int color;
	final boolean death;

	double x;
	double y;
	double z;
	double distance;
	String distanceText = "";
	String timeText = "";
	boolean seen;

	double beamX;
	double beamY;
	double beamZ;
	double beamHeight;
	double beamDepth;
	double flatRadius;
	float texturedAlpha;
	float flatAlpha;

	final LabelState label = new LabelState();

	private Player entity;
	private boolean placed;
	private boolean local;
	private double fromX;
	private double fromY;
	private double fromZ;
	private double toX;
	private double toY;
	private double toZ;
	private long movedAt;
	private double blendX;
	private double blendY;
	private double blendZ;
	private long blendedAt;
	private long shownDistance = -1;
	private int shownSeconds = -1;

	static final class LabelState {
		boolean visible;
		float x;
		float y;
		float width;
		float left;
		float top;
		float drawTop;
		float shift;
		float alpha;
		boolean settled;
		int hiddenAbove;
		int hiddenShown;
		String hiddenText = "";
	}

	BeamTrack(UUID uuid, String name, int color, boolean death) {
		this.uuid = uuid;
		this.name = name;
		this.color = color;
		this.death = death;
	}

	void moveTo(double nextX, double nextY, double nextZ, long now) {
		if (movedAt != 0 && nextX == toX && nextY == toY && nextZ == toZ) {
			return;
		}
		double glide = glide(now);
		double currentX = lerp(glide, fromX, toX);
		double currentY = lerp(glide, fromY, toY);
		double currentZ = lerp(glide, fromZ, toZ);
		boolean jump = death || movedAt == 0 || lengthSq(nextX - currentX, nextY - currentY, nextZ - currentZ) > TELEPORT_SQ;
		fromX = jump ? nextX : currentX;
		fromY = jump ? nextY : currentY;
		fromZ = jump ? nextZ : currentZ;
		toX = nextX;
		toY = nextY;
		toZ = nextZ;
		movedAt = now;
	}

	void follow(Player player) {
		entity = player;
	}

	void showSeconds(int seconds) {
		if (seconds != shownSeconds) {
			shownSeconds = seconds;
			timeText = seconds / 60 + (seconds % 60 < 10 ? ":0" : ":") + seconds % 60;
		}
	}

	void update(long now, float partialTick) {
		boolean nowLocal = entity != null && !entity.isRemoved();
		double rawX;
		double rawY;
		double rawZ;
		if (nowLocal) {
			rawX = lerp(partialTick, entity.xo, entity.getX());
			rawY = lerp(partialTick, entity.yo, entity.getY());
			rawZ = lerp(partialTick, entity.zo, entity.getZ());
		} else {
			double glide = glide(now);
			rawX = lerp(glide, fromX, toX);
			rawY = lerp(glide, fromY, toY);
			rawZ = lerp(glide, fromZ, toZ);
		}
		if (placed && nowLocal != local) {
			boolean jump = lengthSq(x - rawX, y - rawY, z - rawZ) > TELEPORT_SQ;
			blendX = jump ? 0 : x - rawX;
			blendY = jump ? 0 : y - rawY;
			blendZ = jump ? 0 : z - rawZ;
			blendedAt = now;
		}
		local = nowLocal;
		placed = true;
		double blend = Math.max(0, 1 - (now - blendedAt) / BLEND_NANOS);
		x = rawX + blendX * blend;
		y = rawY + blendY * blend;
		z = rawZ + blendZ * blend;
		distance = RenderAccess.distanceToSelf(x, y, z);
	}

	void refreshDistanceText() {
		long rounded = Math.round(distance);
		if (rounded != shownDistance) {
			shownDistance = rounded;
			distanceText = HudTable.distanceText(distance).getString();
		}
	}

	private double glide(long now) {
		return Math.min(1, (now - movedAt) / GLIDE_NANOS);
	}

	private static double lerp(double t, double from, double to) {
		return from + (to - from) * t;
	}

	private static double lengthSq(double dx, double dy, double dz) {
		return dx * dx + dy * dy + dz * dz;
	}
}
