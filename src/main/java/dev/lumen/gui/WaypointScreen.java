package dev.lumen.gui;

import dev.lumen.module.ModuleManager;
import dev.lumen.waypoint.Waypoint;
import dev.lumen.waypoint.WaypointStore;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lists this dimension's waypoints and edits one at a time. */
public final class WaypointScreen extends Screen {
	private static final int[] COLORS = {0xFF7C6CFF, 0xFF4DD9FF, 0xFF6EE7A8, 0xFFFFD166, 0xFFFF8A4C, 0xFFFF5D73};
	private static final String[] COLOR_NAMES = {"Purple", "Blue", "Green", "Yellow", "Orange", "Red"};
	private static final int PER_PAGE = 5, W = 300, H = 190;

	private final Screen parent;
	private boolean editing;
	/** Null while creating a new waypoint. */
	private Waypoint target;
	private String name = "", x = "0", y = "64", z = "0", error = "";
	private int color, page;
	private EditBox nameBox, xBox, yBox, zBox;

	public WaypointScreen(Screen parent) {
		super(Component.literal("Waypoints"));
		this.parent = parent;
	}

	public static WaypointScreen newHere(Screen parent) {
		WaypointScreen screen = new WaypointScreen(parent);
		screen.edit(null);
		return screen;
	}

	private void edit(Waypoint waypoint) {
		editing = true;
		target = waypoint;
		error = "";
		var player = Minecraft.getInstance().player;
		if (waypoint != null) {
			name = waypoint.name;
			x = Integer.toString(waypoint.x);
			y = Integer.toString(waypoint.y);
			z = Integer.toString(waypoint.z);
			color = 0;
			for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == waypoint.color) color = i;
		} else {
			name = "Waypoint " + (WaypointStore.here().size() + 1);
			x = Integer.toString(player.blockPosition().getX());
			y = Integer.toString(player.blockPosition().getY());
			z = Integer.toString(player.blockPosition().getZ());
			color = 0;
		}
	}

	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }

	@Override
	protected void init() {
		if (editing) initEditor(); else initList();
	}

	private void initList() {
		int l = left(), t = top();
		List<Waypoint> list = WaypointStore.here();
		int pages = Math.max(1, (list.size() + PER_PAGE - 1) / PER_PAGE);
		page = Math.max(0, Math.min(page, pages - 1));
		for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < list.size(); i++) {
			Waypoint point = list.get(page * PER_PAGE + i);
			int row = t + 30 + i * 24;
			button(point.visible ? "Hide" : "Show", l + W - 138, row, 40, () -> {
				point.visible = !point.visible;
				WaypointStore.save();
				rebuildWidgets();
			});
			button("Edit", l + W - 94, row, 36, () -> { edit(point); rebuildWidgets(); });
			button("Delete", l + W - 54, row, 44, () -> {
				WaypointStore.remove(point);
				rebuildWidgets();
			});
		}
		button("New here", l + 10, t + H - 28, 70, () -> { edit(null); rebuildWidgets(); });
		if (pages > 1) {
			button("<", l + 90, t + H - 28, 20, () -> { page--; rebuildWidgets(); });
			button(">", l + 114, t + H - 28, 20, () -> { page++; rebuildWidgets(); });
		}
		button("Done", l + W - 70, t + H - 28, 60, this::onClose);
	}

	private void initEditor() {
		int l = left(), t = top();
		nameBox = box(l + 60, t + 32, 228, name, 24);
		xBox = box(l + 60, t + 58, 80, x, 9);
		yBox = box(l + 60, t + 82, 80, y, 9);
		zBox = box(l + 60, t + 106, 80, z, 9);
		nameBox.setResponder(v -> name = v);
		xBox.setResponder(v -> x = v);
		yBox.setResponder(v -> y = v);
		zBox.setResponder(v -> z = v);
		button("Color: " + COLOR_NAMES[color], l + 156, t + 58, 132, () -> {
			color = (color + 1) % COLORS.length;
			rebuildWidgets();
		});
		button("Save", l + 10, t + H - 28, 70, this::store);
		button("Cancel", l + W - 70, t + H - 28, 60, () -> { editing = false; rebuildWidgets(); });
	}

	private void store() {
		try {
			int px = Integer.parseInt(x.trim()), py = Integer.parseInt(y.trim()), pz = Integer.parseInt(z.trim());
			String title = name.isBlank() ? "Waypoint" : name.trim();
			if (target == null) {
				WaypointStore.add(new Waypoint(title, px, py, pz, COLORS[color],
						WaypointStore.currentWorld(), WaypointStore.currentDimension()));
				// Saving a first waypoint should make it visible.
				ModuleManager.waypoints.setEnabled(true);
			} else {
				target.name = title;
				target.x = px;
				target.y = py;
				target.z = pz;
				target.color = COLORS[color];
				WaypointStore.save();
			}
			editing = false;
			error = "";
		} catch (NumberFormatException e) {
			error = "X, Y and Z must be whole numbers";
		}
		rebuildWidgets();
	}

	private EditBox box(int bx, int by, int bw, String value, int max) {
		EditBox box = new EditBox(font, bx, by, bw, 18, Component.literal(""));
		box.setMaxLength(max);
		box.setValue(value);
		return addRenderableWidget(box);
	}

	private void button(String label, int bx, int by, int bw, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(bx, by, bw, 20).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0x80000008);
		Draw.round(g, left() - 1, top() - 1, W + 2, H + 2, 0x40FFFFFF);
		Draw.round(g, left(), top(), W, H, 0xF2101018);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		int l = left(), t = top();
		g.fill(l + 10, t + 10, l + 14, t + 20, ModuleManager.menu.accent.argb());
		String title = editing ? (target == null ? "New waypoint" : "Edit waypoint") : "Waypoints";
		g.text(font, title, l + 20, t + 11, 0xFFEDEDF5, false);
		if (editing) {
			String[] labels = {"Name", "X", "Y", "Z"};
			int[] rows = {37, 63, 87, 111};
			for (int i = 0; i < 4; i++) g.text(font, labels[i], l + 14, t + rows[i], 0xFF8E8EA8, false);
			g.fill(l + 156, t + 82, l + 288, t + 86, COLORS[color]);
			g.text(font, error, l + 14, t + 136, 0xFFFF5D73, false);
			return;
		}
		List<Waypoint> list = WaypointStore.here();
		if (list.isEmpty()) g.text(font, "No waypoints in this dimension yet.", l + 14, t + 40, 0xFF8E8EA8, false);
		for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < list.size(); i++) {
			Waypoint point = list.get(page * PER_PAGE + i);
			int row = t + 30 + i * 24;
			g.fill(l + 10, row + 2, l + 13, row + 18, point.color);
			g.text(font, font.plainSubstrByWidth(point.name, W - 164), l + 18, row + 1, 0xFFEDEDF5, false);
			g.text(font, point.x + ", " + point.y + ", " + point.z, l + 18, row + 11, 0xFF8E8EA8, false);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
