package dev.lumen.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.lumen.LumenClient;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.Setting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen.json");
	/** Stops an early shutdown from overwriting the file with defaults. */
	private static boolean loaded;

	public static void load() {
		loaded = true;
		if (!Files.exists(FILE)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			for (Module module : ModuleManager.all()) {
				if (!root.has(module.id)) continue;
				try {
					JsonObject data = root.getAsJsonObject(module.id);
					for (Setting s : module.settings) {
						if (data.has(s.name)) s.load(data.get(s.name));
					}
					// Settings first, so onEnable sees the saved values.
					if (data.has("enabled")) module.setEnabled(data.get("enabled").getAsBoolean());
				} catch (RuntimeException e) {
					LumenClient.LOG.warn("Skipping bad config for {}", module.id, e);
				}
			}
		} catch (IOException | RuntimeException e) {
			LumenClient.LOG.warn("Could not read {}; keeping a copy and using defaults", FILE, e);
			try {
				Files.copy(FILE, FILE.resolveSibling("lumen.json.bak"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
				LumenClient.LOG.warn("Backup failed");
			}
		}
	}

	public static void save() {
		if (!loaded) return;
		JsonObject root = new JsonObject();
		for (Module module : ModuleManager.all()) {
			JsonObject data = new JsonObject();
			if (module.toggleable()) data.addProperty("enabled", module.isEnabled());
			for (Setting s : module.settings) {
				var json = s.save();
				if (json != null) data.add(s.name, json);
			}
			root.add(module.id, data);
		}
		try {
			Path temp = FILE.resolveSibling("lumen.json.tmp");
			Files.writeString(temp, GSON.toJson(root));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not save {}", FILE, e);
		}
	}

	private ConfigManager() {}
}
