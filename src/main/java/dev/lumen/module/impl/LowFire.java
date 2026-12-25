package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;

public final class LowFire extends Module {
	private final NumberSetting drop = add(new NumberSetting("Lower by", 0.20, 0.0, 0.60, 0.01));
	private final NumberSetting height = add(new NumberSetting("Flame height", 0.60, 0.10, 1.0, 0.05));
	private final NumberSetting opacity = add(new NumberSetting("Opacity", 0.90, 0.10, 1.0, 0.05));

	public LowFire() {
		super("low_fire", "Low Fire", "Smaller, lower first-person flames", Category.VISUALS);
	}

	public float drop() { return (float) drop.get(); }
	public float height() { return (float) height.get(); }
	public float opacity() { return (float) opacity.get(); }
}
