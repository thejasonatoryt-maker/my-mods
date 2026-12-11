package com.natorlib.gui;

import com.natorlib.api.BooleanSetting;
import com.natorlib.api.ButtonSetting;
import com.natorlib.api.ChoiceSetting;
import com.natorlib.api.KeybindSetting;
import com.natorlib.api.NumberSetting;
import com.natorlib.api.Setting;
import com.natorlib.api.TextSetting;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * Builds the widgets for one setting row. To support a new setting type: add the class to the api package,
 * then add one branch here. Nothing else in the Control Centre needs to change.
 */
final class SettingWidgets {
	static final int CONTROL_W = 112;

	private SettingWidgets() {
	}

	static void create(ControlCentreScreen host, Setting<?> setting, int x, int y) {
		if (setting instanceof BooleanSetting b) {
			host.addDyn(Button.builder(boolLabel(b.get()), btn -> {
				b.set(!b.get());
				host.refreshContent();
			}).bounds(x, y, CONTROL_W, 18).build());
		} else if (setting instanceof NumberSetting n) {
			number(host, n, x, y);
		} else if (setting instanceof ChoiceSetting c) {
			host.addDyn(Button.builder(Component.literal(c.labelOf(c.get()) + "  \u25BC"), btn -> host.openChoice(c))
					.bounds(x, y, CONTROL_W, 18).build());
		} else if (setting instanceof TextSetting t) {
			text(host, t, x, y);
		} else if (setting instanceof KeybindSetting k) {
			String conflict = ControlCentre.conflictWith(k);
			Button b = Button.builder(Component.literal(k.keyName() + (conflict == null ? "" : "  \u00a7c!")), btn -> {
			}).bounds(x, y, CONTROL_W, 18).build();
			b.active = false;   // changed in Options > Controls
			host.addDyn(b);
		} else if (setting instanceof ButtonSetting a) {
			host.addDyn(Button.builder(Component.literal(a.buttonLabel()), btn -> {
				if (a.confirmMessage() != null) {
					host.confirm(a.confirmMessage(), () -> runButton(host, a));
				} else {
					runButton(host, a);
				}
			}).bounds(x, y, CONTROL_W, 18).build());
		}

		if (setting.isResettable()) {
			host.addDyn(Button.builder(Component.literal("R"), btn -> {
				setting.resetToDefault();
				host.clearInvalid(setting.id());
				host.refreshContent();
			}).bounds(x + CONTROL_W + 2, y, 16, 18).build());
		}
	}

	private static void runButton(ControlCentreScreen host, ButtonSetting a) {
		a.run();
		host.refreshContent();
	}

	private static Component boolLabel(boolean on) {
		return Component.literal(on ? "\u00a7aON" : "\u00a7cOFF");
	}

	private static void number(ControlCentreScreen host, NumberSetting n, int x, int y) {
		EditBox[] boxRef = new EditBox[1];
		boolean[] syncing = { false };
		SettingSlider slider = new SettingSlider(x, y, 76, 18, n, v -> {
			syncing[0] = true;
			boxRef[0].setValue(n.format(v));
			syncing[0] = false;
			host.clearInvalid(n.id());
		});
		EditBox box = new EditBox(host.font(), x + 78, y, 34, 18, Component.empty());
		box.setMaxLength(8);
		box.setValue(n.format(n.get()));
		box.setResponder(text -> {
			if (syncing[0]) {
				return;
			}
			try {
				double v = Double.parseDouble(text.trim());
				if (v >= n.min() && v <= n.max()) {
					n.set(v);
					slider.syncFrom(n.get());
					host.clearInvalid(n.id());
				} else {
					host.markInvalid(n.id());
				}
			} catch (NumberFormatException e) {
				host.markInvalid(n.id());
			}
		});
		boxRef[0] = box;
		host.addDyn(slider);
		host.addDyn(box);
	}

	private static void text(ControlCentreScreen host, TextSetting t, int x, int y) {
		EditBox box = new EditBox(host.font(), x, y, CONTROL_W, 18, Component.empty());
		box.setMaxLength(t.maxLength());
		box.setValue(t.get());
		box.setResponder(text -> {
			if (t.set(text)) {
				host.clearInvalid(t.id());
			} else {
				host.markInvalid(t.id());
			}
		});
		host.addDyn(box);
	}
}
