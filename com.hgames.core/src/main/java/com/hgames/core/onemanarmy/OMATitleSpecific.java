package com.hgames.core.onemanarmy;

import java.util.List;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.core.title.SkeletalTitleSpecific;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 *
 * @param <T>
 */
public class OMATitleSpecific<T> extends SkeletalTitleSpecific<OneManArmyLevelIdentifier, T> {

	public OMATitleSpecific(Game<OneManArmyLevelIdentifier, T> game) {
		super(game);
	}

	@Override
	public void contributeKillList(int score, List<IColoredString<T>> text, Level<OneManArmyLevelIdentifier, ?> current,
			IAnimate player, boolean lossOrWin) {
		/* Nothing done */
	}

}
