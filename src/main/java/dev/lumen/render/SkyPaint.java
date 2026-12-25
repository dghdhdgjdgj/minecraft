package dev.lumen.render;

import java.util.Random;

/**
 * Paints the Snowy Mountains and Blood Moon skies as a fixed mesh of coloured quads.
 * Plain maths with no game classes; each mesh is built once and reused every frame.
 */
public final class SkyPaint {
	/** Four vertices per quad: x, y, z on a unit sphere, with one ARGB colour each. */
	public static final class Mesh {
		public float[] pos = new float[3 * 4 * 4096];
		public int[] color = new int[4 * 4096];
		public int vertices;

		private void vertex(float az, float el, float layer, int argb) {
			if (vertices == color.length) {
				pos = java.util.Arrays.copyOf(pos, pos.length * 2);
				color = java.util.Arrays.copyOf(color, color.length * 2);
			}
			double a = Math.toRadians(az), e = Math.toRadians(el);
			pos[vertices * 3] = (float) (layer * Math.cos(e) * Math.sin(a));
			pos[vertices * 3 + 1] = (float) (layer * Math.sin(e));
			pos[vertices * 3 + 2] = (float) (-layer * Math.cos(e) * Math.cos(a));
			color[vertices++] = argb;
		}
	}

	private static final float[] ROWS = {-90, -25, -8, -2, 0, 1.2f, 2.4f, 3.6f, 4.8f, 6, 7.2f, 8.4f, 9.6f, 10.8f, 12,
			13.4f, 14.8f, 16.2f, 17.6f, 19, 20.5f, 22, 23.5f, 25, 27, 29, 31, 33.5f, 36, 39, 42, 46, 50, 55, 62, 72, 90};
	private static final int COLUMNS = 240;

	private interface Painter { int at(float az, float el); }

	// ------------------------------------------------------------------ Snowy Mountains

	public static Mesh snowy() {
		Mesh mesh = new Mesh();
		grid(mesh, 1.0f, (az, el) -> {
			float h = clamp(el / 60f);
			int base = ramp(h, rgb(206, 217, 214), rgb(232, 236, 222), rgb(168, 188, 196), rgb(78, 108, 132));
			// Long wind-drawn streaks: the noise is stretched sideways.
			float streak = fbm(az, el, 2.2f, 0.17f, 5);
			base = mix(base, rgb(245, 246, 232), smooth(0.48f, 0.72f, streak) * 0.85f);
			// The heavy slate bank that sits high on one side.
			float side = 0.5f + 0.5f * (float) Math.cos(Math.toRadians(az + 35));
			float bank = smooth(11, 24, el) * smooth(0.25f, 0.85f, side) * smooth(0.34f, 0.60f, fbm(az + 80, el, 1.6f, 0.11f, 11));
			return mix(base, rgb(42, 74, 100), bank * 0.92f);
		});
		// Distant hazy range, then the massif with its summit due north, then dark near crags.
		range(mesh, 0.965f, 21, new float[] {}, 3.5f, 8.5f, 4,
				(az, el, top) -> mix(rgb(170, 188, 194), rgb(204, 214, 210), smooth(0.5f, 0.7f, fbm(az, el, 9, 0.5f, 3))));
		range(mesh, 0.945f, 7, new float[] {0, 24, 17, 14, -21, 10, 48, 12, 165, 17, 250, 13}, 4f, 9f, 7, (az, el, top) -> {
			float ridges = fbm(az * 1.0f + el * 1.7f, el * 0.45f - az * 0.2f, 14, 0.55f, 9);
			float snowy = smooth(0.40f, 0.56f, ridges + 0.10f * clamp((el - top + 7) / 7f));
			int rock = mix(rgb(48, 68, 90), rgb(92, 112, 130), fbm(az, el, 25, 1.4f, 2));
			return mix(rock, rgb(206, 219, 219), snowy);
		});
		range(mesh, 0.92f, 33, new float[] {-10, 12.5f, 31, 9, 78, 11, 140, 8, -75, 10, 215, 11}, 0.5f, 4.5f, 7, (az, el, top) -> {
			float patches = fbm(az - el * 2.1f, el * 0.8f, 17, 0.75f, 17);
			int rock = mix(rgb(18, 28, 46), rgb(40, 56, 76), fbm(az, el, 30, 1.6f, 4));
			return mix(rock, rgb(178, 196, 204), smooth(0.55f, 0.66f, patches));
		});
		// Rolling snow field in front.
		for (int i = 0; i < 240; i++) {
			float a0 = i * 1.5f, a1 = a0 + 1.5f;
			float t0 = 0.4f + 2.6f * fbm(a0, 0, 2.5f, 0.1f, 40), t1 = 0.4f + 2.6f * fbm(a1, 0, 2.5f, 0.1f, 40);
			quad(mesh, 0.90f, a0, a1, -90, -90, -4, -4, field(a0, -30), field(a1, -30), field(a1, -4), field(a0, -4));
			quad(mesh, 0.90f, a0, a1, -4, -4, t0, t1, field(a0, -4), field(a1, -4), field(a1, t1), field(a0, t0));
		}
		return mesh;
	}

