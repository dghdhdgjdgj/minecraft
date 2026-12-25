package dev.lumen.render;

/** Extra data carried on each dropped item's render state. */
public interface TumbleState {
	void lumen$set(boolean active, boolean flat, float yaw, float pitch);
	boolean lumen$active();
	boolean lumen$flat();
	float lumen$yaw();
	float lumen$pitch();
}
