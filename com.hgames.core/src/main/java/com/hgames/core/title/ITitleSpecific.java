package com.hgames.core.title;

import java.util.List;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @param <I>
 * @param <T>
 *            The type of color
 */
public interface ITitleSpecific<I extends ILevelIdentifier, T> {

	public void contributeKillList(int score, List<IColoredString<T>> text, /* @Nullable */ Level<I, ?> current,
			IAnimate player, boolean lossOrWin);

}
