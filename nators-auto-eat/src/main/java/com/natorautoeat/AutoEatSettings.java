package com.natorautoeat;

import com.natorlib.api.BooleanSetting;
import com.natorlib.api.ButtonSetting;
import com.natorlib.api.KeybindSetting;
import com.natorlib.api.ModSettings;
import com.natorlib.api.NatorSettings;
import com.natorlib.api.NumberSetting;

import net.minecraft.client.Minecraft;

/**
 * Registers Nator's Auto Eat with the NatorLib Control Centre.
 *
 * Every setting here is bound to the getters and setters EatConfig already had, so the values are still
 * stored in config/natorautoeat.properties exactly as before, and the Control Centre and the mod's own
 * commands always show and change the same value.
 */
final class AutoEatSettings {
	private AutoEatSettings() {
	}

	static void register() {
		ModSettings mod = ModSettings.create("nators-auto-eat", "Nator's Auto Eat")
				.fromFabricMod("natorautoeat")
				.description("Automatic food management: eats for you when you get hungry.")
				.master(new BooleanSetting("enabled", "Auto Eat", EatConfig::enabled, v -> {
					EatConfig.setEnabled(v);
					if (!v) {
						EatLogic.abort(Minecraft.getInstance());
					}
				}, true).describe("Eat automatically when your food level drops to the level below."));

		mod.group("Hunger", g -> {
			g.add(NumberSetting.ofInt("hungerThreshold", "Eat at food level", EatConfig::threshold,
					EatConfig::setThreshold, 14, 2, 19, 1)
					.describe("Eats when your food level is this low or lower (20 is a full bar)."));
			g.add(new BooleanSetting("pauseWhileAttacking", "Pause while attacking",
					EatConfig::pauseWhileAttacking, EatConfig::setPauseWhileAttacking, true)
					.describe("Do not start eating while the attack button is held."));
		});

		mod.group("Custom foods", g -> {
			g.description("Hold the item in your main hand, then press a button.");
			g.add(new ButtonSetting("addHeld", "Add held item as food", "Add",
					() -> AutoEatClient.heldAction(EatConfig.EXTRA, true, "will now be eaten"))
					.describe("For custom foods that are not detected automatically."));
			g.add(new ButtonSetting("removeHeld", "Remove held item", "Remove",
					() -> AutoEatClient.heldAction(EatConfig.EXTRA, false, "removed from your food list"))
					.describe("Takes the held item off your added foods."));
			g.add(new ButtonSetting("avoidHeld", "Never eat held item", "Avoid",
					() -> AutoEatClient.heldAction(EatConfig.AVOID, true, "will never be eaten"))
					.describe("Keeps the held item from being eaten automatically."));
			g.add(new ButtonSetting("unavoidHeld", "Allow held item again", "Allow",
					() -> AutoEatClient.heldAction(EatConfig.AVOID, false, "can be eaten again"))
					.describe("Removes the held item from your avoided foods."));
		});

		mod.group("Controls", g -> g.add(new KeybindSetting("toggleKey", "Toggle key", AutoEatClient::toggleKey)
				.describe("Switches Auto Eat on or off. Change it in Options > Controls.")));

		NatorSettings.register(mod);
	}
}
