package dev.lumen.module.impl;

import dev.lumen.gui.Draw;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.BoolSetting;
import dev.lumen.setting.NumberSetting;
import java.lang.reflect.Field;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** Shows map pictures in inventories and chests. A map must have been sent to you by the server. */
public final class MapPreview extends Module {
	private final BoolSetting icons = add(new BoolSetting("Picture on the item", true));
	private final BoolSetting hover = add(new BoolSetting("Big preview on hover", true));
	private final NumberSetting size = add(new NumberSetting("Preview size", 128, 64, 192, 8));
	private final MapRenderState state = new MapRenderState();
	private static boolean warned;

	public MapPreview() {
		super("map_preview", "Map Preview", "See maps without holding them", Category.UTILITY);
	}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof AbstractContainerScreen<?> container)) return;
			// Icons go under the tooltip, the large preview goes on top of everything.
			ScreenEvents.afterForeground(screen).register((shown, graphics) -> ModuleManager.mapPreview.drawIcons(container, graphics));
			ScreenEvents.afterExtract(screen).register((shown, graphics) -> ModuleManager.mapPreview.drawHover(container, graphics));
		});
	}

	private void drawIcons(AbstractContainerScreen<?> screen, GuiGraphicsExtractor g) {
		if (!isActive() || !icons.value) return;
		Integer left = read(screen, "leftPos"), top = read(screen, "topPos");
		if (left == null || top == null) return;
		for (Slot slot : screen.getMenu().slots) {
			ItemStack stack = slot.getItem();
			if (!draw(g, stack, left + slot.x, top + slot.y, 16)) continue;
			if (stack.getCount() > 1) {
				var font = Minecraft.getInstance().font;
				String count = Integer.toString(stack.getCount());
				g.text(font, count, left + slot.x + 17 - font.width(count), top + slot.y + 9, 0xFFFFFFFF, true);
			}
		}
	}

	private void drawHover(AbstractContainerScreen<?> screen, GuiGraphicsExtractor g) {
		if (!isActive() || !hover.value) return;
		Slot slot = read(screen, "hoveredSlot");
		if (slot == null || slot.getItem().get(DataComponents.MAP_ID) == null) return;
		int side = (int) size.get();
		// Left of the cursor, where the tooltip is not.
		int x = g.mouseX() - side - 12;
		if (x < 4) x = 4;
		int y = Math.max(4, Math.min(g.guiHeight() - side - 4, g.mouseY() - side / 2));
		Draw.round(g, x - 4, y - 4, side + 8, side + 8, 0xF2101018);
		if (!draw(g, slot.getItem(), x, y, side)) {
			var font = Minecraft.getInstance().font;
			g.text(font, "Not loaded yet", x + 4, y + side / 2 - 4, 0xFF8E8EA8, false);
		}
	}

	/** Returns false when the item is not a map or its picture has not arrived. */
	private boolean draw(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int side) {
		MapId id = stack.get(DataComponents.MAP_ID);
		Minecraft mc = Minecraft.getInstance();
		if (id == null || mc.level == null) return false;
		MapItemSavedData data = mc.level.getMapData(id);
		if (data == null) return false;
		mc.getMapRenderer().extractRenderState(id, data, state);
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(side / 128f, side / 128f);
		g.blit(GuiPipeline.TEXTURED, state.texture, 0, 0, 0f, 0f, 128, 128, 128, 128);
		pose.popMatrix();
		return true;
	}

	/** Reads a field of the inventory screen; if the game renames it, the feature just stays off. */
	@SuppressWarnings("unchecked")
	private static <T> T read(AbstractContainerScreen<?> screen, String name) {
		try {
			Field field = AbstractContainerScreen.class.getDeclaredField(name);
			field.setAccessible(true);
			return (T) field.get(screen);
		} catch (ReflectiveOperationException e) {
			if (!warned) dev.lumen.LumenClient.LOG.warn("Map preview cannot read {}", name, e);
			warned = true;
			return null;
		}
	}
}
