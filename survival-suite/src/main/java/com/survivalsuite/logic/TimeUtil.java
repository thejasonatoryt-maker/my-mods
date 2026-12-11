package com.survivalsuite.logic;

import java.time.LocalDate;
import java.util.Locale;

/** Time parsing and formatting. Everything uses the computer's local real-world clock. */
public final class TimeUtil {
	public static final String[] DAYS = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };

	private TimeUtil() {
	}

	/** Monday = 0 ... Sunday = 6. */
	public static int weekday(LocalDate d) {
		return d.getDayOfWeek().getValue() - 1;
	}

	public static boolean hasDay(int mask, int day) {
		return (mask & (1 << day)) != 0;
	}

	/** Accepts 9, 9:05, 0905, 09:05, 9pm, 9:05 PM. Returns minutes since midnight, or -1 if invalid. */
	public static int parse(String text) {
		if (text == null) {
			return -1;
		}
		String t = text.trim().toLowerCase(Locale.ROOT).replace(" ", "");
		boolean am = false;
		boolean pm = false;
		if (t.endsWith("pm")) {
			pm = true;
			t = t.substring(0, t.length() - 2);
		} else if (t.endsWith("am")) {
			am = true;
			t = t.substring(0, t.length() - 2);
		}
		if (t.isEmpty()) {
			return -1;
		}
		int h;
		int m = 0;
		try {
			if (t.contains(":")) {
				String[] p = t.split(":");
				if (p.length != 2) {
					return -1;
				}
				h = Integer.parseInt(p[0]);
				m = Integer.parseInt(p[1]);
			} else if (t.length() <= 2) {
				h = Integer.parseInt(t);
			} else if (t.length() <= 4) {
				h = Integer.parseInt(t.substring(0, t.length() - 2));
				m = Integer.parseInt(t.substring(t.length() - 2));
			} else {
				return -1;
			}
		} catch (NumberFormatException e) {
			return -1;
		}
		if (am || pm) {
			if (h < 1 || h > 12) {
				return -1;
			}
			if (h == 12) {
				h = 0;
			}
			if (pm) {
				h += 12;
			}
		}
		if (h < 0 || h > 23 || m < 0 || m > 59) {
			return -1;
		}
		return h * 60 + m;
	}

	public static String format(int minutes, boolean hour24) {
		int h = minutes / 60;
		int m = minutes % 60;
		if (hour24) {
			return String.format("%02d:%02d", h, m);
		}
		int h12 = h % 12 == 0 ? 12 : h % 12;
		return h12 + ":" + String.format("%02d", m) + (h < 12 ? " AM" : " PM");
	}

	/** Always 24-hour HH:mm, used inside the edit boxes. */
	public static String field(int minutes) {
		return String.format("%02d:%02d", minutes / 60, minutes % 60);
	}

	public static String daysText(int mask) {
		if (mask == 0x7F) {
			return "Every day";
		}
		if (mask == 0x1F) {
			return "Weekdays";
		}
		if (mask == 0x60) {
			return "Weekends";
		}
		if (mask == 0) {
			return "Never";
		}
		StringBuilder sb = new StringBuilder();
		for (int d = 0; d < 7; d++) {
			if (hasDay(mask, d)) {
				if (sb.length() > 0) {
					sb.append(", ");
				}
				sb.append(DAYS[d]);
			}
		}
		return sb.toString();
	}

	public static String duration(long seconds) {
		if (seconds < 0) {
			seconds = 0;
		}
		long h = seconds / 3600;
		long m = (seconds % 3600) / 60;
		long s = seconds % 60;
		if (h > 0) {
			return h + "h " + String.format("%02d", m) + "m";
		}
		if (m > 0) {
			return m + "m " + String.format("%02d", s) + "s";
		}
		return s + "s";
	}
}
