package com.hgames.shared;

/**
 * Stuff that is global to a game.
 * 
 * @author Clément Hurlin
 */
public class Global {

	public volatile boolean omniscient;

	public static final boolean DEBUG;

	static {
		boolean val;
		try {
			val = Boolean.valueOf(System.getProperty("com.hgames.shared.Global.debug"));
		} catch (NumberFormatException e) {
			val = false;
		}
		DEBUG = val;
	}

	public Global() {
		this.omniscient = false;
	}

}
