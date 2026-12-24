package dev.lumen.module;

import dev.lumen.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class Module {
	public final String id, name, description;
	public final Category category;
	public final List<Setting> settings = new ArrayList<>();
	private boolean enabled;

	protected Module(String id, String name, String description, Category category) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
	}

	protected <T extends Setting> T add(T setting) {
		settings.add(setting);
		return setting;
	}

	/** False for pure settings pages such as the menu theme. */
	public boolean toggleable() { return true; }

	/** True if the server-safe lock should disable this on DonutSMP. */
	public boolean restricted() { return false; }

	public final boolean isEnabled() { return enabled; }

	/** What gameplay hooks must check. */
	public final boolean isActive() {
		return enabled && !ModuleManager.isLocked(this);
	}

	public final void setEnabled(boolean value) {
		if (enabled == value || !toggleable()) return;
		enabled = value;
		if (value) onEnable(); else onDisable();
	}

	protected void onEnable() {}
	protected void onDisable() {}
	public void tick(Minecraft mc) {}
	public void renderHud(Minecraft mc, GuiGraphicsExtractor graphics) {}
}
