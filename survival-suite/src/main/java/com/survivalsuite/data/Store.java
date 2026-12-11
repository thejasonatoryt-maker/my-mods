package com.survivalsuite.data;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Everything the suite saves, as JSON in config/survivalsuite/.
 * A file that cannot be read is kept as *.broken and replaced by defaults, never thrown away silently.
 * Changes are marked dirty and written at most about once a second, and when a screen closes.
 */
public final class Store {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static Settings settings = new Settings();
	public static List<ScheduleEntry> entries = new ArrayList<>();
	public static List<Reminder> reminders = new ArrayList<>();
	public static List<HistoryEvent> history = new ArrayList<>();

	private static boolean dirty = false;
	private static long dirtyAt = 0;

	private static class ScheduleFile {
		List<ScheduleEntry> entries = new ArrayList<>();
	}

	private static class ReminderFile {
		List<Reminder> reminders = new ArrayList<>();
		List<HistoryEvent> history = new ArrayList<>();
	}

	private Store() {
	}

	private static Path dir() {
		return FabricLoader.getInstance().getConfigDir().resolve("survivalsuite");
	}

	public static void load() {
		try {
			Files.createDirectories(dir());
		} catch (IOException ignored) {
		}
		Settings s = read("settings.json", Settings.class);
		if (s != null) {
			settings = s;
		}
		ScheduleFile sf = read("schedule.json", ScheduleFile.class);
		if (sf != null && sf.entries != null) {
			entries = sf.entries;
		}
		ReminderFile rf = read("reminders.json", ReminderFile.class);
		if (rf != null) {
			if (rf.reminders != null) {
				reminders = rf.reminders;
			}
			if (rf.history != null) {
				history = rf.history;
			}
		}
	}

	public static void markDirty() {
		dirty = true;
		dirtyAt = System.currentTimeMillis();
	}

	/** Called every tick: writes the files if something changed more than a second ago. */
	public static void flushIfDue() {
		if (dirty && System.currentTimeMillis() - dirtyAt > 1000) {
			flush();
		}
	}

	public static void flush() {
		if (!dirty) {
			return;
		}
		dirty = false;
		write("settings.json", settings);
		ScheduleFile sf = new ScheduleFile();
		sf.entries = entries;
		write("schedule.json", sf);
		ReminderFile rf = new ReminderFile();
		rf.reminders = reminders;
		rf.history = history;
		write("reminders.json", rf);
	}

	private static <T> T read(String name, Class<T> type) {
		Path file = dir().resolve(name);
		if (!Files.exists(file)) {
			return null;
		}
		try (Reader r = Files.newBufferedReader(file)) {
			return GSON.fromJson(r, type);
		} catch (Exception e) {
			try {
				Files.move(file, dir().resolve(name + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			return null;
		}
	}

	private static void write(String name, Object data) {
		Path file = dir().resolve(name);
		Path tmp = dir().resolve(name + ".tmp");
		try (Writer w = Files.newBufferedWriter(tmp)) {
			GSON.toJson(data, w);
		} catch (IOException e) {
			return;
		}
		try {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			try {
				Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
		}
	}
}
