package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.waypoint.Waypoint;
import dev.lumen.waypoint.WaypointStore;
import net.minecraft.client.Minecraft;

public final class DeathWaypoint extends Module {
	private static final String NAME = "Last death";
	private boolean dead;

	public DeathWaypoint() {
		super("death_waypoint", "Death Waypoint", "Marks where you last died", Category.UTILITY);
	}

	@Override public void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			dead = false;
			return;
		}
		boolean now = mc.player.getHealth() <= 0;
		if (now && !dead && isActive()) {
			// Only the newest death is kept for each dimension.
			for (Waypoint old : WaypointStore.here()) {
				if (old.name.equals(NAME)) WaypointStore.remove(old);
			}
			var pos = mc.player.blockPosition();
			WaypointStore.add(new Waypoint(NAME, pos.getX(), pos.getY(), pos.getZ(), 0xFFFF5D73,
					WaypointStore.currentWorld(), WaypointStore.currentDimension()));
			ModuleManager.waypoints.setEnabled(true);
		}
		dead = now;
	}
}
