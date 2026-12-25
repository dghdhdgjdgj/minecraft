package dev.lumen.mixin;

import dev.lumen.module.ModuleManager;
import dev.lumen.waypoint.CameraState;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
abstract class CameraMixin {
	@ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float lumen$yaw(float yaw) {
		return CameraState.yaw = ModuleManager.freelook.looking() ? ModuleManager.freelook.yaw() : yaw;
	}

	@ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private float lumen$pitch(float pitch) {
		return CameraState.pitch = ModuleManager.freelook.looking() ? ModuleManager.freelook.pitch() : pitch;
	}
}
