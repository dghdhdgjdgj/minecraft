package dev.lumen.module.impl;

import dev.lumen.Keys;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.KeySetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Zoom extends Module {
	private final NumberSetting factor = add(new NumberSetting("Zoom amount", 4, 2, 8, 0.5));
	private float current = 1f;
	private long last = System.nanoTime();

	public Zoom() {
		super("zoom", "Zoom", "Hold a key to zoom in", Category.UTILITY);
		add(new KeySetting("Key", Keys.ZOOM));
	}

	/** Multiplier for the field of view, eased so it does not jump. */
	public float fovScale() {
		long now = System.nanoTime();
		float seconds = Math.min(0.1f, (now - last) / 1_000_000_000f);
		last = now;
		boolean held = isActive() && Keys.ZOOM.isDown() && Minecraft.getInstance().gui.screen() == null;
		float target = held ? (float) (1 / factor.get()) : 1f;
		current += (target - current) * Math.min(1f, seconds * 14);
		return current;
	}
}
