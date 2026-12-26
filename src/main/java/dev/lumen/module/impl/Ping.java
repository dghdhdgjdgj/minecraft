package dev.lumen.module.impl;

import java.util.List;
import net.minecraft.client.Minecraft;

public final class Ping extends TextHud {
	public Ping() { super("ping", "Ping", "Your connection delay", 99, 28); }

	@Override protected List<String> lines(Minecraft mc) {
		if (mc.getConnection() == null) return List.of();
		var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
		return info == null ? List.of() : List.of("Ping  " + info.getLatency() + " ms");
	}
}
