package dev.lumen.mixin;

import dev.lumen.render.TumbleState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
abstract class ItemStateMixin implements TumbleState {
	@Unique private boolean lumen$active, lumen$flat;
	@Unique private float lumen$yaw, lumen$pitch;

	@Override public void lumen$set(boolean active, boolean flat, float yaw, float pitch) {
		this.lumen$active = active;
		this.lumen$flat = flat;
		this.lumen$yaw = yaw;
		this.lumen$pitch = pitch;
	}

	@Override public boolean lumen$active() { return lumen$active; }
	@Override public boolean lumen$flat() { return lumen$flat; }
	@Override public float lumen$yaw() { return lumen$yaw; }
	@Override public float lumen$pitch() { return lumen$pitch; }
}
