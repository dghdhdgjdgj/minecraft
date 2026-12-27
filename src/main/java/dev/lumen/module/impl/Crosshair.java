package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Crosshair extends Module {
	private final ModeSetting style = add(new ModeSetting("Style", "Cross", "Cross + dot", "Dot", "Circle", "Diamond"));
	private final NumberSetting length = add(new NumberSetting("Size", 4, 1, 12, 1));
	private final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 8, 1));
	private final NumberSetting thick = add(new NumberSetting("Thickness", 1, 1, 4, 1));
	private final ColorSetting color = add(new ColorSetting("Color", 0x40FF80));

	public Crosshair() {
		super("crosshair", "Custom Crosshair", "Your own crosshair shape and color", Category.VISUALS);
	}

	public void draw(GuiGraphicsExtractor g) {
		if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
		int c = color.argb(), t = (int) thick.get(), len = (int) length.get(), space = (int) gap.get();
		int x = (g.guiWidth() - t) / 2, y = (g.guiHeight() - t) / 2;
		String shape = style.get();
		if (shape.startsWith("Cross")) {
			g.fill(x - space - len, y, x - space, y + t, c);
			g.fill(x + t + space, y, x + t + space + len, y + t, c);
			g.fill(x, y - space - len, x + t, y - space, c);
			g.fill(x, y + t + space, x + t, y + t + space + len, c);
		}
		if (shape.equals("Dot") || shape.equals("Cross + dot")) g.fill(x, y, x + t, y + t, c);
		if (shape.equals("Diamond")) {
			int reach = Math.max(2, len);
			for (int i = 0; i < reach; i++) {
				int a = i * t, b = (reach - i) * t;
				g.fill(x + a, y - b, x + a + t, y - b + t, c);
				g.fill(x + b, y + a, x + b + t, y + a + t, c);
				g.fill(x - a, y + b, x - a + t, y + b + t, c);
				g.fill(x - b, y - a, x - b + t, y - a + t, c);
			}
		}
		if (shape.equals("Circle")) {
			int radius = space + len;
			for (int i = 0; i < 48; i++) {
				int px = x + (int) Math.round(Math.cos(i * Math.PI / 24) * radius);
				int py = y + (int) Math.round(Math.sin(i * Math.PI / 24) * radius);
				g.fill(px, py, px + t, py + t, c);
			}
		}
	}
}
