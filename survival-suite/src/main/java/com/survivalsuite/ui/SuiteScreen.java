package com.survivalsuite.ui;

import java.time.LocalDateTime;

import com.survivalsuite.data.Store;
import com.survivalsuite.logic.ScheduleLogic;
import com.survivalsuite.logic.TimeUtil;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;

/** The main menu: six module tiles, with the two finished ones (Schedule, Reminders) clickable. */
public class SuiteScreen extends BaseScreen {
	private static final int W = 310;
	private static final int H = 196;

	public SuiteScreen() {
		super("Survival Suite", null);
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
		String[] names = { "Advanced HUD", "Inventory", "Chest Memory", "Potion Optimiser", "Daily Schedule", "Reminders" };
		for (int i = 0; i < 6; i++) {
			int x = x0 + 10 + (i % 2) * 150;
			int y = y0 + 48 + (i / 2) * 32;
			final int index = i;
			Button b = add(i >= 4 ? names[i] : names[i] + "  (next stage)", x, y, 140, 26, btn -> {
				if (index == 4) {
					this.minecraft.gui.setScreen(new ScheduleScreen(this));
				} else if (index == 5) {
					this.minecraft.gui.setScreen(new ReminderScreen(this));
				}
			});
			b.active = i >= 4;   // the other four modules are built in later stages
		}

		int by = y0 + 168;
		add("Accent: " + Theme.ACCENT_NAMES[Theme.colorIndex(Theme.ACCENTS, Store.settings.accent)],
				x0 + 10, by, 100, 20, b -> {
					int next = (Theme.colorIndex(Theme.ACCENTS, Store.settings.accent) + 1) % Theme.ACCENTS.length;
					Store.settings.accent = Theme.ACCENTS[next];
					Store.markDirty();
					this.rebuildWidgets();
				});
		add(Store.settings.hour24 ? "24-hour" : "12-hour", x0 + 114, by, 70, 20, b -> {
			Store.settings.hour24 = !Store.settings.hour24;
			Store.markDirty();
			this.rebuildWidgets();
		});
		add(Store.settings.sound ? "Sound: ON" : "Sound: OFF", x0 + 188, by, 62, 20, b -> {
			Store.settings.sound = !Store.settings.sound;
			Store.markDirty();
			this.rebuildWidgets();
		});
		add("Close", x0 + 254, by, 46, 20, b -> this.onClose());
	}

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		Theme.text(g, this.font, "SURVIVAL SUITE", x0 + 10, y0 + 8, Theme.accent());
		Theme.text(g, this.font, "Stage 1: Schedule and Reminders", x0 + 10, y0 + 20, Theme.MUTED);

		LocalDateTime now = LocalDateTime.now();
		ScheduleLogic.Result r = ScheduleLogic.evaluate(Store.entries, now);
		String line;
		if (r.current != null) {
			line = "Now: " + r.current.name + " (ends in "
					+ TimeUtil.duration((r.currentEndMs - r.computedAt) / 1000) + ")";
		} else if (r.next != null) {
			line = "Free now. Next: " + r.next.name + " in " + TimeUtil.duration((r.nextStartMs - r.computedAt) / 1000);
		} else {
			line = "No schedule yet. Open Daily Schedule to add one.";
		}
		Theme.text(g, this.font, Theme.fit(this.font, line, W - 20), x0 + 10, y0 + 34, Theme.TEXT);
	}
}
