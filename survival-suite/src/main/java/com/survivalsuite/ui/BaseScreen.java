package com.survivalsuite.ui;

import java.util.function.Consumer;

import com.survivalsuite.data.Store;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Shared look for every Survival Suite screen: dimmed world behind one dark translucent panel,
 * with the same helpers for buttons and text boxes. Subclasses give the panel size and add widgets.
 */
public abstract class BaseScreen extends Screen {
	protected int x0;
	protected int y0;
	/** True while a form is being filled in, so text boxes don't treat that as the player typing. */
	protected boolean loading = false;

	private final Screen parent;
	private boolean backgroundHookWorks = false;

	protected BaseScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	protected abstract int panelW();

	protected abstract int panelH();

	protected void computeOrigin() {
		x0 = (this.width - panelW()) / 2;
		y0 = (this.height - panelH()) / 2;
	}

	protected void drawBackdrop(GuiGraphicsExtractor g) {
		g.fill(0, 0, this.width, this.height, 0x66000000);
		Theme.panel(g, x0, y0, panelW(), panelH());
	}

	/** Drawn on top of the widgets: titles, labels, previews. */
	protected void drawLabels(GuiGraphicsExtractor g) {
	}

	// Replaces the vanilla dimmed background where the game calls this method (name may differ between
	// versions, in which case extractRenderState below draws the panel itself).
	public void extractBackground(GuiGraphicsExtractor g) {
		backgroundHookWorks = true;
		drawBackdrop(g);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		if (!backgroundHookWorks) {
			drawBackdrop(g);
		}
		super.extractRenderState(g);
		drawLabels(g);
	}

	@Override
	public void onClose() {
		Store.flush();
		this.minecraft.gui.setScreen(parent);
	}

	// ---------------------------------------------------------------- widget helpers

	protected Button add(String label, int x, int y, int w, int h, Consumer<Button> action) {
		Button b = Button.builder(Component.literal(label), action::accept).bounds(x, y, w, h).build();
		this.addRenderableWidget(b);
		return b;
	}

	protected EditBox box(int x, int y, int w, int maxLength, String initial, Consumer<String> onChange) {
		EditBox b = new EditBox(this.font, x, y, w, 18, Component.literal(""));
		b.setMaxLength(maxLength);
		b.setValue(initial == null ? "" : initial);
		b.setResponder(onChange);
		this.addRenderableWidget(b);
		return b;
	}

	protected static Component label(String text) {
		return Component.literal(text);
	}

	protected static String onOff(String name, boolean on) {
		return name + ": " + (on ? "ON" : "OFF");
	}

	protected static String dayLabel(int mask, int day) {
		return (TimeUtilBridge.has(mask, day) ? "\u00a7a" : "\u00a77") + com.survivalsuite.logic.TimeUtil.DAYS[day];
	}

	/** Tiny indirection so this file does not need its own import of the logic package for one call. */
	private static final class TimeUtilBridge {
		static boolean has(int mask, int day) {
			return com.survivalsuite.logic.TimeUtil.hasDay(mask, day);
		}
	}
}
