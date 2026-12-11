package com.natorlib.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** A category: a named, expandable section holding settings and sub-categories. */
public final class SettingGroup {
	private final String name;
	private String description = "";
	private final List<Setting<?>> settings = new ArrayList<>();
	private final List<SettingGroup> subgroups = new ArrayList<>();
	private boolean collapsed = false;

	public SettingGroup(String name) {
		this.name = name == null || name.isBlank() ? "General" : name;
	}

	public String name() {
		return name;
	}

	public String description() {
		return description;
	}

	public SettingGroup description(String text) {
		this.description = text == null ? "" : text;
		return this;
	}

	public SettingGroup add(Setting<?> setting) {
		if (setting != null) {
			settings.add(setting);
		}
		return this;
	}

	public SettingGroup subgroup(String subName, Consumer<SettingGroup> body) {
		SettingGroup g = new SettingGroup(subName);
		body.accept(g);
		subgroups.add(g);
		return this;
	}

	public List<Setting<?>> settings() {
		return settings;
	}

	public List<SettingGroup> subgroups() {
		return subgroups;
	}

	public boolean collapsed() {
		return collapsed;
	}

	public void setCollapsed(boolean collapsed) {
		this.collapsed = collapsed;
	}

	void collect(List<Setting<?>> out) {
		out.addAll(settings);
		for (SettingGroup g : subgroups) {
			g.collect(out);
		}
	}
}
