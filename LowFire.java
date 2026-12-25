package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;

public final class LowFire extends Module {
	public final NumberSetting drop = add(new NumberSetting("Lower by", 0.30, 0.0, 0.60, 0.01));

	public LowFire() {
		super("low_fire", "Low Fire", "Moves the first-person fire overlay down", Category.VISUALS);
	}
}
