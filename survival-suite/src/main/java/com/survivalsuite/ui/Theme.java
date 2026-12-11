package com.survivalsuite.ui;

import com.survivalsuite.data.Store;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Colours and the rounded dark-grey panel used by every screen and HUD element. */
public final class Theme {
	public static final int[] ACCENTS = { 0xFF4FA3FF, 0xFF57D68D, 0xFFF5B041, 0xFFEC7063, 0xFFBB8FCE, 0xFF48C9B0, 0xFFF1948A, 0xFFE5E7E9 };
	public static final String[] ACCENT_NAMES = { "Blue", "Green", "Amber", "Red", "Purple", "Teal", "Pink", "White" };
	public static final int[] ENTRY_COLORS = { 0xFF4FA3FF, 0xFF57D68D, 0xFFF5B041, 0xFFEC7063, 0xFFBB8FCE,
			0xFF48C9B0, 0xFFF1948A, 0xFFE5E7E9, 0xFFAF7AC5, 0xFF85C1E9 };

	public static final int PANEL_BG = 0xD0141418;
	public static final int EDGE = 0x55FFFFFF;
	public static final int TEXT = 0xFFE6E6E6;
	public static final int MUTED = 0xFFA0A0A8;
	public static final int RED = 0xFFE05A5A;

	private static final int[] CORNER = { 3, 2, 1, 1 };

	private Theme() {
	}

	public static int accent() {
		return Store.settings.accent;
	}

	public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		panel(g, x, y, w, h, PANEL_BG);
	}

	/** Rounded rectangle from non-overlapping strips, with a thin light edge and an accent line on top. */
	public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg) {
		int r = CORNER.length;
		for (int i = 0; i < r; i++) {
			int in = CORNER[i];
			g.fill(x + in, y + i, x + w - in, y + i + 1, bg);
			g.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, bg);
		}
		g.fill(x, y + r, x + w, y + h - r, bg);

		g.fill(x + CORNER[0], y, x + w - CORNER[0], y + 1, EDGE);
		g.fill(x + CORNER[0], y + h - 1, x + w - CORNER[0], y + h, EDGE);
		for (int i = 1; i < r; i++) {
			int in = CORNER[i];
			g.fill(x + in, y + i, x + in + 1, y + i + 1, EDGE);
			g.fill(x + w - in - 1, y + i, x + w - in, y + i + 1, EDGE);
			g.fill(x + in, y + h - 1 - i, x + in + 1, y + h - i, EDGE);
			g.fill(x + w - in - 1, y + h - 1 - i, x + w - in, y + h - i, EDGE);
		}
		g.fill(x, y + r, x + 1, y + h - r, EDGE);
		g.fill(x + w - 1, y + r, x + w, y + h - r, EDGE);

		g.fill(x + 6, y + 1, x + w - 6, y + 2, accent());
	}

	public static void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, int color) {
		g.text(font, s, x, y, color, false);
	}

	public static String fit(Font font, String s, int maxWidth) {
		if (font.width(s) <= maxWidth) {
			return s;
		}
		String t = s;
		while (t.length() > 1 && font.width(t + "..") > maxWidth) {
			t = t.substring(0, t.length() - 1);
		}
		return t + "..";
	}

	public static int colorIndex(int[] palette, int color) {
		for (int i = 0; i < palette.length; i++) {
			if (palette[i] == color) {
				return i;
			}
		}
		return 0;
	}
}
