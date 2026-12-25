package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class InfoHud extends Module {
	private final BoolSetting fps = add(new BoolSetting("FPS", true));
	private final BoolSetting biome = add(new BoolSetting("Biome", true));
	private final BoolSetting memory = add(new BoolSetting("Memory", true));
	private final BoolSetting coords = add(new BoolSetting("Coordinates", true));
	private final BoolSetting facing = add(new BoolSetting("Facing", true));
	private final NumberSetting x = add(new NumberSetting("Position X %", 1, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 2, 0, 100, 1));

	public InfoHud() {
		super("info_hud", "Info HUD", "Biome, FPS and memory use", Category.HUD);
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		List<String> lines = new ArrayList<>(5);
		if (fps.value) lines.add("FPS  " + mc.getFps());
		if (biome.value) {
			String name = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
					.map(k -> Component.translatable("biome." + k.identifier().getNamespace() + "."
							+ k.identifier().getPath().replace("/", ".")).getString())
					.orElse("Unknown");
			lines.add("Biome  " + name);
		}
		if (memory.value) {
			Runtime rt = Runtime.getRuntime();
			long used = (rt.totalMemory() - rt.freeMemory()) >> 20, max = rt.maxMemory() >> 20;
			lines.add("RAM  " + used + " / " + max + " MB (" + used * 100 / max + "%)");
		}
		if (coords.value) {
			var pos = mc.player.blockPosition();
			lines.add("XYZ  " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
		}
		if (facing.value) lines.add("Facing  " + mc.player.getDirection().getName());
		if (lines.isEmpty()) return;

		int w = 0;
		for (String line : lines) w = Math.max(w, mc.font.width(line));
		w += 14;
		int h = lines.size() * 11 + 7;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put("info", left, top, w, h, x, y);
		Draw.round(g, left, top, w, h, 0x90101018);
		g.fill(left, top + 3, left + 2, top + h - 3, ModuleManager.menu.accent.argb());
		for (int i = 0; i < lines.size(); i++) {
			g.text(mc.font, lines.get(i), left + 8, top + 5 + i * 11, 0xFFFFFFFF, true);
		}
	}
}
