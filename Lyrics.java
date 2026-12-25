package dev.lumen.module.impl;

import dev.lumen.filter.Profanity;
import dev.lumen.media.LyricsFetcher;
import dev.lumen.media.Spotify;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import dev.lumen.waypoint.CameraState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Lyrics extends Module {
	private final ModeSetting placement = add(new ModeSetting("Placement", "Floating", "Skybox"));
	private final ModeSetting side = add(new ModeSetting("Sky direction", "North", "East", "South", "West"));
	private final NumberSetting size = add(new NumberSetting("Size", 1.5, 0.75, 3.0, 0.25));
	private final NumberSetting offset = add(new NumberSetting("Timing (seconds)", 0.0, -3.0, 3.0, 0.1));

	private double ax, ay, az;
	private boolean anchored;
	private Long bleeped;

	public Lyrics() {
		super("lyrics", "In-World Lyrics", "Timed lyrics in the sky (needs Spotify)", Category.MEDIA);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.player == null) {
			anchored = false;
			return;
		}
		Spotify.poll();
		LyricsFetcher.update(Spotify.track());
		// The floating anchor drifts toward a spot ahead of where you look.
		double yaw = Math.toRadians(mc.player.getYRot());
		var eye = mc.player.getEyePosition();
		double tx = eye.x - Math.sin(yaw) * 9, ty = eye.y + 2.8, tz = eye.z + Math.cos(yaw) * 9;
		double ease = anchored ? 0.08 : 1;
		ax += (tx - ax) * ease;
		ay += (ty - ay) * ease;
		az += (tz - az) * ease;
		anchored = true;
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		var track = Spotify.track();
		if (track == null || !anchored) return;
		long at = track.position() + Math.round(offset.get() * 1000);
		var line = LyricsFetcher.at(at);
		if (line == null || line.getValue().isBlank()) return;
		var next = LyricsFetcher.lines().higherEntry(line.getKey());
		String now = line.getValue(), after = next == null ? "" : next.getValue();
		var filter = ModuleManager.streamer;
		if (filter.filtersLyrics()) {
			if (Profanity.found(now) && !line.getKey().equals(bleeped)) {
				bleeped = line.getKey();
				filter.bleep();
			}
			now = Profanity.censor(now);
			after = Profanity.censor(after);
		}

		var camera = mc.gameRenderer.mainCamera();
		double dx, dy, dz;
		if (placement.get().equals("Skybox")) {
			// A fixed direction with no position, so it stays put in the sky like a star.
			dx = side.get().equals("East") ? 1 : side.get().equals("West") ? -1 : 0;
			dz = side.get().equals("South") ? 1 : side.get().equals("North") ? -1 : 0;
			dy = 0.55;
		} else {
			var from = camera.position();
			dx = ax - from.x;
			dy = ay - from.y;
			dz = az - from.z;
		}
		double yaw = Math.toRadians(CameraState.yaw), pitch = Math.toRadians(CameraState.pitch);
		double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		double depth = -dx * sy * cp - dy * sp + dz * cy * cp;
		if (depth < 0.2) return;
		double right = -dx * cy - dz * sy;
		double up = -dx * sy * sp + dy * cp + dz * cy * sp;
		double tan = Math.tan(Math.toRadians(CameraState.fov(camera)) / 2);
		double aspect = g.guiWidth() / (double) g.guiHeight();
		if (ModuleManager.stretched.isActive()) aspect *= ModuleManager.stretched.widthScale();
		float px = (float) (g.guiWidth() / 2.0 * (1 + right / (depth * tan * aspect)));
		float py = (float) (g.guiHeight() / 2.0 * (1 - up / (depth * tan)));
		float scale = (float) size.get();
		if (placement.get().equals("Floating")) scale *= (float) Math.max(0.5, Math.min(1.6, 9.5 / depth));

		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(px, py);
		pose.scale(scale, scale);
		g.text(mc.font, now, -mc.font.width(now) / 2, -5, 0xFFFFFFFF, true);
		if (!after.isEmpty()) g.text(mc.font, after, -mc.font.width(after) / 2, 7, 0x90FFFFFF, true);
		pose.popMatrix();
	}
}
