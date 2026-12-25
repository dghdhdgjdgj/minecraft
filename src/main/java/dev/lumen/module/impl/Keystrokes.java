package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Keystrokes extends Module {
	private static final int KEY = 22, GAP = 2, WIDTH = KEY * 3 + GAP * 2, HEIGHT = KEY * 2 + 16 * 2 + GAP * 3;

	private final NumberSetting x = add(new NumberSetting("Position X %", 1, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 45, 0, 100, 1));

	public Keystrokes() {
		super("keystrokes", "Keystrokes", "Shows W A S D, Space and Shift", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		int left = (int) ((g.guiWidth() - WIDTH) * x.get() / 100);
		int top = (int) ((g.guiHeight() - HEIGHT) * y.get() / 100);
		HudLayout.put("keys", left, top, WIDTH, HEIGHT, x, y);
		var o = mc.options;
		key(mc, g, o.keyUp, "W", left + KEY + GAP, top, KEY, KEY);
		int row = top + KEY + GAP;
		key(mc, g, o.keyLeft, "A", left, row, KEY, KEY);
		key(mc, g, o.keyDown, "S", left + KEY + GAP, row, KEY, KEY);
		key(mc, g, o.keyRight, "D", left + (KEY + GAP) * 2, row, KEY, KEY);
		row += KEY + GAP;
		key(mc, g, o.keyJump, "SPACE", left, row, WIDTH, 16);
		key(mc, g, o.keyShift, "SHIFT", left, row + 16 + GAP, WIDTH, 16);
	}

	private void key(Minecraft mc, GuiGraphicsExtractor g, KeyMapping mapping, String label, int x, int y, int w, int h) {
		boolean down = mapping.isDown();
		Draw.round(g, x, y, w, h, down ? ModuleManager.menu.accent.argb() : 0x90101018);
		g.text(mc.font, label, x + (w - mc.font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
	}
}
