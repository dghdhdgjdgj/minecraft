package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Gives a hidden, client-only night vision effect and takes back only its own. */
public final class Fullbright extends Module {
	public Fullbright() {
		super("fullbright", "Fullbright", "See clearly in caves and at night", Category.VISUALS);
	}

	@Override public boolean restricted() { return true; }

	@Override public void tick(Minecraft mc) {
		if (mc.player == null) return;
		if (isActive()) {
			if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
				mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
			}
		} else {
			var effect = mc.player.getEffect(MobEffects.NIGHT_VISION);
			// A real potion or beacon effect has a timer or an icon, so it is left alone.
			if (effect != null && effect.isInfiniteDuration() && !effect.isVisible() && !effect.showIcon()) {
				mc.player.removeEffect(MobEffects.NIGHT_VISION);
			}
		}
	}
}
