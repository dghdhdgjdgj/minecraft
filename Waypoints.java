package dev.lumen.module.impl;

import dev.lumen.Keys;
import dev.lumen.gui.Draw;
import dev.lumen.gui.WaypointScreen;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ButtonSetting;
import dev.lumen.setting.KeySetting;
import dev.lumen.waypoint.CameraState;
import dev.lumen.waypoint.Waypoint;
import dev.lumen.waypoint.WaypointStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Waypoints extends Module {
	private final BoolSetting distance = add(new BoolSetting("Show distance", true));
	private final BoolSetting edges = add(new BoolSetting("Off-screen markers", true));

	public Waypoints() {
		super("waypoints", "Waypoints", "Saved places, marked on your screen", Category.HUD);
		add(new ButtonSetting("Your waypoints", "Manage", () -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null) mc.gui.setScreen(new WaypointScreen(mc.gui.screen()));
		}));
		add(new KeySetting("New waypoint key", Keys.WAYPOINT));
	}

	@Override public void tick(Minecraft mc) {
		boolean pressed = false;
		while (Keys.WAYPOINT.consumeClick()) pressed = true;
		if (pressed && isActive() && mc.player != null && mc.gui.screen() == null) {
			mc.gui.setScreen(WaypointScreen.newHere(null));
		}
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		var camera = mc.gameRenderer.mainCamera();
		var from = camera.position();
		double yaw = Math.toRadians(CameraState.yaw), pitch = Math.toRadians(CameraState.pitch);
		double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		int w = g.guiWidth(), h = g.guiHeight();
		double tan = Math.tan(Math.toRadians(CameraState.fov(camera)) / 2);
		double aspect = w / (double) h;
		if (ModuleManager.stretched.isActive()) aspect *= ModuleManager.stretched.widthScale();

		for (Waypoint point : WaypointStore.here()) {
			if (!point.visible) continue;
			double dx = point.x + 0.5 - from.x, dy = point.y + 1.0 - from.y, dz = point.z + 0.5 - from.z;
			// Split the offset into the camera's forward, right and up directions.
			double depth = -dx * sy * cp - dy * sp + dz * cy * cp;
			double right = -dx * cy - dz * sy;
			double up = -dx * sy * sp + dy * cp + dz * cy * sp;

			double nx = right / (Math.max(Math.abs(depth), 0.01) * tan * aspect);
			double ny = up / (Math.max(Math.abs(depth), 0.01) * tan);
			boolean off = depth <= 0 || Math.abs(nx) > 0.92 || Math.abs(ny) > 0.85;
			if (off) {
				if (!edges.value) continue;
				// Directly behind has no direction, so send it to the bottom edge.
				if (depth <= 0 && Math.abs(nx) < 0.01 && Math.abs(ny) < 0.01) ny = -1;
				double scale = Math.max(Math.abs(nx) / 0.92, Math.abs(ny) / 0.85);
				nx /= scale;
				ny /= scale;
			}
			int px = (int) (w / 2.0 * (1 + nx)), py = (int) (h / 2.0 * (1 - ny));

			Draw.round(g, px - 4, py - 4, 8, 8, 0xFF000000);
			Draw.round(g, px - 3, py - 3, 6, 6, point.color);
			String label = point.name;
			if (distance.value) label += "  " + (int) Math.sqrt(dx * dx + dy * dy + dz * dz) + "m";
			int tw = mc.font.width(label);
			int tx = Math.max(2, Math.min(w - tw - 6, px - tw / 2));
			int ty = py + 18 > h ? py - 18 : py + 7;
			Draw.round(g, tx - 3, ty - 2, tw + 6, 12, 0x90101018);
			g.text(mc.font, label, tx, ty, 0xFFFFFFFF, true);
		}
	}
}
