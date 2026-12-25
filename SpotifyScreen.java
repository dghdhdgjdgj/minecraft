package dev.lumen.gui;

import dev.lumen.media.Spotify;
import dev.lumen.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SpotifyScreen extends Screen {
	private static final int W = 300, H = 180;
	private final Screen parent;
	private String id = Spotify.clientId(), note = "";

	public SpotifyScreen(Screen parent) {
		super(Component.literal("Spotify"));
		this.parent = parent;
	}

	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }

	@Override
	protected void init() {
		int l = left(), t = top();
		EditBox box = new EditBox(font, l + 10, t + 80, W - 20, 18, Component.literal("Client ID"));
		box.setMaxLength(64);
		box.setValue(id);
		box.setResponder(v -> id = v);
		addRenderableWidget(box);
		button("Copy login link", l + 10, t + 106, 130, () -> {
			String url = Spotify.startLogin(id);
			if (url == null) return;
			minecraft.keyboardHandler.setClipboard(url);
			note = "Copied. Paste it into your web browser.";
		});
		button("Disconnect", l + 160, t + 106, 130, () -> {
			Spotify.disconnect();
			note = "";
		});
		button("Done", l + W - 70, t + H - 28, 60, this::onClose);
	}

	private void button(String label, int x, int y, int w, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0x80000008);
		Draw.round(g, left(), top(), W, H, 0xF2101018);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		int l = left() + 10, t = top();
		g.text(font, "Connect Spotify (needs Premium)", l, t + 10, ModuleManager.menu.accent.argb(), false);
		g.text(font, "1. developer.spotify.com/dashboard: create an app", l, t + 26, 0xFFEDEDF5, false);
		g.text(font, "2. Redirect URI: " + Spotify.REDIRECT, l, t + 38, 0xFFEDEDF5, false);
		g.text(font, "3. Tick Web API, save, copy the Client ID", l, t + 50, 0xFFEDEDF5, false);
		g.text(font, "Client ID", l, t + 68, 0xFF8E8EA8, false);
		g.text(font, font.plainSubstrByWidth("Status: " + Spotify.status(), W - 20), l, t + 132, 0xFF6EE7A8, false);
		g.text(font, note, l, t + 144, 0xFF8E8EA8, false);
	}

	@Override
	public boolean isPauseScreen() { return false; }

	@Override
	public void onClose() { minecraft.gui.setScreen(parent); }
}
