package com.hgames.gdx.panel;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.IAnimation;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item;

/**
 * Code that is shared among the two "add runics" panel (see subtypes).
 * 
 * @author smelC
 */
public abstract class AbstractAddRunicPanel extends ConcreteButtonsPanel {

	protected final IAnimateElement player;
	protected final IRunic toPut;

	protected AbstractAddRunicPanel(GDXGame game, IAnimateElement player, IRunic toPut) {
		super(game, null);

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
	protected void addRunics(Item item, Item updated, RunicKind anim, RunicKind toRemove) {
		/* Do the change */
		player.getInventory().replace(item, updated);
		/* Then remove runic from the player's inventory */
		final boolean rmed = player.getInventory().removeOne(toRemove);
		if (rmed) {
			game.writeInInfoPanel(game.getGlobal().messages.aHazeCoalescesAround(item, anim), null);
			game.addAnimation(new IAnimation.Nine(player.getLevel(), 0f, player.toCoord(), anim.getColor()));
		} else
			System.err.println("Cannot remove runic being consumed. This a bug that is nice for the player.");
	}
}
