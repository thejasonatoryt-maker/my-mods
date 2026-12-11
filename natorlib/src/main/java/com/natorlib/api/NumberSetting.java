package com.natorlib.api;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** A number between a minimum and a maximum, moved in fixed steps. Shown as a slider and a number box. */
public final class NumberSetting extends Setting<NumberSetting> {
	private final DoubleSupplier getter;
	private final DoubleConsumer setter;
	private final double defaultValue;
	private final double min;
	private final double max;
	private final double step;
	private final boolean integer;

	public NumberSetting(String id, String name, DoubleSupplier getter, DoubleConsumer setter,
			double defaultValue, double min, double max, double step, boolean integer) {
		super(id, name);
		if (!(max > min) || !(step > 0)) {
			throw new IllegalArgumentException("Setting '" + id + "' needs max > min and step > 0");
		}
		this.getter = getter;
		this.setter = setter;
		this.min = min;
		this.max = max;
		this.step = step;
		this.integer = integer;
		this.defaultValue = normalize(defaultValue);
	}

	/** Convenience for whole-number settings. */
	public static NumberSetting ofInt(String id, String name, IntSupplier getter, IntConsumer setter,
			int defaultValue, int min, int max, int step) {
		return new NumberSetting(id, name, () -> getter.getAsInt(), v -> setter.accept((int) Math.round(v)),
				defaultValue, min, max, step, true);
	}

	public double min() {
		return min;
	}

	public double max() {
		return max;
	}

	public double step() {
		return step;
	}

	public boolean isInteger() {
		return integer;
	}

	public double defaultValue() {
		return defaultValue;
	}

	/** Clamps into range and snaps to the step. */
	public double normalize(double value) {
		double v = Math.max(min, Math.min(max, value));
		v = Math.round((v - min) / step) * step + min;
		v = Math.max(min, Math.min(max, v));
		return integer ? Math.round(v) : v;
	}

	public double get() {
		try {
			return normalize(getter.getAsDouble());
		} catch (RuntimeException e) {
			return defaultValue;
		}
	}

	public boolean set(double value) {
		try {
			setter.accept(normalize(value));
		} catch (RuntimeException e) {
			return false;
		}
		fireChanged();
		return true;
	}

	public String format(double value) {
		return integer ? String.valueOf(Math.round(value)) : String.format("%.2f", value);
	}

	@Override
	public void resetToDefault() {
		set(defaultValue);
	}

	@Override
	public boolean isDefault() {
		return Math.abs(get() - defaultValue) < 1e-9;
	}
}
