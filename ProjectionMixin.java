package dev.lumen.mixin;

import dev.lumen.module.ModuleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** setupPerspective(zNear, zFar, fov, width, height): the fourth float is the width. */
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.Projection")
abstract class ProjectionMixin {
	// Not confirmed against 26.4.1 sources, hence require = 0: worst case the module does nothing.
	@ModifyVariable(method = "setupPerspective", at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
	private float lumen$stretch(float width) {
		var stretched = ModuleManager.stretched;
		return stretched != null && stretched.isActive() ? width * stretched.widthScale() : width;
	}
}
