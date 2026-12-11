package com.natorlib.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** A dropdown: one of several options, each with a stable id and a display label. */
public final class ChoiceSetting extends Setting<ChoiceSetting> {
	public record Option(String id, String label) {
	}

	private final List<Option> options;
	private final Supplier<String> getter;
	private final Consumer<String> setter;
	private final String defaultId;

	public ChoiceSetting(String id, String name, List<Option> options, Supplier<String> getter,
			Consumer<String> setter, String defaultId) {
		super(id, name);
		if (options == null || options.isEmpty()) {
			throw new IllegalArgumentException("Setting '" + id + "' needs at least one option");
		}
		this.options = new ArrayList<>(options);
		this.getter = getter;
		this.setter = setter;
		this.defaultId = hasOption(defaultId) ? defaultId : options.get(0).id();
	}

	public List<Option> options() {
		return options;
	}

	public boolean hasOption(String optionId) {
		for (Option o : options) {
			if (o.id().equals(optionId)) {
				return true;
			}
		}
		return false;
	}

	public String labelOf(String optionId) {
		for (Option o : options) {
			if (o.id().equals(optionId)) {
				return o.label();
			}
		}
		return optionId;
	}

	/** The current option id; falls back to the default if the mod reports something unknown. */
	public String get() {
		try {
			String v = getter.get();
			return hasOption(v) ? v : defaultId;
		} catch (RuntimeException e) {
			return defaultId;
		}
	}

	public boolean set(String optionId) {
		if (!hasOption(optionId)) {
			return false;
		}
		try {
			setter.accept(optionId);
		} catch (RuntimeException e) {
			return false;
		}
		fireChanged();
		return true;
	}

	@Override
	public void resetToDefault() {
		set(defaultId);
	}

	@Override
	public boolean isDefault() {
		return get().equals(defaultId);
	}
}
