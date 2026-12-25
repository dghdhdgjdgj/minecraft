package dev.lumen.filter;

import dev.lumen.LumenClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Word filter. Extra words can be listed one per line in config/lumen-words.txt. */
public final class Profanity {
	private static Pattern pattern;
	private static long lastBleep;

	private static Pattern pattern() {
		if (pattern != null) return pattern;
		List<String> words = new ArrayList<>(List.of("fuck", "fucker", "fucking", "fucked", "motherfucker", "shit",
				"shitty", "bullshit", "bitch", "bitches", "asshole", "ass", "bastard", "dick", "cunt", "piss",
				"pissed", "slut", "whore", "wtf", "stfu"));
		Path file = FabricLoader.getInstance().getConfigDir().resolve("lumen-words.txt");
		try {
			if (Files.exists(file)) {
				for (String line : Files.readAllLines(file)) {
					if (!line.isBlank()) words.add(line.trim());
				}
			}
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not read {}", file, e);
		}
		String joined = String.join("|", words.stream().map(Pattern::quote).toList());
		pattern = Pattern.compile("(?<![\\p{L}\\p{N}])(" + joined + ")(?![\\p{L}\\p{N}])",
				Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
		return pattern;
	}

	public static boolean found(String text) {
		return pattern().matcher(text).find();
	}

	public static String censor(String text) {
		Matcher matcher = pattern().matcher(text);
		StringBuilder out = new StringBuilder();
		while (matcher.find()) matcher.appendReplacement(out, "*".repeat(matcher.group().length()));
		matcher.appendTail(out);
		return out.toString();
	}

	/** At most one bleep per half second, so chat spam can't become a siren. */
	public static void bleep() {
		long now = System.currentTimeMillis();
		if (now - lastBleep < 500) return;
		lastBleep = now;
		Minecraft.getInstance().getSoundManager()
				.play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), 0.7f));
	}

	private Profanity() {}
}
