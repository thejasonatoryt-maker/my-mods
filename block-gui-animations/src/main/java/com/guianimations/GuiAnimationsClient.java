package com.guianimations;

import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.natorlib.command.LibCommands;
import com.natorlib.config.ModConfig;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;

/**
 * Block GUI Animations.
 *
 * Which block was it?  The mod remembers the block you last right-clicked. When a container screen
 * (crafting table, furnace, chest, anvil ...) opens right afterwards, that block picks the animation.
 * If no block was clicked (villager trades, a modded GUI, ...) the screen's menu type picks it instead.
 * The player inventory and screens without a menu type get no animation.
 *
 * The animation is drawn on top of the screen for under a second (see Effects).
 */
public class GuiAnimationsClient implements ClientModInitializer {
	private static final ModConfig CFG = ModConfig.of("guianimations");
	private static final long BASE_MS = 900;
	private static final long CLICK_WINDOW_MS = 2500;

	private static String recentBlock = null;
	private static long recentBlockTime = 0;

	private static Screen animatedScreen = null;
	private static String effectId = "";
	private static long startMs = 0;
	private static long seed = 0;

	@Override
	public void onInitializeClient() {
		// remember the block you right-click
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (player instanceof LocalPlayer) {
				Block block = level.getBlockState(hit.getBlockPos()).getBlock();
				recentBlock = shortId(BuiltInRegistries.BLOCK.getKey(block).toString());
				recentBlockTime = System.currentTimeMillis();
			}
			return InteractionResult.PASS;
		});

		// a screen opened (also fires again if the window is resized: same screen object, so ignored)
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> onScreen(screen));

		Map<String, Supplier<String>> subs = new LinkedHashMap<>();
		subs.put("toggle", () -> {
			CFG.setBoolean("enabled", !enabled());
			return status();
		});
		subs.put("faster", () -> {
			CFG.setInt("speed", clamp(speed() + 25));
			return status();
		});
		subs.put("slower", () -> {
			CFG.setInt("speed", clamp(speed() - 25));
			return status();
		});
		LibCommands.register("blockanim", GuiAnimationsClient::status, subs);
	}

	private static void onScreen(Screen screen) {
		if (!enabled() || screen == animatedScreen) {
			return;
		}
		if (!(screen instanceof AbstractContainerScreen<?> container)) {
			return;
		}

		String menuId;
		try {
			menuId = shortId(BuiltInRegistries.MENU.getKey(container.getMenu().getType()).toString());
		} catch (RuntimeException e) {
			return;   // player inventory and other menus without a type
		}

		long now = System.currentTimeMillis();
		boolean clickedBlock = recentBlock != null && now - recentBlockTime < CLICK_WINDOW_MS;

		animatedScreen = screen;
		effectId = clickedBlock ? recentBlock : menuId;
		startMs = now;
		seed = now;

		registerOverlay(screen);
	}

	/**
	 * Hooks ScreenEvents.afterExtract. Fabric changed that listener's argument list between Minecraft
	 * versions (26.4 moved the mouse and tick values onto the graphics object), so the listener is built
	 * at run time and picks the screen and the graphics object out of whatever arguments it is given.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static void registerOverlay(Screen screen) {
		try {
			Object event = ScreenEvents.afterExtract(screen);
			Class<?> listenerType = null;
			for (Class<?> c : ScreenEvents.class.getDeclaredClasses()) {
				if (c.isInterface() && c.getSimpleName().toLowerCase().contains("afterextract")) {
					listenerType = c;
					break;
				}
			}
			if (listenerType == null) {
				return;
			}
			Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(), new Class<?>[] { listenerType },
					(proxy, method, args) -> {
						if (method.getDeclaringClass() == Object.class) {
							return switch (method.getName()) {
								case "hashCode" -> System.identityHashCode(proxy);
								case "equals" -> proxy == args[0];
								default -> "GuiAnimationsOverlay";
							};
						}
						Screen s = null;
						GuiGraphicsExtractor g = null;
						if (args != null) {
							for (Object a : args) {
								if (a instanceof Screen sc) {
									s = sc;
								} else if (a instanceof GuiGraphicsExtractor ge) {
									g = ge;
								}
							}
						}
						if (s != null && g != null) {
							draw(s, g);
						}
						return null;
					});
			((Event) event).register(listener);
		} catch (Throwable t) {
			// no overlay if the hook cannot be set up; never crash the game over an animation
		}
	}

	private static void draw(Screen screen, GuiGraphicsExtractor g) {
		if (screen != animatedScreen) {
			return;
		}
		long duration = Math.max(200L, BASE_MS * 100L / speed());
		float t = (System.currentTimeMillis() - startMs) / (float) duration;
		if (t >= 1f) {
			return;
		}
		Effects.draw(effectId, g, screen.width, screen.height, t, seed);
	}

	private static String shortId(String id) {
		return id.startsWith("minecraft:") ? id.substring(10) : id;
	}

	private static boolean enabled() {
		return CFG.getBoolean("enabled", true);
	}

	private static int speed() {
		return clamp(CFG.getInt("speed", 100));
	}

	private static int clamp(int v) {
		return Math.max(50, Math.min(300, v));
	}

	private static String status() {
		return "Block GUI Animations: " + (enabled() ? "ON" : "OFF") + " | speed " + speed() + "%";
	}
}
