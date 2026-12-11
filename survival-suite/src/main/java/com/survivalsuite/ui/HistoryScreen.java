package com.survivalsuite.ui;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.survivalsuite.data.HistoryEvent;
import com.survivalsuite.data.Store;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** The last reminder events, newest first. */
public class HistoryScreen extends BaseScreen {
	private static final int W = 360;
	private static final int H = 190;
	private static final int LINES = 11;
	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("MMM d  HH:mm");

	public HistoryScreen(Screen parent) {
		super("Reminder history", parent);
	}

	@Override
	protected int panelW() {
		return W;
	}

	@Override
	protected int panelH() {
		return H;
	}

	@Override
	protected void init() {
		computeOrigin();
		add("Clear history", x0 + 10, y0 + 164, 110, 18, b -> {
			Store.history.clear();
			Store.markDirty();
		});
		add("Back", x0 + W - 70, y0 + 164, 60, 18, b -> this.onClose());
	}

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		Theme.text(g, this.font, "REMINDER HISTORY", x0 + 10, y0 + 8, Theme.accent());
		List<HistoryEvent> list = Store.history;
		if (list.isEmpty()) {
			Theme.text(g, this.font, "Nothing has fired yet.", x0 + 10, y0 + 30, Theme.MUTED);
			return;
		}
		int shown = 0;
		for (int i = list.size() - 1; i >= 0 && shown < LINES; i--, shown++) {
			HistoryEvent e = list.get(i);
			LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(e.time), ZoneId.systemDefault());
			int y = y0 + 24 + shown * 12;
			Theme.text(g, this.font, t.format(FORMAT), x0 + 10, y, Theme.MUTED);
			int color = switch (e.kind) {
				case "MISSED" -> Theme.RED;
				case "OVERDUE", "SNOOZED" -> 0xFFF5B041;
				default -> Theme.TEXT;
			};
			Theme.text(g, this.font, e.kind, x0 + 96, y, color);
			Theme.text(g, this.font, Theme.fit(this.font, e.title, W - 190), x0 + 160, y, Theme.TEXT);
		}
	}
}
