package dev.lumen.module.impl;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class PotionStatus extends TextHud {
	public PotionStatus() { super("potions", "Potion Status", "Active effects and time left", 1, 25); }

	@Override protected List<String> lines(Minecraft mc) {
		List<String> out = new ArrayList<>();
		for (var effect : mc.player.getActiveEffects()) {
			// Skips hidden effects, such as the one Fullbright uses.
			if (!effect.showIcon()) continue;
			String name = effect.getEffect().value().getDisplayName().getString();
			if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
			int seconds = effect.getDuration() / 20;
			out.add(name + "  " + (effect.isInfiniteDuration() ? "--" : String.format("%d:%02d", seconds / 60, seconds % 60)));
		}
		return out;
	}
}
