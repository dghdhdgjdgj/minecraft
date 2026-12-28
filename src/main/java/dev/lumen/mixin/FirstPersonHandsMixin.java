package dev.lumen.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class FirstPersonHandsMixin {
	// Push and pop are unconditional so the stack stays balanced if a setting changes mid-frame.
	@Inject(method = "submitArmWithItem", at = @At("HEAD"))
	private void lumen$adjustHand(CallbackInfo ci, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) PoseStack pose) {
		pose.pushPose();
		if (ModuleManager.lowShield.isActive() && stack.is(Items.SHIELD)) {
			pose.translate(0f, (float) -ModuleManager.lowShield.drop.get(), 0f);
		}
		if (ModuleManager.knives.replacement(stack) != null) ModuleManager.knives.place(pose);
		if (ModuleManager.heldItems.isActive()) ModuleManager.heldItems.place(pose, stack);
	}

	@Inject(method = "submitArmWithItem", at = @At("RETURN"))
	private void lumen$restore(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
		pose.popPose();
	}
}
