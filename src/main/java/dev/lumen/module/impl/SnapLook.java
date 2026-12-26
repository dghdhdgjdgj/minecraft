package dev.lumen.module.impl;

import dev.lumen.Keys;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.KeySetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** Holds the same front view as F5 and puts your camera back when you let go. */
public final class SnapLook extends Module {
	private CameraType previous;

	public SnapLook() {
		super("snap_look", "Snap Look", "Hold a key to glance behind you", Category.UTILITY);
		add(new KeySetting("Key", Keys.SNAP));
	}

	@Override public void tick(Minecraft mc) {
		boolean held = isActive() && mc.player != null && mc.gui.screen() == null && Keys.SNAP.isDown()
				&& !ModuleManager.freelook.looking();
		if (held && previous == null) {
			previous = mc.options.getCameraType();
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
		} else if (!held) {
			restore(mc);
		}
	}

	@Override protected void onDisable() { restore(Minecraft.getInstance()); }

	private void restore(Minecraft mc) {
		if (previous == null) return;
		mc.options.setCameraType(previous);
		previous = null;
	}
}
