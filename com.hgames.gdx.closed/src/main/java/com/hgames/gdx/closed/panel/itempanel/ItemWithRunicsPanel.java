package com.hgames.gdx.closed.panel.itempanel;

import java.util.Map;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class ItemWithRunicsPanel<I extends ILevelIdentifier, T extends ItemWithRunics, U extends Enum<?> & CurseAffectedAction & ItemAction>
		extends ItemPanel<I, T, U> {

	public ItemWithRunicsPanel(GDXGame<I> game, IAnimate player, T item, U[] actions,
			boolean reopenInventoryAtCancel, Map<U, IColoredString<IColor>> buttons) {
		super(game, player, item, actions, reopenInventoryAtCancel, buttons);
	}

	@Override
	protected final boolean selectedButton(U u) {
		if (item.isCursed() && u.forbiddenWhenCursed()) {
			/* Haha you won't escape */
			openUnequidCursedDialog();
			return false;
		} else
			return selectedButton0(u);
	}

	/** @return Whether the actor's turn must be consumed */
	protected abstract boolean selectedButton0(U u);

}
