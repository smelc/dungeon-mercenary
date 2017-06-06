package com.hgames.gdx.dm.panel;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.gdx.dm.GDXGame;

/**
 * Code that is shared among the two "add runics" panel (see subtypes).
 * 
 * @author smelC
 */
public abstract class AbstractAddRunicPanel extends InGameMenu {

	protected final IAnimate player;
	protected final IRunic toPut;

	protected AbstractAddRunicPanel(GDXGame game, IAnimate player, IRunic toPut) {
		super(game);

		this.player = player;
		this.toPut = toPut;
	}

	/**
	 * @param anim
	 *            The runic whose animation and text must be shown.
	 * @param toRemove
	 *            The runic to remove from {@link #player}'s inventory. May not
	 *            be {@code anim} when a boost runics is used to boost a
	 *            non-boost runic.
	 */
	protected void addRunics(ItemWithRunics item, ItemWithRunics updated, RunicKind anim,
			RunicKind toRemove) {
		/* Do the change */
		player.getInventory().replace(item, updated);
		/* Then remove runic from the player's inventory */
		final boolean rmed = player.getInventory().removeOne(toRemove);
		if (rmed) {
			final IMessages msgs = game.getMessages();
			game.getMessageService().write(msgs.aHazeCoalescesAround(item, anim));
			game.getAnimationsPerformer().enqueueAnimation(IAnimation.Sequence.createNineSparks(
					player.getLevel(), player.toCoord(), anim.getColor(), game.getDetailRNG()));
			game.getPermanentInventoryPanel().addRunicPopDown(toRemove);
		} else
			Global.log(Tags.GAME,
					"Cannot remove runic being consumed. This a bug that is nice for the player.", true);
	}
}
