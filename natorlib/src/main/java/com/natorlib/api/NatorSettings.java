package com.natorlib.api;

import java.util.List;

import com.natorlib.gui.ControlCentre;
import com.natorlib.registry.ModRegistry;

/**
 * The public entry point for dependent mods. Everything here is additive: mods that never call it keep
 * working exactly as before, and the Control Centre fills itself from whatever has been registered.
 */
public final class NatorSettings {
	private NatorSettings() {
	}

	/**
	 * Registers a mod. Returns false (and logs why) if the id is already taken or the registration is
	 * invalid, for example duplicate setting ids. A bad registration never breaks other mods.
	 * Safe to call at any time from the client thread, also after startup.
	 */
	public static boolean register(ModSettings settings) {
		return ModRegistry.register(settings);
	}

	/** Shortcut: registers a mod whose settings all sit in the default "General" category. */
	public static boolean registerModSettings(String id, String displayName, String description, Setting<?>... settings) {
		ModSettings m = ModSettings.create(id, displayName).description(description);
		for (Setting<?> s : settings) {
			m.add(s);
		}
		return register(m);
	}

	public static List<ModSettings> registeredMods() {
		return ModRegistry.all();
	}

	/** Opens the Control Centre on the next client tick. */
	public static void openControlCentre() {
		ControlCentre.requestOpen();
	}
}
