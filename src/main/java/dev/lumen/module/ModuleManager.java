package dev.lumen.module;

import dev.lumen.module.impl.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ServerData;

public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();

	public static MenuSettings menu;
	public static Freelook freelook;
	public static ClearWater clearWater;
	public static LowFire lowFire;
	public static LowShield lowShield;
	public static StretchedRes stretched;
	public static Waypoints waypoints;
	public static ItemPhysics itemPhysics;
	public static SwingSpeed swingSpeed;
	public static CustomSky customSky;
	public static Knives knives;
	public static GlassPlayers glass;
	public static StreamerMode streamer;
	public static VoiceChat voiceChat;
	public static Zoom zoom;
	public static Crosshair crosshair;
	public static ChinaHat chinaHat;
	public static HitEffects hitEffects;
	public static MapPreview mapPreview;
	public static Combo combo;
	public static HeldItems heldItems;
	public static HitMarker hitMarker;

	public static void init() {
		customSky = register(new CustomSky());
		glass = register(new GlassPlayers());
		register(new Glint());
		register(new Fullbright());
		itemPhysics = register(new ItemPhysics());
		clearWater = register(new ClearWater());
		register(new NoVignette());
		lowFire = register(new LowFire());
		register(new DeepslateBedrock());
		register(new ClearWeather());
		register(new TextureStyle("noir_items", "Noir Items", "White and grey items and hearts", TextureStyle.Style.NOIR));
		register(new TextureStyle("smooth_blocks", "Smooth Blocks", "Flat blocks and black obsidian", TextureStyle.Style.SMOOTH));
		register(new TextureStyle("vivid_grass", "Vivid Grass", "Bright lime grass and leaves", TextureStyle.Style.GRASS));
		register(new TextureStyle("wire_crystals", "Wireframe Crystals", "End crystals as thin white outlines", TextureStyle.Style.CRYSTAL));
		crosshair = register(new Crosshair());
		chinaHat = register(new ChinaHat());
		register(new AmbientParticles());
		register(new JumpLand());
		register(new Trail());
		register(new Aura());
		stretched = register(new StretchedRes());
		register(new HudEditor());
		register(new Keystrokes());
		register(new InfoHud());
		register(new ArmorStatus());
		register(new PotionStatus());
		register(new ItemCounter());
		register(new Cps());
		register(new Ping());
		register(new Clock());
		register(new ServerInfo());
		register(new LowHealth());
		register(new SpeedDisplay());
		register(new SessionTime());
		register(new Saturation());
		register(new Compass());
		combo = register(new Combo());
		register(new HideElement("hide_scoreboard", "Hide Scoreboard", "Removes the sidebar scoreboard",
				VanillaHudElements.SCOREBOARD)).register();
		register(new HideElement("hide_bossbar", "Hide Boss Bars", "Removes the bars at the top",
				VanillaHudElements.BOSS_BAR)).register();
		waypoints = register(new Waypoints());
		register(new PvpTier());
		lowShield = register(new LowShield());
		swingSpeed = register(new SwingSpeed());
		hitEffects = register(new HitEffects());
		knives = register(new Knives());
		heldItems = register(new HeldItems());
		hitMarker = register(new HitMarker());
		register(new SpotifyHud());
		register(new Lyrics());
		streamer = register(new StreamerMode());
		voiceChat = register(new VoiceChat());
		freelook = register(new Freelook());
		register(new AutoSprint());
		mapPreview = register(new MapPreview());
		register(new DeathWaypoint());
		zoom = register(new Zoom());
		register(new SnapLook());
		menu = register(new MenuSettings());
	}

	private static <T extends Module> T register(T module) {
		MODULES.add(module);
		return module;
	}

	public static List<Module> all() { return MODULES; }

	public static boolean isSelf(double x, double y, double z) {
		var player = Minecraft.getInstance().player;
		return player != null && player.distanceToSqr(x, y, z) < 0.36;
	}

	public static boolean onDonut() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		return server != null && server.ip.toLowerCase(Locale.ROOT).contains("donutsmp");
	}

	public static boolean isLocked(Module module) {
		return module.restricted() && menu.serverSafe.value && onDonut();
	}

	/** Runs for every module so each can clean up when it becomes inactive. */
	public static void tick(Minecraft mc) {
		for (Module m : MODULES) m.tick(mc);
	}

	public static void renderHud(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		dev.lumen.gui.HudLayout.clear();
		if (mc.player == null || mc.level == null) return;
		for (Module m : MODULES) {
			if (m.isActive()) m.renderHud(mc, graphics);
		}
	}

	private ModuleManager() {}
}
