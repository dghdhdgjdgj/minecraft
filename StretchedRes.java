package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class StretchedRes extends Module {
	private final ModeSetting preset = add(new ModeSetting("Aspect", "4:3", "16:10", "5:4", "Custom"));
	private final NumberSetting custom = add(new NumberSetting("Custom ratio", 1.45, 1.00, 2.40, 0.01));

	public StretchedRes() {
		super("stretched", "Stretched Resolution", "Stretches the 3D view; the HUD stays crisp", Category.VISUALS);
	}

	/** Multiplier for the projection width: target aspect divided by the window aspect. */
	public float widthScale() {
		var window = Minecraft.getInstance().getWindow();
		if (window.getWidth() <= 0 || window.getHeight() <= 0) return 1f;
		double target = switch (preset.get()) {
			case "4:3" -> 4.0 / 3.0;
			case "16:10" -> 1.6;
			case "5:4" -> 1.25;
			default -> custom.get();
		};
		return (float) (target * window.getHeight() / window.getWidth());
	}
}
