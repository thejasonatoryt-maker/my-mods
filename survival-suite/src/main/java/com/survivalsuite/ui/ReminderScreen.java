package com.survivalsuite.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.survivalsuite.data.Reminder;
import com.survivalsuite.data.Store;
import com.survivalsuite.logic.ReminderEngine;
import com.survivalsuite.logic.TimeUtil;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Reminder editor: list on the left, form on the right, plus the active notice, history and settings. */
public class ReminderScreen extends BaseScreen {
	private static final int W = 392;
	private static final int H = 218;
	private static final int ROWS = 7;
	private static final int[] SNOOZE_CHOICES = { 1, 5, 10, 15, 30 };

	private int selected;
	private int offset = 0;
	private boolean timeBad = false;
	private boolean dateBad = false;

	public ReminderScreen(Screen parent) {
		super("Reminders", parent);
		selected = Store.reminders.isEmpty() ? -1 : 0;
	}

	@Override
	protected int panelW() {
		return W;
	}

	@Override
	protected int panelH() {
		return H;
	}

	private Reminder sel() {
		return selected >= 0 && selected < Store.reminders.size() ? Store.reminders.get(selected) : null;
	}

	@Override
	protected void init() {
		computeOrigin();
		boolean h24 = Store.settings.hour24;
		int lx = x0 + 8;
		int ly = y0 + 24;
		if (offset >= Store.reminders.size()) {
			offset = 0;
		}

		// ---- list ----
		for (int i = 0; i < ROWS; i++) {
			int idx = offset + i;
			if (idx >= Store.reminders.size()) {
				break;
			}
			Reminder r = Store.reminders.get(idx);
			String text = (idx == selected ? "> " : "") + (r.enabled ? "" : "(off) ")
					+ TimeUtil.format(r.timeMin, h24) + " " + r.title;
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
			if (offset + ROWS < Store.reminders.size()) {
				offset += ROWS;
			}
			this.rebuildWidgets();
		});
		add("Add", lx, y0 + 188, 42, 18, b -> addReminder());
		add("Copy", lx + 45, y0 + 188, 42, 18, b -> copyReminder());
		add("Del", lx + 90, y0 + 188, 42, 18, b -> deleteReminder());

		int fx = x0 + 148;
		int fw = 236;

		// ---- bottom row ----
		add("History", fx, y0 + 196, 52, 18, b -> this.minecraft.gui.setScreen(new HistoryScreen(this)));
		add(Store.settings.overdueShow ? "Overdue: show" : "Overdue: skip", fx + 56, y0 + 196, 72, 18, b -> {
			Store.settings.overdueShow = !Store.settings.overdueShow;
			Store.markDirty();
			this.rebuildWidgets();
		});
		add("Snooze " + Store.settings.snoozeMinutes + "m", fx + 132, y0 + 196, 58, 18, b -> {
			int next = SNOOZE_CHOICES[0];
			for (int i = 0; i < SNOOZE_CHOICES.length; i++) {
				if (SNOOZE_CHOICES[i] == Store.settings.snoozeMinutes) {
					next = SNOOZE_CHOICES[(i + 1) % SNOOZE_CHOICES.length];
				}
			}
			Store.settings.snoozeMinutes = next;
			Store.markDirty();
			this.rebuildWidgets();
		});
		add("Done", fx + 194, y0 + 196, 42, 18, b -> this.onClose());

		// ---- active notice (dismiss / snooze buttons) ----
		if (!ReminderEngine.notices.isEmpty()) {
			add("Dismiss", fx, y0 + 168, 60, 18, b -> {
				ReminderEngine.dismissTop();
				this.rebuildWidgets();
			});
			add("Snooze", fx + 64, y0 + 168, 60, 18, b -> {
				ReminderEngine.snoozeTop();
				this.rebuildWidgets();
			});
		}

		// ---- form ----
		Reminder r = sel();
		if (r == null) {
			return;
		}
		loading = true;
		box(fx, y0 + 34, fw, 60, r.title, s -> {
			if (!loading) {
				r.title = s;
				Store.markDirty();
			}
		});
		box(fx, y0 + 66, fw, 120, r.description, s -> {
			if (!loading) {
				r.description = s;
				Store.markDirty();
			}
		});
		box(fx, y0 + 98, 56, 8, TimeUtil.field(r.timeMin), s -> {
			int m = TimeUtil.parse(s);
			timeBad = m < 0;
			if (!loading && m >= 0) {
				r.timeMin = m;
				Store.markDirty();
			}
		});
		add(r.recurring ? "Repeats" : "One time", fx + 62, y0 + 98, 84, 18, b -> {
			r.recurring = !r.recurring;
			if (!r.recurring && ReminderEngine.parseDate(r.date) == null) {
				r.date = LocalDate.now().toString();
			}
			Store.markDirty();
			this.rebuildWidgets();
		});
		add(onOff("Sound", r.sound), fx + 150, y0 + 98, 86, 18, b -> {
			r.sound = !r.sound;
			b.setMessage(Component.literal(onOff("Sound", r.sound)));
			Store.markDirty();
		});

