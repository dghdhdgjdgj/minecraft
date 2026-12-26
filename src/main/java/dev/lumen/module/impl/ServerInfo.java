package dev.lumen.module.impl;

import java.util.List;
import net.minecraft.client.Minecraft;

public final class ServerInfo extends TextHud {
	public ServerInfo() { super("server_info", "Server Info", "Address of the server you are on", 99, 36); }

	@Override protected List<String> lines(Minecraft mc) {
		var server = mc.getCurrentServer();
		return List.of(server == null ? "Single-player" : server.ip);
	}
}
