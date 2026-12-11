package com.natorautoeat;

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
import net.minecraft.world.item.ItemStack;

/**
 * Nator's Auto Eat.
 * Keybind (Options > Controls): Toggle Auto Eat (unbound until you set it).
 * Commands: /autoeat  toggle | hunger_up | hunger_down | addheld | removeheld | avoidheld | unavoidheld | list
 */
public class AutoEatClient implements ClientModInitializer {
	private static final String MOD_ID = "natorautoeat";

	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		toggleKey = LibKeys.register("key." + MOD_ID + ".toggle", LibKeys.unbound(), category);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (toggleKey.consumeClick()) {
				say(mc, toggle());
			}
			EatLogic.tick(mc);
		});

		Map<String, Supplier<String>> subs = new LinkedHashMap<>();
		subs.put("toggle", AutoEatClient::toggle);
		subs.put("hunger_up", () -> {
			EatConfig.setThreshold(EatConfig.threshold() + 2);
			return status();
		});
		subs.put("hunger_down", () -> {
			EatConfig.setThreshold(EatConfig.threshold() - 2);
			return status();
		});
		subs.put("addheld", () -> changeHeld(EatConfig.EXTRA, true, "will now be eaten"));
		subs.put("removeheld", () -> changeHeld(EatConfig.EXTRA, false, "removed from your food list"));
		subs.put("avoidheld", () -> changeHeld(EatConfig.AVOID, true, "will never be eaten"));
		subs.put("unavoidheld", () -> changeHeld(EatConfig.AVOID, false, "can be eaten again"));
		subs.put("list", () -> "Auto Eat | added foods: " + EatConfig.list(EatConfig.EXTRA)
				+ " | avoided foods: " + EatConfig.list(EatConfig.AVOID));
		LibCommands.register("autoeat", AutoEatClient::status, subs);

		AutoEatSettings.register();   // shows up in the NatorLib Control Centre
	}

	/** The toggle keybind, for the Control Centre's keybind row. */
	static KeyMapping toggleKey() {
		return toggleKey;
	}

	/** Runs an "add / avoid the held item" action and prints the result in chat. */
	static void heldAction(String list, boolean add, String message) {
		Minecraft mc = Minecraft.getInstance();
		say(mc, changeHeld(list, add, message));
	}

	static String toggle() {
		EatConfig.setEnabled(!EatConfig.enabled());
		EatLogic.abort(Minecraft.getInstance());
		return status();
	}

	private static String status() {
		int level = EatConfig.threshold();
		return "Auto Eat: " + (EatConfig.enabled() ? "ON" : "OFF")
				+ " | eats at food level " + level + " or lower (" + (level / 2.0) + " drumsticks of 10)";
	}

	/** Adds or removes the item in your main hand to one of the two lists. */
	static String changeHeld(String list, boolean add, String message) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return "";
		}
		ItemStack held = mc.player.getMainHandItem();
		if (held.isEmpty()) {
			return "Auto Eat: hold the item in your main hand first.";
		}
		String key = FoodRules.keyOf(held);
		if (add) {
			EatConfig.add(list, key);
			// a food can't be on both lists
			EatConfig.remove(list.equals(EatConfig.EXTRA) ? EatConfig.AVOID : EatConfig.EXTRA, key);
		} else {
			EatConfig.remove(list, key);
		}
		return "Auto Eat: " + key + " " + message + ".";
	}

	static void say(Minecraft mc, String message) {
		if (mc.player != null && message != null && !message.isEmpty()) {
			mc.player.sendSystemMessage(Component.literal(message));
		}
	}
}
