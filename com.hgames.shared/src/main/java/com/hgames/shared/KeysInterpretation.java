package com.hgames.shared;

/**
 * How to interpret key. This class is partial, it is completed in UI-dependent
 * projects.
 * 
 * @author smelC
 */
public abstract class KeysInterpretation {

	protected char omniscienceToggle;
	protected char waiting;
	protected char openInventory;

	public KeysInterpretation() {
		this.omniscienceToggle = 'o';
		this.waiting = 'z';
		this.openInventory = 'i';
	}

	public boolean isOmniscienceToggle(char c) {
		return omniscienceToggle == c;
	}

	public boolean isToggleInventory(char c) {
		return openInventory == c;
	}

	public boolean isWaiting(char c) {
		return waiting == c;
	}

	public boolean isToggleCastPanel(char c) {
		return c == getToggleCastPanel();
	}

	public boolean isToggleDropPanel(char c) {
		return c == getToggleDropPanel();
	}

	public char getToggleInventory() {
		return openInventory;
	}

	public char getToggleCastPanel() {
		return 'c';
	}

	public char getToggleDropPanel() {
		return 'd';
	}

}
