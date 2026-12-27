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
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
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
	private static final int ROW = 18, ITEM = 15, TOP = 36;

	// Remembered while the game runs.
	private static Module selected;
	private static String query = "";
	private static final double[] SCROLL = new double[Category.values().length];

	private interface Click { void run(double mx, double my); }
	private interface Drag { void to(double mx, double my); }
	private record Hit(int x, int y, int w, int h, Click action) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private final int[] maxScroll = new int[Category.values().length];
	private Drag drag;
	private Setting openSetting;
	private KeyMapping binding;
	private EditBox search;
	private double panelScroll;
	private int panelMax, columnWidth;

	public ClickGuiScreen() {
		super(Component.literal("Lumen"));
	}

	@Override
	protected void init() {
		search = new EditBox(font, width - 158, 10, 150, 18, Component.literal("Search"));
		search.setMaxLength(32);
		search.setValue(query);
		search.setResponder(value -> query = value);
		addRenderableWidget(search);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0xC808080C);
		g.fill(0, TOP - 2, width, TOP - 1, 0x30FFFFFF);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		hits.clear();
		int mx = g.mouseX(), my = g.mouseY();
		int accent = ModuleManager.menu.accent.argb();
		g.fill(10, 13, 14, 23, accent);
		g.text(font, "LUMEN", 20, 14, TEXT, false);
		g.text(font, "Left click: on / off    Right click: settings", 66, 14, MUTED, false);
		if (query.isEmpty() && !search.isFocused()) g.text(font, "Search...", width - 154, 15, MUTED, false);
		if (ModuleManager.onDonut() && ModuleManager.menu.serverSafe.value) {
			g.text(font, "Donut safe: ON", 8, height - 12, 0xFF6EE7A8, false);
		}

		Category[] categories = Category.values();
		columnWidth = (width - 8) / categories.length;
		String wanted = query.trim().toLowerCase(Locale.ROOT);
		int listTop = TOP + 20, listBottom = height - 16;
		for (int c = 0; c < categories.length; c++) {
			int x = 4 + c * columnWidth, w = columnWidth - 4;
			List<Module> modules = new ArrayList<>();
			for (Module module : ModuleManager.all()) {
				if (module.category == categories[c] && (wanted.isEmpty()
						|| (module.name + " " + module.description).toLowerCase(Locale.ROOT).contains(wanted))) {
					modules.add(module);
				}
			}
			Draw.round(g, x, TOP + 2, w, listBottom - TOP, BG);
			g.text(font, font.plainSubstrByWidth(categories[c].title, w - 24), x + 6, TOP + 7, TEXT, false);
			String count = Integer.toString(modules.size());
			g.text(font, count, x + w - 6 - font.width(count), TOP + 7, MUTED, false);
			g.fill(x + 4, listTop - 3, x + w - 4, listTop - 2, 0x30FFFFFF);

			maxScroll[c] = Math.max(0, modules.size() * ITEM - (listBottom - listTop));
			SCROLL[c] = Math.min(SCROLL[c], maxScroll[c]);
			g.enableScissor(x, listTop, x + w, listBottom);
			int y = listTop - (int) SCROLL[c];
			for (Module module : modules) {
				if (y + ITEM > listTop && y < listBottom) row(g, module, x, y, w, mx, my, accent, listTop, listBottom);
				y += ITEM;
			}
			g.disableScissor();
		}
		if (selected != null) panel(g, mx, my, accent);
	}

	private void row(GuiGraphicsExtractor g, Module m, int x, int y, int w, int mx, int my, int accent, int top, int bottom) {
		boolean locked = ModuleManager.isLocked(m);
		boolean on = m.isEnabled();
		if (selected == null && inside(mx, my, x + 2, y, w - 4, ITEM) && my >= top && my < bottom) {
			Draw.round(g, x + 2, y, w - 4, ITEM, HOVER);
		}
		if (on) g.fill(x + 3, y + 3, x + 5, y + ITEM - 3, locked ? 0xFFFFB454 : accent);
		int color = locked ? 0xFFFFB454 : on || !m.toggleable() ? TEXT : MUTED;
		g.text(font, font.plainSubstrByWidth(m.name, w - 14), x + 9, y + 4, color, false);
		int clippedTop = Math.max(y, top), clippedHeight = Math.min(y + ITEM, bottom) - clippedTop;
		hits.add(new Hit(x + 2, clippedTop, w - 4, clippedHeight, (a, b) -> {
			if (m.toggleable()) m.setEnabled(!m.isEnabled()); else open(m);
		}));
	}

	private void open(Module module) {
		selected = module;
		openSetting = null;
		binding = null;
		panelScroll = 0;
	}

	private int panelX() { return (width - panelW()) / 2; }
	private int panelW() { return Math.min(260, width - 20); }
	private int panelH() { return Math.min(Math.max(96, settingsHeight(selected) + 44), height - TOP - 12); }
	private int panelY() { return Math.max(TOP + 4, (height - panelH()) / 2); }

	private void panel(GuiGraphicsExtractor g, int mx, int my, int accent) {
		// Everything behind the panel stops reacting to clicks.
		hits.clear();
		int x = panelX(), y = panelY(), w = panelW(), h = panelH();
		g.fill(0, TOP, width, height, 0x90000000);
		Draw.round(g, x - 1, y - 1, w + 2, h + 2, 0x50FFFFFF);
		Draw.round(g, x, y, w, h, CARD);
		g.text(font, selected.name, x + 10, y + 8, TEXT, false);
		g.text(font, font.plainSubstrByWidth(selected.description, w - 20), x + 10, y + 20, MUTED, false);
		g.text(font, "x", x + w - 14, y + 7, MUTED, false);
		hits.add(new Hit(x + w - 20, y + 2, 18, 18, (a, b) -> selected = null));
		if (selected.toggleable()) {
			Module module = selected;
			toggle(g, x + w - 46, y + 6, module.isEnabled(), accent);
			hits.add(new Hit(x + w - 46, y + 6, 22, 12, (a, b) -> module.setEnabled(!module.isEnabled())));
		}

		int top = y + 34, bottom = y + h - 6;
		panelMax = Math.max(0, settingsHeight(selected) - (bottom - top));
		panelScroll = Math.min(panelScroll, panelMax);
		int first = hits.size();
		g.enableScissor(x, top, x + w, bottom);
		int sy = top - (int) panelScroll;
		if (selected.settings.isEmpty()) g.text(font, "No extra settings", x + 10, sy + 5, MUTED, false);
		for (Setting s : selected.settings) sy = setting(g, s, x + 10, sy, w - 20, accent);
		g.disableScissor();
		for (int i = hits.size() - 1; i >= first; i--) {
			Hit hit = hits.get(i);
			int a = Math.max(hit.y, top), b = Math.min(hit.y + hit.h, bottom);
			if (b <= a) hits.remove(i);
			else hits.set(i, new Hit(hit.x, a, hit.w, b - a, hit.action));
		}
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
		if (selected == null && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			Category[] categories = Category.values();
			int column = (int) ((event.x() - 4) / Math.max(1, columnWidth));
			int listTop = TOP + 20;
			if (column >= 0 && column < categories.length && event.y() >= listTop && event.y() < height - 16) {
				String wanted = query.trim().toLowerCase(Locale.ROOT);
				int index = (int) ((event.y() - listTop + SCROLL[column]) / ITEM);
				List<Module> modules = ModuleManager.all().stream().filter(m -> m.category == categories[column]
						&& (wanted.isEmpty() || (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(wanted))).toList();
				if (index < modules.size()) open(modules.get(index));
			}
			return true;
		}
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (hit.contains(event.x(), event.y())) {
				setFocused(null);
				hit.action.run(event.x(), event.y());
				return true;
			}
		}
		if (selected != null) {
			// Clicking outside the panel closes it.
			if (!inside(event.x(), event.y(), panelX(), panelY(), panelW(), panelH())) selected = null;
			return true;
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
		if (selected != null) {
			panelScroll = Math.max(0, Math.min(panelMax, panelScroll - sy * 18));
			return true;
		}
		int column = (int) ((mx - 4) / Math.max(1, columnWidth));
		if (column >= 0 && column < SCROLL.length) {
			SCROLL[column] = Math.max(0, Math.min(maxScroll[column], SCROLL[column] - sy * ITEM * 2));
		}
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
		if (event.isEscape() && selected != null) {
			selected = null;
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
