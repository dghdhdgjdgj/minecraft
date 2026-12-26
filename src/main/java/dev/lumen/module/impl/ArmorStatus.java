package dev.lumen.module.impl;

import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorStatus extends Module {
	private final NumberSetting x = add(new NumberSetting("Position X %", 80, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 98, 0, 100, 1));

	public ArmorStatus() {
		super("armor", "Armor Status", "Your armor and its durability", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		List<ItemStack> worn = new ArrayList<>();
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack stack = mc.player.getItemBySlot(slot);
			if (!stack.isEmpty()) worn.add(stack);
		}
		if (worn.isEmpty()) return;
		int w = 58, h = worn.size() * 18 + 4;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put(id, left, top, w, h, x, y);
		Draw.round(g, left, top, w, h, 0x90101018);
		for (int i = 0; i < worn.size(); i++) {
			ItemStack stack = worn.get(i);
			int row = top + 2 + i * 18;
			g.fakeItem(stack, left + 3, row);
			if (stack.getMaxDamage() <= 0) continue;
			int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
			int color = percent > 50 ? 0xFF6EE7A8 : percent > 20 ? 0xFFFFD166 : 0xFFFF5D73;
			g.text(mc.font, percent + "%", left + 24, row + 4, color, true);
		}
	}
}
