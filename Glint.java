package dev.lumen.module.impl;

import dev.lumen.LumenClient;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ModeSetting;
import dev.lumen.setting.NumberSetting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

/** Colour comes from bundled texture packs; speed and strength are the game's own options. */
public final class Glint extends Module {
	public static final List<String> COLORS = List.of("Purple", "Red", "Gold", "Green", "Cyan", "Pink", "White");

	private final ModeSetting color = add(new ModeSetting("Color", COLORS.toArray(String[]::new)));
	private final NumberSetting speed = add(new NumberSetting("Speed", 0.5, 0.0, 1.0, 0.05));
	private final NumberSetting strength = add(new NumberSetting("Strength", 0.75, 0.0, 1.0, 0.05));
	private String applied = "";

	public Glint() {
		super("glint", "Enchant Glint", "Glint color, speed and strength", Category.VISUALS);
	}

	public static String pack(String color) {
		return "glint_" + color.toLowerCase(Locale.ROOT);
	}

	@Override public void tick(Minecraft mc) {
		if (!isActive()) return;
		if (mc.options.glintSpeed().get() != speed.get()) mc.options.glintSpeed().set(speed.get());
		if (mc.options.glintStrength().get() != strength.get()) mc.options.glintStrength().set(strength.get());
		// Wait for the menu to close so picking a colour does not reload behind the dropdown twice.
		if (!applied.equals(color.get()) && mc.gui.screen() == null) usePack(mc, color.get());
	}

	@Override protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		mc.options.glintSpeed().set(0.5);
		mc.options.glintStrength().set(0.75);
		usePack(mc, "Purple");
		applied = "";
	}

	/** Purple is the normal glint, so it means "no pack". */
	private void usePack(Minecraft mc, String wanted) {
		PackRepository repository = mc.getResourcePackRepository();
		boolean changed = false;
		for (String name : COLORS) {
			if (name.equals("Purple")) continue;
			String id = LumenClient.id(pack(name)).toString();
			changed |= name.equals(wanted) ? repository.addPack(id) : repository.removePack(id);
		}
		applied = wanted;
		if (changed) mc.options.updateResourcePacks(repository);
	}
}
