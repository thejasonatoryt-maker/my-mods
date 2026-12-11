package com.natorlib.gui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.natorlib.api.BooleanSetting;
import com.natorlib.api.ChoiceSetting;
import com.natorlib.api.ModSettings;
import com.natorlib.api.Setting;
import com.natorlib.api.SettingGroup;
import com.natorlib.config.ConfigManager;
import com.natorlib.registry.ModRegistry;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The NatorLib Control Centre. Nothing in here knows about any particular mod: the sidebar, the dashboard
 * and every settings page are generated from what mods registered with NatorSettings.
 *
 * Layout: sidebar (Dashboard, Global, one button per connected mod) on the left; search box, page title,
 * six rows and a paging bar on the right. Dropdowns and "are you sure" questions open as a small dialog.
 */
public final class ControlCentreScreen extends Screen {
	private enum Page { DASHBOARD, MOD, GLOBAL, SEARCH }

	private record RowInfo(int y, String title, String subtitle, int indent, String badge, boolean red, boolean lit) {
	}

	private record Row(SettingGroup group, Setting<?> setting, int depth, List<SettingGroup> path) {
	}

	private record Choice(String label, Runnable action) {
	}

	private record Modal(String title, String message, List<Choice> choices) {
	}

	private static final int W = 404;
	private static final int H = 232;
	private static final int SIDEBAR_W = 108;
	private static final int MAIN_W = 278;
	private static final int ROW_H = 28;
	private static final int ROWS = 6;

	private final Screen parent;
	private final long openedAt = System.currentTimeMillis();

	private int x0;
	private int y0;
	private Page page = Page.DASHBOARD;
	private Page pageBeforeSearch = Page.DASHBOARD;
	private String modId = null;
	private int offset = 0;
	private int sideOffset = 0;
	private int categoryIndex = 0;       // 0 = all categories
	private String search = "";
	private String highlight = null;
	private long highlightUntil = 0;
	private int totalRows = 0;
	private boolean suppressSearch = false;
	private boolean backgroundHookWorks = false;

	private EditBox searchBox;
	private final List<AbstractWidget> dyn = new ArrayList<>();
	private final List<RowInfo> rowInfos = new ArrayList<>();
	private final Set<String> invalid = new HashSet<>();
	private Modal modal = null;
	private int mpX;
	private int mpY;
	private int mpW;
	private int mpH;

	public ControlCentreScreen(Screen parent) {
		super(Component.literal("NatorLib Control Centre"));
		this.parent = parent;
	}

	Font font() {
		return this.font;
	}

	private int mx() {
		return x0 + SIDEBAR_W + 12;
	}

	private int rowY(int i) {
		return y0 + 44 + i * ROW_H;
	}

	// ---------------------------------------------------------------- building

	@Override
	protected void init() {
		x0 = (this.width - W) / 2;
		y0 = (this.height - H) / 2;
		dyn.clear();
		int mx = mx();

		searchBox = new EditBox(this.font, mx, y0 + 6, 196, 18, Component.literal("Search"));
		searchBox.setMaxLength(60);
		suppressSearch = true;
		searchBox.setValue(search);
		suppressSearch = false;
		searchBox.setResponder(this::onSearch);
		this.addRenderableWidget(searchBox);
		this.addRenderableWidget(Button.builder(Component.literal("Clear"), b -> {
			clearSearchBox();
			onSearch("");
		}).bounds(mx + 200, y0 + 6, 52, 18).build());
		this.addRenderableWidget(Button.builder(Component.literal("X"), b -> this.onClose())
				.bounds(mx + 256, y0 + 6, 22, 18).build());

		buildContent();
	}

	<T extends AbstractWidget> T addDyn(T widget) {
		this.addRenderableWidget(widget);
		dyn.add(widget);
		return widget;
	}

	void refreshContent() {
		for (AbstractWidget w : dyn) {
			this.removeWidget(w);
		}
		dyn.clear();
		buildContent();
	}

	private void clearSearchBox() {
		suppressSearch = true;
		searchBox.setValue("");
		suppressSearch = false;
		search = "";
	}

	private void onSearch(String text) {
		if (suppressSearch) {
			return;
		}
		search = text.trim();
		if (search.isEmpty()) {
			if (page == Page.SEARCH) {
				page = pageBeforeSearch;
			}
		} else {
			if (page != Page.SEARCH) {
				pageBeforeSearch = page;
			}
			page = Page.SEARCH;
		}
		offset = 0;
		refreshContent();
	}

