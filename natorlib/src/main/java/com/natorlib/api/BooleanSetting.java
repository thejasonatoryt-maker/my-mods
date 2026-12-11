package com.natorlib.api;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** An on/off switch. */
public final class BooleanSetting extends Setting<BooleanSetting> {
	private final BooleanSupplier getter;
	private final Consumer<Boolean> setter;
	private final boolean defaultValue;

	public BooleanSetting(String id, String name, BooleanSupplier getter, Consumer<Boolean> setter, boolean defaultValue) {
		super(id, name);
		this.getter = getter;
		this.setter = setter;
		this.defaultValue = defaultValue;
	}

	public boolean get() {
		try {
			return getter.getAsBoolean();
		} catch (RuntimeException e) {
			return defaultValue;
		}
	}

	/** Returns false if the mod's setter threw (the value is then unchanged as far as we know). */
	public boolean set(boolean value) {
		try {
			setter.accept(value);
		} catch (RuntimeException e) {
			return false;
		}
		fireChanged();
		return true;
	}

	public boolean defaultValue() {
		return defaultValue;
	}

	@Override
	public void resetToDefault() {
		set(defaultValue);
	}

	@Override
	public boolean isDefault() {
		return get() == defaultValue;
	}
}
