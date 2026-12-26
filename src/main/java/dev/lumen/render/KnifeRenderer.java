package dev.lumen.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.lumen.LumenClient;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Draws a knife as a real lit triangle mesh, loaded from assets/lumen/knives. */
public final class KnifeRenderer implements NoDataSpecialModelRenderer {
	private static final Identifier WHITE = LumenClient.id("textures/misc/white.png");
	private static final int FLOATS = 6;

	/** Per vertex: x, y, z, normal x, y, z; one colour each; four vertices per face. */
	private final float[] data;
	private final int[] colors;

	private KnifeRenderer(String name) {
		float[] points = new float[0];
		int[] tints = new int[0];
		String path = "/assets/lumen/knives/" + name + ".mesh";
		try (InputStream stream = KnifeRenderer.class.getResourceAsStream(path)) {
			if (stream == null) throw new IOException("missing " + path);
			DataInputStream in = new DataInputStream(stream);
			int vertices = in.readInt() * 4;
			points = new float[vertices * FLOATS];
			tints = new int[vertices];
			for (int i = 0; i < vertices; i++) {
				for (int f = 0; f < FLOATS; f++) points[i * FLOATS + f] = in.readFloat();
				tints[i] = in.readInt();
			}
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not load knife {}", name, e);
		}
		this.data = points;
		this.colors = tints;
	}

	public static void register() {
		Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, LumenClient.id("knife"), Unbaked.MAP_CODEC);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords,
			boolean hasFoil, int outlineColor) {
		collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE), (pose, buffer) -> {
			for (int i = 0; i < colors.length; i++) {
				int at = i * FLOATS;
				buffer.addVertex(pose, data[at], data[at + 1], data[at + 2])
						.setColor(colors[i])
						.setUv(0.5f, 0.5f)
						.setOverlay(overlayCoords)
						.setLight(lightCoords)
						.setNormal(pose, data[at + 3], data[at + 4], data[at + 5]);
			}
		});
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		for (int i = 0; i < colors.length; i++) {
			int at = i * FLOATS;
			output.accept(new Vector3f(data[at], data[at + 1], data[at + 2]));
		}
	}

	private record Unbaked(String knife) implements NoDataSpecialModelRenderer.Unbaked {
		static final MapCodec<Unbaked> MAP_CODEC = Codec.STRING.fieldOf("knife").xmap(Unbaked::new, Unbaked::knife);

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public KnifeRenderer bake(final SpecialModelRenderer.BakingContext context) {
			return new KnifeRenderer(knife);
		}
	}
}
