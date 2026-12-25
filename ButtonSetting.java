package dev.lumen.setting;

/** A menu button; nothing is saved. */
public final class ButtonSetting extends Setting {
	public final String label;
	public final Runnable action;

	public ButtonSetting(String name, String label, Runnable action) {
		super(name);
		this.label = label;
		this.action = action;
	}
}
