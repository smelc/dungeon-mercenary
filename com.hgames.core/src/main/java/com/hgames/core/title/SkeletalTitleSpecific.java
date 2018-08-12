package com.hgames.core.title;

import com.hgames.core.game.Game;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public abstract class SkeletalTitleSpecific<I extends ILevelIdentifier, T> implements ITitleSpecific<I, T> {

	protected final Game<I, T> game;

	protected SkeletalTitleSpecific(Game<I, T> game) {
		this.game = game;
	}

}
