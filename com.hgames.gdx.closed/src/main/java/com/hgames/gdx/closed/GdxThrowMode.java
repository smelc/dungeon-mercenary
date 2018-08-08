package com.hgames.gdx.closed;

import com.badlogic.gdx.scenes.scene2d.Actor;

/**
 * Data kept while in 'throw' mode.
 * 
 * @author smelC
 */
public class GdxThrowMode {

	public final Actor cancelMenu;

	GdxThrowMode(/* @Nullabe */ Actor cancelMenu) {
		this.cancelMenu = cancelMenu;
	}

}
