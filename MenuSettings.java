package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.Keys;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.KeySetting;

public final class MenuSettings extends Module {
	public final ColorSetting accent = add(new ColorSetting("Accent color", 0x7C6CFF));
	public final BoolSetting serverSafe = add(new BoolSetting("Server-safe lock (DonutSMP)", true));

	public MenuSettings() {
		super("menu", "Menu and Safety", "Theme, menu key and server-safe lock", Category.UTILITY);
		add(new KeySetting("Menu key", Keys.MENU));
	}

	@Override public boolean toggleable() { return false; }
}
