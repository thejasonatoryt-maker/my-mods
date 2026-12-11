package com.natorlib.api;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class of every setting a mod can register with the Control Centre.
 *
 * A setting never stores its own value. It is bound to the owning mod's own configuration through a
 * getter and a setter, so there is exactly one copy of each value (the mod's) and the Control Centre
 * and the mod can never disagree. To add a new kind of setting, extend this class, then teach
 * SettingWidgets how to draw it.
 *
 * @param <S> the concrete type, so describe(...) and onChange(...) can be chained
 */
public abstract class Setting<S extends Setting<S>> {
	private static final Logger LOG = LoggerFactory.getLogger("natorlib");

	private final String id;
	private final String name;
	private String description = "";
	private boolean restartRequired = false;
	private final List<Runnable> listeners = new ArrayList<>();

	protected Setting(String id, String name) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("A setting needs a non-empty id");
		}
		this.id = id;
		this.name = (name == null || name.isBlank()) ? id : name;
	}

	public final String id() {
		return id;
	}

	public final String name() {
		return name;
	}

	public final String description() {
		return description;
	}

	public final boolean restartRequired() {
		return restartRequired;
	}

	@SuppressWarnings("unchecked")
	private S self() {
		return (S) this;
	}

	/** Short help text shown under the setting's name and searched by the global search. */
	public S describe(String text) {
		this.description = text == null ? "" : text;
		return self();
	}

	/** Marks a setting whose change only takes effect after restarting Minecraft. */
	public S requiresRestart() {
		this.restartRequired = true;
		return self();
	}

	/** Extra callback run after the Control Centre changes this setting (the setter has already run). */
	public S onChange(Runnable callback) {
		if (callback != null) {
			listeners.add(callback);
		}
		return self();
	}

	protected final void fireChanged() {
		for (Runnable r : listeners) {
			try {
				r.run();
			} catch (RuntimeException e) {
				LOG.warn("A change callback for setting '{}' failed: {}", id, e.toString());
			}
		}
	}

	/** Puts the setting back to its default value (through the mod's own setter). */
	public abstract void resetToDefault();

	public abstract boolean isDefault();

	/** False for settings with no value to reset (buttons, keybinds). */
	public boolean isResettable() {
		return true;
	}
}