	private static int field(float az, float el) {
		return mix(rgb(196, 209, 213), rgb(236, 240, 228), smooth(0.35f, 0.65f, fbm(az, el, 4, 0.4f, 51)));
	}

	// ------------------------------------------------------------------ Blood Moon

	private static final float MOON_AZ = 180, MOON_EL = 21, MOON_R = 10.5f;

	public static Mesh bloodMoon() {
		Mesh mesh = new Mesh();
		grid(mesh, 1.0f, (az, el) -> {
			float h = clamp(el / 55f);
			int base = ramp(h, rgb(255, 92, 30), rgb(232, 24, 28), rgb(176, 8, 44), rgb(72, 0, 24));
			float wisps = fbm(az, el, 3.0f, 0.24f, 63);
			base = mix(base, rgb(255, 40, 36), smooth(0.52f, 0.70f, wisps) * 0.55f);
			// Dark broken cloud, heaviest to the upper left of the moon.
			float side = 0.5f + 0.5f * (float) Math.cos(Math.toRadians(az - 135));
			float clumps = fbm(az + 30, el * 1.0f, 3.4f, 0.16f, 71);
			float cover = smooth(0.56f - 0.14f * side * smooth(8, 30, el), 0.70f - 0.10f * side, clumps);
			int cloud = mix(rgb(92, 2, 20), rgb(30, 0, 9), smooth(0.45f, 0.75f, fbm(az, el, 8, 0.4f, 77)));
			base = mix(base, cloud, cover * 0.93f);
			// Thin low bars just above the trees.
			float bars = smooth(0.54f, 0.64f, fbm(az, el, 2.6f, 0.55f, 83)) * smooth(2, 5, el) * (1 - smooth(10, 15, el));
			return mix(base, rgb(78, 0, 18), bars * 0.85f);
		});
		// Soft halo, then the moon itself on a slightly nearer layer.
		ring(mesh, 0.975f, MOON_R * 0.98f, MOON_R * 1.3f, argb(150, 255, 110, 60), argb(60, 255, 60, 40));
		ring(mesh, 0.975f, MOON_R * 1.3f, MOON_R * 2.0f, argb(60, 255, 60, 40), argb(0, 255, 40, 30));
		int rings = 22, slices = 72;
		for (int r = 0; r < rings; r++) {
			for (int s = 0; s < slices; s++) {
				float r0 = r / (float) rings, r1 = (r + 1) / (float) rings;
				float t0 = s * 360f / slices, t1 = (s + 1) * 360f / slices;
				moonVertex(mesh, r0, t0);
				moonVertex(mesh, r0, t1);
				moonVertex(mesh, r1, t1);
				moonVertex(mesh, r1, t0);
			}
		}
		// Black treeline with rounded crowns and a few taller trees.
		Random random = new Random(9);
		float[] tops = new float[720];
		for (int i = 0; i < tops.length; i++) tops[i] = 1.0f + 1.4f * fbm(i * 0.5f, 0, 9, 0.1f, 90);
		for (int tree = 0; tree < 210; tree++) {
			int center = random.nextInt(tops.length);
			boolean tall = tree % 23 == 0;
			float height = tall ? 4.5f + random.nextFloat() * 3f : 1.6f + random.nextFloat() * 2.2f;
			int half = tall ? 7 : 2 + random.nextInt(4);
			for (int d = -half; d <= half; d++) {
				int i = Math.floorMod(center + d, tops.length);
				float crown = height * (float) Math.sqrt(1 - Math.pow(d / (half + 1.0), 2)) + random.nextFloat() * 0.7f;
				tops[i] = Math.max(tops[i], crown);
			}
		}
		int black = argb(255, 9, 0, 2);
		for (int i = 0; i < tops.length; i++) {
			float a0 = i * 0.5f, a1 = a0 + 0.5f;
			// Split so no single face stretches from the trees to straight down.
			quad(mesh, 0.92f, a0, a1, -30, -30, tops[i], tops[(i + 1) % tops.length], black, black, black, black);
			quad(mesh, 0.92f, a0, a1, -90, -90, -30, -30, black, black, black, black);
		}
		return mesh;
	}

