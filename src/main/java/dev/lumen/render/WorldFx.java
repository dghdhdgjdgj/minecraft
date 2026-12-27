package dev.lumen.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.lumen.waypoint.CameraState;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** Lumen's own small particles and ground rings, drawn as coloured shapes in the world. */
public final class WorldFx {
	public enum Shape { SQUARE, DIAMOND, HEART, STAR }

	private static final int LIMIT = 2000, SEGMENTS = 64;
	private static final List<Dot> DOTS = new ArrayList<>();
	private static final List<Ring> RINGS = new ArrayList<>();
	private static long last = System.nanoTime();

	private static final class Dot {
		double x, y, z, vx, vy, vz, gravity;
		float age, life, size;
		int rgb;
		Shape shape;
	}

	private static final class Ring {
		double x, y, z;
		float age, life, radius;
		int rgb;
	}

	/** Velocities are in blocks per second, life in seconds, size in blocks. */
	public static void dot(double x, double y, double z, double vx, double vy, double vz, double gravity,
			float life, float size, int rgb, Shape shape) {
		if (DOTS.size() >= LIMIT) return;
		Dot d = new Dot();
		d.x = x; d.y = y; d.z = z;
		d.vx = vx; d.vy = vy; d.vz = vz;
		d.gravity = gravity;
		d.life = life;
		d.size = size;
		d.rgb = rgb & 0xFFFFFF;
		d.shape = shape;
		DOTS.add(d);
	}

	public static void ring(double x, double y, double z, float radius, float life, int rgb) {
		if (RINGS.size() >= 40) RINGS.remove(0);
		Ring r = new Ring();
		r.x = x; r.y = y; r.z = z;
		r.radius = radius;
		r.life = life;
		r.rgb = rgb & 0xFFFFFF;
		RINGS.add(r);
	}

