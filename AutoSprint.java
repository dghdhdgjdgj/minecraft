package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import net.minecraft.client.Minecraft;

/** Holds the vanilla sprint key, so hunger, sneaking and item-use rules still apply. */
public final class AutoSprint extends Module {
	private boolean holding;

	public AutoSprint() {
		super("auto_sprint", "Auto Sprint", "Sprints while you move forward", Category.UTILITY);
	}

	@Override public void tick(Minecraft mc) {
		// With vanilla "Toggle Sprint" on, pressing the key flips state each time, so stay out of the way.
		boolean want = isActive() && mc.player != null && mc.gui.screen() == null
				&& !mc.options.toggleSprint().get() && mc.options.keyUp.isDown();
		if (want) {
			mc.options.keySprint.setDown(true);
			holding = true;
		} else if (holding) {
			release(mc);
		}
	}

	@Override protected void onDisable() {
		if (holding) release(Minecraft.getInstance());
	}

	private void release(Minecraft mc) {
		mc.options.keySprint.setDown(false);
		holding = false;
	}
}
