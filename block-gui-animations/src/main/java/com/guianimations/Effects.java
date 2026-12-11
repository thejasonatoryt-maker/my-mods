package com.guianimations;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The animations. Each one is drawn from just a time value t (0 = start, 1 = end) and a random seed,
 * using only filled rectangles, so there is nothing to load and nothing that can look different between
 * resource packs. Block ids and menu ids are written without the "minecraft:" prefix.
 */
public final class Effects {
	private Effects() {
	}

	public static void draw(String id, GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		switch (id) {
			case "crafting_table", "crafting" -> crafting(g, w, h, t, 205, 160, 90);
			case "crafter" -> crafting(g, w, h, t, 220, 70, 60);
			case "furnace" -> furnace(g, w, h, t, seed, 255, 120, 30, false);
			case "blast_furnace" -> furnace(g, w, h, t, seed, 255, 60, 20, false);
			case "smoker" -> furnace(g, w, h, t, seed, 255, 150, 60, true);
			case "anvil", "chipped_anvil", "damaged_anvil" -> anvil(g, w, h, t, seed);
			case "enchanting_table", "enchantment" -> enchant(g, w, h, t, seed);
			case "grindstone" -> grindstone(g, w, h, t, seed);
			case "smithing_table", "smithing" -> smithing(g, w, h, t, seed);
			case "stonecutter" -> stonecutter(g, w, h, t, seed);
			case "loom" -> loom(g, w, h, t, seed);
			case "cartography_table" -> paper(g, w, h, t, 222, 200, 150);
			case "lectern" -> paper(g, w, h, t, 245, 240, 225);
			case "brewing_stand" -> bubbles(g, w, h, t, seed, 120, 255, 160, 200, 120, 255);
			case "merchant" -> bubbles(g, w, h, t, seed, 60, 220, 110, 120, 255, 170);
			case "chest", "trapped_chest" -> lid(g, w, h, t, seed, 110, 70, 30);
			case "barrel" -> lid(g, w, h, t, seed, 140, 100, 55);
			case "ender_chest" -> lid(g, w, h, t, seed, 40, 12, 70);
			case "hopper", "dispenser", "dropper", "generic_3x3" -> falling(g, w, h, t, seed);
			case "beacon" -> beacon(g, w, h, t, seed);
			default -> {
				if (id.contains("shulker_box")) {
					lid(g, w, h, t, seed, 130, 90, 150);
				} else if (id.startsWith("generic_9x")) {
					lid(g, w, h, t, seed, 110, 70, 30);
				} else {
					glow(g, w, h, t);
				}
			}
		}
	}

	// ------------------------------------------------------------------ helpers

	private static float rnd(long seed, int i, int k) {
		long x = seed * 0x9E3779B97F4A7C15L + i * 0xBF58476D1CE4E5B9L + k * 0x94D049BB133111EBL;
		x ^= x >>> 31;
		x *= 0xBF58476D1CE4E5B9L;
		x ^= x >>> 29;
		x *= 0x94D049BB133111EBL;
		x ^= x >>> 32;
		return (x & 0xFFFFFFL) / (float) 0x1000000;
	}

	private static float ease(float t) {
		return t * t * (3f - 2f * t);
	}

	private static int c255(int v) {
		return Math.max(0, Math.min(255, v));
	}

	private static int col(float a, int r, int g, int b) {
		int alpha = c255((int) (a * 255f));
		return (alpha << 24) | (c255(r) << 16) | (c255(g) << 8) | c255(b);
	}

	private static void dot(GuiGraphicsExtractor g, int x, int y, int size, int color) {
		g.fill(x, y, x + size, y + size, color);
	}

	private static void outline(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
		g.fill(x0, y0, x1, y0 + 1, color);
		g.fill(x0, y1 - 1, x1, y1, color);
		g.fill(x0, y0 + 1, x0 + 1, y1 - 1, color);
		g.fill(x1 - 1, y0 + 1, x1, y1 - 1, color);
	}