	public static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null) {
				DOTS.clear();
				RINGS.clear();
				return;
			}
			long now = System.nanoTime();
			float dt = mc.isPaused() ? 0f : Math.min(0.1f, (now - last) / 1_000_000_000f);
			last = now;
			DOTS.removeIf(d -> (d.age += dt) >= d.life);
			RINGS.removeIf(r -> (r.age += dt) >= r.life);
			for (Dot d : DOTS) {
				d.vy -= d.gravity * dt;
				d.x += d.vx * dt;
				d.y += d.vy * dt;
				d.z += d.vz * dt;
			}
			if (DOTS.isEmpty() && RINGS.isEmpty()) return;
			Vec3 camera = context.levelState().cameraRenderState.pos;
			context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(),
					(pose, buffer) -> draw(pose, buffer, camera));
		});
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Vec3 camera) {
		// Screen-facing directions, so flat shapes always look at the camera.
		double yaw = Math.toRadians(CameraState.yaw), pitch = Math.toRadians(CameraState.pitch);
		float sy = (float) Math.sin(yaw), cy = (float) Math.cos(yaw), sp = (float) Math.sin(pitch), cp = (float) Math.cos(pitch);
		float[] right = {-cy, 0, -sy};
		float[] up = {-sy * sp, cp, cy * sp};

		for (Dot d : DOTS) {
			float x = (float) (d.x - camera.x), y = (float) (d.y - camera.y), z = (float) (d.z - camera.z);
			// Fade in quickly and out over the last third.
			float fade = Math.min(1f, d.age * 6) * Math.min(1f, (d.life - d.age) / (d.life * 0.35f));
			int color = (int) (fade * 235) << 24 | d.rgb;
			float s = d.size;
			switch (d.shape) {
				case SQUARE -> flat(pose, buffer, x, y, z, right, up, color, -s, -s, s, -s, s, s, -s, s);
				case DIAMOND -> flat(pose, buffer, x, y, z, right, up, color, 0, -s, s, 0, 0, s, -s, 0);
				case STAR -> {
					flat(pose, buffer, x, y, z, right, up, color, 0, -s * 1.6f, s * 0.28f, 0, 0, s * 1.6f, -s * 0.28f, 0);
					flat(pose, buffer, x, y, z, right, up, color, -s * 1.6f, 0, 0, -s * 0.28f, s * 1.6f, 0, 0, s * 0.28f);
				}
				case HEART -> {
					flat(pose, buffer, x, y, z, right, up, color, -s, s * 0.2f, -s * 0.5f, -s * 0.3f, 0, s * 0.2f, -s * 0.5f, s * 0.8f);
					flat(pose, buffer, x, y, z, right, up, color, 0, s * 0.2f, s * 0.5f, -s * 0.3f, s, s * 0.2f, s * 0.5f, s * 0.8f);
					flat(pose, buffer, x, y, z, right, up, color, -s, s * 0.2f, 0, -s, s, s * 0.2f, 0, s * 0.2f);
				}
			}
		}

		for (Ring r : RINGS) {
			float t = r.age / r.life;
			float outer = r.radius * (1 - (1 - t) * (1 - t) * (1 - t)) + 0.15f;
			float alpha = 1 - t * t;
			float x = (float) (r.x - camera.x), y = (float) (r.y - camera.y) + 0.03f, z = (float) (r.z - camera.z);
			// A bright thin edge with a soft glow fading inward.
			band(pose, buffer, x, y, z, outer - 0.07f, outer, (int) (alpha * 230) << 24 | r.rgb, (int) (alpha * 230) << 24 | r.rgb);
			band(pose, buffer, x, y, z, outer * 0.6f, outer - 0.07f, r.rgb, (int) (alpha * 120) << 24 | r.rgb);
		}
	}

	private static void band(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z,
			float inner, float outer, int innerColor, int outerColor) {
		for (int i = 0; i < SEGMENTS; i++) {
			double a = Math.PI * 2 * i / SEGMENTS, b = Math.PI * 2 * (i + 1) / SEGMENTS;
			float ca = (float) Math.cos(a), sa = (float) Math.sin(a), cb = (float) Math.cos(b), sb = (float) Math.sin(b);
			quad(pose, buffer,
					x + ca * inner, y, z + sa * inner, innerColor, x + ca * outer, y, z + sa * outer, outerColor,
					x + cb * outer, y, z + sb * outer, outerColor, x + cb * inner, y, z + sb * inner, innerColor);
		}
	}

	/** Four corners given as (right, up) offsets from the centre. */
	private static void flat(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float[] right, float[] up,
			int color, float r0, float u0, float r1, float u1, float r2, float u2, float r3, float u3) {
		quad(pose, buffer,
				x + right[0] * r0 + up[0] * u0, y + up[1] * u0, z + right[2] * r0 + up[2] * u0, color,
				x + right[0] * r1 + up[0] * u1, y + up[1] * u1, z + right[2] * r1 + up[2] * u1, color,
				x + right[0] * r2 + up[0] * u2, y + up[1] * u2, z + right[2] * r2 + up[2] * u2, color,
				x + right[0] * r3 + up[0] * u3, y + up[1] * u3, z + right[2] * r3 + up[2] * u3, color);
	}

	/** Both windings, so it shows from either side. */
	private static void quad(PoseStack.Pose pose, VertexConsumer buffer,
			float x0, float y0, float z0, int c0, float x1, float y1, float z1, int c1,
			float x2, float y2, float z2, int c2, float x3, float y3, float z3, int c3) {
		buffer.addVertex(pose, x0, y0, z0).setColor(c0);
		buffer.addVertex(pose, x1, y1, z1).setColor(c1);
		buffer.addVertex(pose, x2, y2, z2).setColor(c2);
		buffer.addVertex(pose, x3, y3, z3).setColor(c3);
		buffer.addVertex(pose, x3, y3, z3).setColor(c3);
		buffer.addVertex(pose, x2, y2, z2).setColor(c2);
		buffer.addVertex(pose, x1, y1, z1).setColor(c1);
		buffer.addVertex(pose, x0, y0, z0).setColor(c0);
	}

	private WorldFx() {}
}
