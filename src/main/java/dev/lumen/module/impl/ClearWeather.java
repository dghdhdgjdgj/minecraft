package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import net.minecraft.client.Minecraft;

/** Hides rain and thunder on your screen. The server's weather is unchanged. */
public final class ClearWeather extends Module {
	public ClearWeather() {
		super("clear_weather", "Clear Weather", "Hides rain, snow and storms", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.level == null) return;
		mc.level.setRainLevel(0f);
		mc.level.setThunderLevel(0f);
	}
}
