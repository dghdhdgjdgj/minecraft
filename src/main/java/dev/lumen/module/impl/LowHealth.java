package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class LowHealth extends Module {
	private final NumberSetting hearts = add(new NumberSetting("Warn below (hearts)", 4, 1, 9, 1));

	public LowHealth() {
		super("low_health", "Low Health Warning", "Red screen edges when you are hurt", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		if (!mc.player.isAlive() || mc.player.getHealth() > hearts.get() * 2) return;
		int w = g.guiWidth(), h = g.guiHeight();
		double pulse = 0.6 + 0.4 * Math.sin(System.currentTimeMillis() / 180.0);
		for (int i = 0; i < 10; i++) {
			int color = (int) (pulse * (100 - i * 10)) << 24 | 0xD01020;
			int t = i * 3;
			g.fill(t, t, w - t, t + 3, color);
			g.fill(t, h - t - 3, w - t, h - t, color);
			g.fill(t, t + 3, t + 3, h - t - 3, color);
			g.fill(w - t - 3, t + 3, w - t, h - t - 3, color);
		}
	}
}
