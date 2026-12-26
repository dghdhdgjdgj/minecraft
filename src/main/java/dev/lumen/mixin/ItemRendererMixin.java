package dev.lumen.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.lumen.module.ModuleManager;
import dev.lumen.render.TumbleState;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
abstract class ItemRendererMixin {
	private static final String EXTRACT = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;"
			+ "Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V";
	private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;"
			+ "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
			+ "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

	@Inject(method = EXTRACT, at = @At("TAIL"), require = 0)
	private void lumen$extract(CallbackInfo ci, @Local(argsOnly = true) ItemEntity entity,
			@Local(argsOnly = true) ItemEntityRenderState state) {
		boolean active = ModuleManager.itemPhysics.isActive();
		boolean flat = false;
		float yaw = 0, pitch = 0;
		if (active) {
			// Thin models can lie down; blocks stay upright.
			flat = state.item.getModelBoundingBox().getZsize() < 0.2;
			yaw = state.bobOffset;
			if (entity.onGround()) pitch = flat ? (float) (Math.PI / 2) : 0f;
			else pitch = state.ageInTicks * 0.25f + state.bobOffset;
			// These two values make vanilla's bob and spin both come out as zero.
			state.bobOffset = (float) (Math.PI / 2);
			state.ageInTicks = (float) (-10 * Math.PI);
		}
		((TumbleState) state).lumen$set(active, flat && entity.onGround(), yaw, pitch);
	}

	// Push and pop are unconditional so the stack always stays balanced.
	@Inject(method = SUBMIT, at = @At("HEAD"), require = 0)
	private void lumen$rotate(CallbackInfo ci, @Local(argsOnly = true) ItemEntityRenderState state,
			@Local(argsOnly = true) PoseStack pose) {
		pose.pushPose();
		TumbleState tumble = (TumbleState) state;
		if (!tumble.lumen$active()) return;
		float lift = tumble.lumen$flat() ? 0.03f : 0.2f;
		pose.translate(0f, lift, 0f);
		pose.rotate(Axis.YP, tumble.lumen$yaw());
		pose.rotate(Axis.XP, tumble.lumen$pitch());
		if (!tumble.lumen$flat()) pose.translate(0f, -lift, 0f);
	}

	@Inject(method = SUBMIT, at = @At("RETURN"), require = 0)
	private void lumen$restore(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		pose.popPose();
	}
}
