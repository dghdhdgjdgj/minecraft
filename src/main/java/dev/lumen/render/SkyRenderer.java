package dev.lumen.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.lumen.module.ModuleManager;
import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;

/** Procedural skies: coloured quads on a large dome around the camera, behind all loaded terrain. */
public final class SkyRenderer {
	private static final int SEG = 48;
	private static final float[][] STARS = new float[900][4];

	static {
		Random random = new Random(42);
		for (int i = 0; i < STARS.length; i++) {
			// The first 350 cover the whole sky; the rest crowd along a band.
			float az = random.nextFloat() * 360f;
			float el = i < 350 ? random.nextFloat() * 85f
					: (float) (35 + 28 * Math.sin(Math.toRadians(az)) + random.nextGaussian() * 6);
			STARS[i] = new float[] {az, el, 0.07f + random.nextFloat() * 0.13f, random.nextFloat() * 6.28f};
		}
	}

	public static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			if (ModuleManager.customSky == null || !ModuleManager.customSky.isActive()) return;
			if (mc.level == null || mc.player == null || mc.player.isUnderWater()) return;
			if (!mc.level.dimension().identifier().toString().equals("minecraft:overworld")) return;

			float radius = mc.options.renderDistance().get() * 16 * 1.6f + 32;
			String theme = ModuleManager.customSky.theme();
			float strength = ModuleManager.customSky.strength();
			float time = (float) (System.currentTimeMillis() % 1_000_000L) / 1000f * ModuleManager.customSky.speed();
			PoseStack poses = context.poseStack();
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugFilledBox(),
					(pose, buffer) -> draw(pose, buffer, theme, radius, strength, time));
		});
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, String theme, float r, float alpha, float time) {
		float[] top, mid, low;
		switch (theme) {
			case "Milky Way" -> { top = rgb(3, 3, 14); mid = rgb(12, 10, 34); low = rgb(30, 22, 56); }
			case "Snowy Mountains" -> { top = rgb(48, 98, 170); mid = rgb(124, 172, 222); low = rgb(214, 232, 248); }
			case "Sunset" -> { top = rgb(42, 30, 94); mid = rgb(214, 90, 110); low = rgb(255, 176, 90); }
			case "Blood Moon" -> { top = rgb(8, 0, 4); mid = rgb(44, 4, 12); low = rgb(104, 18, 20); }
			default -> { top = rgb(4, 8, 24); mid = rgb(8, 24, 46); low = rgb(16, 46, 64); }
		}
		// Dome: three gradient stops from below the horizon to straight up.
		float[] heights = {-90, -5, 8, 22, 40, 62, 90};
		float[][] colors = {low, low, low, mid, mid, top, top};
		for (int ring = 0; ring < heights.length - 1; ring++) {
			for (int i = 0; i < SEG; i++) {
				float a0 = i * 360f / SEG, a1 = (i + 1) * 360f / SEG;
				int c0 = color(colors[ring], alpha), c1 = color(colors[ring + 1], alpha);
				quad(pose, buffer, r, a0, heights[ring], c0, a1, heights[ring], c0,
						a1, heights[ring + 1], c1, a0, heights[ring + 1], c1);
			}
		}

		boolean night = !theme.equals("Snowy Mountains") && !theme.equals("Sunset");
		if (night) {
			int count = theme.equals("Milky Way") ? STARS.length : 350;
			for (int i = 0; i < count; i++) {
				float[] s = STARS[i];
				float glow = 0.6f + 0.4f * (float) Math.sin(time * 1.7f + s[3]);
				disc(pose, buffer, r * 0.97f, s[0], s[1], s[2] * 1.2f, ARGB.colorFromFloat(glow * alpha, 1f, 0.97f, 0.92f), 4);
			}
		}

		switch (theme) {
			case "Aurora" -> {
				ribbon(pose, buffer, r * 0.95f, 20, 26, time * 0.5f, rgb(60, 255, 150), alpha * 0.55f);
				ribbon(pose, buffer, r * 0.93f, 32, 20, time * 0.35f + 2, rgb(70, 200, 255), alpha * 0.42f);
				ribbon(pose, buffer, r * 0.91f, 44, 16, time * 0.6f + 4, rgb(180, 100, 255), alpha * 0.32f);
			}
			case "Milky Way" -> {
				// A soft glow along the same path the dense stars follow.
				for (int i = 0; i < SEG; i++) {
					float a0 = i * 360f / SEG, a1 = (i + 1) * 360f / SEG;
					float e0 = 35 + 28 * (float) Math.sin(Math.toRadians(a0)), e1 = 35 + 28 * (float) Math.sin(Math.toRadians(a1));
					int core = color(rgb(150, 120, 220), alpha * 0.28f), edge = color(rgb(150, 120, 220), 0f);
					quad(pose, buffer, r * 0.98f, a0, e0 - 13, edge, a1, e1 - 13, edge, a1, e1, core, a0, e0, core);
					quad(pose, buffer, r * 0.98f, a0, e0, core, a1, e1, core, a1, e1 + 13, edge, a0, e0 + 13, edge);
				}
			}
			case "Snowy Mountains" -> {
				mountains(pose, buffer, r * 0.95f, 17, 11, rgb(142, 166, 200), alpha);
				mountains(pose, buffer, r * 0.92f, 11, 47, rgb(78, 98, 132), alpha);
			}
			case "Sunset" -> {
				disc(pose, buffer, r * 0.97f, 90, 7, 8f, color(rgb(255, 214, 120), alpha), 32);
				ribbon(pose, buffer, r * 0.95f, 14, 4, time * 0.1f, rgb(255, 130, 130), alpha * 0.45f);
				ribbon(pose, buffer, r * 0.94f, 26, 3, time * 0.14f + 3, rgb(150, 80, 150), alpha * 0.4f);
			}
			case "Blood Moon" -> {
				disc(pose, buffer, r * 0.96f, 120, 38, 17f, color(rgb(150, 20, 20), alpha * 0.25f), 32);
				disc(pose, buffer, r * 0.95f, 120, 38, 10f, color(rgb(232, 70, 46), alpha), 32);
				disc(pose, buffer, r * 0.94f, 118, 40, 2.6f, color(rgb(170, 40, 30), alpha), 16);
				disc(pose, buffer, r * 0.94f, 123, 35, 1.7f, color(rgb(170, 40, 30), alpha), 16);
			}
			default -> {}
		}
	}

	private static void ribbon(PoseStack.Pose pose, VertexConsumer buffer, float r, float base, float height,
			float phase, float[] rgb, float alpha) {
		int steps = SEG * 2;
		for (int i = 0; i < steps; i++) {
			float a0 = i * 360f / steps, a1 = (i + 1) * 360f / steps;
			float e0 = wave(a0, phase, base), e1 = wave(a1, phase, base);
			int b0 = color(rgb, alpha * shimmer(a0, phase)), b1 = color(rgb, alpha * shimmer(a1, phase));
			int clear = color(rgb, 0f);
			quad(pose, buffer, r, a0, e0 - height * 0.15f, clear, a1, e1 - height * 0.15f, clear, a1, e1, b1, a0, e0, b0);
			quad(pose, buffer, r, a0, e0, b0, a1, e1, b1, a1, e1 + height, clear, a0, e0 + height, clear);
		}
	}

	private static float wave(float azimuth, float phase, float base) {
		double a = Math.toRadians(azimuth);
		return base + (float) (7 * Math.sin(a * 3 + phase) + 3 * Math.sin(a * 7 - phase * 1.6));
	}

	private static float shimmer(float azimuth, float phase) {
		double a = Math.toRadians(azimuth);
		return (float) (0.6 + 0.4 * Math.sin(a * 11 + phase * 2.2));
	}

	private static void mountains(PoseStack.Pose pose, VertexConsumer buffer, float r, float peak, int seed,
			float[] rock, float alpha) {
		Random random = new Random(seed);
		int peaks = 18;
		float[] heights = new float[peaks * 2];
		for (int i = 0; i < heights.length; i++) {
			heights[i] = i % 2 == 0 ? peak * (0.55f + random.nextFloat() * 0.6f) : peak * (0.15f + random.nextFloat() * 0.3f);
		}
		int stone = color(rock, alpha), snow = color(rgb(244, 249, 255), alpha);
		for (int i = 0; i < heights.length; i++) {
			float a0 = i * 360f / heights.length, a1 = (i + 1) * 360f / heights.length;
			float h0 = heights[i], h1 = heights[(i + 1) % heights.length];
			float s0 = h0 * 0.68f, s1 = h1 * 0.68f;
			quad(pose, buffer, r, a0, -8, stone, a1, -8, stone, a1, s1, stone, a0, s0, stone);
			quad(pose, buffer, r, a0, s0, snow, a1, s1, snow, a1, h1, snow, a0, h0, snow);
		}
	}

	/** A small polygon facing the camera; size is in degrees-like units at the given radius. */
	private static void disc(PoseStack.Pose pose, VertexConsumer buffer, float r, float az, float el, float size,
			int color, int points) {
		float stretch = 1f / Math.max(0.15f, (float) Math.cos(Math.toRadians(el)));
		for (int i = 0; i < points; i += 2) {
			double a = 2 * Math.PI * i / points, b = 2 * Math.PI * (i + 1) / points, c = 2 * Math.PI * (i + 2) / points;
			quad(pose, buffer, r, az, el, color,
					az + (float) Math.cos(a) * size * stretch, el + (float) Math.sin(a) * size, color,
					az + (float) Math.cos(b) * size * stretch, el + (float) Math.sin(b) * size, color,
					az + (float) Math.cos(c) * size * stretch, el + (float) Math.sin(c) * size, color);
		}
	}

	/** Emitted with both windings so it shows from inside the dome whether or not faces are culled. */
	private static void quad(PoseStack.Pose pose, VertexConsumer buffer, float r,
			float a0, float e0, int c0, float a1, float e1, int c1,
			float a2, float e2, int c2, float a3, float e3, int c3) {
		vertex(pose, buffer, r, a0, e0, c0);
		vertex(pose, buffer, r, a1, e1, c1);
		vertex(pose, buffer, r, a2, e2, c2);
		vertex(pose, buffer, r, a3, e3, c3);
		vertex(pose, buffer, r, a3, e3, c3);
		vertex(pose, buffer, r, a2, e2, c2);
		vertex(pose, buffer, r, a1, e1, c1);
		vertex(pose, buffer, r, a0, e0, c0);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float r, float az, float el, int color) {
		double a = Math.toRadians(az), e = Math.toRadians(el);
		buffer.addVertex(pose, (float) (r * Math.cos(e) * Math.sin(a)), (float) (r * Math.sin(e)),
				(float) (-r * Math.cos(e) * Math.cos(a))).setColor(color);
	}

	private static float[] rgb(int r, int g, int b) {
		return new float[] {r / 255f, g / 255f, b / 255f};
	}

	private static int color(float[] rgb, float alpha) {
		return ARGB.colorFromFloat(alpha, rgb[0], rgb[1], rgb[2]);
	}

	private SkyRenderer() {}
}
