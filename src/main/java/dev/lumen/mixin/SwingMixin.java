package dev.lumen.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class SwingMixin {
	@ModifyReturnValue(method = "getModifiedSwingDuration", at = @At("RETURN"), require = 0)
	private int lumen$swingSpeed(int duration) {
		if ((Object) this != Minecraft.getInstance().player || !ModuleManager.swingSpeed.isActive()) return duration;
		return Math.max(1, (int) Math.round(duration / ModuleManager.swingSpeed.speed.get()));
	}
}
