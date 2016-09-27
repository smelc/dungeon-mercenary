package com.hgames.shared.level;

import java.io.Serializable;

/**
 * @author smelC
 */
public class LevelExtras<T> implements Serializable {

	protected final Level<T> level;

	public boolean seenWhiteGhost = false;

	private static final long serialVersionUID = 5955601992175305193L;

	LevelExtras(Level<T> level) {
		this.level = level;
	}

}
