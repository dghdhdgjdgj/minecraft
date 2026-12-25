package dev.lumen.module.impl;

import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shows the tier you pick. It does not look anyone up. */
public final class PvpTier extends Module {
	private final ModeSetting tier = add(new ModeSetting("Your tier",
			"LT5", "HT5", "LT4", "HT4", "LT3", "HT3", "LT2", "HT2", "LT1", "HT1"));
	private final ModeSetting mode = add(new ModeSetting("Game mode",
			"Sword", "Axe", "Mace", "Crystal", "UHC", "Pot", "SMP"));
	private final NumberSetting x = add(new NumberSetting("Position X %", 99, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 2, 0, 100, 1));

	public PvpTier() {
		super("pvp_tier", "PvP Tier", "A badge showing your chosen tier", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		String label = mode.get() + "  " + tier.get();
		int w = mc.font.width(label) + 14, h = 16;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put("tier", left, top, w, h, x, y);
		Draw.round(g, left, top, w, h, 0x90101018);
		g.fill(left + 3, top + h - 2, left + w - 3, top + h - 1, ModuleManager.menu.accent.argb());
		g.text(mc.font, label, left + 7, top + 4, 0xFFFFFFFF, true);
	}
}
