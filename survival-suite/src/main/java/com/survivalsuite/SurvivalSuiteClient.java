package com.survivalsuite;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.natorlib.command.LibCommands;
import com.natorlib.input.LibKeys;
import com.survivalsuite.data.Store;
import com.survivalsuite.hud.ScheduleHud;
import com.survivalsuite.hud.ToastHud;
import com.survivalsuite.logic.ReminderEngine;
import com.survivalsuite.logic.ScheduleLogic;
import com.survivalsuite.logic.TimeUtil;
import com.survivalsuite.ui.QuickReminderScreen;
import com.survivalsuite.ui.ScheduleScreen;
import com.survivalsuite.ui.SuiteScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Survival Suite, stage 1: main menu, Daily Schedule and Reminders.
 *
 * Keybinds (Options > Controls > Key Binds > "Survival Suite"):
 *   O open menu, B dismiss notice, H snooze reminder; schedule editor, panel toggle and quick reminder
 *   are unbound until you set them.
 * Commands: /suite menu | schedule | quick | panel | status
 */
public class SurvivalSuiteClient implements ClientModInitializer {
	private static final String MOD_ID = "survivalsuite";

	public static KeyMapping keyMenu;
	public static KeyMapping keySchedule;
	public static KeyMapping keyPanel;
	public static KeyMapping keyQuick;
	public static KeyMapping keyDismiss;
	public static KeyMapping keySnooze;

	private static boolean openMenu = false;
	private static boolean openSchedule = false;
	private static boolean openQuick = false;

	@Override
	public void onInitializeClient() {
		Store.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		keyMenu = LibKeys.register("key.survivalsuite.menu", LibKeys.O, category);
		keySchedule = LibKeys.register("key.survivalsuite.schedule", LibKeys.unbound(), category);
		keyPanel = LibKeys.register("key.survivalsuite.panel", LibKeys.unbound(), category);
		keyQuick = LibKeys.register("key.survivalsuite.quick", LibKeys.unbound(), category);
		keyDismiss = LibKeys.register("key.survivalsuite.dismiss", LibKeys.B, category);
		keySnooze = LibKeys.register("key.survivalsuite.snooze", LibKeys.H, category);

		ScheduleHud.register();
		ToastHud.register();
		ClientTickEvents.END_CLIENT_TICK.register(SurvivalSuiteClient::onTick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Store.flush());

		Map<String, Supplier<String>> subs = new LinkedHashMap<>();
		subs.put("menu", () -> {
			openMenu = true;
			return "";
		});
		subs.put("schedule", () -> {
			openSchedule = true;
			return "";
		});
		subs.put("quick", () -> {
			openQuick = true;
			return "";
		});
		subs.put("panel", () -> {
			Store.settings.panelVisible = !Store.settings.panelVisible;
			Store.markDirty();
			return "Survival Suite: schedule panel " + (Store.settings.panelVisible ? "shown" : "hidden");
		});
		subs.put("status", SurvivalSuiteClient::status);
		LibCommands.register("suite", SurvivalSuiteClient::status, subs);
	}

	private static void onTick(Minecraft mc) {
		ReminderEngine.tick(mc);
		Store.flushIfDue();

		while (keyMenu.consumeClick()) {
			openMenu = true;
		}
		while (keySchedule.consumeClick()) {
			openSchedule = true;
		}
		while (keyQuick.consumeClick()) {
			openQuick = true;
		}
		while (keyPanel.consumeClick()) {
			Store.settings.panelVisible = !Store.settings.panelVisible;
			Store.markDirty();
		}
		while (keyDismiss.consumeClick()) {
			ReminderEngine.dismissTop();
		}
		while (keySnooze.consumeClick()) {
			ReminderEngine.snoozeTop();
		}

		if (mc.player != null && mc.gui.screen() == null) {
			if (openMenu) {
				mc.gui.setScreen(new SuiteScreen());
			} else if (openSchedule) {
				mc.gui.setScreen(new ScheduleScreen(null));
			} else if (openQuick) {
				mc.gui.setScreen(new QuickReminderScreen());
			}
		}
		openMenu = false;
		openSchedule = false;
		openQuick = false;
	}

	/** The key's current name for on-screen hints ("B", "Not bound", ...). */
	public static String keyName(KeyMapping key) {
		return key == null ? "?" : key.getTranslatedKeyMessage().getString();
	}

	private static String status() {
		boolean h24 = Store.settings.hour24;
		LocalDateTime now = LocalDateTime.now();
		ScheduleLogic.Result r = ScheduleLogic.evaluate(Store.entries, now);
		String current = r.current != null
				? r.current.name + " (ends in " + TimeUtil.duration((r.currentEndMs - r.computedAt) / 1000) + ")"
				: "nothing scheduled";
		String next = r.next != null
				? r.next.name + " at " + TimeUtil.format(r.next.startMin, h24) + " (in "
						+ TimeUtil.duration((r.nextStartMs - r.computedAt) / 1000) + ")"
				: "nothing";
		return "Survival Suite | Now: " + current + " | Next: " + next;
	}
}
