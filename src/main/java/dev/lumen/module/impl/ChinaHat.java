package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ColorSetting;
import dev.lumen.setting.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** A see-through cone hat over your own head, shown in third person. */
public final class ChinaHat extends Module {
	private static final int SIDES = 40;

	private final ColorSetting color = add(new ColorSetting("Color", 0x7C6CFF));
	private final NumberSetting opacity = add(new NumberSetting("Opacity", 0.55, 0.15, 1.0, 0.05));
	private final NumberSetting radius = add(new NumberSetting("Width", 0.6, 0.3, 1.0, 0.05));
	private Vec3 before, now;
	private long ticked;

	public ChinaHat() {
		super("china_hat", "China Hat", "A cone hat you see in third person", Category.VISUALS);
	}

	@Override public void tick(Minecraft mc) {
		if (mc.player == null) {
			now = null;
			return;
		}
		before = now == null ? mc.player.position() : now;
		now = mc.player.position();
		ticked = System.nanoTime();
	}

	public static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			ChinaHat hat = ModuleManager.chinaHat;
			if (hat == null || !hat.isActive() || hat.now == null || mc.player == null) return;
			if (mc.options.getCameraType().isFirstPerson() || mc.player.isInvisible()) return;
			// Blend between the last two ticks so the hat moves smoothly with you.
			double t = Math.min(1.0, (System.nanoTime() - hat.ticked) / 50_000_000.0);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			float x = (float) (hat.before.x + (hat.now.x - hat.before.x) * t - camera.x);
			float y = (float) (hat.before.y + (hat.now.y - hat.before.y) * t - camera.y) + mc.player.getBbHeight() + 0.02f;
			float z = (float) (hat.before.z + (hat.now.z - hat.before.z) * t - camera.z);
			float r = (float) hat.radius.get();
			int rgb = hat.color.argb() & 0xFFFFFF;
			int edge = (int) (hat.opacity.get() * 255) << 24 | rgb;
			int tip = (int) (hat.opacity.get() * 150) << 24 | rgb;
			context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(), (pose, buffer) -> {
				for (int i = 0; i < SIDES; i++) {
					double a = Math.PI * 2 * i / SIDES, b = Math.PI * 2 * (i + 1) / SIDES;
					float ax = x + (float) Math.cos(a) * r, az = z + (float) Math.sin(a) * r;
					float bx = x + (float) Math.cos(b) * r, bz = z + (float) Math.sin(b) * r;
					// Both windings, so the hat shows from above and below.
					buffer.addVertex(pose, x, y + 0.3f, z).setColor(tip);
					buffer.addVertex(pose, ax, y, az).setColor(edge);
					buffer.addVertex(pose, bx, y, bz).setColor(edge);
					buffer.addVertex(pose, x, y + 0.3f, z).setColor(tip);
					buffer.addVertex(pose, x, y + 0.3f, z).setColor(tip);
					buffer.addVertex(pose, bx, y, bz).setColor(edge);
					buffer.addVertex(pose, ax, y, az).setColor(edge);
					buffer.addVertex(pose, x, y + 0.3f, z).setColor(tip);
				}
			});
		});
	}
}
