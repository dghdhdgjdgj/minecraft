package dev.lumen.module.impl;

import java.util.List;
import net.minecraft.client.Minecraft;

public final class Saturation extends TextHud {
	public Saturation() { super("saturation", "Saturation", "Your hidden food saturation", 60, 92); }

	@Override protected List<String> lines(Minecraft mc) {
		var food = mc.player.getFoodData();
		return List.of(String.format("Food  %d   Saturation  %.1f", food.getFoodLevel(), food.getSaturationLevel()));
	}
}
