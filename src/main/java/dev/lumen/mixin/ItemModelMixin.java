package dev.lumen.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Changes only which model is looked up; the item itself is never modified. */
@Mixin(ItemModelResolver.class)
abstract class ItemModelMixin {
	@ModifyExpressionValue(method = "appendItemLayers", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
			ordinal = 0))
	private Object lumen$knife(Object modelId, @Local(argsOnly = true) ItemStack stack) {
		if (modelId == null || ModuleManager.knives == null) return modelId;
		Object replacement = ModuleManager.knives.replacement(stack);
		return replacement != null ? replacement : modelId;
	}
}
