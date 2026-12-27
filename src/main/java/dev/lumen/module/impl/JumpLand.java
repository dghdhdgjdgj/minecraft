package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class JumpLand extends Module {
	private final ModeSetting type = add(new ModeSetting("Particle", "Cloud", "Sparkles", "Soul flames", "Hearts"));
	private boolean grounded = true;

	public JumpLand() {
		super("jump_land", "Jump & Land", "A ring of particles when you jump or land", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		boolean now = mc.player.onGround();
		boolean jumped = grounded && !now && mc.player.getDeltaMovement().y > 0;
		boolean landed = !grounded && now;
		grounded = now;
		if (!isActive() || !(jumped || landed)) return;
		var particle = switch (type.get()) {
			case "Sparkles" -> ParticleTypes.END_ROD;
			case "Soul flames" -> ParticleTypes.SOUL_FIRE_FLAME;
			case "Hearts" -> ParticleTypes.HEART;
			default -> ParticleTypes.CLOUD;
		};
		for (int i = 0; i < 16; i++) {
			double angle = Math.PI * 2 * i / 16;
			double dx = Math.cos(angle), dz = Math.sin(angle);
			mc.level.addParticle(particle, mc.player.getX() + dx * 0.4, mc.player.getY() + 0.1, mc.player.getZ() + dz * 0.4,
					dx * 0.08, 0.01, dz * 0.08);
		}
	}
}
