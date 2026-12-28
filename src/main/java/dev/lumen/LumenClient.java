package dev.lumen;

import dev.lumen.config.ConfigManager;
import dev.lumen.gui.ClickGuiScreen;
import dev.lumen.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LumenClient implements ClientModInitializer {
	public static final String ID = "lumen";
	public static final Logger LOG = LoggerFactory.getLogger(ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitializeClient() {
		ResourceLoader.registerBuiltinPack(id("deepslate_bedrock"),
				FabricLoader.getInstance().getModContainer(ID).orElseThrow(), PackActivationType.NORMAL);

		// Key mappings must be registered now; saved settings load once the client is ready.
		dev.lumen.render.KnifeRenderer.register();
		ModuleManager.init();
		dev.lumen.module.impl.ChinaHat.register();
		dev.lumen.render.WorldFx.register();
		dev.lumen.module.impl.HitEffects.register();
		dev.lumen.module.impl.MapPreview.register();
		dev.lumen.module.impl.Combo.register();
		dev.lumen.module.impl.HitMarker.register();
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> graphics -> {
			if (ModuleManager.crosshair.isActive()) ModuleManager.crosshair.draw(graphics);
			else original.extractRenderState(graphics);
		});
		dev.lumen.module.impl.StreamerMode.register();
		for (String color : dev.lumen.module.impl.Glint.COLORS) {
			if (color.equals("Purple")) continue;
			ResourceLoader.registerBuiltinPack(id(dev.lumen.module.impl.Glint.pack(color)),
					FabricLoader.getInstance().getModContainer(ID).orElseThrow(), PackActivationType.NORMAL);
		}
		dev.lumen.media.Spotify.load();
		dev.lumen.render.SkyRenderer.register();

		HudElementRegistry.addLast(id("hud"), graphics -> ModuleManager.renderHud(graphics));

		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			ModuleManager.voiceChat.findKeys(client);
			ConfigManager.load();
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (Keys.MENU.consumeClick()) {
				if (client.gui.screen() == null) client.gui.setScreen(new ClickGuiScreen());
			}
			ModuleManager.tick(client);
		});
	}
}
