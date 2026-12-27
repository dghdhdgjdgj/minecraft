package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.render.WorldFx;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import java.awt.Color;
import net.minecraft.client.Minecraft;

/** A glowing circle that spreads across the ground where you jumped. */
public final class JumpLand extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0x7C6CFF));
	private final BoolSetting rainbow = add(new BoolSetting("Rainbow", false));
	private final NumberSetting radius = add(new NumberSetting("Circle size", 1.3, 0.5, 3.0, 0.1));
	private final NumberSetting time = add(new NumberSetting("Fade time (seconds)", 0.8, 0.3, 2.0, 0.1));
	private final BoolSetting landing = add(new BoolSetting("Also on landing", false));
	private boolean grounded = true;

	public JumpLand() {
		super("jump_land", "Jump Circles", "A circle spreads out when you jump", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		boolean now = mc.player.onGround();
		boolean jumped = grounded && !now && mc.player.getDeltaMovement().y > 0;
		boolean landed = !grounded && now;
		grounded = now;
		if (!isActive() || !(jumped || (landed && landing.value))) return;
		int rgb = rainbow.value ? Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, 0.8f, 1f) : color.argb();
		// On take-off you are already a little above the block, so use its top.
		double y = jumped ? mc.player.yOld : mc.player.getY();
		WorldFx.ring(mc.player.getX(), y, mc.player.getZ(), (float) radius.get(), (float) time.get(), rgb);
	}
}
