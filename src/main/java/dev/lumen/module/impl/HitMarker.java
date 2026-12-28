package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public final class HitMarker extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFFF));
	private final NumberSetting size = add(new NumberSetting("Size", 5, 3, 12, 1));
	private long hitAt;

	public HitMarker() {
		super("hit_marker", "Hit Marker", "A quick X on your crosshair when you hit", Category.COMBAT);
	}

	public static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
				ModuleManager.hitMarker.hitAt = System.currentTimeMillis();
			}
			return InteractionResult.PASS;
		});
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		if (System.currentTimeMillis() - hitAt > 250) return;
		int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, c = color.argb();
		for (int i = 3; i < 3 + (int) size.get(); i++) {
			g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, c);
			g.fill(cx - i - 1, cy + i, cx - i, cy + i + 1, c);
			g.fill(cx + i, cy - i - 1, cx + i + 1, cy - i, c);
			g.fill(cx - i - 1, cy - i - 1, cx - i, cy - i, c);
		}
	}
}
