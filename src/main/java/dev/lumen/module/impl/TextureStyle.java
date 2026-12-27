package dev.lumen.module.impl;

import dev.lumen.LumenClient;
import dev.lumen.module.Category;
import dev.lumen.module.Module;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.PackRepository;

/**
 * Restyles textures by making a small resource pack on your computer from the textures your game already has.
 * Turning it on or off reloads resources once.
 */
public final class TextureStyle extends Module {
	public enum Style { NOIR, SMOOTH, GRASS, CRYSTAL }

	private static final String[] ITEMS = {
			"wooden_sword", "stone_sword", "iron_sword", "golden_sword", "diamond_sword", "netherite_sword",
			"iron_pickaxe", "diamond_pickaxe", "netherite_pickaxe", "iron_axe", "diamond_axe", "netherite_axe",
			"diamond_shovel", "netherite_shovel", "totem_of_undying", "golden_apple", "ender_pearl", "end_crystal",
			"experience_bottle", "bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2", "crossbow_standby",
			"mace", "trident", "shield", "elytra", "firework_rocket", "cooked_beef", "golden_carrot", "arrow",
			"diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots",
			"netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots"};
	private static final String[] HEARTS = {"full", "half", "full_blinking", "half_blinking"};
	private static final String[] BLOCKS = {
			"stone", "cobblestone", "deepslate", "cobbled_deepslate", "dirt", "grass_block_top", "netherrack",
			"end_stone", "sand", "gravel", "andesite", "diorite", "granite", "tuff", "oak_planks", "spruce_planks"};

	private final Style style;
	private final String folder;

	public TextureStyle(String id, String name, String description, Style style) {
		super(id, name, description, Category.VISUALS);
		this.style = style;
		this.folder = "lumen_" + id + (style == Style.NOIR ? "_v2" : "");
	}

	@Override protected void onEnable() {
		Minecraft mc = Minecraft.getInstance();
		Path root = FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(folder);
		try {
			// pack.mcmeta is written last, so a half-made pack is simply made again.
			if (!Files.exists(root.resolve("pack.mcmeta"))) build(mc, root);
		} catch (IOException e) {
			LumenClient.LOG.warn("Could not make the {} texture pack", folder, e);
			return;
		}
		PackRepository repository = mc.getResourcePackRepository();
		repository.reload();
		boolean changed = repository.addPack("file/" + folder);
		if (style == Style.NOIR) changed |= repository.removePack("file/lumen_noir_items");
		if (changed) mc.options.updateResourcePacks(repository);
	}

