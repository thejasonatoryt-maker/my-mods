package com.natorlib.input;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/**
 * One place for key bindings, so a Minecraft update that changes how keys are declared only needs
 * fixing here instead of in every mod.
 *
 * The numbers are SDL scancodes (Minecraft 26.3+ uses SDL): A = 4 ... Z = 29. They name the physical
 * key position on a US keyboard layout, like InputConstants.KEY_* / InputConstants.G do.
 */
public final class LibKeys {
	public static final int A = 4, B = 5, C = 6, D = 7, E = 8, F = 9, G = 10, H = 11, I = 12, J = 13,
			K = 14, L = 15, M = 16, N = 17, O = 18, P = 19, Q = 20, R = 21, S = 22, T = 23, U = 24,
			V = 25, W = 26, X = 27, Y = 28, Z = 29;

	/** Right Shift (SDL scancode 229), used as the Control Centre's default modifier. */
	public static final int RSHIFT = 229;

	private LibKeys() {
	}

	/** The "not bound" key code, for keybinds the player has to set themselves. */
	public static int unbound() {
		return InputConstants.UNKNOWN.getValue();
	}

	/** Creates the key mapping and registers it with Fabric. */
	public static KeyMapping register(String translationKey, int scancode, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(translationKey, scancode, category));
	}
}
