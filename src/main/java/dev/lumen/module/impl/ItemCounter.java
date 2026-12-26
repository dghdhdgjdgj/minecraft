package dev.lumen.module.impl;

import dev.lumen.setting.BoolSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Counts what is in your own inventory. */
public final class ItemCounter extends TextHud {
	private final BoolSetting totems = add(new BoolSetting("Totems", true));
	private final BoolSetting crystals = add(new BoolSetting("End crystals", true));
	private final BoolSetting apples = add(new BoolSetting("Golden apples", true));
	private final BoolSetting pearls = add(new BoolSetting("Ender pearls", true));
	private final BoolSetting pots = add(new BoolSetting("Splash potions", true));

	public ItemCounter() { super("item_counter", "PvP Item Counter", "Totems, crystals, pots and more", 99, 55); }

	@Override protected List<String> lines(Minecraft mc) {
		List<String> out = new ArrayList<>();
		count(mc, out, totems, "Totems", Items.TOTEM_OF_UNDYING);
		count(mc, out, crystals, "Crystals", Items.END_CRYSTAL);
		count(mc, out, apples, "Gapples", Items.GOLDEN_APPLE);
		count(mc, out, pearls, "Pearls", Items.ENDER_PEARL);
		count(mc, out, pots, "Splash pots", Items.SPLASH_POTION);
		return out;
	}

	private void count(Minecraft mc, List<String> out, BoolSetting show, String label, Item item) {
		if (!show.value) return;
		var inventory = mc.player.getInventory();
		int total = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (inventory.getItem(i).is(item)) total += inventory.getItem(i).getCount();
		}
		out.add(label + "  " + total);
	}
}
