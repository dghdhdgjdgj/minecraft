package dev.lumen.module.impl;

import java.util.List;
import net.minecraft.client.Minecraft;

public final class SpeedDisplay extends TextHud {
	private double speed;

	public SpeedDisplay() { super("speed", "Speed", "How fast you move, in blocks per second", 30, 92); }

	@Override public void tick(Minecraft mc) {
		if (mc.player == null) return;
		double dx = mc.player.getX() - mc.player.xOld, dz = mc.player.getZ() - mc.player.zOld;
		speed = Math.sqrt(dx * dx + dz * dz) * 20;
	}

	@Override protected List<String> lines(Minecraft mc) {
		return List.of(String.format("Speed  %.1f b/s", speed));
	}
}
