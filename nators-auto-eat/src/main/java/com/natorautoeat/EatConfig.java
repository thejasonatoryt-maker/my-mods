package com.natorautoeat;

import java.util.ArrayList;
import java.util.List;

import com.natorlib.config.ModConfig;

/** Settings, saved in config/natorautoeat.properties. Every setter saves straight away. */
public final class EatConfig {
	private static final ModConfig CFG = ModConfig.of("natorautoeat");

	/** Foods you added by hand (for custom foods the automatic check misses). */
	public static final String EXTRA = "extraFoods";
	/** Foods you never want eaten. */
	public static final String AVOID = "avoidFoods";

	private EatConfig() {
	}

	public static boolean enabled() {
		return CFG.getBoolean("enabled", true);
	}

	public static void setEnabled(boolean v) {
		CFG.setBoolean("enabled", v);
	}

	/** Eat when the food level is at or below this (food level 20 = a full bar of 10 drumsticks). */
	public static int threshold() {
		return clamp(CFG.getInt("hungerThreshold", 14));
	}

	public static void setThreshold(int v) {
		CFG.setInt("hungerThreshold", clamp(v));
	}

	/** Don't start eating while the attack button is held (fighting). */
	public static boolean pauseWhileAttacking() {
		return CFG.getBoolean("pauseWhileAttacking", true);
	}

	public static void setPauseWhileAttacking(boolean v) {
		CFG.setBoolean("pauseWhileAttacking", v);
	}

	private static int clamp(int v) {
		return Math.max(2, Math.min(19, v));
	}

	// ---- lists of food keys, stored as one text value separated by ';' ----

	public static List<String> list(String listKey) {
		List<String> out = new ArrayList<>();
		for (String part : CFG.getString(listKey, "").split(";")) {
			String t = part.trim();
			if (!t.isEmpty()) {
				out.add(t);
			}
		}
		return out;
	}

	public static boolean contains(String listKey, String key) {
		return list(listKey).contains(key);
	}

	public static void add(String listKey, String key) {
		List<String> items = list(listKey);
		if (!items.contains(key)) {
			items.add(key);
			CFG.setString(listKey, String.join(";", items));
		}
	}

	public static void remove(String listKey, String key) {
		List<String> items = list(listKey);
		if (items.remove(key)) {
			CFG.setString(listKey, String.join(";", items));
		}
	}
}
