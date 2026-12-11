package com.survivalsuite.data;

import java.util.UUID;

/** A one-time or recurring reminder. Real-world local time. */
public class Reminder {
	public String id = UUID.randomUUID().toString();
	public String title = "New reminder";
	public String description = "";
	public int timeMin = 12 * 60;
	public boolean recurring = true;
	public int days = 0x7F;               // recurring: bit 0 = Monday ... bit 6 = Sunday
	public String date = "";              // one-time: yyyy-MM-dd
	public boolean sound = true;
	public boolean enabled = true;
	public String lastFiredDate = "";     // recurring: date it last fired, so it only fires once a day
	public long snoozedUntil = 0;         // epoch millis, 0 = not snoozed

	public Reminder copy() {
		Reminder c = new Reminder();
		c.title = title + " (copy)";
		c.description = description;
		c.timeMin = timeMin;
		c.recurring = recurring;
		c.days = days;
		c.date = date;
		c.sound = sound;
		c.enabled = enabled;
		return c;
	}
}
