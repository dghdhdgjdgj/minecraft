package dev.lumen.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting {
	public final double min, max, step;
	private double value;

	public NumberSetting(String name, double value, double min, double max, double step) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		set(value);
	}

	public double get() { return value; }

	public void set(double v) {
		if (!Double.isFinite(v)) return;
		double snapped = Math.round((v - min) / step) * step + min;
		value = Math.max(min, Math.min(max, snapped));
	}

	public double fraction() { return (value - min) / (max - min); }

	public String display() {
		return step >= 1 ? Integer.toString((int) Math.round(value)) : String.format("%.2f", value);
	}

	@Override public JsonElement save() { return new JsonPrimitive(value); }
	@Override public void load(JsonElement json) { set(json.getAsDouble()); }
}
