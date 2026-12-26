package dev.lumen.module.impl;

import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.NumberSetting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A movable box of text lines; subclasses only say what the lines are. */
public abstract class TextHud extends Module {
	private final NumberSetting x, y;

	protected TextHud(String id, String name, String description, int defaultX, int defaultY) {
		super(id, name, description, Category.HUD);
		x = add(new NumberSetting("Position X %", defaultX, 0, 100, 1));
		y = add(new NumberSetting("Position Y %", defaultY, 0, 100, 1));
	}

	protected abstract List<String> lines(Minecraft mc);

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		List<String> lines = lines(mc);
		if (lines.isEmpty()) return;
		int w = 0;
		for (String line : lines) w = Math.max(w, mc.font.width(line));
		w += 14;
		int h = lines.size() * 11 + 7;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put(id, left, top, w, h, x, y);
		Draw.round(g, left, top, w, h, 0x90101018);
		g.fill(left, top + 3, left + 2, top + h - 3, ModuleManager.menu.accent.argb());
		for (int i = 0; i < lines.size(); i++) g.text(mc.font, lines.get(i), left + 8, top + 5 + i * 11, 0xFFFFFFFF, true);
	}
}
