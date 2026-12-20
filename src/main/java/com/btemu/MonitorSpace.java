package com.btemu;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.IntToDoubleFunction;

public final class MonitorSpace {
	private MonitorSpace() {}

	public static IntToDoubleFunction scale = null;
	public static IntToDoubleFunction base = null;
	public static BiConsumer<World, int[]> light = null;
	public static BiFunction<World, TilePosc, TilePosc> aimed = null;

	public static boolean scaled(int y) {
		return scale != null && scale.applyAsDouble(y) != 1.0;
	}

	public static double k(int y) {
		return scale == null ? 1.0 : scale.applyAsDouble(y);
	}

	public static double b(int y) {
		return base == null ? 0.0 : base.applyAsDouble(y);
	}

	public static double[] toWorld(double x, double y, double z, int yRef) {
		if (!scaled(yRef)) return new double[]{x, y, z};
		double k = k(yRef), b = b(yRef);
		return new double[]{x * k, (y - b) * k, z * k};
	}

	public static double[] toLocal(double x, double y, double z, int yRef) {
		if (!scaled(yRef)) return new double[]{x, y, z};
		double k = k(yRef), b = b(yRef);
		return new double[]{x / k, y / k + b, z / k};
	}

	public static double[] center(TilePosc p) {
		return toWorld(p.x() + 0.5, p.y() + 0.5, p.z() + 0.5, p.y());
	}

	public static TilePosc aim(World w, TilePosc p) {
		if (aimed == null || p == null) return p;
		TilePosc r = aimed.apply(w, p);
		return r == null ? p : r;
	}
}
