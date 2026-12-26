package dev.lumen.module.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumen.LumenClient;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.Locale;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

/** 3D knife models for swords and axes, on your screen only. */
public final class Knives extends Module {
	private final ModeSetting knife = add(new ModeSetting("Knife",
			"Karambit", "Balisong", "Shuriken", "Combat Knife", "Bayonet"));
	private final ModeSetting applyTo = add(new ModeSetting("Apply to", "Swords", "Axes", "Both"));
	private final NumberSetting side = add(new NumberSetting("Hand left / right", -0.10, -1.0, 0.5, 0.02));
	private final NumberSetting lift = add(new NumberSetting("Hand down / up", 0.0, -0.5, 0.8, 0.02));
	private final NumberSetting push = add(new NumberSetting("Hand distance", 0.0, -0.3, 1.0, 0.02));
	private final NumberSetting size = add(new NumberSetting("Hand size", 0.90, 0.3, 1.5, 0.05));

	public Knives() {
		super("knives", "Custom Knives", "3D knives for swords, axes or both", Category.COMBAT);
	}

	/** The model to draw instead, or null to leave the item alone. */
	public Identifier replacement(ItemStack stack) {
		if (!isActive()) return null;
		String mode = applyTo.get();
		boolean match = (!mode.equals("Axes") && stack.is(ItemTags.SWORDS))
				|| (!mode.equals("Swords") && stack.is(ItemTags.AXES));
		return match ? LumenClient.id(knife.get().toLowerCase(Locale.ROOT).replace(' ', '_')) : null;
	}

	/** Moves and resizes a held knife around the usual right-hand spot. */
	public void place(PoseStack pose) {
		float x = 0.56f, y = -0.52f, z = -0.72f;
		// Stretched view widens everything, which would push the hand off the screen.
		float stretch = ModuleManager.stretched.isActive() ? ModuleManager.stretched.widthScale() : 1f;
		pose.translate(x * stretch + (float) side.get(), y + (float) lift.get(), z - (float) push.get());
		float scale = (float) size.get();
		pose.scale(scale, scale, scale);
		pose.translate(-x, -y, -z);
	}
}
