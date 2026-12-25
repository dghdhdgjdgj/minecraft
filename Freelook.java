package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.Keys;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.KeySetting;
import dev.lumen.setting.ModeSetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

public final class Freelook extends Module {
	private final ModeSetting mode = add(new ModeSetting("Activation", "Hold", "Toggle"));
	private final BoolSetting invert = add(new BoolSetting("Invert pitch", false));

	private boolean looking;
	private float yaw, pitch;
	private CameraType previous;

	public Freelook() {
		super("freelook", "Freelook", "Look around without turning your character", Category.UTILITY);
		add(new KeySetting("Key", Keys.FREELOOK));
	}

	@Override public boolean restricted() { return true; }

	public boolean looking() { return looking; }
	public float yaw() { return yaw; }
	public float pitch() { return pitch; }

	/** Receives raw mouse deltas in the same units as Entity.turn. */
	public void turn(double dx, double dy) {
		yaw += (float) dx * 0.15f;
		pitch += (float) dy * 0.15f * (invert.value ? -1 : 1);
		pitch = Math.max(-90f, Math.min(90f, pitch));
	}

	@Override public void tick(Minecraft mc) {
		boolean clicked = false;
		while (Keys.FREELOOK.consumeClick()) clicked = !clicked;

		if (!isActive() || mc.player == null) {
			stop(mc);
		} else if (mode.get().equals("Hold")) {
			if (Keys.FREELOOK.isDown() && mc.gui.screen() == null) start(mc); else stop(mc);
		} else if (clicked) {
			if (looking) stop(mc); else start(mc);
		}
	}

	@Override protected void onDisable() { stop(Minecraft.getInstance()); }

	private void start(Minecraft mc) {
		if (looking) return;
		yaw = mc.player.getYRot();
		pitch = mc.player.getXRot();
		previous = mc.options.getCameraType();
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		looking = true;
	}

	private void stop(Minecraft mc) {
		if (!looking) return;
		looking = false;
		mc.options.setCameraType(previous);
	}
}
