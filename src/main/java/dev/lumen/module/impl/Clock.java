package dev.lumen.module.impl;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class Clock extends TextHud {
	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("h:mm a");

	public Clock() { super("clock", "Clock", "Your real-world time", 99, 12); }

	@Override protected List<String> lines(Minecraft mc) {
		return List.of(LocalTime.now().format(FORMAT));
	}
}
