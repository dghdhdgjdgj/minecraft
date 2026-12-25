package dev.lumen.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
	@ModifyReturnValue(method = "setupFog", at = @At("RETURN"), require = 0)
	private FogData lumen$clearWater(FogData fog) {
		var player = Minecraft.getInstance().player;
		if (player != null && player.isUnderWater() && ModuleManager.clearWater.isActive()) {
			fog.environmentalStart = fog.renderDistanceStart;
			fog.environmentalEnd = fog.renderDistanceEnd;
		}
		return fog;
	}
}
