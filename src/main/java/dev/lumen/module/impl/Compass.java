package dev.lumen.module.impl;

import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Compass extends Module {
	private static final String[] NAMES = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
	private final NumberSetting x = add(new NumberSetting("Position X %", 50, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 2, 0, 100, 1));

	public Compass() {
		super("compass", "Compass Bar", "Which way you are facing", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		int w = 180, h = 18;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put(id, left, top, w, h, x, y);
		Draw.round(g, left, top, w, h, 0x90101018);
		float yaw = mc.player.getYRot();
		for (int i = 0; i < NAMES.length; i++) {
			// Difference between this direction and where you look, from -180 to 180 degrees.
			float delta = ((i * 45 - yaw) % 360 + 540) % 360 - 180;
			if (Math.abs(delta) > 80) continue;
			int px = left + w / 2 + (int) delta;
			g.text(mc.font, NAMES[i], px - mc.font.width(NAMES[i]) / 2, top + 5, i % 2 == 0 ? 0xFFFFFFFF : 0xFF8E8EA8, true);
		}
		g.fill(left + w / 2, top + 1, left + w / 2 + 1, top + 4, ModuleManager.menu.accent.argb());
	}
}
