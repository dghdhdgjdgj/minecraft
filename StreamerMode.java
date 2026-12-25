package dev.lumen.module.impl;

import dev.lumen.filter.Profanity;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.module.ModuleManager;
import dev.lumen.setting.BoolSetting;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Stars out swear words in chat and lyrics. It cannot hear audio. */
public final class StreamerMode extends Module {
	private final BoolSetting bleep = add(new BoolSetting("Bleep sound", true));
	private final BoolSetting chat = add(new BoolSetting("Filter chat", true));
	private final BoolSetting lyrics = add(new BoolSetting("Filter lyrics", true));

	public StreamerMode() {
		super("streamer", "Streamer Mode", "Hides swear words in chat and lyrics", Category.MEDIA);
	}

	public boolean filtersLyrics() { return isActive() && lyrics.value; }

	public void bleep() {
		if (bleep.value) Profanity.bleep();
	}

	public static void register() {
		ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
			StreamerMode mode = ModuleManager.streamer;
			if (mode == null || !mode.isActive() || !mode.chat.value || !Profanity.found(message.getString())) return message;
			mode.bleep();
			return Component.literal(Profanity.censor(message.getString()));
		});
		// Player chat can't be edited in place, so the original is hidden and a clean copy is shown.
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, bound, time) -> {
			StreamerMode mode = ModuleManager.streamer;
			if (mode == null || !mode.isActive() || !mode.chat.value) return true;
			String full = bound.decorate(message).getString();
			if (!Profanity.found(full)) return true;
			mode.bleep();
			Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(Profanity.censor(full)));
			return false;
		});
	}
}
