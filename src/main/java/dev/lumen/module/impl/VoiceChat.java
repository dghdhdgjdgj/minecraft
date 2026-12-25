package dev.lumen.module.impl;

import dev.lumen.module.Category;
import dev.lumen.module.Module;
import dev.lumen.setting.ButtonSetting;
import dev.lumen.setting.KeySetting;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Puts your voice chat mod's keys in this menu. The voice chat itself comes from that mod. */
public final class VoiceChat extends Module {
	public VoiceChat() {
		super("voice_chat", "Voice Chat", "Keys for Simple Voice Chat", Category.MEDIA);
	}

	@Override public boolean toggleable() { return false; }

	/** Runs once every mod has registered its keys. */
	public void findKeys(Minecraft mc) {
		boolean installed = FabricLoader.getInstance().isModLoaded("voicechat");
		add(new ButtonSetting("Simple Voice Chat", installed ? "Installed" : "Not installed", () -> {}));
		for (KeyMapping mapping : mc.options.keyMappings) {
			String name = mapping.getName().toLowerCase(Locale.ROOT);
			if (name.contains("voice") || name.contains("microphone") || name.contains("push_to_talk")
					|| name.contains("whisper")) {
				String label = Component.translatable(mapping.getName()).getString();
				add(new KeySetting(label.length() > 26 ? label.substring(0, 26) : label, mapping));
			}
		}
	}
}
