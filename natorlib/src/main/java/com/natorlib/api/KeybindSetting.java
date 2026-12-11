package com.natorlib.api;

import java.util.function.Supplier;

import net.minecraft.client.KeyMapping;

/**
 * Shows one of the mod's key mappings: its current key, and a warning when another registered keybind
 * uses the same key. The key itself is changed in Options > Controls (the game's own, conflict-aware
 * screen); this setting does not capture key presses.
 */
public final class KeybindSetting extends Setting<KeybindSetting> {
	private final Supplier<KeyMapping> mapping;

	public KeybindSetting(String id, String name, Supplier<KeyMapping> mapping) {
		super(id, name);
		this.mapping = mapping;
	}

	public KeyMapping mapping() {
		try {
			return mapping.get();
		} catch (RuntimeException e) {
			return null;
		}
	}

	public boolean isUnbound() {
		KeyMapping m = mapping();
		return m == null || m.isUnbound();
	}

	public String keyName() {
		KeyMapping m = mapping();
		return m == null ? "?" : m.getTranslatedKeyMessage().getString();
	}

	@Override
	public void resetToDefault() {
	}

	@Override
	public boolean isDefault() {
		return true;
	}

	@Override
	public boolean isResettable() {
		return false;
	}
}
