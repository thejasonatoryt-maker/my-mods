package com.survivalsuite.logic;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import com.survivalsuite.data.ScheduleEntry;

/**
 * Works out what is on right now and what comes next, from the real-world clock only.
 * It never uses Minecraft's tick or world time, so it is right while paused or in menus.
 * An entry whose end is at or before its start runs past midnight and belongs to the day it starts on.
 */
public final class ScheduleLogic {
	private ScheduleLogic() {
	}

	public static final class Result {
		public ScheduleEntry current;
		public long currentEndMs;      // epoch millis when the current entry ends
		public ScheduleEntry next;
		public long nextStartMs;       // epoch millis when the next entry starts
		public long computedAt;
	}

	public static Result evaluate(List<ScheduleEntry> entries, LocalDateTime now) {
		Result r = new Result();
		long nowMs = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
		int day = TimeUtil.weekday(now.toLocalDate());
		int prev = (day + 6) % 7;
		long nowSec = now.toLocalTime().toSecondOfDay();

		long bestAgo = Long.MAX_VALUE;
		for (ScheduleEntry e : entries) {
			if (!e.enabled) {
				continue;
			}
			long startSec = e.startMin * 60L;
			long endSec = e.endMin * 60L;
			boolean spans = endSec <= startSec;
			long endsIn = -1;
			long ago = 0;
			if (!spans) {
				if (TimeUtil.hasDay(e.days, day) && nowSec >= startSec && nowSec < endSec) {
					endsIn = endSec - nowSec;
					ago = nowSec - startSec;
				}
			} else if (TimeUtil.hasDay(e.days, day) && nowSec >= startSec) {
				endsIn = 86400 - nowSec + endSec;
				ago = nowSec - startSec;
			} else if (TimeUtil.hasDay(e.days, prev) && nowSec < endSec) {
				endsIn = endSec - nowSec;
				ago = 86400 - startSec + nowSec;
			}
			if (endsIn >= 0 && ago < bestAgo) {   // if two overlap, the one that started last wins
				bestAgo = ago;
				r.current = e;
				r.currentEndMs = nowMs + endsIn * 1000;
			}
		}

		long bestIn = Long.MAX_VALUE;
		for (int off = 0; off <= 7; off++) {
			int d = (day + off) % 7;
			for (ScheduleEntry e : entries) {
				if (!e.enabled || !TimeUtil.hasDay(e.days, d)) {
					continue;
				}
				long in = off * 86400L + e.startMin * 60L - nowSec;
				if (in > 0 && in < bestIn) {
					bestIn = in;
					r.next = e;
					r.nextStartMs = nowMs + in * 1000;
				}
			}
		}
		r.computedAt = nowMs;
		return r;
	}
}