	// ------------------------------------------------------------------ effects

	/** Soft light along the screen edges. Used for any GUI without its own animation. */
	private static void glow(GuiGraphicsExtractor g, int w, int h, float t) {
		for (int k = 0; k < 6; k++) {
			float a = (1f - t) * 0.35f * (1f - k / 6f);
			int c = col(a, 255, 255, 255);
			g.fill(0, k * 3, w, k * 3 + 3, c);
			g.fill(0, h - k * 3 - 3, w, h - k * 3, c);
			g.fill(k * 3, 0, k * 3 + 3, h, c);
			g.fill(w - k * 3 - 3, 0, w - k * 3, h, c);
		}
	}

	/** Crafting table / crafter: a 3x3 grid of squares pops out from the centre. */
	private static void crafting(GuiGraphicsExtractor g, int w, int h, float t, int r, int gr, int b) {
		int cx = w / 2;
		int cy = h / 2;
		float e = ease(Math.min(1f, t * 1.4f));
		int size = (int) (6 + 12 * e);
		int dist = (int) (e * 48);
		int color = col((1f - t) * 0.9f, r, gr, b);
		for (int row = -1; row <= 1; row++) {
			for (int c = -1; c <= 1; c++) {
				int x = cx + c * dist - size / 2;
				int y = cy + row * dist - size / 2;
				outline(g, x, y, x + size, y + size, color);
			}
		}
	}

	/** Furnace family: warm glow along the bottom and embers floating up. */
	private static void furnace(GuiGraphicsExtractor g, int w, int h, float t, long seed,
			int r, int gr, int b, boolean smoky) {
		int cx = w / 2;
		for (int k = 0; k < 8; k++) {
			float ga = (1f - t) * 0.30f * (1f - k / 8f);
			g.fill(0, h - (k + 1) * 6, w, h - k * 6, col(ga, r, gr - 40, 10));
		}
		for (int i = 0; i < 34; i++) {
			float rx = rnd(seed, i, 0);
			float ry = rnd(seed, i, 1);
			float rs = rnd(seed, i, 2);
			float speed = 0.5f + rs * 0.6f;
			int px = cx + (int) ((rx - 0.5f) * 170f + Math.sin(t * 6f + ry * 6f) * 6f);
			int py = h - (int) (t * h * speed * 0.9f) - (int) (ry * 20f);
			float a = (1f - t) * (0.5f + 0.5f * rs);
			int size = 1 + (int) (rs * 2.5f);
			dot(g, px, py, size, col(a, r, gr + (int) (rs * 110f), 30));
			if (smoky && i % 3 == 0) {
				dot(g, px + 2, py - 6, 2, col(a * 0.5f, 150, 150, 150));
			}
		}
	}

	/** Anvil: a block drops from the top, hits the middle, and sparks fly out. */
	private static void anvil(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		int cy = h / 2;
		if (t < 0.35f) {
			float fall = t / 0.35f;
			int y = (int) (-40 + fall * fall * (cy + 10));
			int c = col(0.9f, 70, 70, 78);
			g.fill(cx - 18, y, cx + 18, y + 10, c);
			g.fill(cx - 8, y + 10, cx + 8, y + 20, c);
			g.fill(cx - 14, y + 20, cx + 14, y + 26, c);
			return;
		}
		float it = (t - 0.35f) / 0.65f;
		int ring = (int) (10 + it * 150);
		int ix = cx - ring / 2;
		int iy = cy + 10 - ring / 2;
		outline(g, ix, iy, ix + ring, iy + ring, col((1f - it) * 0.8f, 255, 255, 255));
		for (int i = 0; i < 18; i++) {
			float ang = rnd(seed, i, 0) * 6.2832f;
			float dist = it * (30f + rnd(seed, i, 1) * 70f);
			int sx = cx + (int) (Math.cos(ang) * dist);
			int sy = cy + 10 + (int) (Math.sin(ang) * dist * 0.6f);
			dot(g, sx, sy, 2, col(1f - it, 255, 210, 90));
		}
	}

