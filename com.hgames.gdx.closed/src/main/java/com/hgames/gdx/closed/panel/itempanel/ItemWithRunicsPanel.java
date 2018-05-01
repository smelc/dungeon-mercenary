package com.hgames.gdx.closed.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.messages.IMessages;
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
			boolean reopenInventoryAtCancel) {
		super(game, player, item, actions, reopenInventoryAtCancel);
	}

	@Override
	protected final IColoredString<IColor> buttonText(IMessages msgs, U u) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final IColor color;
		if (isDisabled(u))
			color = hcc.toIColor(hcc.getDisabledButtonColor());
		else
			color = null;
		return IColoredString.Impl.create(buttonString(msgs, u), color);
	}

	@Override
	protected boolean isDisabled(U u) {
		return super.isDisabled(u) || (item.isCursed() && u.forbiddenWhenCursed());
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
