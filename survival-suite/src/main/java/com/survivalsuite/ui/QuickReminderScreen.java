package com.survivalsuite.ui;

import java.time.LocalDateTime;

import com.survivalsuite.data.Reminder;
import com.survivalsuite.data.Store;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

/** One-time reminder in N minutes: type what and how long, press Create. */
public class QuickReminderScreen extends BaseScreen {
	private static final int W = 250;
	private static final int H = 120;

	private EditBox titleBox;
	private EditBox minutesBox;
	private boolean bad = false;

	public QuickReminderScreen() {
		super("Quick reminder", null);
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
		titleBox = box(x0 + 10, y0 + 34, W - 20, 60, "Reminder", s -> {
		});
		minutesBox = box(x0 + 10, y0 + 68, 56, 5, "10", s -> bad = false);
		add("Create", x0 + 10, y0 + 94, 110, 18, b -> create());
		add("Cancel", x0 + 130, y0 + 94, 110, 18, b -> this.onClose());
	}

	private void create() {
		int minutes;
		try {
			minutes = Integer.parseInt(minutesBox.getValue().trim());
		} catch (NumberFormatException e) {
			minutes = -1;
		}
		if (minutes < 1 || minutes > 10080) {
			bad = true;
			return;
		}
		LocalDateTime target = LocalDateTime.now().plusMinutes(minutes);
		Reminder r = new Reminder();
		r.title = titleBox.getValue().isBlank() ? "Reminder" : titleBox.getValue().trim();
		r.recurring = false;
		r.date = target.toLocalDate().toString();
		r.timeMin = target.getHour() * 60 + target.getMinute();
		Store.reminders.add(r);
		Store.markDirty();
		this.onClose();
	}

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		Theme.text(g, this.font, "QUICK REMINDER", x0 + 10, y0 + 8, Theme.accent());
		Theme.text(g, this.font, "What should I remind you about?", x0 + 10, y0 + 24, Theme.MUTED);
		Theme.text(g, this.font, bad ? "Enter minutes from 1 to 10080" : "minutes from now", x0 + 72, y0 + 73,
				bad ? Theme.RED : Theme.MUTED);
	}
}
