package dev.lumen.waypoint;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;

/** Remembers where the camera points so markers can be placed on screen. */
public final class CameraState {
	public static float yaw, pitch;

	/** Live vertical FOV if the game exposes it (sprint and zoom included), else the video setting. */
	public static double fov(Camera camera) {
		return rawFov(camera) * dev.lumen.module.ModuleManager.zoom.fovScale();
	}

	private static double rawFov(Camera camera) {
		try {
			var method = Camera.class.getDeclaredMethod("getFov");
			method.setAccessible(true);
			return ((Number) method.invoke(camera)).doubleValue();
		} catch (ReflectiveOperationException | RuntimeException e) {
			return Minecraft.getInstance().options.fov().get();
		}
	}

	private CameraState() {}
}
