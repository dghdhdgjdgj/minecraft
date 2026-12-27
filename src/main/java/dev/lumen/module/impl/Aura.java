package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.render.WorldFx;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;

/** Lights circling your body, visible in third person. */
public final class Aura extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0xFF66CC));
	private final NumberSetting orbs = add(new NumberSetting("Orbs", 3, 1, 6, 1));
	private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.3, 3.0, 0.1));
	private double angle;

	public Aura() {
		super("aura", "Aura", "Lights circling you (press F5 to see)", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.player == null || mc.level == null || mc.isPaused()
				|| mc.options.getCameraType().isFirstPerson()) return;
		double step = 0.22 * speed.get();
		int count = (int) orbs.get();
		// Several small steps per tick keep the trails continuous.
		for (int s = 0; s < 4; s++) {
			angle += step / 4;
			for (int i = 0; i < count; i++) {
				double a = angle + Math.PI * 2 * i / count;
				WorldFx.dot(mc.player.getX() + Math.cos(a) * 0.75, mc.player.getY() + 1.0 + Math.sin(a * 0.7) * 0.6,
						mc.player.getZ() + Math.sin(a) * 0.75, 0, 0, 0, 0, 0.45f, 0.07f, color.argb(), WorldFx.Shape.DIAMOND);
			}
		}
	}
}