		if (r.recurring) {
			for (int d = 0; d < 7; d++) {
				final int day = d;
				add(dayLabel(r.days, d), fx + d * 34, y0 + 122, 32, 18, b -> {
					r.days ^= (1 << day);
					b.setMessage(Component.literal(dayLabel(r.days, day)));
					Store.markDirty();
				});
			}
		} else {
			box(fx, y0 + 122, 110, 10, r.date, s -> {
				dateBad = ReminderEngine.parseDate(s) == null;
				if (!loading && !dateBad) {
					r.date = s.trim();
					Store.markDirty();
				}
			});
		}

		add(r.enabled ? "Enabled" : "Disabled", fx, y0 + 146, 74, 18, b -> {
			r.enabled = !r.enabled;
			b.setMessage(Component.literal(r.enabled ? "Enabled" : "Disabled"));
			Store.markDirty();
		});
		add("Test", fx + 78, y0 + 146, 52, 18, b -> ReminderEngine.test(r));
		loading = false;
	}

	// ---------------------------------------------------------------- list actions

	private void addReminder() {
		Reminder r = new Reminder();
		LocalDateTime later = LocalDateTime.now().plusMinutes(10);
		r.timeMin = later.getHour() * 60 + later.getMinute();
		Store.reminders.add(r);
		selected = Store.reminders.size() - 1;
		offset = Math.max(0, selected - ROWS + 1);
		Store.markDirty();
		this.rebuildWidgets();
	}

	private void copyReminder() {
		Reminder r = sel();
		if (r == null) {
			return;
		}
		Store.reminders.add(selected + 1, r.copy());
		selected++;
		offset = Math.max(0, selected - ROWS + 1);
		Store.markDirty();
		this.rebuildWidgets();
	}

	private void deleteReminder() {
		if (sel() == null) {
			return;
		}
		Store.reminders.remove(selected);
		selected = Store.reminders.isEmpty() ? -1 : Math.min(selected, Store.reminders.size() - 1);
		offset = 0;
		Store.markDirty();
		this.rebuildWidgets();
	}

	// ---------------------------------------------------------------- drawing

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		Theme.text(g, this.font, "REMINDERS", x0 + 10, y0 + 8, Theme.accent());
		LocalDateTime now = LocalDateTime.now();
		String clock = TimeUtil.DAYS[TimeUtil.weekday(now.toLocalDate())] + " "
				+ TimeUtil.format(now.getHour() * 60 + now.getMinute(), Store.settings.hour24);
		Theme.text(g, this.font, clock, x0 + W - 10 - this.font.width(clock), y0 + 8, Theme.MUTED);

		int fx = x0 + 148;
		if (!ReminderEngine.notices.isEmpty()) {
			ReminderEngine.Notice n = ReminderEngine.notices.get(0);
			Theme.text(g, this.font, Theme.fit(this.font, "Active: " + n.title, 108), fx + 128, y0 + 173, Theme.TEXT);
		}
		Reminder r = sel();
		if (r == null) {
			Theme.text(g, this.font, "No reminders yet. Press Add to create one.", fx, y0 + 40, Theme.MUTED);
			return;
		}
		Theme.text(g, this.font, "Title", fx, y0 + 24, Theme.MUTED);
		Theme.text(g, this.font, "Description (optional)", fx, y0 + 56, Theme.MUTED);
		Theme.text(g, this.font, timeBad ? "Time (invalid)" : "Time", fx, y0 + 88, timeBad ? Theme.RED : Theme.MUTED);
		if (!r.recurring) {
			Theme.text(g, this.font, dateBad ? "Date: use YYYY-MM-DD" : "Date (YYYY-MM-DD)", fx + 116, y0 + 127,
					dateBad ? Theme.RED : Theme.MUTED);
		}
		if (r.snoozedUntil > 0) {
			long secs = (r.snoozedUntil - System.currentTimeMillis()) / 1000;
			Theme.text(g, this.font, "Snoozed, back in " + TimeUtil.duration(secs), fx + 134, y0 + 151, 0xFFF5B041);
		} else if (r.recurring) {
			Theme.text(g, this.font, TimeUtil.daysText(r.days), fx + 134, y0 + 151, Theme.MUTED);
		}
	}
}
