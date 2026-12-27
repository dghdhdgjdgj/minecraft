package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.render.WorldFx;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Trail extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0x40E0FF));
	private final NumberSetting length = add(new NumberSetting("Length (seconds)", 1.0, 0.3, 3.0, 0.1));

	public Trail() {
		super("trail", "Trail", "A glowing trail behind your feet", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.player == null || mc.level == null || mc.isPaused()) return;
		var p = mc.player;
		double dx = p.getX() - p.xOld, dy = p.getY() - p.yOld, dz = p.getZ() - p.zOld;
		if (dx * dx + dy * dy + dz * dz < 0.001) return;
		for (int i = 0; i < 5; i++) {
			double t = i / 5.0;
			WorldFx.dot(p.xOld + dx * t, p.yOld + dy * t + 0.15, p.zOld + dz * t, 0, 0, 0, 0,
					(float) length.get(), 0.09f, color.argb(), WorldFx.Shape.DIAMOND);
		}
	}
}
