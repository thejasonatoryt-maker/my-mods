package com.natorlib.api;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** A text value with an optional validator. Invalid text is never passed to the mod. */
public final class TextSetting extends Setting<TextSetting> {
	private final Supplier<String> getter;
	private final Consumer<String> setter;
	private final String defaultValue;
	private final int maxLength;
	private final Predicate<String> validator;

	public TextSetting(String id, String name, Supplier<String> getter, Consumer<String> setter,
			String defaultValue, int maxLength, Predicate<String> validator) {
		super(id, name);
		this.getter = getter;
		this.setter = setter;
		this.defaultValue = defaultValue == null ? "" : defaultValue;
		this.maxLength = Math.max(1, maxLength);
		this.validator = validator == null ? s -> true : validator;
	}

	public int maxLength() {
		return maxLength;
	}

	public boolean isValid(String text) {
		try {
			return text != null && text.length() <= maxLength && validator.test(text);
		} catch (RuntimeException e) {
			return false;
		}
	}

	public String get() {
		try {
			String v = getter.get();
			return v == null ? defaultValue : v;
		} catch (RuntimeException e) {
			return defaultValue;
		}
	}

	/** Returns false (and changes nothing) if the text is invalid or the mod's setter threw. */
	public boolean set(String text) {
		if (!isValid(text)) {
			return false;
		}
		try {
			setter.accept(text);
		} catch (RuntimeException e) {
			return false;
		}
		fireChanged();
		return true;
	}

	@Override
	public void resetToDefault() {
		set(defaultValue);
	}

	@Override
	public boolean isDefault() {
		return get().equals(defaultValue);
	}
}
