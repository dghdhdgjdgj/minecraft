package dev.lumen.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Gets timed lyrics for the current track from the community database LRCLIB. */
public final class LyricsFetcher {
	private static final Pattern LINE = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)]\\s*(.*)");
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

	private static String forTrack = "";
	private static volatile TreeMap<Long, String> lines = new TreeMap<>();

	public static TreeMap<Long, String> lines() { return lines; }

	public static void update(Spotify.Track track) {
		if (track == null || track.id().equals(forTrack)) return;
		forTrack = track.id();
		TreeMap<Long, String> target = new TreeMap<>();
		lines = target;
		String url = "https://lrclib.net/api/get?track_name=" + enc(track.title()) + "&artist_name=" + enc(track.artist())
				+ "&album_name=" + enc(track.album()) + "&duration=" + track.durationMs() / 1000;
		HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15))
				.header("User-Agent", "LumenVisuals (Minecraft mod)").build();
		HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			if (response.statusCode() != 200) return;
			JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
			if (!json.has("syncedLyrics") || json.get("syncedLyrics").isJsonNull()) return;
			TreeMap<Long, String> parsed = new TreeMap<>();
			for (String raw : json.get("syncedLyrics").getAsString().split("\n")) {
				Matcher m = LINE.matcher(raw.trim());
				if (m.matches()) {
					parsed.put((long) ((Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2))) * 1000), m.group(3));
				}
			}
			// Only publish if the song has not changed in the meantime.
			if (lines == target) lines = parsed;
		});
	}

	public static Map.Entry<Long, String> at(long ms) {
		return lines.floorEntry(ms);
	}

	private static String enc(String s) {
		return URLEncoder.encode(s, StandardCharsets.UTF_8);
	}

	private LyricsFetcher() {}
}
