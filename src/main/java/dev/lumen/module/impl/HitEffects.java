package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.render.WorldFx;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.Random;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Extra particles when you hit or defeat something. Only you see them. */
public final class HitEffects extends Module {
	private final ModeSetting hit = add(new ModeSetting("Hit particle", "Crit", "Sharpness", "Hearts", "Notes", "Flames"));
	private final NumberSetting amount = add(new NumberSetting("Amount", 10, 2, 40, 1));
	private final BoolSetting sound = add(new BoolSetting("Hit sound", false));
	private final ModeSetting kill = add(new ModeSetting("Kill effect", "Totem", "Explosion", "Fireworks", "None"));
	private final Random random = new Random();
	private LivingEntity target;
	private long hitAt;

	public HitEffects() {
		super("hit_effects", "Hit & Kill Effects", "Particles when you hit or defeat something", Category.COMBAT);
	}

	public static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			Minecraft mc = Minecraft.getInstance();
			if (level.isClientSide() && player == mc.player && ModuleManager.hitEffects.isActive()) {
				ModuleManager.hitEffects.onHit(mc, entity);
			}
			// Never changes the attack itself.
			return InteractionResult.PASS;
		});
	}

	private void onHit(Minecraft mc, Entity entity) {
		for (int i = 0; i < (int) amount.get(); i++) {
			int rgb = switch (hit.get()) {
				case "Sharpness" -> 0x55F0FF;
				case "Hearts" -> 0xFF3B5C;
				case "Notes" -> java.awt.Color.HSBtoRGB(random.nextFloat(), 0.8f, 1f);
				case "Flames" -> random.nextBoolean() ? 0xFF8A1E : 0xFFD23A;
				default -> 0xFFE08A;
			};
			WorldFx.Shape shape = switch (hit.get()) {
				case "Hearts" -> WorldFx.Shape.HEART;
				case "Flames" -> WorldFx.Shape.SQUARE;
				case "Notes" -> WorldFx.Shape.DIAMOND;
				default -> WorldFx.Shape.STAR;
			};
			WorldFx.dot(entity.getX() + spread(0.5), entity.getY() + entity.getBbHeight() * random.nextDouble(),
					entity.getZ() + spread(0.5), spread(5), spread(4) + 1, spread(5), 9, 0.8f, 0.07f, rgb, shape);
		}
		if (sound.value) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT, 1.4f, 0.6f));
		if (entity instanceof LivingEntity living) {
			target = living;
			hitAt = System.currentTimeMillis();
		}
	}

	@Override public void tick(Minecraft mc) {
		if (target == null) return;
		if (!isActive() || mc.level == null || System.currentTimeMillis() - hitAt > 8000) {
			target = null;
			return;
		}
		if (!target.isDeadOrDying()) return;
		if (!kill.get().equals("None")) {
			boolean smoke = kill.get().equals("Explosion");
			float hue = random.nextFloat();
			for (int i = 0; i < (smoke ? 50 : 110); i++) {
				int rgb = switch (kill.get()) {
					case "Explosion" -> random.nextBoolean() ? 0xBFBFBF : 0xFF9A3D;
					case "Fireworks" -> java.awt.Color.HSBtoRGB(hue + random.nextFloat() * 0.15f, 0.8f, 1f);
					default -> random.nextBoolean() ? 0x9BE84A : 0xFFE24A;
				};
				WorldFx.dot(target.getX(), target.getY() + 1, target.getZ(), spread(8), spread(8) + 2, spread(8),
						smoke ? 1 : 7, 1.2f, smoke ? 0.18f : 0.08f, rgb, smoke ? WorldFx.Shape.SQUARE : WorldFx.Shape.DIAMOND);
			}
		}
		target = null;
	}

	private double spread(double size) {
		return (random.nextDouble() - 0.5) * size;
	}
}
