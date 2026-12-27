package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class AmbientParticles extends Module {
	private final ModeSetting type = add(new ModeSetting("Particle", "Snow", "Cherry petals", "Sparkles", "Soul embers", "Magic"));
	private final NumberSetting amount = add(new NumberSetting("Amount", 4, 1, 15, 1));
	private final Random random = new Random();

	public AmbientParticles() {
		super("ambient", "Ambient Particles", "Snow, petals or sparkles around you", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.level == null || mc.player == null || mc.isPaused()) return;
		var particle = switch (type.get()) {
			case "Cherry petals" -> ParticleTypes.CHERRY_LEAVES;
			case "Sparkles" -> ParticleTypes.END_ROD;
			case "Soul embers" -> ParticleTypes.SOUL_FIRE_FLAME;
			case "Magic" -> ParticleTypes.ENCHANT;
			default -> ParticleTypes.SNOWFLAKE;
		};
		for (int i = 0; i < (int) amount.get(); i++) {
			double x = mc.player.getX() + (random.nextDouble() - 0.5) * 24;
			double y = mc.player.getY() + random.nextDouble() * 9;
			double z = mc.player.getZ() + (random.nextDouble() - 0.5) * 24;
			mc.level.addParticle(particle, x, y, z, 0, -0.02, 0);
		}
	}
}
