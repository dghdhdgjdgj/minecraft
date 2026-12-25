package dev.lumen.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lumen.LumenClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Waypoints are kept per server (or single-player world) and per dimension. */
public final class WaypointStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen-waypoints.json");
	private static List<Waypoint> all;

	private static List<Waypoint> all() {
		if (all != null) return all;
		all = new ArrayList<>();
		if (!Files.exists(FILE)) return all;
		try {
			Waypoint[] saved = GSON.fromJson(Files.readString(FILE), Waypoint[].class);
			if (saved != null) {
				for (Waypoint w : saved) {
					if (w != null && w.name != null && w.world != null && w.dimension != null) all.add(w);
				}
			}
		} catch (IOException | RuntimeException e) {
			LumenClient.LOG.warn("Could not read {}; keeping a backup", FILE, e);
			try {
				Files.copy(FILE, FILE.resolveSibling("lumen-waypoints.json.bak"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
				LumenClient.LOG.warn("Backup failed");
			}
		}
		return all;
	}

	public static String currentWorld() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getCurrentServer() != null) return "server:" + mc.getCurrentServer().ip;
		if (mc.getSingleplayerServer() != null) return "world:" + mc.getSingleplayerServer().getWorldData().getLevelName();
		return "unknown";
	}

	public static String currentDimension() {
		var level = Minecraft.getInstance().level;
		return level == null ? "unknown" : level.dimension().identifier().toString();
	}

	public static List<Waypoint> here() {
		String world = currentWorld(), dimension = currentDimension();
		return all().stream().filter(w -> w.world.equals(world) && w.dimension.equals(dimension)).toList();
	}

	public static void add(Waypoint waypoint) {
		all().add(waypoint);
		save();
	}

	public static void remove(Waypoint waypoint) {
		all().remove(waypoint);
		save();
	}

	public static void save() {
		try {
			Path temp = FILE.resolveSibling("lumen-waypoints.json.tmp");
			Files.writeString(temp, GSON.toJson(all()));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not save {}", FILE, e);
		}
	}

	private WaypointStore() {}
}
