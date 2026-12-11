package com.natorautoeat;

import java.util.Set;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * What counts as food.
 *
 * Nothing here looks at item names or ids to decide "this is food". An item is food if it carries the
 * game's own food AND consumable data (the same data vanilla foods, other mods' foods and a server's
 * custom foods use), so custom food works without being listed anywhere.
 * For items that eat some other way, hold one and run /autoeat addheld.
 */
public final class FoodRules {
	/** Never eaten automatically (bad effects or worth saving). Skipped for renamed (custom) items. */
	private static final Set<String> DEFAULT_AVOID = Set.of(
			"rotten_flesh", "spider_eye", "pufferfish", "poisonous_potato", "chicken",
			"suspicious_stew", "golden_apple", "enchanted_golden_apple", "chorus_fruit", "ominous_bottle");

	private FoodRules() {
	}

	public static String idOf(ItemStack s) {
		String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
		return id.startsWith("minecraft:") ? id.substring(10) : id;
	}

	/** The key used in your lists: the item id, plus "|name" when the item has a custom name. */
	public static String keyOf(ItemStack s) {
		if (s.has(DataComponents.CUSTOM_NAME)) {
			return idOf(s) + "|" + s.getHoverName().getString();
		}
		return idOf(s);
	}

	public static boolean isEdible(ItemStack s) {
		if (s.isEmpty()) {
			return false;
		}
		String key = keyOf(s);
		if (EatConfig.contains(EatConfig.AVOID, key)) {
			return false;
		}
		if (EatConfig.contains(EatConfig.EXTRA, key)) {
			return true;
		}
		if (!s.has(DataComponents.CUSTOM_NAME) && DEFAULT_AVOID.contains(idOf(s))) {
			return false;
		}
		return s.has(DataComponents.FOOD) && s.has(DataComponents.CONSUMABLE);
	}

	public static int nutrition(ItemStack s) {
		var food = s.get(DataComponents.FOOD);
		return food == null ? 4 : food.nutrition();
	}

	public static float saturation(ItemStack s) {
		var food = s.get(DataComponents.FOOD);
		return food == null ? 2.0F : food.saturation();
	}
}
