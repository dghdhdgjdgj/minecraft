package dev.lumen.mixin;

import dev.lumen.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityTurnMixin {
	@Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
	private void lumen$freelook(double dx, double dy, CallbackInfo ci) {
		if ((Object) this == Minecraft.getInstance().player && ModuleManager.freelook.looking()) {
			ModuleManager.freelook.turn(dx, dy);
			ci.cancel();
		}
	}
}
