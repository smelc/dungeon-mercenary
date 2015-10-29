package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;

/**
 * What happens when something is done with a potion.
 * 
 * @author Clément Hurlin
 */
public class PotionSolver {

	protected final Game<?> game;
	protected final Potion potion;
	protected final PotionActionKind pak;

	protected final IAnimateElement player;

	public PotionSolver(Game<?> game, Potion potion, PotionActionKind pak) {
		this.game = game;
		this.potion = potion;
		this.pak = pak;

		this.player = game.getPlayers(true).get(0);
	}

	public final RedrawNeeds solve() {
		switch (pak) {
		case DRINK:
			return drink();
		case DROP:
			return drop();
		case THROW:
			throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(pak);
	}

	protected RedrawNeeds drink() {
		final PotionKind pk = potion.getPotionKind();
		player.getInventory().removeOne(pk);
		switch (pk) {
		case HEALTH:
			player.setHealth(player.getFullHealth());
			game.writeInInfoPanel(game.getGlobal().messages.yourWoundsInstantlyHeal(), null);
			/* No need to redraw the info panel, it has been done already */
			return new RedrawNeeds(true, false, true);
		}
		throw Utils.newUnmatchedISE(potion.getPotionKind());
	}

	protected RedrawNeeds drop() {
		throw Utils.newImplementMeISE();
	}

}
