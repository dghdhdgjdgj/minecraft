package dev.lumen;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/** Vanilla key mappings, so binds also show up in Options > Controls and save with the game. */
public final class Keys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(LumenClient.id("main"));

	public static final KeyMapping MENU = register("key.lumen.menu", InputConstants.KEY_RSHIFT);
	public static final KeyMapping FREELOOK = register("key.lumen.freelook", InputConstants.KEY_LALT);
	public static final KeyMapping WAYPOINT = register("key.lumen.new_waypoint",
			InputConstants.getKey("key.keyboard.grave.accent").getValue());

	public static final KeyMapping ZOOM = register("key.lumen.zoom",
			InputConstants.getKey("key.keyboard.c").getValue());
	public static final KeyMapping SNAP = register("key.lumen.snap",
			InputConstants.getKey("key.keyboard.z").getValue());

	// Unbound until you choose keys in the menu.
	public static final KeyMapping PLAY_PAUSE = register("key.lumen.play_pause", InputConstants.UNKNOWN.getValue());
	public static final KeyMapping PREVIOUS = register("key.lumen.previous", InputConstants.UNKNOWN.getValue());
	public static final KeyMapping NEXT = register("key.lumen.next", InputConstants.UNKNOWN.getValue());

	private static KeyMapping register(String name, int key) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, key, CATEGORY));
	}

	private Keys() {}
}
