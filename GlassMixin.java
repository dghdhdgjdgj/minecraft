package dev.lumen.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lumen.module.ModuleManager;
import dev.lumen.module.impl.GlassPlayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntityRenderer.class)
abstract class GlassMixin {
	// The second boolean asks for the see-through render type. It is only set for bodies that are
	// already visible, so invisible players stay invisible.
	@ModifyVariable(method = "getRenderType", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
	private boolean lumen$translucent(boolean transparent, @Local(argsOnly = true) LivingEntityRenderState state,
			@Local(argsOnly = true, ordinal = 0) boolean bodyVisible) {
		return transparent || (bodyVisible && lumen$glass(state));
	}

	@ModifyReturnValue(method = "getModelTint", at = @At("RETURN"), require = 0)
	private int lumen$tint(int color, @Local(argsOnly = true) LivingEntityRenderState state) {
		return lumen$glass(state) ? ModuleManager.glass.argb() : color;
	}

	private static boolean lumen$glass(LivingEntityRenderState state) {
		GlassPlayers glass = ModuleManager.glass;
		if (glass == null || !glass.isActive() || state.entityType != EntityTypes.PLAYER) return false;
		// Your own body is the only one that can be this close to your position.
		return glass.includeSelf() || !ModuleManager.isSelf(state.x, state.y, state.z);
	}
}
