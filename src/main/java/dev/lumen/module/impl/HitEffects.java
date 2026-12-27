package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.Random;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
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
		var particle = switch (hit.get()) {
			case "Sharpness" -> ParticleTypes.ENCHANTED_HIT;
			case "Hearts" -> ParticleTypes.HEART;
			case "Notes" -> ParticleTypes.NOTE;
			case "Flames" -> ParticleTypes.FLAME;
			default -> ParticleTypes.CRIT;
		};
		for (int i = 0; i < (int) amount.get(); i++) {
			mc.level.addParticle(particle, entity.getX() + spread(0.5), entity.getY() + entity.getBbHeight() * random.nextDouble(),
					entity.getZ() + spread(0.5), spread(0.6), spread(0.6), spread(0.6));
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
			var particle = switch (kill.get()) {
				case "Explosion" -> ParticleTypes.EXPLOSION;
				case "Fireworks" -> ParticleTypes.FIREWORK;
				default -> ParticleTypes.TOTEM_OF_UNDYING;
			};
			int count = kill.get().equals("Explosion") ? 4 : 60;
			for (int i = 0; i < count; i++) {
				mc.level.addParticle(particle, target.getX() + spread(0.6), target.getY() + 1 + spread(0.8),
						target.getZ() + spread(0.6), spread(0.7), spread(0.7), spread(0.7));
			}
		}
		target = null;
	}

	private double spread(double size) {
		return (random.nextDouble() - 0.5) * size;
	}
}
