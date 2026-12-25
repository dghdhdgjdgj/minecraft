package dev.lumen.gui;

import dev.lumen.setting.NumberSetting;
import java.util.LinkedHashMap;
import java.util.Map;

/** Where each HUD box was drawn this frame, so the editor can drag it. */
public final class HudLayout {
	public record Box(int left, int top, int width, int height, NumberSetting x, NumberSetting y) {}

	private static final Map<String, Box> BOXES = new LinkedHashMap<>();

	public static void clear() { BOXES.clear(); }

	public static void put(String name, int left, int top, int width, int height, NumberSetting x, NumberSetting y) {
		BOXES.put(name, new Box(left, top, width, height, x, y));
	}

	public static Map<String, Box> boxes() { return BOXES; }

	private HudLayout() {}
}
