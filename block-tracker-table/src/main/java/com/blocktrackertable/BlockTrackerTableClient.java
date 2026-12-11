package com.blocktrackertable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.natorlib.command.LibCommands;
import com.natorlib.input.LibKeys;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Block Tracker Table. Keybinds (change them in Options > Controls > Key Binds):
 * open settings, start, stop, freeze, show, hide, reset.
 * Commands: /btt start | stop | freeze | show | hide | reset | status | gui
 */
public class BlockTrackerTableClient implements ClientModInitializer {
	private static final String MOD_ID = "blocktrackertable";

	private static KeyMapping keyOpen;
	private static KeyMapping keyStart;
	private static KeyMapping keyStop;
	private static KeyMapping keyFreeze;
	private static KeyMapping keyShow;
	private static KeyMapping keyHide;
	private static KeyMapping keyReset;

	private static boolean openRequested = false;

	@Override
	public void onInitializeClient() {
		Tracker.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		keyOpen = key("open", LibKeys.J, category);
		keyStart = key("start", LibKeys.K, category);
		keyStop = key("stop", LibKeys.U, category);
		keyFreeze = key("freeze", LibKeys.I, category);
		keyShow = key("show", LibKeys.unbound(), category);   // N is now the Control Centre key
		keyHide = key("hide", LibKeys.M, category);
		keyReset = key("reset", LibKeys.Z, category);

		CounterHud.register();
		ClientTickEvents.END_CLIENT_TICK.register(BlockTrackerTableClient::onTick);

		Map<String, Supplier<String>> subs = new LinkedHashMap<>();
		subs.put("start", Tracker::start);
		subs.put("stop", Tracker::stop);
		subs.put("freeze", Tracker::toggleFreeze);
		subs.put("show", Tracker::show);
		subs.put("hide", Tracker::hide);
		subs.put("reset", Tracker::reset);
		subs.put("status", Tracker::status);
		subs.put("gui", () -> {
			openRequested = true;
			return "";
		});
		LibCommands.register("btt", Tracker::status, subs);
	}

	private static KeyMapping key(String name, int code, KeyMapping.Category category) {
		return LibKeys.register("key." + MOD_ID + "." + name, code, category);
	}

	private static void onTick(Minecraft mc) {
		Tracker.tick();

		while (keyStart.consumeClick()) {
			say(mc, Tracker.start());
		}
		while (keyStop.consumeClick()) {
			say(mc, Tracker.stop());
		}
		while (keyFreeze.consumeClick()) {
			say(mc, Tracker.toggleFreeze());
		}
		while (keyShow.consumeClick()) {
			say(mc, Tracker.show());
		}
		while (keyHide.consumeClick()) {
			say(mc, Tracker.hide());
		}
		while (keyReset.consumeClick()) {
			say(mc, Tracker.reset());
		}

		boolean wantOpen = openRequested;
		openRequested = false;
		while (keyOpen.consumeClick()) {
			wantOpen = true;
		}
		if (wantOpen && mc.player != null) {
			mc.gui.setScreen(new TrackerScreen());
		}
	}

	private static void say(Minecraft mc, String message) {
		if (mc.player != null && message != null && !message.isEmpty()) {
			mc.player.sendSystemMessage(Component.literal(message));
		}
	}
}
