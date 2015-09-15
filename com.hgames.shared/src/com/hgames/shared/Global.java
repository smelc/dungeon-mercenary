package com.hgames.shared;

/**
 * Stuff that is global to a game.
 * 
 * @author Clément Hurlin
 */
public class Global {

	public volatile boolean omniscient;

	public Global() {
		this.omniscient = false;
	}

}
