package dev.lumen.module.impl;

import dev.lumen.gui.HudEditorScreen;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ButtonSetting;
import net.minecraft.client.Minecraft;

public final class HudEditor extends Module {
	public HudEditor() {
		super("hud_editor", "HUD Layout", "Drag your HUD boxes where you want them", Category.HUD);
		add(new ButtonSetting("Move boxes", "Edit layout", () -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null) mc.gui.setScreen(new HudEditorScreen(mc.gui.screen()));
		}));
	}

	@Override public boolean toggleable() { return false; }
}