	private static void moonVertex(Mesh mesh, float r, float angle) {
		float u = r * (float) Math.cos(Math.toRadians(angle)), v = r * (float) Math.sin(Math.toRadians(angle));
		float maria = smooth(0.47f, 0.66f, fbm(u * 60 + 40, v * 1.0f, 2.6f, 2.0f, 101));
		float speckle = fbm(u * 60 + 90, v, 14, 9, 111);
		int color = mix(rgb(255, 170, 96), rgb(196, 76, 40), maria);
		color = mix(color, rgb(255, 224, 176), smooth(0.58f, 0.75f, speckle) * (1 - maria * 0.5f));
		color = mix(color, rgb(190, 58, 28), smooth(0.7f, 1.0f, r) * 0.55f);
		float el = MOON_EL + v * MOON_R;
		mesh.vertex(MOON_AZ + u * MOON_R / (float) Math.cos(Math.toRadians(el)), el, 0.97f, color);
	}

	private static void ring(Mesh mesh, float layer, float inner, float outer, int innerColor, int outerColor) {
		int slices = 64;
		for (int s = 0; s < slices; s++) {
			float t0 = s * 360f / slices, t1 = (s + 1) * 360f / slices;
			ringVertex(mesh, layer, inner, t0, innerColor);
			ringVertex(mesh, layer, inner, t1, innerColor);
			ringVertex(mesh, layer, outer, t1, outerColor);
			ringVertex(mesh, layer, outer, t0, outerColor);
		}
	}

	private static void ringVertex(Mesh mesh, float layer, float r, float angle, int color) {
		float el = MOON_EL + r * (float) Math.sin(Math.toRadians(angle));
		float az = MOON_AZ + r * (float) Math.cos(Math.toRadians(angle)) / (float) Math.cos(Math.toRadians(el));
		mesh.vertex(az, el, layer, color);
	}

	// ------------------------------------------------------------------ shared

	private interface Slope { int at(float az, float el, float top); }

	/** A mountain range. Peaks are pairs of azimuth and height; the rest is fractal ridge line. */
	private static void range(Mesh mesh, float layer, int seed, float[] peaks, float low, float high, int bands, Slope slope) {
		int columns = 360;
		float[] top = new float[columns];
		for (int i = 0; i < columns; i++) {
			float az = i * 360f / columns;
			float h = low + (high - low) * clamp((fbm(az, 0, 6, 0.1f, seed) - 0.3f) * 2.2f);
			for (int p = 0; p < peaks.length; p += 2) {
				float d = Math.abs(((az - peaks[p]) % 360 + 540) % 360 - 180);
				float cone = peaks[p + 1] * (1 - d / (peaks[p + 1] * 1.55f));
				h = Math.max(h, cone);
			}
			float jag = (fbm(az, 0, 34, 0.1f, seed + 5) - 0.5f) * 3.2f + (fbm(az, 0, 110, 0.1f, seed + 9) - 0.5f) * 1.3f;
			top[i] = Math.max(0.5f, h + jag);
		}
		for (int i = 0; i < columns; i++) {
			float a0 = i * 360f / columns, a1 = (i + 1) * 360f / columns;
			float t0 = top[i], t1 = top[(i + 1) % columns];
			for (int b = 0; b < bands; b++) {
				float e00 = -3 + (t0 + 3) * b / bands, e01 = -3 + (t0 + 3) * (b + 1) / bands;
				float e10 = -3 + (t1 + 3) * b / bands, e11 = -3 + (t1 + 3) * (b + 1) / bands;
				quad(mesh, layer, a0, a1, e00, e10, e01, e11,
						slope.at(a0, e00, t0), slope.at(a1, e10, t1), slope.at(a1, e11, t1), slope.at(a0, e01, t0));
			}
		}
	}