	private void buildContent() {
		rowInfos.clear();
		totalRows = 0;
		if (modal != null) {
			buildModal();
			return;
		}
		buildSidebar();
		switch (page) {
			case DASHBOARD -> buildDashboard();
			case MOD -> buildMod();
			case GLOBAL -> buildGlobal();
			case SEARCH -> buildSearch();
		}
		buildBottomBar();
	}

	private void buildSidebar() {
		int sx = x0 + 6;
		addDyn(Button.builder(Component.literal(page == Page.DASHBOARD ? "> Dashboard" : "Dashboard"), b -> {
			clearSearchBox();
			page = Page.DASHBOARD;
			offset = 0;
			refreshContent();
		}).bounds(sx, y0 + 30, SIDEBAR_W, 18).build());
		addDyn(Button.builder(Component.literal(page == Page.GLOBAL ? "> Global" : "Global"), b -> {
			clearSearchBox();
			page = Page.GLOBAL;
			offset = 0;
			refreshContent();
		}).bounds(sx, y0 + 50, SIDEBAR_W, 18).build());

		List<ModSettings> mods = ModRegistry.all();
		if (sideOffset >= mods.size()) {
			sideOffset = 0;
		}
		for (int i = 0; i < 6; i++) {
			int idx = sideOffset + i;
			if (idx >= mods.size()) {
				break;
			}
			ModSettings m = mods.get(idx);
			String dot = m.master() == null ? "\u00a77\u25CF" : (m.master().get() ? "\u00a7a\u25CF" : "\u00a7c\u25CF");
			boolean selected = page == Page.MOD && m.id().equals(modId);
			String label = dot + "\u00a7r " + (selected ? "> " : "") + m.name();
			addDyn(Button.builder(Component.literal(CCTheme.fit(this.font, label, SIDEBAR_W - 8)), b -> openMod(m.id()))
					.bounds(sx, y0 + 74 + i * 20, SIDEBAR_W, 18).build());
		}
		if (mods.size() > 6) {
			addDyn(Button.builder(Component.literal("\u25B2"), b -> {
				sideOffset = Math.max(0, sideOffset - 6);
				refreshContent();
			}).bounds(sx, y0 + 198, 52, 16).build());
			addDyn(Button.builder(Component.literal("\u25BC"), b -> {
				if (sideOffset + 6 < mods.size()) {
					sideOffset += 6;
				}
				refreshContent();
			}).bounds(sx + 56, y0 + 198, 52, 16).build());
		}
	}

