package dev.lumen.setting;

import net.minecraft.client.KeyMapping;

/** A view onto a vanilla key mapping; options.txt does the saving. */
public final class KeySetting extends Setting {
	public final KeyMapping mapping;

	public KeySetting(String name, KeyMapping mapping) {
		super(name);
		this.mapping = mapping;
	}
}
