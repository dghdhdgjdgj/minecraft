package dev.lumen.module;

public enum Category {
	VISUALS("Visuals"),
	HUD("HUD"),
	COMBAT("Combat / Models"),
	UTILITY("Utility"),
	MEDIA("Audio / Media");

	public final String title;

	Category(String title) {
		this.title = title;
	}
}
