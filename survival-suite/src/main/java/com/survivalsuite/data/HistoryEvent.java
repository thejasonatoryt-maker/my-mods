package com.survivalsuite.data;

/** One line of reminder history. kind: FIRED, OVERDUE, MISSED, DISMISSED, SNOOZED. */
public class HistoryEvent {
	public long time;
	public String kind = "";
	public String title = "";

	public HistoryEvent() {
	}

	public HistoryEvent(long time, String kind, String title) {
		this.time = time;
		this.kind = kind;
		this.title = title;
	}
}
