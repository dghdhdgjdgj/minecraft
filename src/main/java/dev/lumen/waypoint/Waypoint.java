package dev.lumen.waypoint;

public final class Waypoint {
	public String name, world, dimension;
	public int x, y, z, color;
	public boolean visible = true;

	public Waypoint(String name, int x, int y, int z, int color, String world, String dimension) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.z = z;
		this.color = color;
		this.world = world;
		this.dimension = dimension;
	}
}
