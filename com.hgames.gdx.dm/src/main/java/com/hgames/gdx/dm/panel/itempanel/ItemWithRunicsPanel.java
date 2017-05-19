package com.hgames.gdx.dm.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.CurseAffectedAction;
import com.hgames.core.dm.item.ItemAction;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class ItemWithRunicsPanel<T extends ItemWithRunics, U extends Enum<?> & CurseAffectedAction & ItemAction>
		extends ItemPanel<T, U> {

	public ItemWithRunicsPanel(GDXGame game, IAnimate player, T item, U[] actions,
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
