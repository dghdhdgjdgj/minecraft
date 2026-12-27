package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.render.WorldFx;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.Random;
import net.minecraft.client.Minecraft;

public final class AmbientParticles extends Module {
	private final ModeSetting type = add(new ModeSetting("Particle", "Snow", "Cherry petals", "Sparkles", "Soul embers", "Magic"));
	private final NumberSetting amount = add(new NumberSetting("Amount", 5, 1, 15, 1));
	private final NumberSetting size = add(new NumberSetting("Size", 1.0, 0.5, 3.0, 0.1));
	private final Random random = new Random();

	public AmbientParticles() {
		super("ambient", "Ambient Particles", "Snow, petals or sparkles around you", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive() || mc.level == null || mc.player == null || mc.isPaused()) return;
		String kind = type.get();
		for (int i = 0; i < (int) amount.get(); i++) {
			double x = mc.player.getX() + spread(24);
			double y = mc.player.getY() - 1 + random.nextDouble() * 10;
			double z = mc.player.getZ() + spread(24);
			float s = (float) size.get() * (0.035f + random.nextFloat() * 0.03f);
			switch (kind) {
				case "Cherry petals" -> WorldFx.dot(x, y, z, 0.3 + spread(0.4), -0.6, spread(0.5), 0, 4f, s * 1.3f,
						random.nextBoolean() ? 0xFFB7D5 : 0xF78FBC, WorldFx.Shape.DIAMOND);
				case "Sparkles" -> WorldFx.dot(x, y, z, spread(0.2), spread(0.2), spread(0.2), 0, 2.2f, s,
						0xFFF2B0, WorldFx.Shape.STAR);
				case "Soul embers" -> WorldFx.dot(x, y, z, spread(0.4), 0.5 + random.nextDouble() * 0.4, spread(0.4), 0, 3f, s * 0.9f,
						0x52E6F0, WorldFx.Shape.SQUARE);
				case "Magic" -> WorldFx.dot(x, y, z, spread(0.6), spread(0.4), spread(0.6), 0, 3f, s,
						random.nextBoolean() ? 0xB27CFF : 0x7C9CFF, WorldFx.Shape.DIAMOND);
				default -> WorldFx.dot(x, y, z, spread(0.3), -0.9, spread(0.3), 0, 4f, s * 0.8f,
						0xFFFFFF, WorldFx.Shape.SQUARE);
			}
		}
	}

	private double spread(double width) {
		return (random.nextDouble() - 0.5) * width;
	}
}
