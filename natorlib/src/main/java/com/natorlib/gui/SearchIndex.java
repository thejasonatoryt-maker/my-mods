package com.natorlib.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.natorlib.api.ModSettings;
import com.natorlib.api.Setting;
import com.natorlib.api.SettingGroup;
import com.natorlib.registry.ModRegistry;

/** Global search across mod names, descriptions, category names, setting names and setting descriptions. */
final class SearchIndex {
	private static final int LIMIT = 100;

	/** setting == null means the whole mod matched. path is the chain of categories the setting sits in. */
	record Hit(ModSettings mod, Setting<?> setting, List<SettingGroup> path) {
		String title() {
			if (setting == null) {
				return mod.name();
			}
			return mod.name() + " > " + path.get(path.size() - 1).name() + " > " + setting.name();
		}

		String subtitle() {
			if (setting == null) {
				return mod.description();
			}
			return setting.description();
		}
	}

	private SearchIndex() {
	}

	static List<Hit> search(String query) {
		String[] tokens = query.toLowerCase(Locale.ROOT).trim().split("\\s+");
		List<Hit> out = new ArrayList<>();
		for (ModSettings m : ModRegistry.all()) {
			if (matches((m.name() + " " + m.description()).toLowerCase(Locale.ROOT), tokens)) {
				out.add(new Hit(m, null, List.of()));
			}
			for (SettingGroup g : m.groups()) {
				walk(m, g, new ArrayList<>(), tokens, out);
			}
			if (out.size() >= LIMIT) {
				break;
			}
		}
		return out;
	}

	private static void walk(ModSettings m, SettingGroup g, List<SettingGroup> parents, String[] tokens, List<Hit> out) {
		List<SettingGroup> path = new ArrayList<>(parents);
		path.add(g);
		StringBuilder groupNames = new StringBuilder();
		for (SettingGroup p : path) {
			groupNames.append(p.name()).append(' ');
		}
		for (Setting<?> s : g.settings()) {
			String text = (s.name() + " " + s.description() + " " + groupNames + m.name()).toLowerCase(Locale.ROOT);
			if (matches(text, tokens)) {
				out.add(new Hit(m, s, path));
			}
		}
		for (SettingGroup sub : g.subgroups()) {
			walk(m, sub, path, tokens, out);
		}
	}

	private static boolean matches(String text, String[] tokens) {
		for (String t : tokens) {
			if (!t.isEmpty() && !text.contains(t)) {
				return false;
			}
		}
		return true;
	}
}
