package com.natorlib.api;

/** A button that runs an action the mod registered (reset something, trigger a feature). */
public final class ButtonSetting extends Setting<ButtonSetting> {
	private final String buttonLabel;
	private final Runnable action;
	private String confirmMessage = null;

	public ButtonSetting(String id, String name, String buttonLabel, Runnable action) {
		super(id, name);
		this.buttonLabel = buttonLabel == null || buttonLabel.isBlank() ? "Run" : buttonLabel;
		this.action = action;
	}

	/** Ask "are you sure?" with this message before running the action. */
	public ButtonSetting confirm(String message) {
		this.confirmMessage = message;
		return this;
	}

	public String buttonLabel() {
		return buttonLabel;
	}

	public String confirmMessage() {
		return confirmMessage;
	}

	/** Runs the action. A failing action is reported as false and never crashes the screen. */
	public boolean run() {
		try {
			action.run();
		} catch (RuntimeException e) {
			return false;
		}
		fireChanged();
		return true;
	}

	@Override
	public void resetToDefault() {
	}

	@Override
	public boolean isDefault() {
		return true;
	}

	@Override
	public boolean isResettable() {
		return false;
	}
}
