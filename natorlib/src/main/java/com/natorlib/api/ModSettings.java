package com.natorlib.api;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Everything one mod tells the Control Centre about itself: who it is, an optional master on/off switch,
 * and its settings grouped into categories. Build one, then pass it to NatorSettings.register(...).
 *
 *   ModSettings m = ModSettings.create("my-mod", "My Mod").fromFabricMod("mymod").description("...");
 *   m.group("General", g -> g.add(new BooleanSetting(...)));
 *   NatorSettings.register(m);
 */
public final class ModSettings {
	private final String id;
	private final String name;
	private String description = "";
	private String version = "";
	private BooleanSetting master = null;
	private SettingGroup general = null;
	private final List<SettingGroup> groups = new ArrayList<>();

	private ModSettings(String id, String name) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("A mod needs a non-empty settings id");
		}
		this.id = id;
		this.name = name == null || name.isBlank() ? id : name;
	}

	public static ModSettings create(String id, String displayName) {
		return new ModSettings(id, displayName);
	}

	public String id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String description() {
		return description;
	}

	public String version() {
		return version;
	}

	public BooleanSetting master() {
		return master;
	}

	public List<SettingGroup> groups() {
		return groups;
	}

	public ModSettings description(String text) {
		this.description = text == null ? "" : text;
		return this;
	}

	public ModSettings version(String text) {
		this.version = text == null ? "" : text;
		return this;
	}

	/** Takes the version from the Fabric mod with this id (if it is installed). */
	public ModSettings fromFabricMod(String fabricModId) {
		FabricLoader.getInstance().getModContainer(fabricModId)
				.ifPresent(c -> this.version = c.getMetadata().getVersion().getFriendlyString());
		return this;
	}

	/** The mod's main on/off switch. It also drives the enabled/disabled indicators. */
	public ModSettings master(BooleanSetting setting) {
		this.master = setting;
		return this;
	}

	/** Adds a setting to the default "General" category. */
	public ModSettings add(Setting<?> setting) {
		if (general == null) {
			general = new SettingGroup("General");
			groups.add(0, general);
		}
		general.add(setting);
		return this;
	}

	/** Adds a named category. */
	public ModSettings group(String groupName, Consumer<SettingGroup> body) {
		SettingGroup g = new SettingGroup(groupName);
		body.accept(g);
		groups.add(g);
		return this;
	}

	public List<Setting<?>> allSettings() {
		List<Setting<?>> out = new ArrayList<>();
		if (master != null) {
			out.add(master);
		}
		for (SettingGroup g : groups) {
			g.collect(out);
		}
		return out;
	}

	/** Throws if two settings of this mod share an id. */
	public void validate() {
		Set<String> seen = new HashSet<>();
		for (Setting<?> s : allSettings()) {
			if (!seen.add(s.id())) {
				throw new IllegalStateException("Mod '" + id + "' registers the setting id '" + s.id() + "' twice");
			}
		}
	}

	/** Resets every resettable setting of this mod to its default (through the mod's own setters). */
	public void resetAll() {
		for (Setting<?> s : allSettings()) {
			if (s.isResettable()) {
				s.resetToDefault();
			}
		}
	}
}
