package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.LumenClient;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

/** Toggles the bundled resource pack. Causes one resource reload. */
public final class DeepslateBedrock extends Module {
	public DeepslateBedrock() {
		super("deepslate_bedrock", "No Bedrock", "Bedrock looks like deepslate (reloads resources)", Category.VISUALS);
	}

	@Override protected void onEnable() { apply(true); }
	@Override protected void onDisable() { apply(false); }

	private void apply(boolean on) {
		Minecraft mc = Minecraft.getInstance();
		PackRepository repository = mc.getResourcePackRepository();
		String pack = LumenClient.id("deepslate_bedrock").toString();
		boolean changed = on ? repository.addPack(pack) : repository.removePack(pack);
		// Saves the pack list and reloads only if it actually changed.
		if (changed) mc.options.updateResourcePacks(repository);
	}
}
