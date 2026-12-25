package dev.lumen.module.impl;

import dev.lumen.LumenClient;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

/** Swaps the look of swords and axes on your screen only. */
public final class Knives extends Module {
	private final ModeSetting knife = add(new ModeSetting("Knife",
			"Karambit", "Balisong", "Shuriken", "Combat Knife", "Bayonet"));
	private final ModeSetting applyTo = add(new ModeSetting("Apply to", "Swords", "Axes", "Both"));

	public Knives() {
		super("knives", "Custom Knives", "Knife looks for swords, axes or both", Category.COMBAT);
	}

	/** The model to draw instead, or null to leave the item alone. */
	public Identifier replacement(ItemStack stack) {
		if (!isActive()) return null;
		String mode = applyTo.get();
		boolean match = (!mode.equals("Axes") && stack.is(ItemTags.SWORDS))
				|| (!mode.equals("Swords") && stack.is(ItemTags.AXES));
		return match ? LumenClient.id(knife.get().toLowerCase(java.util.Locale.ROOT).replace(' ', '_')) : null;
	}
}
