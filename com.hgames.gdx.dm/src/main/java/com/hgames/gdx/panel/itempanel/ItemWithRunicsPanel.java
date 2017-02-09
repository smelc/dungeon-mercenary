package com.hgames.gdx.panel.itempanel;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.CurseAffectedAction;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public abstract class ItemWithRunicsPanel<T extends ItemWithRunics, U extends Enum<?> & CurseAffectedAction>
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
		return item.isCursed() && u.forbiddenWhenCursed();
	}

	@Override
	protected final void selectedButton(U u) {
		if (item.isCursed() && u.forbiddenWhenCursed()) {
			/* Haha you won't escape */
			openUnequidCursedDialog();
		} else
			selectedButton0(u);
	}

	protected abstract void selectedButton0(U u);

}
