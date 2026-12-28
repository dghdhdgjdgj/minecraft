package dev.lumen.module.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Moves and resizes what you hold in first person. */
public final class HeldItems extends Module {
	private final NumberSetting side = add(new NumberSetting("Closer / wider", 0.0, -0.4, 0.6, 0.02));
	private final NumberSetting lift = add(new NumberSetting("Down / up", 0.0, -0.6, 0.5, 0.02));
	private final NumberSetting push = add(new NumberSetting("Distance", 0.0, -0.3, 1.0, 0.02));
	private final NumberSetting size = add(new NumberSetting("Item size", 1.0, 0.3, 1.5, 0.05));
	private final NumberSetting totem = add(new NumberSetting("Totem size", 0.6, 0.2, 1.0, 0.05));
	private final NumberSetting shield = add(new NumberSetting("Shield size", 0.75, 0.3, 1.0, 0.05));

	public HeldItems() {
		super("held_items", "Held Items", "Position and size, small totem and shield", Category.COMBAT);
	}

	public void place(PoseStack pose, ItemStack stack) {
		var player = Minecraft.getInstance().player;
		if (player == null || stack.isEmpty()) return;
		// The off hand sits mirrored on the other side of the screen.
		boolean off = ItemStack.matches(stack, player.getOffhandItem()) && !ItemStack.matches(stack, player.getMainHandItem());
		float hand = off ? -1f : 1f;
		float x = 0.56f * hand, y = -0.52f, z = -0.72f;
		float scale = (float) size.get();
		if (stack.is(Items.TOTEM_OF_UNDYING)) scale *= (float) totem.get();
		if (stack.is(Items.SHIELD)) scale *= (float) shield.get();
		// Knives have their own sliders and already allow for stretched view.
		if (ModuleManager.knives.replacement(stack) == null) {
			pose.translate(x + (float) side.get() * hand, y + (float) lift.get(), z - (float) push.get());
		} else {
			pose.translate(x, y, z);
		}
		pose.scale(scale, scale, scale);
		pose.translate(-x, -y, -z);
	}
}
