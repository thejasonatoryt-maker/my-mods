package com.natorlib.gui;

import java.util.function.DoubleConsumer;

import com.natorlib.api.NumberSetting;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** The game's own slider widget, wired to a NumberSetting (range, steps and clamping come from the setting). */
final class SettingSlider extends AbstractSliderButton {
	private final NumberSetting setting;
	private final DoubleConsumer onValue;

	SettingSlider(int x, int y, int w, int h, NumberSetting setting, DoubleConsumer onValue) {
		super(x, y, w, h, Component.empty(), toSlider(setting, setting.get()));
		this.setting = setting;
		this.onValue = onValue;
		updateMessage();
	}

	private static double toSlider(NumberSetting s, double v) {
		return (v - s.min()) / (s.max() - s.min());
	}

	private double real() {
		return setting.normalize(setting.min() + this.value * (setting.max() - setting.min()));
	}

	@Override
	protected void updateMessage() {
		if (setting == null) {
			return;   // the game may call this once before our fields exist
		}
		this.setMessage(Component.literal(setting.format(real())));
	}

	@Override
	protected void applyValue() {
		double r = real();
		setting.set(r);
		this.value = toSlider(setting, r);
		onValue.accept(r);
	}

	/** Moves the slider to match a value typed into the number box. */
	void syncFrom(double v) {
		this.value = toSlider(setting, setting.normalize(v));
		updateMessage();
	}
}
