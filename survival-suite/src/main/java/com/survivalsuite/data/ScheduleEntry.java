package com.survivalsuite.data;

import java.util.UUID;

/** One slot in the daily timetable. Times are minutes since midnight in your computer's local time. */
public class ScheduleEntry {
	public String id = UUID.randomUUID().toString();
	public String name = "New activity";
	public int startMin = 9 * 60;
	public int endMin = 10 * 60;          // an end at or before the start means "runs past midnight"
	public String description = "";
	public int color = 0xFF4FA3FF;
	public boolean reminder = false;
	public int reminderLeadMin = 5;       // 0 = at the start
	public int days = 0x7F;               // bit 0 = Monday ... bit 6 = Sunday
	public boolean enabled = true;
	public String lastReminderKey = "";   // date (of the start) the start reminder already ran for

	public ScheduleEntry copy() {
		ScheduleEntry c = new ScheduleEntry();
		c.name = name + " (copy)";
		c.startMin = startMin;
		c.endMin = endMin;
		c.description = description;
		c.color = color;
		c.reminder = reminder;
		c.reminderLeadMin = reminderLeadMin;
		c.days = days;
		c.enabled = enabled;
		return c;
	}
}
