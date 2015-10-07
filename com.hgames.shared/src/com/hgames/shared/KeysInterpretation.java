package com.hgames.shared;


/**
 * How to interpret key. This class is partial, it is completed in UI-dependent
 * projects.
 * 
 * @author Clément Hurlin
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

	public boolean isOpenInventory(char c) {
		return openInventory == c;
	}

	public boolean isWaiting(char c) {
		return waiting == c;
	}

}
