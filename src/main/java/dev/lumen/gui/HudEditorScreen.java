package dev.lumen.gui;

import dev.lumen.config.ConfigManager;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
	private final Screen parent;
	private HudLayout.Box dragging;
	private double grabX, grabY;

	public HudEditorScreen(Screen parent) {
		super(Component.literal("HUD layout"));
		this.parent = parent;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0x40000008);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		int accent = ModuleManager.menu.accent.argb();
		String help = HudLayout.boxes().isEmpty()
				? "Turn on a HUD module first. Esc to go back."
				: "Drag the outlined boxes. Esc to save and go back.";
		g.text(font, help, (width - font.width(help)) / 2, height / 2, 0xFFFFFFFF, true);
		for (var entry : HudLayout.boxes().entrySet()) {
			var box = entry.getValue();
			int l = box.left() - 1, t = box.top() - 1, r = l + box.width() + 2, b = t + box.height() + 2;
			g.fill(l, t, r, t + 1, accent);
			g.fill(l, b - 1, r, b, accent);
			g.fill(l, t, l + 1, b, accent);
			g.fill(r - 1, t, r, b, accent);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (var box : HudLayout.boxes().values()) {
			if (event.x() >= box.left() && event.x() < box.left() + box.width()
					&& event.y() >= box.top() && event.y() < box.top() + box.height()) {
				dragging = box;
				grabX = event.x() - box.left();
				grabY = event.y() - box.top();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return super.mouseDragged(event, dx, dy);
		if (width > dragging.width()) dragging.x().set((event.x() - grabX) * 100 / (width - dragging.width()));
		if (height > dragging.height()) dragging.y().set((event.y() - grabY) * 100 / (height - dragging.height()));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean isPauseScreen() { return false; }

	@Override
	public void onClose() {
		ConfigManager.save();
		minecraft.gui.setScreen(parent);
	}
}
