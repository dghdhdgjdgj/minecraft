package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;

public final class GlassPlayers extends Module {
	private final NumberSetting opacity = add(new NumberSetting("Opacity", 0.45, 0.15, 0.9, 0.05));
	private final ColorSetting tint = add(new ColorSetting("Glass tint", 0xBFE6FF));
	private final BoolSetting self = add(new BoolSetting("Include yourself", true));

	public GlassPlayers() {
		super("glass_players", "Glass Characters", "See-through player bodies", Category.VISUALS);
	}

	public boolean includeSelf() { return self.value; }

	public int argb() {
		return ((int) (opacity.get() * 255) << 24) | (tint.argb() & 0xFFFFFF);
	}
}
