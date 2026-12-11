package com.survivalsuite.hud;

import java.util.List;

import com.survivalsuite.SurvivalSuiteClient;
import com.survivalsuite.logic.ReminderEngine;
import com.survivalsuite.ui.Theme;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** The on-screen notice for reminders and schedule starts: slides in at the top centre. */
public final class ToastHud {
	private static final int W = 250;
	private static final int H = 48;

	private ToastHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("survivalsuite", "toast"),
				ToastHud::render);
	}

	private static void render(GuiGraphicsExtractor g) {
		List<ReminderEngine.Notice> list = ReminderEngine.notices;
		Minecraft mc = Minecraft.getInstance();
		if (list.isEmpty() || mc.player == null) {
			return;
		}
		ReminderEngine.Notice n = list.get(0);
		Font font = mc.font;

		float t = Math.min(1f, (System.currentTimeMillis() - n.shownAt) / 300f);
		float e = t * t * (3f - 2f * t);
		int x = (mc.getWindow().getGuiScaledWidth() - W) / 2;
		int y = 6 - (int) ((1f - e) * (H + 6));

		Theme.panel(g, x, y, W, H, 0xE0141418);
		g.fill(x + 5, y + 5, x + 8, y + H - 5, n.color);

		String title = (n.overdue ? "(overdue) " : "") + n.title;
		Theme.text(g, font, Theme.fit(font, title, W - 24), x + 14, y + 6, Theme.TEXT);
		if (!n.description.isEmpty()) {
			Theme.text(g, font, Theme.fit(font, n.description, W - 24), x + 14, y + 18, Theme.MUTED);
		}
		if (n.reminderId != null) {
			String hint = "Dismiss: " + SurvivalSuiteClient.keyName(SurvivalSuiteClient.keyDismiss)
					+ "   Snooze: " + SurvivalSuiteClient.keyName(SurvivalSuiteClient.keySnooze);
			Theme.text(g, font, Theme.fit(font, hint, W - 24), x + 14, y + 33, Theme.accent());
		}
		if (list.size() > 1) {
			String more = "+" + (list.size() - 1) + " more";
			Theme.text(g, font, more, x + W - 8 - font.width(more), y + 6, Theme.MUTED);
		}
	}
}
