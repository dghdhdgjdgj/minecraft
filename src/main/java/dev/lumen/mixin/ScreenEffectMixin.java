package dev.lumen.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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

	/** Draws the two first-person flames ourselves so position, height and opacity are all adjustable. */
	@Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
	private static void lumen$fire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		var fire = ModuleManager.lowFire;
		if (!fire.isActive()) return;
		ci.cancel();
		float bottom = -0.8f - fire.drop();
		float top = bottom + fire.height();
		int color = ((int) (fire.opacity() * 255) << 24) | 0xFFFFFF;
		float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();
		for (int side = -1; side <= 1; side += 2) {
			pose.pushPose();
			pose.translate(-side * 0.24f, 0f, 0f);
			pose.rotate(Axis.YP, (float) Math.toRadians(side * 10));
			collector.submitCustomGeometry(pose, RenderTypes.blockScreenEffect(sprite.atlasLocation()), (at, buffer) -> {
				buffer.addVertex(at, -0.5f, bottom, -0.5f).setUv(u1, v1).setColor(color);
				buffer.addVertex(at, 0.5f, bottom, -0.5f).setUv(u0, v1).setColor(color);
				buffer.addVertex(at, 0.5f, top, -0.5f).setUv(u0, v0).setColor(color);
				buffer.addVertex(at, -0.5f, top, -0.5f).setUv(u1, v0).setColor(color);
			});
			pose.popPose();
		}
	}
}
