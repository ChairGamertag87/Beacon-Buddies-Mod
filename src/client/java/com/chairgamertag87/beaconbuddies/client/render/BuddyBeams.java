package com.chairgamertag87.beaconbuddies.client.render;

import com.chairgamertag87.beaconbuddies.client.BuddiesConfig;
import com.chairgamertag87.beaconbuddies.client.BuddiesSession;
import com.chairgamertag87.beaconbuddies.client.BuddyColors;
import com.chairgamertag87.beaconbuddies.client.DeathMarker;
import com.chairgamertag87.beaconbuddies.client.relay.Buddy;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class BuddyBeams implements RenderAccess.Client {
	private final Map<UUID, BeamTrack> buddies = new HashMap<>();
	private final Map<UUID, BeamTrack> deaths = new HashMap<>();
	private final List<BeamTrack> tracks = new ArrayList<>();
	private final BeamLabels labels = new BeamLabels();

	private BuddyBeams() {
	}

	public static void init() {
		RenderAccess.register(new BuddyBeams());
	}

	public static void renderLabels(GuiGraphics graphics) {
		RenderAccess.drawLabels(graphics);
	}

	@Override
	public void tick() {
		BuddiesConfig config = BuddiesConfig.get();
		if (!config.beams || !BuddiesSession.isEnabled() || !RenderAccess.hasWorld()) {
			clear();
			return;
		}
		Map<UUID, Buddy> currentBuddies = BuddiesSession.getBuddies();
		Map<UUID, DeathMarker> currentDeaths = config.deathMarkers ? BuddiesSession.getDeaths() : Map.of();
		if (currentBuddies.isEmpty() && currentDeaths.isEmpty()) {
			clear();
			return;
		}
		String dimension = RenderAccess.dimension();
		long now = System.nanoTime();
		for (int i = 0; i < tracks.size(); i++) {
			tracks.get(i).seen = false;
		}
		for (Buddy buddy : currentBuddies.values()) {
			if (buddy.dimension().equals(dimension)) {
				BeamTrack track = track(buddies, buddy.uuid(), buddy.name(), BuddyColors.of(buddy.uuid()), false);
				track.moveTo(buddy.x(), buddy.y(), buddy.z(), now);
				track.follow(RenderAccess.findPlayer(buddy.uuid()));
			}
		}
		for (DeathMarker death : currentDeaths.values()) {
			int seconds = death.secondsLeft();
			if (seconds > 0 && death.dimension().equals(dimension)) {
				BeamTrack track = track(deaths, death.uuid(), death.name(), BuddyColors.DEATH, true);
				track.moveTo(death.x(), death.y(), death.z(), now);
				track.showSeconds(seconds);
			}
		}
		for (int i = tracks.size() - 1; i >= 0; i--) {
			BeamTrack track = tracks.get(i);
			if (!track.seen) {
				tracks.remove(i);
				(track.death ? deaths : buddies).remove(track.uuid);
			}
		}
	}

	private BeamTrack track(Map<UUID, BeamTrack> known, UUID uuid, String name, int color, boolean death) {
		BeamTrack track = known.get(uuid);
		if (track == null) {
			track = new BeamTrack(uuid, name, color, death);
			known.put(uuid, track);
			tracks.add(track);
		}
		track.seen = true;
		return track;
	}

	private void clear() {
		if (!tracks.isEmpty()) {
			tracks.clear();
			buddies.clear();
			deaths.clear();
		}
	}

	private boolean updatePositions() {
		if (tracks.isEmpty() || !RenderAccess.hasWorld()) {
			return false;
		}
		long now = System.nanoTime();
		float partialTick = RenderAccess.partialTick();
		for (int i = 0; i < tracks.size(); i++) {
			tracks.get(i).update(now, partialTick);
		}
		return true;
	}

	@Override
	public boolean prepareBeams() {
		if (!updatePositions()) {
			return false;
		}
		Vec3 camera = RenderAccess.cameraPosition();
		BeamShape.beginFrame();
		for (int i = 0; i < tracks.size(); i++) {
			BeamShape.shape(tracks.get(i), camera);
		}
		return true;
	}

	@Override
	public boolean uses(RenderAccess.Layer layer) {
		for (int i = 0; i < tracks.size(); i++) {
			if (BeamShape.uses(tracks.get(i), layer)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void paint(RenderAccess.Layer layer) {
		for (int i = 0; i < tracks.size(); i++) {
			BeamShape.paint(tracks.get(i), layer);
		}
	}

	@Override
	public void drawLabels() {
		if (BuddiesConfig.get().beamLabels && updatePositions()) {
			labels.draw(tracks);
		}
	}
}
