package com.survivalsuite.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.survivalsuite.data.ScheduleEntry;
import com.survivalsuite.data.Store;
import com.survivalsuite.logic.TimeUtil;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The timetable editor: list on the left, form on the right, a 24-hour preview bar underneath.
 * Everything saves as you type or click.
 */
public class ScheduleScreen extends BaseScreen {
	private static final int W = 392;
	private static final int H = 218;
	private static final int ROWS = 7;

	private int selected;
	private int offset = 0;
	private int previewDay = TimeUtil.weekday(LocalDate.now());
	private boolean startBad = false;
	private boolean endBad = false;

	public ScheduleScreen(Screen parent) {
		super("Daily Schedule", parent);
		selected = Store.entries.isEmpty() ? -1 : 0;
	}

	@Override
	protected int panelW() {
		return W;
	}

	@Override
	protected int panelH() {
		return H;
	}

	private ScheduleEntry sel() {
		return selected >= 0 && selected < Store.entries.size() ? Store.entries.get(selected) : null;
	}

	@Override
	protected void init() {
		computeOrigin();
		boolean h24 = Store.settings.hour24;
		int lx = x0 + 8;
		int ly = y0 + 24;
		if (offset >= Store.entries.size()) {
			offset = 0;
		}

		// ---- entry list ----
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= Store.entries.size()) {
				break;
			}
			ScheduleEntry e = Store.entries.get(idx);
			String text = (idx == selected ? "> " : "") + TimeUtil.format(e.startMin, h24) + " " + e.name;
			add(Theme.fit(this.font, text, 122), lx, ly + i * 20, 132, 18, b -> {
				selected = idx;
				this.rebuildWidgets();
			});
		}
		add("\u25B2", lx, y0 + 166, 64, 16, b -> {
			offset = Math.max(0, offset - ROWS);
			this.rebuildWidgets();
		});
		add("\u25BC", lx + 68, y0 + 166, 64, 16, b -> {
			if (offset + ROWS < Store.entries.size()) {
				offset += ROWS;
			}
			this.rebuildWidgets();
		});
		add("Add", lx, y0 + 188, 42, 18, b -> addEntry());
		add("Copy", lx + 45, y0 + 188, 42, 18, b -> copyEntry());
		add("Del", lx + 90, y0 + 188, 42, 18, b -> deleteEntry());

		// ---- bottom row (always there) ----
		int fx = x0 + 148;
		int fw = 236;
		add("\u25C0", fx, y0 + 196, 20, 18, b -> previewDay = (previewDay + 6) % 7);
		add("\u25B6", fx + 22, y0 + 196, 20, 18, b -> previewDay = (previewDay + 1) % 7);
		add(h24 ? "24h" : "12h", fx + 74, y0 + 196, 50, 18, b -> {
			Store.settings.hour24 = !Store.settings.hour24;
			Store.markDirty();
			this.rebuildWidgets();
		});
		add("Panel", fx + 128, y0 + 196, 58, 18, b -> this.minecraft.gui.setScreen(new PanelSettingsScreen(this)));
		add("Done", fx + 190, y0 + 196, 46, 18, b -> this.onClose());

		// ---- form for the selected entry ----
		ScheduleEntry e = sel();
		if (e == null) {
			return;
		}
		loading = true;
		box(fx, y0 + 34, fw, 40, e.name, s -> {
			if (!loading) {
				e.name = s;
				Store.markDirty();
			}
		});
		box(fx, y0 + 66, 56, 8, TimeUtil.field(e.startMin), s -> {
			int m = TimeUtil.parse(s);
			startBad = m < 0;
			if (!loading && m >= 0) {
				e.startMin = m;
				Store.markDirty();
			}
		});
		box(fx + 62, y0 + 66, 56, 8, TimeUtil.field(e.endMin), s -> {
			int m = TimeUtil.parse(s);
			endBad = m < 0;
			if (!loading && m >= 0) {
				e.endMin = m;
				Store.markDirty();
			}
		});
		add("Colour", fx + 124, y0 + 66, fw - 124, 18, b -> {
			int next = (Theme.colorIndex(Theme.ENTRY_COLORS, e.color) + 1) % Theme.ENTRY_COLORS.length;
			e.color = Theme.ENTRY_COLORS[next];
			Store.markDirty();
		});
		box(fx, y0 + 98, fw, 120, e.description, s -> {
			if (!loading) {
				e.description = s;
				Store.markDirty();
			}
		});

		// weekdays
		for (int d = 0; d < 7; d++) {
			final int day = d;
			add(dayLabel(e.days, d), fx + d * 34, y0 + 122, 32, 18, b -> {
				e.days ^= (1 << day);
				b.setMessage(Component.literal(dayLabel(e.days, day)));
				Store.markDirty();
			});
		}

		// reminder on/off, lead time, enabled
		Button[] remind = new Button[1];
		remind[0] = add(remindLabel(e), fx, y0 + 144, 118, 18, b -> {
			e.reminder = !e.reminder;
			b.setMessage(Component.literal(remindLabel(e)));
			Store.markDirty();
		});
		add("-", fx + 122, y0 + 144, 20, 18, b -> {
			e.reminderLeadMin = Math.max(0, e.reminderLeadMin - 5);
			remind[0].setMessage(Component.literal(remindLabel(e)));
			Store.markDirty();
		});
		add("+", fx + 144, y0 + 144, 20, 18, b -> {
			e.reminderLeadMin = Math.min(120, e.reminderLeadMin + 5);
			remind[0].setMessage(Component.literal(remindLabel(e)));
			Store.markDirty();
		});
		add(e.enabled ? "Enabled" : "Disabled", fx + 170, y0 + 144, 66, 18, b -> {
			e.enabled = !e.enabled;
			b.setMessage(Component.literal(e.enabled ? "Enabled" : "Disabled"));
			Store.markDirty();
		});
		loading = false;
	}

	private static String remindLabel(ScheduleEntry e) {
		if (!e.reminder) {
			return "Reminder: off";
		}
		return e.reminderLeadMin == 0 ? "Remind: at start" : "Remind: " + e.reminderLeadMin + "m before";
	}

	// ---------------------------------------------------------------- list actions

	private void addEntry() {
		ScheduleEntry e = new ScheduleEntry();
		e.color = Theme.ENTRY_COLORS[Store.entries.size() % Theme.ENTRY_COLORS.length];
		Store.entries.add(e);
		selected = Store.entries.size() - 1;
		offset = Math.max(0, selected - ROWS + 1);
		Store.markDirty();
		this.rebuildWidgets();
	}

	private void copyEntry() {
		ScheduleEntry e = sel();
		if (e == null) {
			return;
		}
		Store.entries.add(selected + 1, e.copy());
		selected++;
		offset = Math.max(0, selected - ROWS + 1);
		Store.markDirty();
		this.rebuildWidgets();
	}

	private void deleteEntry() {
		if (sel() == null) {
			return;
		}
		Store.entries.remove(selected);
		selected = Store.entries.isEmpty() ? -1 : Math.min(selected, Store.entries.size() - 1);
		offset = 0;
		Store.markDirty();
		this.rebuildWidgets();
	}

	// ---------------------------------------------------------------- drawing

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		boolean h24 = Store.settings.hour24;
		Theme.text(g, this.font, "DAILY SCHEDULE", x0 + 10, y0 + 8, Theme.accent());
		LocalDateTime now = LocalDateTime.now();
		String clock = TimeUtil.DAYS[TimeUtil.weekday(now.toLocalDate())] + " "
				+ TimeUtil.format(now.getHour() * 60 + now.getMinute(), h24);
		Theme.text(g, this.font, clock, x0 + W - 10 - this.font.width(clock), y0 + 8, Theme.MUTED);

		int fx = x0 + 148;
		Theme.text(g, this.font, TimeUtil.DAYS[previewDay], fx + 46, y0 + 201, Theme.TEXT);

		ScheduleEntry e = sel();
		if (e == null) {
			Theme.text(g, this.font, "No entries yet. Press Add to create one.", fx, y0 + 40, Theme.MUTED);
			drawTimeline(g, fx);
			return;
		}
		Theme.text(g, this.font, "Name", fx, y0 + 24, Theme.MUTED);
		Theme.text(g, this.font, startBad ? "Start (invalid)" : "Start", fx, y0 + 56, startBad ? Theme.RED : Theme.MUTED);
		Theme.text(g, this.font, endBad ? "End (invalid)" : "End", fx + 62, y0 + 56, endBad ? Theme.RED : Theme.MUTED);
		Theme.text(g, this.font, "Description", fx, y0 + 88, Theme.MUTED);
		g.fill(fx + 128, y0 + 70, fx + 138, y0 + 80, e.color);   // colour swatch on the Colour button
		drawTimeline(g, fx);
	}

	/** 24-hour bar for the previewed weekday. Entries that run past midnight show on both days. */
	private void drawTimeline(GuiGraphicsExtractor g, int fx) {
		int bx = fx;
		int by = y0 + 170;
		int bw = 236;
		int bh = 14;
		g.fill(bx, by, bx + bw, by + bh, 0xFF202026);
		int day = previewDay;
		int prev = (day + 6) % 7;
		for (ScheduleEntry e : Store.entries) {
			if (!e.enabled) {
				continue;
			}
			boolean spans = e.endMin <= e.startMin;
			if (!spans) {
				if (TimeUtil.hasDay(e.days, day)) {
					segment(g, e, e.startMin, e.endMin, bx, by, bw, bh);
				}
			} else {
				if (TimeUtil.hasDay(e.days, day)) {
					segment(g, e, e.startMin, 1440, bx, by, bw, bh);
				}
				if (TimeUtil.hasDay(e.days, prev)) {
					segment(g, e, 0, e.endMin, bx, by, bw, bh);
				}
			}
		}
		for (int h = 0; h <= 24; h += 6) {
			int tx = bx + bw * h / 24 - (h == 24 ? 1 : 0);
			g.fill(tx, by + bh, tx + 1, by + bh + 3, 0xFF888890);
			String label = String.format("%02d", h % 24);
			Theme.text(g, this.font, label, Math.min(tx - this.font.width(label) / 2, bx + bw - this.font.width(label)),
					by + bh + 4, Theme.MUTED);
		}
		LocalDateTime now = LocalDateTime.now();
		if (previewDay == TimeUtil.weekday(now.toLocalDate())) {
			int nx = bx + bw * (now.getHour() * 60 + now.getMinute()) / 1440;
			g.fill(nx, by - 2, nx + 1, by + bh + 2, 0xFFFFFFFF);
		}
	}

	private static void segment(GuiGraphicsExtractor g, ScheduleEntry e, int from, int to, int bx, int by, int bw, int bh) {
		int x1 = bx + bw * from / 1440;
		int x2 = bx + bw * to / 1440;
		if (x2 <= x1) {
			x2 = x1 + 1;
		}
		g.fill(x1, by, x2, by + bh, e.color);
	}
}
