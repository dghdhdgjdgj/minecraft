package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;

public final class CustomSky extends Module {
	private final ModeSetting theme = add(new ModeSetting("Theme",
			"Aurora", "Milky Way", "Snowy Mountains", "Sunset", "Blood Moon"));
	private final NumberSetting strength = add(new NumberSetting("Strength", 0.95, 0.3, 1.0, 0.05));
	private final NumberSetting speed = add(new NumberSetting("Animation speed", 1.0, 0.0, 3.0, 0.1));

	public CustomSky() {
		super("custom_sky", "Custom Sky", "Five built-in skies for the Overworld", Category.VISUALS);
	}

	public String theme() { return theme.get(); }
	public float strength() { return (float) strength.get(); }
	public float speed() { return (float) speed.get(); }
}
