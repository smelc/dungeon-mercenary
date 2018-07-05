package com.hgames.core.status;

import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.wall.TextNote;

/**
 * Stuff that burns.
 * 
 * @author smelC
 */
public enum BurntKind {
	/** Kind associated to {@link IDoor} */
	DOOR,
	/** Kind associated to nothing */
	GRASS,
	/** Kind associated to {@link Item} */
	ITEM,
	/** Kind associated to {@link TextNote} */
	TEXT_NOTE,
}
