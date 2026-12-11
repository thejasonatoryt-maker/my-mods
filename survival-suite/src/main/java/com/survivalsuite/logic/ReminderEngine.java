package com.survivalsuite.logic;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.survivalsuite.data.HistoryEvent;
import com.survivalsuite.data.Reminder;
import com.survivalsuite.data.ScheduleEntry;
import com.survivalsuite.data.Settings;
import com.survivalsuite.data.Store;
import com.survivalsuite.ui.Theme;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/**
 * Fires reminders and schedule start-notices.
 *
 * It looks at the real-world clock at most once a second (not every tick) and every reminder
 * remembers the date it last fired, so nothing can repeat. It only fires while you are in a world,
 * because that is where the on-screen notice can be seen. Anything that came due more than two
 * minutes ago (game closed, computer asleep, sitting in the title screen) is "overdue" and is
 * either shown or quietly logged as missed, depending on your setting.
 */
public final class ReminderEngine {
	private static final long OVERDUE_SECONDS = 120;
	private static final int HISTORY_MAX = 200;

	public static final class Notice {
		public final String title;
		public final String description;
		public final String reminderId;   // null for schedule notices
		public final int color;
		public final long shownAt;
		public final boolean persistent;  // reminders stay until dismissed, schedule notices fade
		public final boolean overdue;

		Notice(String title, String description, String reminderId, int color, boolean persistent, boolean overdue) {
			this.title = title;
			this.description = description;
			this.reminderId = reminderId;
			this.color = color;
			this.shownAt = System.currentTimeMillis();
			this.persistent = persistent;
			this.overdue = overdue;
		}
	}

	public static final List<Notice> notices = new ArrayList<>();
	private static long lastCheck = 0;

	private ReminderEngine() {
	}

	public static void tick(Minecraft mc) {
		long nowMs = System.currentTimeMillis();
		if (nowMs - lastCheck < 1000) {
			return;
		}
		lastCheck = nowMs;
		notices.removeIf(n -> !n.persistent && nowMs - n.shownAt > 15000);
		if (mc.player == null) {
			return;
		}
		LocalDateTime now = LocalDateTime.now();
		checkReminders(now, nowMs);
		checkScheduleStarts(now);
	}

	// ------------------------------------------------------------------ reminders

	private static void checkReminders(LocalDateTime now, long nowMs) {
		LocalDate today = now.toLocalDate();
		for (Reminder r : new ArrayList<>(Store.reminders)) {
			if (!r.enabled) {
				continue;
			}
			if (r.snoozedUntil > 0) {
				if (nowMs >= r.snoozedUntil) {
					r.snoozedUntil = 0;
					Store.markDirty();
					fire(r, false);
				}
				continue;
			}
			LocalDateTime due;
			if (r.recurring) {
				if (!TimeUtil.hasDay(r.days, TimeUtil.weekday(today)) || today.toString().equals(r.lastFiredDate)) {
					continue;
				}
				due = today.atTime(r.timeMin / 60, r.timeMin % 60);
			} else {
				LocalDate d = parseDate(r.date);
				if (d == null) {
					continue;
				}
				due = d.atTime(r.timeMin / 60, r.timeMin % 60);
			}
			if (now.isBefore(due)) {
				continue;
			}
			long late = Duration.between(due, now).getSeconds();
			if (r.recurring) {
				r.lastFiredDate = today.toString();
			} else {
				r.enabled = false;   // one-time reminders switch themselves off after they fire
			}
			Store.markDirty();
			if (late > OVERDUE_SECONDS && !Store.settings.overdueShow) {
				addHistory("MISSED", r.title);
			} else {
				fire(r, late > OVERDUE_SECONDS);
			}
		}
	}

	private static void fire(Reminder r, boolean overdue) {
		notices.add(new Notice(r.title, r.description == null ? "" : r.description, r.id,
				Theme.accent(), true, overdue));
		addHistory(overdue ? "OVERDUE" : "FIRED", r.title);
		if (r.sound && Store.settings.sound) {
			ping();
		}
	}

	/** Shows a reminder right now without touching its schedule (the Test button). */
	public static void test(Reminder r) {
		notices.add(new Notice(r.title, r.description == null ? "" : r.description, r.id,
				Theme.accent(), true, false));
		if (r.sound && Store.settings.sound) {
			ping();
		}
	}

	public static void dismissTop() {
		if (notices.isEmpty()) {
			return;
		}
		Notice n = notices.remove(0);
		if (n.reminderId != null) {
			addHistory("DISMISSED", n.title);
		}
	}

	public static void snoozeTop() {
		if (notices.isEmpty()) {
			return;
		}
		Notice n = notices.get(0);
		if (n.reminderId == null) {
			dismissTop();
			return;
		}
		notices.remove(0);
		for (Reminder r : Store.reminders) {
			if (r.id.equals(n.reminderId)) {
				r.snoozedUntil = System.currentTimeMillis() + Store.settings.snoozeMinutes * 60_000L;
				r.enabled = true;
				break;
			}
		}
		addHistory("SNOOZED", n.title + " (" + Store.settings.snoozeMinutes + " min)");
		Store.markDirty();
	}

	// ------------------------------------------------------------------ schedule start notices

	private static void checkScheduleStarts(LocalDateTime now) {
		LocalDate today = now.toLocalDate();
		Settings s = Store.settings;
		for (ScheduleEntry e : Store.entries) {
			if (!e.enabled || !e.reminder) {
				continue;
			}
			for (int off = 0; off <= 1; off++) {
				LocalDate d = today.plusDays(off);
				if (!TimeUtil.hasDay(e.days, TimeUtil.weekday(d))) {
					continue;
				}
				String key = d.toString();
				if (key.equals(e.lastReminderKey)) {
					continue;
				}
				LocalDateTime start = d.atTime(e.startMin / 60, e.startMin % 60);
				LocalDateTime trigger = start.minusMinutes(e.reminderLeadMin);
				if (now.isBefore(trigger)) {
					continue;
				}
				e.lastReminderKey = key;
				Store.markDirty();
				if (now.isAfter(start.plusMinutes(2))) {
					continue;   // too late to be useful, skipped quietly
				}
				String when = e.reminderLeadMin > 0 ? "Starts at " + TimeUtil.format(e.startMin, s.hour24)
						: "Starting now";
				notices.add(new Notice(e.name, when, null, e.color, false, false));
				if (s.sound) {
					ping();
				}
			}
		}
	}

	// ------------------------------------------------------------------ helpers

	public static void addHistory(String kind, String title) {
		Store.history.add(new HistoryEvent(System.currentTimeMillis(), kind, title));
		while (Store.history.size() > HISTORY_MAX) {
			Store.history.remove(0);
		}
		Store.markDirty();
	}

	public static LocalDate parseDate(String text) {
		try {
			return LocalDate.parse(text == null ? "" : text.trim());
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private static void ping() {
		Minecraft mc = Minecraft.getInstance();
		mc.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), 1.0F, 1.0F));
	}
}
