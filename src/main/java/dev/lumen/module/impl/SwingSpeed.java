package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;

/** Animation only: block breaking speed is not touched. */
public final class SwingSpeed extends Module {
	public final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.25, 3.0, 0.05));

	public SwingSpeed() {
		super("swing_speed", "Swing Speed", "Changes how fast your arm swings (looks only)", Category.COMBAT);
	}
}
