package com.survivalsuite.data;

/** Saved in config/survivalsuite/settings.json. Missing values fall back to these defaults. */
public class Settings {
	public int accent = 0xFF4FA3FF;
	public boolean hour24 = true;
	public boolean sound = true;

	// reminders
	public boolean overdueShow = true;   // show reminders that came due while the game was closed
	public int snoozeMinutes = 5;

	// schedule panel
	public boolean panelVisible = true;
	public boolean panelMinimized = false;
	public int panelCorner = 1;          // 0 top-left, 1 top-right, 2 bottom-left, 3 bottom-right
	public int panelX = 8;               // distance from that corner's sides
	public int panelY = 8;
	public int panelWidth = 180;
	public int panelOpacity = 70;        // percent
}
