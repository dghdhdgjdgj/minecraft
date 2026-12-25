package dev.lumen.setting;

import com.google.gson.JsonElement;

public abstract class Setting {
	public final String name;

	protected Setting(String name) {
		this.name = name;
	}

	/** Null means "not stored in lumen.json". */
	public JsonElement save() {
		return null;
	}

	public void load(JsonElement json) {}
}
