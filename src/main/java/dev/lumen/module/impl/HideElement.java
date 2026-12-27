package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

/** Hides one piece of the normal screen overlay while turned on. */
public final class HideElement extends Module {
	private final Identifier element;

	public HideElement(String id, String name, String description, Identifier element) {
		super(id, name, description, Category.HUD);
		this.element = element;
	}

	public void register() {
		HudElementRegistry.replaceElement(element, original -> graphics -> {
			if (!isActive()) original.extractRenderState(graphics);
		});
	}
}
