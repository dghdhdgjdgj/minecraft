package dev.lumen.mixin;

import dev.lumen.module.ModuleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** setupPerspective(zNear, zFar, fov, width, height): floats number 2 and 3 are fov and width. */
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.Projection")
abstract class ProjectionMixin {
	@ModifyVariable(method = "setupPerspective", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
	private float lumen$zoom(float fov) {
		var zoom = ModuleManager.zoom;
		return zoom == null ? fov : fov * zoom.fovScale();
	}

	@ModifyVariable(method = "setupPerspective", at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
	private float lumen$stretch(float width) {
		var stretched = ModuleManager.stretched;
		return stretched != null && stretched.isActive() ? width * stretched.widthScale() : width;
	}
}
