package com.chairgamertag87.beaconbuddies.client.render;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;

import java.util.List;

final class BeamLabels {
	private static final double HIDDEN_DISTANCE = 8;
	private static final double FULL_DISTANCE = 14;
	private static final double ANCHOR_HEIGHT = 2.4;
	private static final int HEIGHT = 12;
	private static final int HEAD_SIZE = 8;
	private static final int PADDING = 2;
	private static final int SPACING = 4;
	private static final int GAP = 4;
	private static final int POINTER = 3;
	private static final int ROW = HEIGHT + 2;
	private static final int MAX_LIFT = ROW * 5;
	private static final int SCREEN_MARGIN = 2;
	private static final int BOTTOM_MARGIN = 62;
	private static final int CROSSHAIR_CLEARANCE = 12;
	private static final int BACKGROUND = 0x101315;
	private static final int BACKGROUND_ALPHA = 0xB0;
	private static final int TEXT = 0xFFFFFF;
	private static final int MUTED = 0xB4BEC3;
	private static final int DEATH_TEXT = 0xFF8A84;
	private static final double EASING = 14;

	private BeamTrack[] order = new BeamTrack[8];
	private int count;
	private long lastFrame;

	void draw(List<BeamTrack> tracks) {
		long now = System.nanoTime();
		double elapsed = Math.min(0.1, (now - lastFrame) / 1e9);
		lastFrame = now;
		sort(tracks);
		int width = RenderAccess.guiWidth();
		int height = RenderAccess.guiHeight();
		Matrix4f matrix = RenderAccess.viewProjection();
		Vec3 camera = RenderAccess.cameraPosition();
		for (int i = 0; i < count; i++) {
			project(order[i], matrix, camera, width, height);
		}
		for (int i = 0; i < count; i++) {
			settle(i, width, height, elapsed);
		}
		float scale = RenderAccess.guiScale();
		for (int i = count - 1; i >= 0; i--) {
			if (order[i].label.visible) {
				drawLabel(order[i], scale);
			}
			order[i] = null;
		}
	}

	private void sort(List<BeamTrack> tracks) {
		count = tracks.size();
		if (order.length < count) {
			order = new BeamTrack[count * 2];
		}
		for (int i = 0; i < count; i++) {
			BeamTrack track = tracks.get(i);
			int slot = i;
			while (slot > 0 && order[slot - 1].distance > track.distance) {
				order[slot] = order[slot - 1];
				slot--;
			}
			order[slot] = track;
		}
	}

	private static void project(BeamTrack track, Matrix4f matrix, Vec3 camera, int width, int height) {
		BeamTrack.LabelState label = track.label;
		boolean wasVisible = label.visible;
		label.visible = false;
		label.hiddenAbove = 0;
		label.alpha = (float) BeamShape.smooth((track.distance - HIDDEN_DISTANCE) / (FULL_DISTANCE - HIDDEN_DISTANCE));
		if (label.alpha < 0.05F) {
			return;
		}
		double dx = track.x - camera.x;
		double dy = track.y + ANCHOR_HEIGHT - camera.y;
		double dz = track.z - camera.z;
		double clipX = matrix.m00() * dx + matrix.m10() * dy + matrix.m20() * dz + matrix.m30();
		double clipY = matrix.m01() * dx + matrix.m11() * dy + matrix.m21() * dz + matrix.m31();
		double clipW = matrix.m03() * dx + matrix.m13() * dy + matrix.m23() * dz + matrix.m33();
		if (clipW <= 0.05) {
			return;
		}
		double lowest = 1 - 2.0 * (height - BOTTOM_MARGIN) / height;
		if (clipY / clipW < lowest) {
			double climb = (lowest * clipW - clipY) / (matrix.m11() - lowest * matrix.m13());
			clipX += matrix.m10() * climb;
			clipY += matrix.m11() * climb;
			clipW += matrix.m13() * climb;
			if (climb < 0 || clipW <= 0.05) {
				return;
			}
		}
		double x = (clipX / clipW * 0.5 + 0.5) * width;
		double y = (0.5 - clipY / clipW * 0.5) * height;
		if (x < 0 || x > width || y < 0) {
			return;
		}
		track.refreshDistanceText();
		label.x = (float) x;
		label.y = (float) y;
		label.width = labelWidth(track);
		label.visible = true;
		label.settled &= wasVisible;
	}

