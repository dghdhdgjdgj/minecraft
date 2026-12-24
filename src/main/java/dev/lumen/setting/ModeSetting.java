package dev.lumen.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

public final class ModeSetting extends Setting {
	public final List<String> options;
	private String value;

	public ModeSetting(String name, String... options) {
		super(name);
		this.options = List.of(options);
		this.value = options[0];
	}

	public String get() { return value; }

	public void set(String v) {
		if (options.contains(v)) value = v;
	}

	@Override public JsonElement save() { return new JsonPrimitive(value); }
	@Override public void load(JsonElement json) { set(json.getAsString()); }
}