	/** Enchanting table: purple and blue sparkles swirl outward. */
	private static void enchant(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		int cy = h / 2;
		for (int i = 0; i < 26; i++) {
			float ang = rnd(seed, i, 0) * 6.2832f + t * 3.5f;
			float rad = 25f + t * 60f + rnd(seed, i, 1) * 20f;
			int px = cx + (int) (Math.cos(ang) * rad);
			int py = cy + (int) (Math.sin(ang) * rad * 0.7f);
			float twinkle = 0.5f + 0.5f * (float) Math.sin(t * 20f + i);
			boolean purple = i % 2 == 0;
			dot(g, px, py, 2 + i % 2,
					col((1f - t) * twinkle, purple ? 170 : 90, purple ? 90 : 200, 255));
		}
	}

	/** Grindstone: sparks spray sideways and fall. */
	private static void grindstone(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		int cy = h / 2;
		for (int i = 0; i < 24; i++) {
			boolean right = i % 2 == 0;
			float ang = (rnd(seed, i, 0) - 0.5f) * 0.9f;
			float dist = t * (60f + rnd(seed, i, 1) * 120f);
			int px = cx + (int) (Math.cos(ang) * dist * (right ? 1 : -1));
			int py = cy + 10 + (int) (Math.sin(ang) * dist + t * t * 60f);
			dot(g, px, py, 2, col(1f - t, 255, 230, 140));
		}
	}

	/** Smithing table: three hammer-blow flashes with sparks. */
	private static void smithing(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		int cy = h / 2;
		for (int beat = 0; beat < 3; beat++) {
			float at = 0.15f + beat * 0.25f;
			float d = Math.abs(t - at);
			if (d < 0.07f) {
				g.fill(0, 0, w, h, col((1f - d / 0.07f) * 0.30f, 255, 150, 40));
			}
			float it = (t - at) / 0.3f;
			if (it > 0f && it < 1f) {
				for (int i = 0; i < 8; i++) {
					float ang = rnd(seed, i + beat * 8, 0) * 6.2832f;
					float dist = it * (20f + rnd(seed, i + beat * 8, 1) * 50f);
					int sx = cx + (int) (Math.cos(ang) * dist);
					int sy = cy + 20 + (int) (Math.sin(ang) * dist * 0.6f);
					dot(g, sx, sy, 2, col(1f - it, 255, 190, 80));
				}
			}
		}
	}

	/** Stonecutter: saw lines sweep down the screen. */
	private static void stonecutter(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		for (int k = 0; k < 6; k++) {
			float lt = Math.max(0f, Math.min(1f, t * 1.6f - k * 0.08f));
			int y = (int) (lt * h);
			float a = (1f - t) * 0.5f;
			g.fill(0, y, w, y + 2, col(a, 190, 190, 195));
			for (int i = 0; i < 6; i++) {
				int px = (int) (rnd(seed, i + k * 6, 0) * w);
				dot(g, px, y + 3 + (int) (rnd(seed, i + k * 6, 1) * 8f), 1, col(a, 170, 170, 175));
			}
		}
	}

	/** Loom: coloured threads draw down the screen. */
	private static void loom(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int[][] palette = { { 220, 60, 60 }, { 240, 180, 50 }, { 80, 190, 90 }, { 70, 130, 230 }, { 170, 90, 220 }, { 240, 240, 240 } };
		float e = ease(Math.min(1f, t * 1.5f));
		for (int k = 0; k < 14; k++) {
			int x = (int) (w * (k + 0.5f) / 14f);
			int start = (int) (rnd(seed, k, 0) * h * 0.2f);
			int len = (int) (e * h * 0.6f);
			int[] c = palette[k % palette.length];
			g.fill(x, start, x + 1, start + len, col((1f - t) * 0.7f, c[0], c[1], c[2]));
		}
	}

