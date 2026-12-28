package dev.lumen.module.impl;

import java.util.List;
import net.minecraft.client.Minecraft;

/** Time since you joined the current world or server. */
public final class SessionTime extends TextHud {
	private long joined;

	public SessionTime() { super("session", "Session Time", "How long you have been playing", 99, 44); }

	@Override public void tick(Minecraft mc) {
		if (mc.level == null) joined = 0;
		else if (joined == 0) joined = System.currentTimeMillis();
	}

	@Override protected List<String> lines(Minecraft mc) {
		long s = joined == 0 ? 0 : (System.currentTimeMillis() - joined) / 1000;
		return List.of(String.format("Session  %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
	}
}
