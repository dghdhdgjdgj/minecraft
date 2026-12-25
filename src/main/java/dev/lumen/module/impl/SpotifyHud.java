package dev.lumen.module.impl;

import dev.lumen.Keys;
import dev.lumen.gui.Draw;
import dev.lumen.gui.HudLayout;
import dev.lumen.gui.SpotifyScreen;
import dev.lumen.media.Spotify;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.ButtonSetting;
import dev.lumen.setting.KeySetting;
import dev.lumen.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SpotifyHud extends Module {
	private final NumberSetting x = add(new NumberSetting("Position X %", 1, 0, 100, 1));
	private final NumberSetting y = add(new NumberSetting("Position Y %", 98, 0, 100, 1));

	public SpotifyHud() {
		super("spotify", "Spotify", "Now playing, with playback controls", Category.MEDIA);
		add(new ButtonSetting("Account", "Connect", () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.gui.setScreen(new SpotifyScreen(mc.gui.screen()));
		}));
		add(new ButtonSetting("Playback", "Play / Pause", Spotify::playPause));
		add(new ButtonSetting("Go back", "Previous", Spotify::previous));
		add(new ButtonSetting("Skip", "Next", Spotify::next));
		add(new KeySetting("Play / pause key", Keys.PLAY_PAUSE));
		add(new KeySetting("Previous key", Keys.PREVIOUS));
		add(new KeySetting("Next key", Keys.NEXT));
	}

	@Override public void tick(Minecraft mc) {
		boolean play = false, back = false, skip = false;
		while (Keys.PLAY_PAUSE.consumeClick()) play = true;
		while (Keys.PREVIOUS.consumeClick()) back = true;
		while (Keys.NEXT.consumeClick()) skip = true;
		if (play) Spotify.playPause();
		if (back) Spotify.previous();
		if (skip) Spotify.next();
		if (isActive()) Spotify.poll();
	}

	@Override public void renderHud(Minecraft mc, GuiGraphicsExtractor g) {
		var track = Spotify.track();
		int w = 160, h = 36;
		int left = (int) ((g.guiWidth() - w) * x.get() / 100);
		int top = (int) ((g.guiHeight() - h) * y.get() / 100);
		HudLayout.put("spotify", left, top, w, h, x, y);
		int accent = ModuleManager.menu.accent.argb();
		Draw.round(g, left, top, w, h, 0xB0101018);
		String title = track == null ? "Spotify" : track.title();
		String below = track == null ? Spotify.status() : (track.playing() ? "" : "Paused: ") + track.artist();
		g.text(mc.font, mc.font.plainSubstrByWidth(title, w - 14), left + 7, top + 6, 0xFFFFFFFF, true);
		g.text(mc.font, mc.font.plainSubstrByWidth(below, w - 14), left + 7, top + 18, 0xFF9E9EB8, false);
		if (track != null && track.durationMs() > 0) {
			int bar = (int) ((w - 14) * track.position() / track.durationMs());
			g.fill(left + 7, top + h - 5, left + w - 7, top + h - 3, 0xFF34344A);
			g.fill(left + 7, top + h - 5, left + 7 + bar, top + h - 3, accent);
		}
	}
}
