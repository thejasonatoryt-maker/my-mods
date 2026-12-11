package com.natorlib.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.natorlib.api.KeybindSetting;
import com.natorlib.api.ModSettings;
import com.natorlib.api.Setting;
import com.natorlib.command.LibCommands;
import com.natorlib.config.ConfigManager;
import com.natorlib.input.LibKeys;
import com.natorlib.registry.ModRegistry;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Starts the Control Centre: its keybinds (default Right Shift + N, both changeable in Options > Controls)
 * and the /natorlib menu command. Opening it only shows a screen; it sends nothing to any server.
 */
public final class ControlCentre {
	private static KeyMapping openKey;
	private static KeyMapping modifierKey;
	private static boolean openRequested = false;

	private ControlCentre() {
	}

	public static void init() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("natorlib", "main"));
		openKey = LibKeys.register("key.natorlib.open", LibKeys.N, category);
		// The modifier is its own key mapping: bind it to nothing and the Control Centre opens with the open key alone.
		modifierKey = LibKeys.register("key.natorlib.modifier", LibKeys.RSHIFT, category);

		ClientTickEvents.END_CLIENT_TICK.register(ControlCentre::onTick);

		Map<String, Supplier<String>> subs = new LinkedHashMap<>();
		subs.put("menu", () -> {
			openRequested = true;
			return "";
		});
		LibCommands.register("natorlib",
				() -> "NatorLib Control Centre: " + ModRegistry.all().size() + " mod(s) connected. Use /natorlib menu to open it.",
				subs);
	}

	public static void requestOpen() {
		openRequested = true;
	}

	private static void onTick(Minecraft mc) {
		boolean open = openRequested;
		openRequested = false;
		while (openKey.consumeClick()) {
			if (modifierKey.isUnbound() || modifierKey.isDown()) {
				open = true;
			}
		}
		if (open && mc.player != null && mc.gui.screen() == null) {
			mc.gui.setScreen(new ControlCentreScreen(null));
		}
	}

	/** The Global page: NatorLib's own appearance settings plus its two keybinds. */
	static List<Setting<?>> globalPage() {
		List<Setting<?>> list = new ArrayList<>(ConfigManager.globalSettings());
		list.add(new KeybindSetting("openKey", "Open key", () -> openKey)
				.describe("Opens this screen together with the modifier key. Change it in Options > Controls."));
		list.add(new KeybindSetting("modifierKey", "Modifier key", () -> modifierKey)
				.describe("Hold this with the open key. Set it to 'Not bound' to open with the open key alone."));
		return list;
	}

	/** Name of another registered keybind using the same key, or null. */
	static String conflictWith(KeybindSetting setting) {
		if (setting.isUnbound()) {
			return null;
		}
		List<KeybindSetting> all = new ArrayList<>();
		for (Setting<?> s : globalPage()) {
			if (s instanceof KeybindSetting k) {
				all.add(k);
			}
		}
		for (ModSettings m : ModRegistry.all()) {
			for (Setting<?> s : m.allSettings()) {
				if (s instanceof KeybindSetting k) {
					all.add(k);
				}
			}
		}
		String mine = setting.keyName();
		for (KeybindSetting other : all) {
			if (other != setting && other.mapping() != setting.mapping() && !other.isUnbound()
					&& other.keyName().equals(mine)) {
				return other.name();
			}
		}
		return null;
	}
}
