package com.natorlib.integration;

import java.util.List;
import java.util.function.Predicate;

import com.natorlib.api.BooleanSetting;
import com.natorlib.api.ChoiceSetting;
import com.natorlib.api.NumberSetting;
import com.natorlib.api.TextSetting;
import com.natorlib.config.ModConfig;

/**
 * Shortcuts for mods that keep their settings in a natorlib ModConfig (config/<name>.properties):
 * each helper binds a Control Centre setting straight to one key of that file. The file stays the only
 * copy of the value, and the mod keeps reading it with the same ModConfig calls as before.
 */
public final class ModSettingsIntegration {
	private ModSettingsIntegration() {
	}

	public static BooleanSetting bool(ModConfig cfg, String key, String name, boolean def) {
		return new BooleanSetting(key, name, () -> cfg.getBoolean(key, def), v -> cfg.setBoolean(key, v), def);
	}

	public static NumberSetting integer(ModConfig cfg, String key, String name, int def, int min, int max, int step) {
		return NumberSetting.ofInt(key, name, () -> cfg.getInt(key, def), v -> cfg.setInt(key, v), def, min, max, step);
	}

	public static TextSetting text(ModConfig cfg, String key, String name, String def, int maxLength,
			Predicate<String> validator) {
		return new TextSetting(key, name, () -> cfg.getString(key, def), v -> cfg.setString(key, v), def, maxLength, validator);
	}

	public static ChoiceSetting choice(ModConfig cfg, String key, String name, List<ChoiceSetting.Option> options, String def) {
		return new ChoiceSetting(key, name, options, () -> cfg.getString(key, def), v -> cfg.setString(key, v), def);
	}
}
