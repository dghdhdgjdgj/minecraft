package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;

public final class ItemPhysics extends Module {
	public ItemPhysics() {
		super("item_physics", "Item Physics", "Dropped items tumble, then lie flat", Category.VISUALS);
	}
}
