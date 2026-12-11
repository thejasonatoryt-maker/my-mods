package com.natorlib.registry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.natorlib.api.ModSettings;

/** Holds every registered mod. The Control Centre reads this; nothing about any one mod is hardcoded. */
public final class ModRegistry {
	private static final Logger LOG = LoggerFactory.getLogger("natorlib");
	private static final Map<String, ModSettings> MODS = new LinkedHashMap<>();

	private ModRegistry() {
	}

	public static synchronized boolean register(ModSettings mod) {
		if (mod == null) {
			return false;
		}
		try {
			mod.validate();
		} catch (RuntimeException e) {
			LOG.warn("NatorLib rejected the settings of '{}': {}", mod.id(), e.getMessage());
			return false;
		}
		if (MODS.containsKey(mod.id())) {
			LOG.warn("NatorLib: a mod with the settings id '{}' is already registered, ignoring the second one", mod.id());
			return false;
		}
		MODS.put(mod.id(), mod);
		return true;
	}

	/** A copy, sorted by display name, safe to loop over while other mods register. */
	public static synchronized List<ModSettings> all() {
		List<ModSettings> list = new ArrayList<>(MODS.values());
		list.sort(Comparator.comparing(m -> m.name().toLowerCase(Locale.ROOT)));
		return list;
	}

	public static synchronized ModSettings get(String id) {
		return MODS.get(id);
	}

	/** Resets every registered mod. One mod failing does not stop the others. */
	public static void resetAllMods() {
		for (ModSettings m : all()) {
			try {
				m.resetAll();
			} catch (RuntimeException e) {
				LOG.warn("NatorLib could not reset '{}': {}", m.id(), e.toString());
			}
		}
	}
}
