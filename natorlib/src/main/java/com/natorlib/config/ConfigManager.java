package com.natorlib.config;

import java.util.ArrayList;
import java.util.List;

import com.natorlib.api.BooleanSetting;
import com.natorlib.api.ButtonSetting;
import com.natorlib.api.ChoiceSetting;
import com.natorlib.api.NumberSetting;
import com.natorlib.api.Setting;
import com.natorlib.registry.ModRegistry;

/**
 * NatorLib's own settings (how the Control Centre looks) plus the "reset everything" operations.
 * Stored in config/natorlib.properties through ModConfig, the same system dependent mods already use.
 * A mod's own settings are never copied here: they stay in that mod's configuration.
 */
public final class ConfigManager {
	public static final String[] ACCENT_NAMES = { "Blue", "Green", "Amber", "Red", "Purple", "Teal", "Pink", "White" };
	public static final int[] ACCENTS = { 0xFF4FA3FF, 0xFF57D68D, 0xFFF5B041, 0xFFEC7063, 0xFFBB8FCE, 0xFF48C9B0, 0xFFF1948A, 0xFFE5E7E9 };

	private static final ModConfig CFG = ModConfig.of("natorlib");

	private ConfigManager() {
	}

	public static int accentIndex() {
		return ConfigValidator.index(CFG.getInt("accent", 0), ACCENTS.length);
	}

	public static void setAccentIndex(int index) {
		CFG.setInt("accent", ConfigValidator.index(index, ACCENTS.length));
	}

	/** Panel opacity in percent (30 to 100). */
	public static int opacity() {
		return ConfigValidator.clamp(CFG.getInt("opacity", 90), 30, 100);
	}

	public static void setOpacity(int percent) {
		CFG.setInt("opacity", ConfigValidator.clamp(percent, 30, 100));
	}

	public static boolean showDescriptions() {
		return CFG.getBoolean("showDescriptions", true);
	}

	public static void setShowDescriptions(boolean v) {
		CFG.setBoolean("showDescriptions", v);
	}

	public static boolean animations() {
		return CFG.getBoolean("animations", true);
	}

	public static void setAnimations(boolean v) {
		CFG.setBoolean("animations", v);
	}

	/** The settings shown on the Control Centre's own "Global" page. */
	public static List<Setting<?>> globalSettings() {
		List<ChoiceSetting.Option> accents = new ArrayList<>();
		for (int i = 0; i < ACCENT_NAMES.length; i++) {
			accents.add(new ChoiceSetting.Option(String.valueOf(i), ACCENT_NAMES[i]));
		}
		List<Setting<?>> list = new ArrayList<>();
		list.add(new ChoiceSetting("accent", "Accent colour", accents,
				() -> String.valueOf(accentIndex()), v -> setAccentIndex(Integer.parseInt(v)), "0")
				.describe("Highlight colour of the Control Centre."));
		list.add(new NumberSetting("opacity", "Panel opacity", () -> opacity(), v -> setOpacity((int) Math.round(v)),
				90, 30, 100, 5, true).describe("How see-through the panels are (percent)."));
		list.add(new BooleanSetting("showDescriptions", "Show descriptions", ConfigManager::showDescriptions,
				ConfigManager::setShowDescriptions, true).describe("Small help text under each setting."));
		list.add(new BooleanSetting("animations", "Fade-in animation", ConfigManager::animations,
				ConfigManager::setAnimations, true).describe("A short fade when the Control Centre opens."));
		list.add(new ButtonSetting("resetAppearance", "Reset appearance", "Reset", ConfigManager::resetGlobal)
				.describe("Puts the accent, opacity and the options above back to default."));
		list.add(new ButtonSetting("resetAllMods", "Reset ALL mod settings", "Reset all", ModRegistry::resetAllMods)
				.confirm("Reset the settings of every connected mod to their defaults?")
				.describe("Every setting of every mod listed here goes back to its default."));
		return list;
	}

	/** Resets only NatorLib's own appearance settings. */
	public static void resetGlobal() {
		setAccentIndex(0);
		setOpacity(90);
		setShowDescriptions(true);
		setAnimations(true);
	}
}
