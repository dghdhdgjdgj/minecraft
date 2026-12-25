package dev.lumen.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.lumen.LumenClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Spotify Web API with PKCE login (no client secret). All network work runs on one background thread,
 * so the game never waits and the token fields are never touched by two threads at once.
 */
public final class Spotify {
	public static final String REDIRECT = "http://127.0.0.1:43879/callback";
	private static final int PORT = 43879;
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen-spotify.json");
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
		Thread thread = new Thread(r, "Lumen Spotify");
		thread.setDaemon(true);
		return thread;
	});

	public record Track(String id, String title, String artist, String album, long durationMs,
			long progressMs, boolean playing, long takenAt) {
		public long position() {
			long now = playing ? progressMs + System.currentTimeMillis() - takenAt : progressMs;
			return Math.min(now, durationMs);
		}
	}

	private static volatile Track track;
	private static volatile String status = "Not connected";
	private static volatile String clientId = "", refreshToken = "";
	private static volatile boolean busy;
	private static String accessToken = "";
	private static long expiresAt, nextPoll;
	private static ServerSocket server;

	public static Track track() { return track; }
	public static String status() { return status; }
	public static String clientId() { return clientId; }
	public static boolean connected() { return !refreshToken.isEmpty(); }

	public static void load() {
		try {
			if (!Files.exists(FILE)) return;
			JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			clientId = json.get("clientId").getAsString();
			refreshToken = json.get("refreshToken").getAsString();
			if (connected()) status = "Connected";
		} catch (IOException | RuntimeException e) {
			LumenClient.LOG.warn("Could not read Spotify login", e);
		}
	}

	private static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("clientId", clientId);
		json.addProperty("refreshToken", refreshToken);
		try {
			Files.writeString(FILE, json.toString());
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not save Spotify login", e);
		}
	}

	public static void disconnect() {
		WORK.execute(() -> {
			refreshToken = "";
			accessToken = "";
			track = null;
			status = "Not connected";
			save();
		});
	}

	/** Starts a local listener and returns the login page address, or null on failure. */
	public static String startLogin(String id) {
		if (id == null || !id.trim().matches("[0-9a-zA-Z]{20,64}")) {
			status = "That does not look like a Client ID";
			return null;
		}
		try {
			if (server != null) server.close();
			ServerSocket listener = new ServerSocket(PORT, 4, InetAddress.getByName("127.0.0.1"));
			listener.setSoTimeout(180_000);
			server = listener;
			String verifier = random(64), state = random(16), client = id.trim();
			String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
					MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
			Thread thread = new Thread(() -> await(listener, client, verifier, state), "Lumen Spotify login");
			thread.setDaemon(true);
			thread.start();
			status = "Waiting for you to log in (3 minutes)";
			return "https://accounts.spotify.com/authorize?" + form(Map.of(
					"client_id", client, "response_type", "code", "redirect_uri", REDIRECT,
					"code_challenge_method", "S256", "code_challenge", challenge, "state", state,
					"scope", "user-read-playback-state user-modify-playback-state"));
		} catch (Exception e) {
			LumenClient.LOG.warn("Could not start Spotify login", e);
			status = "Could not start login (is port " + PORT + " in use?)";
			return null;
		}
	}

	private static void await(ServerSocket listener, String client, String verifier, String state) {
		try (listener) {
			while (true) {
				try (Socket socket = listener.accept()) {
					socket.setSoTimeout(5000);
					String line = new BufferedReader(
							new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)).readLine();
					Map<String, String> query = query(line);
					boolean ours = state.equals(query.get("state"));
					boolean ok = ours && query.containsKey("code");
					String page = ok ? "Done. Go back to Minecraft." : "Login was not completed.";
					socket.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: "
							+ page.length() + "\r\nConnection: close\r\n\r\n" + page).getBytes(StandardCharsets.US_ASCII));
					if (!ours) continue;
					if (!ok) {
						status = "Login cancelled";
						return;
					}
					String code = query.get("code");
					WORK.execute(() -> {
						clientId = client;
						token(Map.of("client_id", client, "grant_type", "authorization_code",
								"code", code, "redirect_uri", REDIRECT, "code_verifier", verifier));
					});
					return;
				}
			}
		} catch (IOException e) {
			if (status.startsWith("Waiting")) status = "Login timed out";
		}
	}

	private static Map<String, String> query(String requestLine) {
		Map<String, String> out = new HashMap<>();
		if (requestLine == null || !requestLine.startsWith("GET /callback?")) return out;
		String raw = requestLine.substring("GET /callback?".length()).split(" ")[0];
		for (String pair : raw.split("&")) {
			int at = pair.indexOf('=');
			if (at > 0) out.put(pair.substring(0, at), URLDecoder.decode(pair.substring(at + 1), StandardCharsets.UTF_8));
		}
		return out;
	}

	private static boolean token(Map<String, String> fields) {
		try {
			HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
					.timeout(Duration.ofSeconds(10))
					.header("Content-Type", "application/x-www-form-urlencoded")
					.POST(HttpRequest.BodyPublishers.ofString(form(fields))).build(), HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				status = "Login failed (" + response.statusCode() + "). Connect again.";
				return false;
			}
			JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
			accessToken = json.get("access_token").getAsString();
			expiresAt = System.currentTimeMillis() + (json.get("expires_in").getAsLong() - 60) * 1000;
			if (json.has("refresh_token")) refreshToken = json.get("refresh_token").getAsString();
			status = "Connected";
			save();
			return true;
		} catch (Exception e) {
			status = "Could not reach Spotify";
			return false;
		}
	}

	private static HttpResponse<String> call(String method, String path) throws IOException, InterruptedException {
		if (System.currentTimeMillis() >= expiresAt || accessToken.isEmpty()) {
			if (!token(Map.of("client_id", clientId, "grant_type", "refresh_token", "refresh_token", refreshToken))) return null;
		}
		HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(URI.create("https://api.spotify.com/v1/me/player" + path))
				.timeout(Duration.ofSeconds(10))
				.header("Authorization", "Bearer " + accessToken)
				.method(method, HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() == 401) accessToken = "";
		return response;
	}

	/** Call every client tick while the HUD or lyrics need data. */
	public static void poll() {
		if (!connected() || busy || System.currentTimeMillis() < nextPoll) return;
		busy = true;
		nextPoll = System.currentTimeMillis() + 3000;
		WORK.execute(() -> {
			try {
				read();
			} catch (Exception e) {
				status = "Could not reach Spotify";
			} finally {
				busy = false;
			}
		});
	}

	private static void read() throws IOException, InterruptedException {
		HttpResponse<String> response = call("GET", "");
		if (response == null) {
			nextPoll = System.currentTimeMillis() + 15_000;
			return;
		}
		int code = response.statusCode();
		if (code == 204) {
			track = null;
			status = "Nothing is playing";
		} else if (code == 200) {
			JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
			if (!json.has("item") || json.get("item").isJsonNull()) {
				track = null;
				return;
			}
			JsonObject item = json.getAsJsonObject("item");
			String artist = item.has("artists") ? item.getAsJsonArray("artists").get(0).getAsJsonObject().get("name").getAsString() : "";
			String album = item.has("album") ? item.getAsJsonObject("album").get("name").getAsString() : "";
			track = new Track(item.get("id").isJsonNull() ? item.get("name").getAsString() : item.get("id").getAsString(),
					item.get("name").getAsString(), artist, album, item.get("duration_ms").getAsLong(),
					json.get("progress_ms").isJsonNull() ? 0 : json.get("progress_ms").getAsLong(),
					json.get("is_playing").getAsBoolean(), System.currentTimeMillis());
			status = "Connected";
		} else {
			status = explain(code);
			long wait = response.headers().firstValueAsLong("Retry-After").orElse(10);
			nextPoll = System.currentTimeMillis() + wait * 1000;
		}
	}

	public static void playPause() {
		Track now = track;
		boolean playing = now != null && now.playing();
		control("PUT", playing ? "/pause" : "/play");
	}

	public static void next() { control("POST", "/next"); }
	public static void previous() { control("POST", "/previous"); }

	private static void control(String method, String path) {
		if (!connected()) return;
		WORK.execute(() -> {
			try {
				HttpResponse<String> response = call(method, path);
				if (response != null && response.statusCode() >= 300) status = explain(response.statusCode());
				// Give Spotify a moment before reading the new state.
				nextPoll = System.currentTimeMillis() + 700;
			} catch (Exception e) {
				status = "Could not reach Spotify";
			}
		});
	}

	private static String explain(int code) {
		return switch (code) {
			case 403 -> "Spotify refused (Premium is required)";
			case 404 -> "No active device: press play in Spotify first";
			case 429 -> "Too many requests, waiting";
			default -> "Spotify error " + code;
		};
	}

	private static String form(Map<String, String> fields) {
		StringBuilder out = new StringBuilder();
		fields.forEach((k, v) -> {
			if (!out.isEmpty()) out.append('&');
			out.append(k).append('=').append(URLEncoder.encode(v, StandardCharsets.UTF_8));
		});
		return out.toString();
	}

	private static String random(int bytes) {
		byte[] data = new byte[bytes];
		new SecureRandom().nextBytes(data);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
	}

	private Spotify() {}
}
