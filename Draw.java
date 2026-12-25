package dev.lumen.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Draw {
	/** Rectangle with softly rounded corners (radius 3), built from plain fills. */
	public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
		if (w < 6 || h < 6) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		g.fill(x + 3, y, x + w - 3, y + 1, color);
		g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
		g.fill(x, y + 3, x + w, y + h - 3, color);
		g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
		g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
	}

	private Draw() {}
}
