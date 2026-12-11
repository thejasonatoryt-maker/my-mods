package com.natorlib.gui;

import com.natorlib.config.ConfigManager;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Colours and the rounded translucent panel of the Control Centre. */
final class CCTheme {
	static final int TEXT = 0xFFE6E6E6;
	static final int MUTED = 0xFFA0A0A8;
	static final int RED = 0xFFE05A5A;
	static final int EDGE = 0x55FFFFFF;

	private static final int[] CORNER = { 3, 2, 1, 1 };

	private CCTheme() {
	}

	static int accent() {
		return ConfigManager.ACCENTS[ConfigManager.accentIndex()];
	}

	static int withAlpha(int color, int alpha) {
		return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0xFFFFFF);
	}

	/** Panel colour: the opacity setting times the fade-in factor (0 to 1). */
	static int panelBg(float fade) {
		return withAlpha(0x15151A, (int) (0xE0 * ConfigManager.opacity() / 100f * fade));
	}

	static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg) {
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

	static void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, int color) {
		g.text(font, s, x, y, color, false);
	}

	static String fit(Font font, String s, int maxWidth) {
		if (font.width(s) <= maxWidth) {
			return s;
		}
		String t = s;
		while (t.length() > 1 && font.width(t + "..") > maxWidth) {
			t = t.substring(0, t.length() - 1);
		}
		return t + "..";
	}
}