	/** Cartography table / lectern: a sheet of paper unfolds in the middle. */
	private static void paper(GuiGraphicsExtractor g, int w, int h, float t, int r, int gr, int b) {
		int cx = w / 2;
		int cy = h / 2;
		float open = ease(Math.min(1f, t * 2f));
		int hw = (int) (open * 95);
		int hh = (int) (open * 62);
		float a = 1f - t;
		g.fill(cx - hw, cy - hh, cx + hw, cy + hh, col(a * 0.30f, r, gr, b));
		outline(g, cx - hw, cy - hh, cx + hw, cy + hh, col(a * 0.8f, r - 60, gr - 60, b - 60));
	}

	/** Brewing stand / villager trades: bubbles or sparkles rise from the middle. */
	private static void bubbles(GuiGraphicsExtractor g, int w, int h, float t, long seed,
			int r1, int g1, int b1, int r2, int g2, int b2) {
		int cx = w / 2;
		int cy = h / 2;
		for (int i = 0; i < 22; i++) {
			float rx = rnd(seed, i, 0);
			float ry = rnd(seed, i, 1);
			float rs = rnd(seed, i, 2);
			int px = cx + (int) ((rx - 0.5f) * 80f + Math.sin(t * 8f + i) * 3f);
			int py = cy + 50 - (int) (t * (70f + rs * 60f)) - (int) (ry * 20f);
			boolean first = i % 2 == 0;
			dot(g, px, py, 2 + (int) (rs * 2f),
					col(1f - t, first ? r1 : r2, first ? g1 : g2, first ? b1 : b2));
		}
	}

	/** Chests, barrels, shulker boxes, ender chests: two dark bars slide apart like a lid opening. */
	private static void lid(GuiGraphicsExtractor g, int w, int h, float t, long seed, int r, int gr, int b) {
		int cx = w / 2;
		int cy = h / 2;
		float e = ease(Math.min(1f, t * 1.6f));
		int bar = (int) ((1f - e) * (h / 2));
		int c = col(0.6f * (1f - t * 0.7f), r, gr, b);
		g.fill(0, 0, w, bar, c);
		g.fill(0, h - bar, w, h, c);
		for (int i = 0; i < 16; i++) {
			int px = cx + (int) ((rnd(seed, i, 0) - 0.5f) * 140f);
			int py = cy + (int) ((rnd(seed, i, 1) - 0.5f) * 80f) - (int) (t * 30f);
			dot(g, px, py, 2, col((1f - t) * 0.7f, r + 90, gr + 90, b + 90));
		}
	}

	/** Hopper / dispenser / dropper: little items fall from the top. */
	private static void falling(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		for (int i = 0; i < 14; i++) {
			float rs = rnd(seed, i, 2);
			int px = cx + (int) ((rnd(seed, i, 0) - 0.5f) * 120f);
			int py = -10 + (int) (t * (h + 20) * (0.6f + rs * 0.6f));
			dot(g, px, py, 3, col(1f - t * 0.6f, 200, 200, 210));
		}
	}

	/** Beacon: a bright beam shoots up the middle with sparkles. */
	private static void beacon(GuiGraphicsExtractor g, int w, int h, float t, long seed) {
		int cx = w / 2;
		int bw = (int) (6 + 10 * Math.sin(t * 3.1416f));
		g.fill(cx - bw / 2, 0, cx + bw / 2, h, col((1f - t) * 0.45f, 120, 255, 255));
		g.fill(cx - 1, 0, cx + 1, h, col((1f - t) * 0.8f, 255, 255, 255));
		for (int i = 0; i < 16; i++) {
			int px = cx + (int) ((rnd(seed, i, 0) - 0.5f) * 40f);
			int py = h - (int) (t * h * (0.6f + rnd(seed, i, 1) * 0.6f));
			dot(g, px, py, 2, col(1f - t, 160, 255, 255));
		}
	}
}
