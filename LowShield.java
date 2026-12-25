package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;

public final class LowShield extends Module {
	public final NumberSetting drop = add(new NumberSetting("Lower by", 0.20, 0.0, 0.60, 0.01));

	public LowShield() {
		super("low_shield", "Low Shield", "Moves a held shield lower in first person", Category.COMBAT);
	}
}
