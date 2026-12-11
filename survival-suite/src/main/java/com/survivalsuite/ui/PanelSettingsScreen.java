package com.survivalsuite.ui;

import com.survivalsuite.data.Settings;
import com.survivalsuite.data.Store;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** Position, size, opacity and visibility of the always-on schedule panel. */
public class PanelSettingsScreen extends BaseScreen {
	private static final int W = 250;
	private static final int H = 174;
	private static final String[] CORNERS = { "Top left", "Top right", "Bottom left", "Bottom right" };

	public PanelSettingsScreen(Screen parent) {
		super("Schedule panel", parent);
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
		Settings s = Store.settings;
		int y = y0 + 28;
		add("-", x0 + 170, y, 20, 18, b -> change(() -> s.panelX = Math.max(0, s.panelX - 4)));
		add("+", x0 + 194, y, 20, 18, b -> change(() -> s.panelX = Math.min(400, s.panelX + 4)));
		y += 22;
		add("-", x0 + 170, y, 20, 18, b -> change(() -> s.panelY = Math.max(0, s.panelY - 4)));
		add("+", x0 + 194, y, 20, 18, b -> change(() -> s.panelY = Math.min(300, s.panelY + 4)));
		y += 22;
		add("-", x0 + 170, y, 20, 18, b -> change(() -> s.panelWidth = Math.max(120, s.panelWidth - 10)));
		add("+", x0 + 194, y, 20, 18, b -> change(() -> s.panelWidth = Math.min(300, s.panelWidth + 10)));
		y += 22;
		add("-", x0 + 170, y, 20, 18, b -> change(() -> s.panelOpacity = Math.max(10, s.panelOpacity - 10)));
		add("+", x0 + 194, y, 20, 18, b -> change(() -> s.panelOpacity = Math.min(100, s.panelOpacity + 10)));

		add(s.panelVisible ? "Panel: shown" : "Panel: hidden", x0 + 10, y0 + 120, 110, 18, b -> change(() -> s.panelVisible = !s.panelVisible));
		add(s.panelMinimized ? "Minimised" : "Full size", x0 + 124, y0 + 120, 110, 18, b -> change(() -> s.panelMinimized = !s.panelMinimized));
		add("Corner: " + CORNERS[s.panelCorner], x0 + 10, y0 + 146, 150, 18, b -> change(() -> s.panelCorner = (s.panelCorner + 1) % 4));
		add("Done", x0 + 164, y0 + 146, 76, 18, b -> this.onClose());
	}

	private void change(Runnable r) {
		r.run();
		Store.markDirty();
		this.rebuildWidgets();
	}

	@Override
	protected void drawLabels(GuiGraphicsExtractor g) {
		Settings s = Store.settings;
		Theme.text(g, this.font, "SCHEDULE PANEL", x0 + 10, y0 + 8, Theme.accent());
		String[] names = { "Distance from side", "Distance from edge", "Width", "Opacity" };
		String[] values = { s.panelX + "", s.panelY + "", s.panelWidth + "", s.panelOpacity + "%" };
		for (int i = 0; i < 4; i++) {
			Theme.text(g, this.font, names[i], x0 + 10, y0 + 33 + i * 22, Theme.TEXT);
			Theme.text(g, this.font, values[i], x0 + 218, y0 + 33 + i * 22, Theme.MUTED);
		}
	}
}