	private static void grid(Mesh mesh, float layer, Painter painter) {
		int[][] colors = new int[ROWS.length][COLUMNS];
		for (int r = 0; r < ROWS.length; r++) {
			for (int c = 0; c < COLUMNS; c++) colors[r][c] = painter.at(c * 360f / COLUMNS, ROWS[r]);
		}
		for (int r = 0; r < ROWS.length - 1; r++) {
			for (int c = 0; c < COLUMNS; c++) {
				int n = (c + 1) % COLUMNS;
				float a0 = c * 360f / COLUMNS, a1 = (c + 1) * 360f / COLUMNS;
				quad(mesh, layer, a0, a1, ROWS[r], ROWS[r], ROWS[r + 1], ROWS[r + 1],
						colors[r][c], colors[r][n], colors[r + 1][n], colors[r + 1][c]);
			}
		}
	}

	/** Bottom-left, bottom-right, top-right, top-left. */
	private static void quad(Mesh mesh, float layer, float a0, float a1, float bottom0, float bottom1, float top0, float top1,
			int c00, int c10, int c11, int c01) {
		mesh.vertex(a0, bottom0, layer, c00);
		mesh.vertex(a1, bottom1, layer, c10);
		mesh.vertex(a1, top1, layer, c11);
		mesh.vertex(a0, top0, layer, c01);
	}

	/** Fractal value noise that wraps cleanly around the compass. Returns roughly 0 to 1. */
	private static float fbm(float az, float el, float aroundScale, float upScale, int seed) {
		double a = Math.toRadians(az);
		float x = (float) Math.cos(a) * aroundScale, z = (float) Math.sin(a) * aroundScale, y = el * upScale;
		float sum = 0, weight = 0.5f, total = 0;
		for (int octave = 0; octave < 4; octave++) {
			sum += weight * noise(x, y, z, seed + octave);
			total += weight;
			x *= 2.03f;
			y *= 2.03f;
			z *= 2.03f;
			weight *= 0.55f;
		}
		return sum / total;
	}

	private static float noise(float x, float y, float z, int seed) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y), iz = (int) Math.floor(z);
		float fx = x - ix, fy = y - iy, fz = z - iz;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		fz = fz * fz * (3 - 2 * fz);
		float near = lerp(lerp(hash(ix, iy, iz, seed), hash(ix + 1, iy, iz, seed), fx),
				lerp(hash(ix, iy + 1, iz, seed), hash(ix + 1, iy + 1, iz, seed), fx), fy);
		float far = lerp(lerp(hash(ix, iy, iz + 1, seed), hash(ix + 1, iy, iz + 1, seed), fx),
				lerp(hash(ix, iy + 1, iz + 1, seed), hash(ix + 1, iy + 1, iz + 1, seed), fx), fy);
		return lerp(near, far, fz);
	}

	private static float hash(int x, int y, int z, int seed) {
		int h = x * 374761393 + y * 668265263 + z * 1274126177 + seed * 1103515245;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
	}

	private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
	private static float clamp(float v) { return Math.max(0, Math.min(1, v)); }

	private static float smooth(float from, float to, float v) {
		float t = clamp((v - from) / (to - from));
		return t * t * (3 - 2 * t);
	}

	private static int rgb(int r, int g, int b) { return argb(255, r, g, b); }
	private static int argb(int a, int r, int g, int b) { return a << 24 | r << 16 | g << 8 | b; }

	private static int mix(int a, int b, float t) {
		t = clamp(t);
		int out = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			out |= Math.round(lerp((a >>> shift) & 255, (b >>> shift) & 255, t)) << shift;
		}
		return out;
	}

	private static int ramp(float t, int a, int b, int c, int d) {
		if (t < 0.12f) return mix(a, b, t / 0.12f);
		if (t < 0.45f) return mix(b, c, (t - 0.12f) / 0.33f);
		return mix(c, d, (t - 0.45f) / 0.55f);
	}

	private SkyPaint() {}
}
