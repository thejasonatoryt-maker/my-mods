package com.natorautoeat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.natorlib.inventory.Hotbars;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The eating itself.
 *
 * When your food level is at or below the threshold, it picks food from your hotbar or offhand,
 * switches to it, holds the "use" button until you have finished eating, then switches back.
 * It only ever uses normal client actions (select a slot, hold use). It waits if you are in a menu,
 * already using an item, or holding attack, and it gives up on an item that does not raise your
 * hunger twice in a row (for 2 minutes), so it can never get stuck eating the same thing.
 */
public final class EatLogic {
	private record Candidate(int slot, String key, int nutrition, float saturation) {
	}

	private static boolean eating = false;
	private static int ticks = 0;
	private static int cooldown = 0;
	private static boolean sawUsing = false;
	private static int originalSlot = -1;
	private static InteractionHand hand = InteractionHand.MAIN_HAND;

	// checks that an item actually fed you
	private static String verifyKey = null;
	private static int levelBefore = 0;
	private static final Map<String, Integer> failures = new HashMap<>();
	private static final Map<String, Long> ignoreUntil = new HashMap<>();

	private static long lastWarn = 0;

	private EatLogic() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || mc.gameMode == null
				|| !p.isAlive() || p.isSpectator() || p.isCreative() || mc.gui.screen() != null) {
			abort(mc);
			return;
		}
		if (eating) {
			eatTick(mc, p);
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		verify(p);

		if (!EatConfig.enabled()) {
			return;
		}
		int level = p.getFoodData().getFoodLevel();
		if (level > EatConfig.threshold()) {
			return;
		}
		if (p.isUsingItem() || mc.options.keyUse.isDown()) {
			return;
		}
		if (EatConfig.pauseWhileAttacking() && mc.options.keyAttack.isDown()) {
			return;
		}
		start(mc, p, level);
	}

	/** Stop eating right now (used when switching the mod off or a screen opens). */
	public static void abort(Minecraft mc) {
		if (eating) {
			mc.options.keyUse.setDown(false);
			restore(mc);
			eating = false;
		}
	}

	// ------------------------------------------------------------------ steps

	private static void start(Minecraft mc, LocalPlayer p, int level) {
		Inventory inv = p.getInventory();
		long now = System.currentTimeMillis();
		List<Candidate> list = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			addCandidate(list, i, inv.getItem(i), now);
		}
		addCandidate(list, -1, p.getOffhandItem(), now);

		Candidate best = choose(list, 20 - level);
		if (best == null) {
			warn(p);
			cooldown = 60;
			return;
		}

		levelBefore = level;
		verifyKey = best.key();
		ticks = 0;
		sawUsing = false;
		if (best.slot() == -1) {
			hand = InteractionHand.OFF_HAND;
			originalSlot = -1;
		} else {
			hand = InteractionHand.MAIN_HAND;
			originalSlot = inv.getSelectedSlot();
			Hotbars.select(mc, best.slot());
		}
		mc.options.keyUse.setDown(true);
		mc.gameMode.useItem(p, hand);
		eating = true;
	}

	private static void eatTick(Minecraft mc, LocalPlayer p) {
		ticks++;
		mc.options.keyUse.setDown(true);   // keep "use" held until the food is finished
		if (p.isUsingItem()) {
			sawUsing = true;
		}
		boolean done = sawUsing ? !p.isUsingItem() : ticks >= 5;   // no animation = instant item
		if (done || ticks > 120) {
			mc.options.keyUse.setDown(false);
			restore(mc);
			eating = false;
			cooldown = 10;
		}
	}

	private static void restore(Minecraft mc) {
		if (originalSlot >= 0) {
			Hotbars.select(mc, originalSlot);
		}
		originalSlot = -1;
	}

	/** After eating: did it raise the food level? Two misses in a row and the item is ignored for 2 minutes. */
	private static void verify(LocalPlayer p) {
		if (verifyKey == null) {
			return;
		}
		if (p.getFoodData().getFoodLevel() <= levelBefore) {
			int misses = failures.merge(verifyKey, 1, Integer::sum);
			if (misses >= 2) {
				ignoreUntil.put(verifyKey, System.currentTimeMillis() + 120_000L);
				failures.remove(verifyKey);
			}
		} else {
			failures.remove(verifyKey);
		}
		verifyKey = null;
	}

	// ------------------------------------------------------------------ choosing

	private static void addCandidate(List<Candidate> list, int slot, ItemStack stack, long now) {
		if (!FoodRules.isEdible(stack)) {
			return;
		}
		String key = FoodRules.keyOf(stack);
		Long until = ignoreUntil.get(key);
		if (until != null && until > now) {
			return;
		}
		list.add(new Candidate(slot, key, FoodRules.nutrition(stack), FoodRules.saturation(stack)));
	}

	/** Prefer food that fits the missing hunger without wasting any (biggest fit, then most saturation). */
	private static Candidate choose(List<Candidate> list, int missing) {
		Candidate best = null;
		for (Candidate c : list) {
			if (c.nutrition() <= missing
					&& (best == null || c.nutrition() > best.nutrition()
							|| (c.nutrition() == best.nutrition() && c.saturation() > best.saturation()))) {
				best = c;
			}
		}
		if (best != null) {
			return best;
		}
		for (Candidate c : list) {   // nothing fits: take the smallest to waste the least
			if (best == null || c.nutrition() < best.nutrition()
					|| (c.nutrition() == best.nutrition() && c.saturation() > best.saturation())) {
				best = c;
			}
		}
		return best;
	}

	private static void warn(LocalPlayer p) {
		long now = System.currentTimeMillis();
		if (now - lastWarn > 30_000L) {
			lastWarn = now;
			p.sendSystemMessage(Component.literal("Auto Eat: you are hungry, but there is no food in your hotbar or offhand."));
		}
	}
}
