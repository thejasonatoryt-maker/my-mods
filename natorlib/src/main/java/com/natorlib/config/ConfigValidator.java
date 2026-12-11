package com.natorlib.config;

/** Small value checks shared by the settings system. */
public final class ConfigValidator {
	private ConfigValidator() {
	}

	public static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	public static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

	/** Index into an array of a given length, wrapping negatives. */
	public static int index(int value, int length) {
		return length <= 0 ? 0 : Math.floorMod(value, length);
	}
}
