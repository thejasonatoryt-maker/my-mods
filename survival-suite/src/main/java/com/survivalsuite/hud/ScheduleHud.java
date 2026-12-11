package com.survivalsuite.hud;

import java.time.LocalDateTime;

import com.survivalsuite.data.ScheduleEntry;
import com.survivalsuite.data.Settings;
import com.survivalsuite.data.Store;
import com.survivalsuite.logic.ScheduleLogic;
import com.survivalsuite.logic.TimeUtil;
import com.survivalsuite.ui.Theme;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * The always-visible schedule panel. The schedule is recalculated from the real-world clock about once
 * a second (or the moment the current slot ends), and the countdowns are worked out from absolute
 * times every frame, so they stay correct and smooth.
 */
public final class ScheduleHud {
	private static ScheduleLogic.Result cache;

	private ScheduleHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("survivalsuite", "schedule"),
				ScheduleHud::render);
	}

	private static void render(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		Settings s = Store.settings;
		if (!s.panelVisible || mc.player == null) {
			return;
		}
		long nowMs = System.currentTimeMillis();
		if (cache == null || nowMs - cache.computedAt >= 1000
				|| (cache.current != null && nowMs >= cache.currentEndMs)
				|| (cache.next != null && nowMs >= cache.nextStartMs)) {
			cache = ScheduleLogic.evaluate(Store.entries, LocalDateTime.now());
		}
		ScheduleLogic.Result r = cache;
		Font font = mc.font;
		boolean h24 = s.hour24;

		String l1;
		String l2;
		String l3 = "";
		String l4 = "";
		int dot = Theme.MUTED;
		if (r.current != null) {
			ScheduleEntry c = r.current;
			dot = c.color;
			l1 = c.name;
			l2 = TimeUtil.format(c.startMin, h24) + " - " + TimeUtil.format(c.endMin, h24)
					+ "   ends in " + TimeUtil.duration((r.currentEndMs - nowMs) / 1000);
		} else if (!Store.entries.isEmpty()) {
			l1 = "Free time";
			l2 = "Nothing scheduled right now";
		} else {
			l1 = "No schedule yet";
			l2 = "Open Survival Suite to add one";
		}
		if (r.next != null) {
			l3 = "Next: " + r.next.name;
			l4 = TimeUtil.format(r.next.startMin, h24) + "   in " + TimeUtil.duration((r.nextStartMs - nowMs) / 1000);
		}

		int w = s.panelWidth;
		int h = s.panelMinimized ? 20 : (l3.isEmpty() ? 38 : 62);
		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();
		int x = (s.panelCorner % 2 == 0) ? s.panelX : sw - w - s.panelX;
		int y = (s.panelCorner < 2) ? s.panelY : sh - h - s.panelY;
		int bg = ((s.panelOpacity * 255 / 100) << 24) | 0x141418;
		Theme.panel(g, x, y, w, h, bg);

		int textW = w - 20;
		if (s.panelMinimized) {
			String line = r.current != null
					? r.current.name + "  " + TimeUtil.duration((r.currentEndMs - nowMs) / 1000)
					: (r.next != null ? "Next: " + r.next.name + "  " + TimeUtil.duration((r.nextStartMs - nowMs) / 1000)
							: l1);
			g.fill(x + 6, y + 8, x + 11, y + 13, dot);
			Theme.text(g, font, Theme.fit(font, line, w - 24), x + 14, y + 6, Theme.TEXT);
			return;
		}
		Theme.text(g, font, "SCHEDULE", x + 6, y + 5, Theme.accent());
		g.fill(x + 6, y + 19, x + 11, y + 24, dot);
		Theme.text(g, font, Theme.fit(font, l1, textW), x + 14, y + 17, Theme.TEXT);
		Theme.text(g, font, Theme.fit(font, l2, textW), x + 14, y + 28, Theme.MUTED);
		if (!l3.isEmpty()) {
			Theme.text(g, font, Theme.fit(font, l3, textW), x + 14, y + 40, Theme.TEXT);
			Theme.text(g, font, Theme.fit(font, l4, textW), x + 14, y + 51, Theme.MUTED);
		}
	}
}