	@Override protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		PackRepository repository = mc.getResourcePackRepository();
		if (repository.removePack("file/" + folder)) mc.options.updateResourcePacks(repository);
	}

	private void build(Minecraft mc, Path root) throws IOException {
		Path textures = root.resolve("assets/minecraft/textures");
		switch (style) {
			case NOIR -> {
				for (String name : ITEMS) edit(mc, textures, "item/" + name, TextureStyle::grey);
				for (String name : HEARTS) edit(mc, textures, "gui/sprites/hud/heart/" + name, TextureStyle::grey);
				// Worn armour, elytra and the shield are entity textures, separate from the item icons.
				var worn = mc.getResourceManager().listResources("textures/entity", id -> id.getNamespace().equals("minecraft")
						&& id.getPath().endsWith(".png") && !id.getPath().contains("leather")
						&& (id.getPath().contains("equipment/") || id.getPath().contains("armor/")
								|| id.getPath().contains("shield")));
				for (Identifier id : worn.keySet()) edit(mc, textures, strip(id), TextureStyle::white);
			}
			case SMOOTH -> {
				for (String name : BLOCKS) edit(mc, textures, "block/" + name, image -> flatten(image, 0.25f, 1f));
				edit(mc, textures, "block/obsidian", image -> flatten(image, 0.3f, 0.25f));
			}
			case CRYSTAL -> {
				var found = mc.getResourceManager().listResources("textures/entity", id -> id.getNamespace().equals("minecraft")
						&& id.getPath().endsWith("/end_crystal.png"));
				if (found.isEmpty()) throw new IOException("end crystal texture not found");
				for (Identifier id : found.keySet()) edit(mc, textures, strip(id), TextureStyle::wireframe);
			}
			case GRASS -> {
				solid(textures.resolve("colormap/grass.png"), 0x86E84A);
				solid(textures.resolve("colormap/foliage.png"), 0x55C83C);
			}
		}
		Files.createDirectories(root);
		Files.writeString(root.resolve("pack.mcmeta"),
				"{\"pack\":{\"description\":\"Lumen: " + name + "\",\"min_format\":71,\"max_format\":2048}}");
	}

	private interface Edit { BufferedImage apply(BufferedImage image); }

	/** Textures this game version does not have are skipped. */
	private void edit(Minecraft mc, Path textures, String path, Edit edit) throws IOException {
		// The bottom of the stack is the game's own file, so styles never pile on top of each other.
		var stack = mc.getResourceManager().getResourceStack(Identifier.withDefaultNamespace("textures/" + path + ".png"));
		if (stack.isEmpty()) return;
		BufferedImage source;
		try (InputStream in = stack.get(0).open()) {
			source = ImageIO.read(in);
		}
		if (source == null) return;
		Path out = textures.resolve(path + ".png");
		Files.createDirectories(out.getParent());
		ImageIO.write(edit.apply(argb(source)), "png", out.toFile());
	}

	/** "textures/entity/x.png" to "entity/x". */
	private static String strip(Identifier id) {
		String path = id.getPath();
		return path.substring("textures/".length(), path.length() - ".png".length());
	}

	/** Bright white with just enough of the old shading left to show the shape. */
	private static BufferedImage white(BufferedImage image) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int p = image.getRGB(x, y);
				int light = (((p >> 16) & 255) * 30 + ((p >> 8) & 255) * 59 + (p & 255) * 11) / 100;
				int v = Math.min(255, 185 + light * 2 / 5);
				image.setRGB(x, y, (p & 0xFF000000) | v << 16 | v << 8 | v);
			}
		}
		return image;
	}

	/**
	 * The crystal sheet is 64x32: glass cube at (0,0), pink core at (32,0), base underneath. It is redrawn
	 * eight times larger so the outlines can be thin: glass keeps only face edges and the core is left empty.
	 */
	private static BufferedImage wireframe(BufferedImage original) {
		int scale = 8, line = 3, face = 8 * scale;
		BufferedImage out = new BufferedImage(64 * scale, 32 * scale, BufferedImage.TYPE_INT_ARGB);
		// Keep the base (lower half) as it was.
		for (int y = 16 * scale; y < 32 * scale; y++) {
			for (int x = 0; x < 64 * scale; x++) {
				out.setRGB(x, y, original.getRGB(x * original.getWidth() / (64 * scale), y * original.getHeight() / (32 * scale)));
			}
		}
		// Top and bottom faces, then the four sides.
		int[][] faces = {{8, 0}, {16, 0}, {0, 8}, {8, 8}, {16, 8}, {24, 8}};
		for (int[] corner : faces) {
			for (int y = 0; y < face; y++) {
				for (int x = 0; x < face; x++) {
					if (x < line || y < line || x >= face - line || y >= face - line) {
						out.setRGB(corner[0] * scale + x, corner[1] * scale + y, 0xFFFFFFFF);
					}
				}
			}
		}
		return out;
	}

	/** Reads grey images directly, because Java would otherwise brighten them. */
	private static BufferedImage argb(BufferedImage source) {
		int w = source.getWidth(), h = source.getHeight();
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		boolean grey = source.getColorModel().getNumColorComponents() == 1
				&& source.getColorModel().getPixelSize() >= 8;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int pixel = source.getRGB(x, y);
				if (grey) {
					int v = source.getRaster().getSample(x, y, 0);
					pixel = (pixel & 0xFF000000) | v << 16 | v << 8 | v;
				}
				out.setRGB(x, y, pixel);
			}
		}
		return out;
	}

	private static BufferedImage grey(BufferedImage image) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int p = image.getRGB(x, y);
				int light = (((p >> 16) & 255) * 30 + ((p >> 8) & 255) * 59 + (p & 255) * 11) / 100;
				// Lifted a little so items read as white rather than muddy.
				int v = light < 40 ? light : Math.min(255, 70 + light * 4 / 5);
				image.setRGB(x, y, (p & 0xFF000000) | v << 16 | v << 8 | v);
			}
		}
		return image;
	}

	/** Pulls every pixel toward the average colour, then scales the brightness. */
	private static BufferedImage flatten(BufferedImage image, float keep, float brightness) {
		long r = 0, g = 0, b = 0, count = 0;
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int p = image.getRGB(x, y);
				if ((p >>> 24) == 0) continue;
				r += (p >> 16) & 255;
				g += (p >> 8) & 255;
				b += p & 255;
				count++;
			}
		}
		if (count == 0) return image;
		float ar = r / (float) count, ag = g / (float) count, ab = b / (float) count;
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int p = image.getRGB(x, y);
				int nr = Math.round((ar + (((p >> 16) & 255) - ar) * keep) * brightness);
				int ng = Math.round((ag + (((p >> 8) & 255) - ag) * keep) * brightness);
				int nb = Math.round((ab + ((p & 255) - ab) * keep) * brightness);
				image.setRGB(x, y, (p & 0xFF000000) | nr << 16 | ng << 8 | nb);
			}
		}
		return image;
	}

	private static void solid(Path file, int rgb) throws IOException {
		BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < 256; y++) {
			for (int x = 0; x < 256; x++) image.setRGB(x, y, 0xFF000000 | rgb);
		}
		Files.createDirectories(file.getParent());
		ImageIO.write(image, "png", file.toFile());
	}
}
