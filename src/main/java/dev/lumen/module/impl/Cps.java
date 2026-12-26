package dev.lumen.module.impl;

import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Checked every frame, so quick clicks are not missed and no input is consumed. */
public final class Cps extends TextHud {
	private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
	private boolean leftDown, rightDown;

	public Cps() { super("cps", "Clicks Per Second", "Left and right CPS", 99, 20); }

	@Override protected List<String> lines(Minecraft mc) {
		long now = System.currentTimeMillis();
		boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
		if (l && !leftDown) left.add(now);
		if (r && !rightDown) right.add(now);
		leftDown = l;
		rightDown = r;
		while (!left.isEmpty() && now - left.peek() > 1000) left.poll();
		while (!right.isEmpty() && now - right.peek() > 1000) right.poll();
		return List.of("CPS  " + left.size() + " | " + right.size());
	}
}