	private void settle(int index, int width, int height, double elapsed) {
		BeamTrack.LabelState label = order[index].label;
		if (!label.visible) {
			return;
		}
		label.left = Mth.clamp(label.x - label.width / 2, SCREEN_MARGIN, Math.max(SCREEN_MARGIN, width - SCREEN_MARGIN - label.width));
		float wanted = Math.max(SCREEN_MARGIN, label.y - GAP - HEIGHT);
		label.top = wanted;
		BeamTrack.LabelState below = null;
		boolean moved = true;
		while (moved) {
			moved = avoidCrosshair(label, width, height);
			for (int i = 0; i < index; i++) {
				BeamTrack.LabelState other = order[i].label;
				if (other.visible && overlaps(label, other)) {
					label.top = other.top - ROW;
					below = other;
					moved = true;
				}
			}
		}
		if (below != null && (wanted - label.top > MAX_LIFT || label.top < SCREEN_MARGIN)) {
			label.visible = false;
			below.hiddenAbove++;
			return;
		}
		float target = wanted - label.top;
		label.shift = label.settled ? label.shift + (target - label.shift) * (float) (1 - Math.exp(-elapsed * EASING)) : target;
		label.settled = true;
		label.drawTop = wanted - label.shift;
	}

	private static boolean avoidCrosshair(BeamTrack.LabelState label, int width, int height) {
		float centerX = width / 2F;
		float centerY = height / 2F;
		if (label.left >= centerX + CROSSHAIR_CLEARANCE || label.left + label.width <= centerX - CROSSHAIR_CLEARANCE
				|| label.top >= centerY + CROSSHAIR_CLEARANCE || label.top + HEIGHT <= centerY - CROSSHAIR_CLEARANCE) {
			return false;
		}
		label.top = centerY - CROSSHAIR_CLEARANCE - HEIGHT;
		return true;
	}

	private static boolean overlaps(BeamTrack.LabelState label, BeamTrack.LabelState other) {
		return label.left < other.left + other.width + 2 && other.left < label.left + label.width + 2
				&& label.top < other.top + ROW && other.top < label.top + ROW;
	}

	private static int labelWidth(BeamTrack track) {
		int width = PADDING + HEAD_SIZE + SPACING + RenderAccess.textWidth(track.name) + SPACING + RenderAccess.textWidth(track.distanceText) + PADDING + 1;
		return track.death ? width + SPACING + RenderAccess.textWidth(track.timeText) : width;
	}

	private static void drawLabel(BeamTrack track, float scale) {
		BeamTrack.LabelState label = track.label;
		float left = Math.round(label.left * scale) / scale;
		float top = Math.round(label.drawTop * scale) / scale;
		int width = (int) label.width;
		RenderAccess.pushOffset(left, top);
		RenderAccess.fill(0, 0, width, HEIGHT - 1, faded(BACKGROUND, BACKGROUND_ALPHA, label.alpha));
		RenderAccess.fill(0, HEIGHT - 1, width, HEIGHT, faded(track.color, 0xFF, label.alpha));
		if (label.shift < 0.5F) {
			int tip = Math.round(label.x - left);
			if (tip >= POINTER && tip <= width - POINTER) {
				for (int i = 0; i < POINTER; i++) {
					RenderAccess.fill(tip - POINTER + 1 + i, HEIGHT + i, tip + POINTER - 1 - i, HEIGHT + 1 + i, faded(track.color, 0xFF, label.alpha));
				}
			}
		}
		int x = PADDING;
		RenderAccess.head(track.uuid, x, (HEIGHT - 1 - HEAD_SIZE) / 2 + 1, HEAD_SIZE, faded(0xFFFFFF, 0xFF, label.alpha));
		x += HEAD_SIZE + SPACING;
		x = drawText(track.name, x, faded(TEXT, 0xFF, label.alpha));
		x = drawText(track.distanceText, x, faded(MUTED, 0xFF, label.alpha));
		if (track.death) {
			x = drawText(track.timeText, x, faded(DEATH_TEXT, 0xFF, label.alpha));
		}
		if (label.hiddenAbove > 0) {
			if (label.hiddenShown != label.hiddenAbove) {
				label.hiddenShown = label.hiddenAbove;
				label.hiddenText = "+" + label.hiddenAbove;
			}
			RenderAccess.text(label.hiddenText, width + SPACING, 2, faded(TEXT, 0xFF, label.alpha));
		}
		RenderAccess.popOffset();
	}

	private static int drawText(String text, int x, int color) {
		RenderAccess.text(text, x, 2, color);
		return x + RenderAccess.textWidth(text) + SPACING;
	}

	private static int faded(int color, int alpha, float factor) {
		return BeamShape.withAlpha(color, alpha * factor);
	}
}
