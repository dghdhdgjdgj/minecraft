package dev.lumen.module.impl;

import dev.lumen.module.ModuleManager;
import java.util.List;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Hits in a row. Resets when you are hit or stop attacking for three seconds. */
public final class Combo extends TextHud {
	private int count;
	private long last;

	public Combo() { super("combo", "Combo Counter", "Hits in a row", 60, 55); }

	public static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			Combo combo = ModuleManager.combo;
			long now = System.currentTimeMillis();
			// Spam clicks inside the same half second count once, like a real hit does.
			if (level.isClientSide() && player == Minecraft.getInstance().player
					&& entity instanceof LivingEntity && now - combo.last >= 500) {
				combo.count++;
				combo.last = now;
			}
			return InteractionResult.PASS;
		});
	}

	@Override public void tick(Minecraft mc) {
		if (mc.player == null || mc.player.hurtTime > 0 || System.currentTimeMillis() - last > 3000) count = 0;
	}

	@Override protected List<String> lines(Minecraft mc) {
		return count < 2 ? List.of() : List.of("Combo  " + count);
	}
}
