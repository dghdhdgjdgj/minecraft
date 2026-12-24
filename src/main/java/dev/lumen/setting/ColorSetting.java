package dev.lumen.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.awt.Color;

/** Stored as HSB so the hue is not lost when saturation or brightness hits zero. */
public final class ColorSetting extends Setting {
	public float hue, saturation, brightness;

	public ColorSetting(String name, int rgb) {
		super(name);
		float[] hsb = Color.RGBtoHSB((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, null);
		hue = hsb[0];
		saturation = hsb[1];
		brightness = hsb[2];
	}

	/** Opaque ARGB. */
	public int argb() {
		return 0xFF000000 | Color.HSBtoRGB(hue, saturation, brightness);
	}

	@Override public JsonElement save() {
		JsonArray a = new JsonArray();
		a.add(hue);
		a.add(saturation);
		a.add(brightness);
		return a;
	}

	@Override public void load(JsonElement json) {
		JsonArray a = json.getAsJsonArray();
		hue = a.get(0).getAsFloat();
		saturation = a.get(1).getAsFloat();
		brightness = a.get(2).getAsFloat();
	}
}
