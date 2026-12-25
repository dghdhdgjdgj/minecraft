package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;

public final class ClearWater extends Module {
	public ClearWater() {
		super("clear_water", "Clear Water", "Removes underwater overlay and close-range fog", Category.VISUALS);
	}

	@Override public boolean restricted() { return true; }
}