	private void buildDashboard() {
		List<ModSettings> mods = ModRegistry.all();
		totalRows = mods.size();
		clampOffset();
		int mx = mx();
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= mods.size()) {
				break;
			}
			ModSettings m = mods.get(idx);
			int y = rowY(i);
			String name = m.name() + (m.version().isBlank() ? "" : "  v" + m.version());
			String desc = ConfigManager.showDescriptions() ? m.description() : "";
			rowInfos.add(new RowInfo(y, name, desc, 0, m.name().substring(0, 1).toUpperCase(), false, false));
			addDyn(Button.builder(Component.literal("Open"), b -> openMod(m.id()))
					.bounds(mx + MAIN_W - 52, y + 5, 50, 18).build());
			BooleanSetting master = m.master();
			if (master != null) {
				addDyn(Button.builder(Component.literal(master.get() ? "\u00a7aON" : "\u00a7cOFF"), b -> {
					master.set(!master.get());
					refreshContent();
				}).bounds(mx + MAIN_W - 100, y + 5, 44, 18).build());
			}
		}
	}

	private void buildMod() {
		ModSettings m = ModRegistry.get(modId);
		if (m == null) {
			page = Page.DASHBOARD;
			buildDashboard();
			return;
		}
		List<Row> rows = flatten(m);
		totalRows = rows.size();
		clampOffset();
		int mx = mx();
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= rows.size()) {
				break;
			}
			Row r = rows.get(idx);
			int y = rowY(i);
			if (r.setting() == null) {
				SettingGroup g = r.group();
				int indent = (r.depth()) * 8;
				String arrow = g.collapsed() ? "\u25B6 " : "\u25BC ";
				addDyn(Button.builder(Component.literal(CCTheme.fit(this.font, arrow + g.name(), MAIN_W - indent - 10)), b -> {
					g.setCollapsed(!g.collapsed());
					refreshContent();
				}).bounds(mx + indent, y + 3, MAIN_W - indent, 22).build());
			} else {
				addSettingRow(y, r.setting(), Math.max(0, (r.depth() - 1) * 8));
			}
		}
	}

	private void buildGlobal() {
		List<Setting<?>> list = ControlCentre.globalPage();
		totalRows = list.size();
		clampOffset();
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= list.size()) {
				break;
			}
			addSettingRow(rowY(i), list.get(idx), 0);
		}
	}

	private void buildSearch() {
		List<SearchIndex.Hit> hits = SearchIndex.search(search);
		totalRows = hits.size();
		clampOffset();
		int mx = mx();
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= hits.size()) {
				break;
			}
			SearchIndex.Hit hit = hits.get(idx);
			int y = rowY(i);
			String sub = ConfigManager.showDescriptions() ? hit.subtitle() : "";
			rowInfos.add(new RowInfo(y, "", sub, 0, null, false, false));
			addDyn(Button.builder(Component.literal(CCTheme.fit(this.font, hit.title(), MAIN_W - 10)), b -> openHit(hit))
					.bounds(mx, y, MAIN_W, 16).build());
		}
	}

	private void addSettingRow(int y, Setting<?> s, int indent) {
		boolean bad = invalid.contains(s.id());
		String title = s.name() + (s.restartRequired() ? " *" : "") + (bad ? " (invalid)" : "");
		String sub = "";
		if (ConfigManager.showDescriptions()) {
			sub = s.description() + (s.restartRequired() ? " (restart required)" : "");
		}
		boolean lit = s.id().equals(highlight) && System.currentTimeMillis() < highlightUntil;
		rowInfos.add(new RowInfo(y, title, sub, indent, null, bad, lit));
		SettingWidgets.create(this, s, mx() + 142, y + 5);
	}

	private void buildBottomBar() {
		int mx = mx();
		int by = y0 + 210;
		addDyn(Button.builder(Component.literal("\u25B2"), b -> {
			offset = Math.max(0, offset - ROWS);
			refreshContent();
		}).bounds(mx, by, 28, 18).build());
		addDyn(Button.builder(Component.literal("\u25BC"), b -> {
			if (offset + ROWS < totalRows) {
				offset += ROWS;
			}
			refreshContent();
		}).bounds(mx + 30, by, 28, 18).build());

		if (page == Page.MOD) {
			ModSettings m = ModRegistry.get(modId);
			if (m != null) {
				List<String> cats = new ArrayList<>();
				cats.add("All");
				for (SettingGroup g : m.groups()) {
					cats.add(g.name());
				}
				if (categoryIndex >= cats.size()) {
					categoryIndex = 0;
				}
				String label = "Category: " + cats.get(categoryIndex);
				addDyn(Button.builder(Component.literal(CCTheme.fit(this.font, label, 84)), b -> {
					categoryIndex = (categoryIndex + 1) % cats.size();
					offset = 0;
					refreshContent();
				}).bounds(mx + 112, by, 92, 18).build());
				addDyn(Button.builder(Component.literal("Reset mod"), b ->
						confirm("Reset all settings of " + m.name() + " to their defaults?", m::resetAll))
						.bounds(mx + 208, by, 70, 18).build());
			}
		}
	}

	private void buildModal() {
		Modal m = modal;
		int n = m.choices().size();
		int cols = n > 7 ? 2 : 1;
		int rowsN = (n + cols - 1) / cols;
		int bw = cols == 1 ? 184 : 92;
		mpW = 204;
		mpH = 56 + rowsN * 22;
		mpX = x0 + (W - mpW) / 2;
		mpY = y0 + (H - mpH) / 2;
		for (int i = 0; i < n; i++) {
			Choice c = m.choices().get(i);
			int col = i % cols;
			int row = i / cols;
			addDyn(Button.builder(Component.literal(CCTheme.fit(this.font, c.label(), bw - 8)), b -> {
				modal = null;
				c.action().run();
				refreshContent();
			}).bounds(mpX + 10 + col * (bw + 4), mpY + 46 + row * 22, bw, 20).build());
		}
	}

	// ---------------------------------------------------------------- navigation and dialogs

	private void openMod(String id) {
		clearSearchBox();
		modId = id;
		page = Page.MOD;
		categoryIndex = 0;
		offset = 0;
		highlight = null;
		refreshContent();
	}

	private void openHit(SearchIndex.Hit hit) {
		clearSearchBox();
		modId = hit.mod().id();
		page = Page.MOD;
		categoryIndex = 0;
		offset = 0;
		highlight = null;
		if (hit.setting() != null) {
			for (SettingGroup g : hit.path()) {
				g.setCollapsed(false);   // make sure the setting is visible
			}
			List<Row> rows = flatten(hit.mod());
			for (int i = 0; i < rows.size(); i++) {
				if (rows.get(i).setting() == hit.setting()) {
					offset = Math.max(0, i - 1);
					break;
				}
			}
			highlight = hit.setting().id();
			highlightUntil = System.currentTimeMillis() + 3000;
		}
		refreshContent();
	}

	void confirm(String message, Runnable onYes) {
		List<Choice> choices = new ArrayList<>();
		choices.add(new Choice("Yes", onYes));
		choices.add(new Choice("Cancel", () -> {
		}));
		modal = new Modal("Are you sure?", message, choices);
		refreshContent();
	}

	void openChoice(ChoiceSetting setting) {
		List<Choice> choices = new ArrayList<>();
		String current = setting.get();
		for (ChoiceSetting.Option o : setting.options()) {
			String label = (o.id().equals(current) ? "> " : "") + o.label();
			choices.add(new Choice(label, () -> setting.set(o.id())));
		}
		choices.add(new Choice("Cancel", () -> {
		}));
		modal = new Modal(setting.name(), setting.description(), choices);
		refreshContent();
	}

	void markInvalid(String settingId) {
		invalid.add(settingId);
	}

	void clearInvalid(String settingId) {
		invalid.remove(settingId);
	}

	private void clampOffset() {
		if (offset >= totalRows) {
			offset = Math.max(0, ((totalRows - 1) / ROWS) * ROWS);
		}
		if (offset < 0) {
			offset = 0;
		}
	}

	/** The visible rows of a mod page: category headers (expandable) and their settings, filtered by category. */
	private List<Row> flatten(ModSettings m) {
		List<Row> rows = new ArrayList<>();
		List<SettingGroup> groups = m.groups();
		for (int i = 0; i < groups.size(); i++) {
			if (categoryIndex > 0 && i != categoryIndex - 1) {
				continue;
			}
			addGroup(rows, groups.get(i), 0, new ArrayList<>());
		}
		return rows;
	}

	private void addGroup(List<Row> rows, SettingGroup g, int depth, List<SettingGroup> parents) {
		List<SettingGroup> path = new ArrayList<>(parents);
		path.add(g);
		rows.add(new Row(g, null, depth, path));
		if (g.collapsed()) {
			return;
		}
		for (Setting<?> s : g.settings()) {
			rows.add(new Row(g, s, depth + 1, path));
		}
		for (SettingGroup sub : g.subgroups()) {
			addGroup(rows, sub, depth + 1, path);
		}
	}

	// ---------------------------------------------------------------- drawing

	private float fade() {
		if (!ConfigManager.animations()) {
			return 1f;
		}
		return Math.min(1f, (System.currentTimeMillis() - openedAt) / 180f);
	}

	private void drawBackdrop(GuiGraphicsExtractor g) {
		g.fill(0, 0, this.width, this.height, 0x66000000);
		CCTheme.panel(g, x0, y0, W, H, CCTheme.panelBg(fade()));
		g.fill(x0 + SIDEBAR_W + 9, y0 + 28, x0 + SIDEBAR_W + 10, y0 + H - 8, 0x33FFFFFF);
		if (modal != null) {
			g.fill(x0 + 4, y0 + 28, x0 + W - 4, y0 + H - 4, 0x99000000);
			CCTheme.panel(g, mpX, mpY, mpW, mpH, 0xF0202026);
		}
	}

	// Replaces the vanilla dimmed background where the game calls this method; if the name differs between
	// versions, extractRenderState below draws the panel itself.
	public void extractBackground(GuiGraphicsExtractor g) {
		backgroundHookWorks = true;
		drawBackdrop(g);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (!backgroundHookWorks) {
			drawBackdrop(g);
		}
		super.extractRenderState(g);
		drawLabels(g);
	}

	private void drawLabels(GuiGraphicsExtractor g) {
		int mx = mx();
		CCTheme.text(g, this.font, "NATORLIB", x0 + 10, y0 + 8, CCTheme.accent());
		CCTheme.text(g, this.font, "Control Centre", x0 + 10, y0 + 18, CCTheme.MUTED);

		if (modal != null) {
			CCTheme.text(g, this.font, CCTheme.fit(this.font, modal.title(), mpW - 20), mpX + 10, mpY + 10, CCTheme.accent());
			List<String> lines = wrap(modal.message(), mpW - 20, 2);
			for (int i = 0; i < lines.size(); i++) {
				CCTheme.text(g, this.font, lines.get(i), mpX + 10, mpY + 22 + i * 10, CCTheme.TEXT);
			}
			return;
		}

		String title = switch (page) {
			case DASHBOARD -> "Connected mods (" + ModRegistry.all().size() + ")";
			case GLOBAL -> "Global settings";
			case SEARCH -> "Search results (" + totalRows + ")";
			case MOD -> {
				ModSettings m = ModRegistry.get(modId);
				yield m == null ? "" : m.name() + (m.version().isBlank() ? "" : "  v" + m.version());
			}
		};
		CCTheme.text(g, this.font, CCTheme.fit(this.font, title, MAIN_W), mx, y0 + 30, CCTheme.accent());

		for (RowInfo ri : rowInfos) {
			if (ri.lit()) {
				g.fill(mx - 2, ri.y(), mx + MAIN_W + 2, ri.y() + ROW_H - 2, CCTheme.withAlpha(CCTheme.accent(), 0x30));
			}
			int tx = mx + 4 + ri.indent();
			int maxW = 134 - ri.indent();
			if (ri.badge() != null) {
				g.fill(mx, ri.y() + 2, mx + 24, ri.y() + 26, CCTheme.withAlpha(CCTheme.accent(), 0x60));
				CCTheme.text(g, this.font, ri.badge(), mx + 12 - this.font.width(ri.badge()) / 2, ri.y() + 10, CCTheme.TEXT);
				tx = mx + 30;
				maxW = 146;
			}
			if (ri.title().isEmpty() && ri.badge() == null) {
				// search result: the button carries the title, the description goes underneath
				CCTheme.text(g, this.font, CCTheme.fit(this.font, ri.subtitle(), MAIN_W - 10), mx + 4, ri.y() + 17, CCTheme.MUTED);
				continue;
			}
			CCTheme.text(g, this.font, CCTheme.fit(this.font, ri.title(), maxW), tx, ri.y() + 5,
					ri.red() ? CCTheme.RED : CCTheme.TEXT);
			if (!ri.subtitle().isEmpty()) {
				CCTheme.text(g, this.font, CCTheme.fit(this.font, ri.subtitle(), maxW), tx, ri.y() + 16, CCTheme.MUTED);
			}
		}

		if (totalRows == 0) {
			String msg = switch (page) {
				case DASHBOARD -> "No mods have registered settings yet.";
				case SEARCH -> "No settings match \"" + search + "\".";
				case MOD -> "This mod has no settings to show.";
				case GLOBAL -> "";
			};
			CCTheme.text(g, this.font, msg, mx + 4, y0 + 50, CCTheme.MUTED);
		} else {
			String info = (offset + 1) + "-" + Math.min(offset + ROWS, totalRows) + " / " + totalRows;
			CCTheme.text(g, this.font, info, mx + 62, y0 + 215, CCTheme.MUTED);
		}
	}

	private List<String> wrap(String text, int width, int maxLines) {
		List<String> lines = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		for (String word : text.split(" ")) {
			String trial = current.length() == 0 ? word : current + " " + word;
			if (this.font.width(trial) > width && current.length() > 0) {
				lines.add(current.toString());
				current = new StringBuilder(word);
			} else {
				current = new StringBuilder(trial);
			}
		}
		if (current.length() > 0) {
			lines.add(current.toString());
		}
		while (lines.size() > maxLines) {
			lines.remove(lines.size() - 1);
		}
		return lines;
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}
}
