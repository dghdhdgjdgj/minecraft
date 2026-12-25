package dev.lumen.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectMixin {
	@Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
	private static void lumen$noWaterOverlay(CallbackInfo ci) {
		if (ModuleManager.clearWater.isActive()) ci.cancel();
	}

	@Inject(method = "submitFire", at = @At("HEAD"))
	private static void lumen$lowerFire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.pushPose();
		if (ModuleManager.lowFire.isActive()) pose.translate(0f, (float) -ModuleManager.lowFire.drop.get(), 0f);
	}

	@Inject(method = "submitFire", at = @At("RETURN"))
	private static void lumen$restoreFire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.popPose();
	}
}
