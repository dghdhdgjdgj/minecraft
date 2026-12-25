package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import net.minecraft.client.Minecraft;

/** Drives the vanilla "Show Vignette" video option, so no mixin is needed. */
public final class NoVignette extends Module {
	public NoVignette() {
		super("no_vignette", "No Vignette", "Removes the dark screen edges", Category.VISUALS);
	}

	@Override protected void onEnable() { Minecraft.getInstance().options.vignette().set(false); }
	@Override protected void onDisable() { Minecraft.getInstance().options.vignette().set(true); }
}
