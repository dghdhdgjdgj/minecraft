package dev.lumen.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumen.Keys;
import dev.lumen.config.ConfigManager;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.*;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Immediate-style menu: every frame draws the widgets and records their hit boxes,
 * so what you click is always exactly what you see.
 */
public final class ClickGuiScreen extends Screen {
	private static final int BG = 0xF2101018, SIDE = 0xFF16161F, CARD = 0xFF1C1C28, HOVER = 0xFF242434;
	private static final int TEXT = 0xFFEDEDF5, MUTED = 0xFF8E8EA8, TRACK = 0xFF34344A;
	private static final int SIDEBAR = 112, ROW = 18;

	// Remembered while the game runs.
	private static Category category = Category.VISUALS;
	private static Module expanded;

	private interface Click { void run(double mx, double my); }
	private interface Drag { void to(double mx, double my); }
	private record Hit(int x, int y, int w, int h, Click action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private Drag drag;
	private Setting openSetting;
	private KeyMapping binding;
	private double scroll;
	private int maxScroll, clipTop, clipBottom;

	public ClickGuiScreen() {
		super(Component.literal("Lumen"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0x80000008);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		hits.clear();
		int mx = g.mouseX(), my = g.mouseY();
		int accent = ModuleManager.menu.accent.argb();
		int w = Math.min(440, width - 16), h = Math.min(280, height - 16);
		int x = (width - w) / 2, y = (height - h) / 2;

		Draw.round(g, x - 1, y - 1, w + 2, h + 2, 0x40FFFFFF);
		Draw.round(g, x, y, w, h, BG);
		g.fill(x + 1, y + 3, x + SIDEBAR, y + h - 3, SIDE);
		g.fill(x + 12, y + 13, x + 16, y + 23, accent);
		g.text(font, "LUMEN", x + 22, y + 14, TEXT, false);

		int cy = y + 38;
		for (Category c : Category.values()) {
			boolean selected = c == category;
			if (selected || inside(mx, my, x + 6, cy, SIDEBAR - 12, 20)) {
				Draw.round(g, x + 6, cy, SIDEBAR - 12, 20, selected ? HOVER : CARD);
			}
			if (selected) g.fill(x + 6, cy + 5, x + 8, cy + 15, accent);
			g.text(font, c.title, x + 14, cy + 6, selected ? TEXT : MUTED, false);
			hits.add(new Hit(x + 6, cy, SIDEBAR - 12, 20, (a, b) -> {
				category = c;
				openSetting = null;
				binding = null;
				scroll = 0;
			}));
			cy += 23;
		}
		if (ModuleManager.onDonut() && ModuleManager.menu.serverSafe.value) {
			g.text(font, "Donut safe: ON", x + 10, y + h - 16, 0xFF6EE7A8, false);
		}

		int left = x + SIDEBAR + 8, inner = w - SIDEBAR - 16;
		g.text(font, category.title, left, y + 14, TEXT, false);
		clipTop = y + 32;
		clipBottom = y + h - 8;
		int firstContentHit = hits.size();

		g.enableScissor(left, clipTop, left + inner, clipBottom);
		int top = clipTop - (int) scroll;
		int cursor = top;
		for (Module module : ModuleManager.all()) {
			if (module.category == category) cursor = card(g, module, left, cursor, inner, mx, my, accent) + 6;
		}
		if (cursor == top) {
			g.text(font, "Nothing here yet.", left + 4, cursor + 8, TEXT, false);
			g.text(font, "These modules arrive in a later step.", left + 4, cursor + 22, MUTED, false);
		}
		g.disableScissor();

		maxScroll = Math.max(0, cursor - top - (clipBottom - clipTop));
		scroll = Math.min(scroll, maxScroll);
		// Trim hit boxes to the visible area.
		for (int i = hits.size() - 1; i >= firstContentHit; i--) {
			Hit hit = hits.get(i);
			int a = Math.max(hit.y, clipTop), b = Math.min(hit.y + hit.h, clipBottom);
			if (b <= a) hits.remove(i);
			else hits.set(i, new Hit(hit.x, a, hit.w, b - a, hit.action));
		}
	}

	private int card(GuiGraphicsExtractor g, Module m, int x, int y, int w, int mx, int my, int accent) {
		boolean open = expanded == m;
		boolean locked = ModuleManager.isLocked(m);
		boolean hover = inside(mx, my, x, y, w, 30) && my >= clipTop && my < clipBottom;
		int height = 30 + (open ? settingsHeight(m) : 0);
		Draw.round(g, x, y, w, height, CARD);
		if (hover) Draw.round(g, x, y, w, 30, HOVER);

		g.text(font, m.name, x + 9, y + 6, TEXT, false);
		String info = locked ? "Locked on DonutSMP by server-safe mode" : m.description;
		g.text(font, font.plainSubstrByWidth(info, w - 52), x + 9, y + 18, locked ? 0xFFFFB454 : MUTED, false);

		hits.add(new Hit(x, y, w, 30, (a, b) -> {
			expanded = open ? null : m;
			openSetting = null;
			binding = null;
		}));
		if (m.toggleable()) {
			toggle(g, x + w - 32, y + 9, m.isEnabled(), locked ? TRACK : accent);
			// Added after the card so it takes priority.
			hits.add(new Hit(x + w - 38, y, 38, 30, (a, b) -> m.setEnabled(!m.isEnabled())));
		} else {
			g.text(font, open ? "-" : "+", x + w - 18, y + 11, MUTED, false);
		}

		if (!open) return y + height;
		int sy = y + 32;
		if (m.settings.isEmpty()) g.text(font, "No extra settings", x + 14, sy + 4, MUTED, false);
		for (Setting s : m.settings) sy = setting(g, s, x + 14, sy, w - 24, accent);
		return y + height;
	}

	private int settingsHeight(Module m) {
		if (m.settings.isEmpty()) return ROW + 4;
		int total = 4;
		for (Setting s : m.settings) {
			total += ROW;
			if (s == openSetting && s instanceof ModeSetting mode) total += mode.options.size() * 14 + 2;
			if (s == openSetting && s instanceof ColorSetting) total += 54;
		}
		return total;
	}

	private int setting(GuiGraphicsExtractor g, Setting s, int x, int y, int w, int accent) {
		g.text(font, s.name, x, y + 5, TEXT, false);
		int right = x + w;
		int next = y + ROW;

		if (s instanceof BoolSetting bool) {
			toggle(g, right - 22, y + 3, bool.value, accent);
			hits.add(new Hit(x, y, w, ROW, (a, b) -> bool.value = !bool.value));
		} else if (s instanceof NumberSetting number) {
			int barW = Math.min(100, w / 3), barX = right - barW;
			g.fill(barX, y + 8, right, y + 10, TRACK);
			int knob = barX + (int) (barW * number.fraction());
			g.fill(barX, y + 8, knob, y + 10, accent);
			Draw.round(g, knob - 3, y + 5, 6, 8, TEXT);
			String value = number.display();
			g.text(font, value, barX - font.width(value) - 8, y + 5, MUTED, false);
			Drag slide = (a, b) -> number.set(number.min + (number.max - number.min) * clamp01((a - barX) / barW));
			hits.add(new Hit(barX - 4, y, barW + 8, ROW, (a, b) -> {
				drag = slide;
				slide.to(a, b);
			}));
		} else if (s instanceof ModeSetting mode) {
			boolean open = openSetting == s;
			String label = mode.get() + (open ? "  ^" : "  v");
			int boxW = 74, boxX = right - boxW;
			Draw.round(g, boxX, y + 2, boxW, 14, TRACK);
			g.text(font, label, boxX + (boxW - font.width(label)) / 2, y + 5, TEXT, false);
			hits.add(new Hit(boxX, y + 2, boxW, 14, (a, b) -> openSetting = open ? null : s));
			if (open) {
				int oy = next;
				for (String option : mode.options) {
					Draw.round(g, boxX, oy, boxW, 13, HOVER);
					g.text(font, option, boxX + 6, oy + 3, option.equals(mode.get()) ? accent : MUTED, false);
					hits.add(new Hit(boxX, oy, boxW, 14, (a, b) -> {
						mode.set(option);
						openSetting = null;
					}));
					oy += 14;
				}
				next = oy + 2;
			}
		} else if (s instanceof ColorSetting color) {
			boolean open = openSetting == s;
			Draw.round(g, right - 26, y + 3, 26, 12, color.argb());
			hits.add(new Hit(right - 26, y + 3, 26, 12, (a, b) -> openSetting = open ? null : s));
			if (open) next = picker(g, color, right - 116, next);
		} else if (s instanceof ButtonSetting button) {
			int boxW = Math.max(60, font.width(button.label) + 12), boxX = right - boxW;
			Draw.round(g, boxX, y + 2, boxW, 14, accent);
			g.text(font, button.label, boxX + (boxW - font.width(button.label)) / 2, y + 5, TEXT, false);
			hits.add(new Hit(boxX, y + 2, boxW, 14, (a, b) -> button.action.run()));
		} else if (s instanceof KeySetting key) {
			String label = binding == key.mapping ? "Press a key..." : key.mapping.getTranslatedKeyMessage().getString();
			int boxW = Math.max(60, font.width(label) + 12), boxX = right - boxW;
			Draw.round(g, boxX, y + 2, boxW, 14, binding == key.mapping ? accent : TRACK);
			g.text(font, label, boxX + (boxW - font.width(label)) / 2, y + 5, TEXT, false);
			hits.add(new Hit(boxX, y + 2, boxW, 14, (a, b) -> binding = key.mapping));
		}
		return next;
	}

	/** Saturation/brightness square plus a hue bar. */
	private int picker(GuiGraphicsExtractor g, ColorSetting c, int x, int y) {
		int cols = 24, rows = 12, cell = 4, sw = cols * cell, sh = rows * cell;
		for (int i = 0; i < cols; i++) {
			for (int j = 0; j < rows; j++) {
				int rgb = Color.HSBtoRGB(c.hue, i / (float) (cols - 1), 1f - j / (float) (rows - 1));
				g.fill(x + i * cell, y + j * cell, x + (i + 1) * cell, y + (j + 1) * cell, 0xFF000000 | rgb);
			}
		}
		int hueX = x + sw + 8;
		for (int j = 0; j < sh; j++) {
			g.fill(hueX, y + j, hueX + 10, y + j + 1, 0xFF000000 | Color.HSBtoRGB(j / (float) sh, 1f, 1f));
		}
		int px = x + (int) (c.saturation * (sw - 3)), py = y + (int) ((1 - c.brightness) * (sh - 3));
		g.fill(px, py, px + 3, py + 3, c.brightness > 0.5f ? 0xFF000000 : 0xFFFFFFFF);
		int hy = y + (int) (c.hue * (sh - 2));
		g.fill(hueX - 2, hy, hueX + 12, hy + 2, TEXT);

		Drag square = (a, b) -> {
			c.saturation = (float) clamp01((a - x) / sw);
			c.brightness = 1f - (float) clamp01((b - y) / sh);
		};
		Drag hue = (a, b) -> c.hue = (float) Math.min(0.999, clamp01((b - y) / sh));
		hits.add(new Hit(x, y, sw, sh, (a, b) -> { drag = square; square.to(a, b); }));
		hits.add(new Hit(hueX - 2, y, 14, sh, (a, b) -> { drag = hue; hue.to(a, b); }));
		return y + 54;
	}

	private void toggle(GuiGraphicsExtractor g, int x, int y, boolean on, int accent) {
		Draw.round(g, x, y, 22, 12, on ? accent : TRACK);
		Draw.round(g, on ? x + 12 : x + 2, y + 2, 8, 8, TEXT);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (binding != null) {
			bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
			return true;
		}
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (hit.contains(event.x(), event.y())) {
				hit.action.run(event.x(), event.y());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (drag == null) return super.mouseDragged(event, dx, dy);
		drag.to(event.x(), event.y());
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		drag = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sx, double sy) {
		scroll = Math.max(0, Math.min(maxScroll, scroll - sy * 18));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (binding != null) {
			// Escape cancels and keeps the old bind, so the menu can't be left without a key.
			if (event.isEscape()) binding = null;
			else bind(InputConstants.getKey(event));
			return true;
		}
		if (Keys.MENU.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	private void bind(InputConstants.Key key) {
		binding.setKey(key);
		KeyMapping.resetMapping();
		minecraft.options.save();
		binding = null;
	}

	@Override
	public void removed() {
		ConfigManager.save();
		super.removed();
	}

	private static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static double clamp01(double v) {
		return Math.max(0, Math.min(1, v));
	}
}
