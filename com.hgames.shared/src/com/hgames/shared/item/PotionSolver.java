package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;

/**
 * What happens when something is done with a potion.
 * 
 * @author Clément Hurlin
 */
public class PotionSolver extends ItemSolver<Potion> {

	protected final PotionActionKind pak;

	public PotionSolver(Game<?> game, Potion potion, PotionActionKind pak) {
		super(game, game.getPlayers(true).get(0), potion);
		this.pak = pak;
	}

	@Override
	public final RedrawNeeds solve() {
		switch (pak) {
		case DRINK:
			final RedrawNeeds result = drink();
			/*
			 * We always need to redraw the map, to repaint over the closed
			 * panel.
			 */
			return result.setMap(true);
		case DROP:
			return drop();
		// case THROW:
		// throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(pak);
	}

	protected RedrawNeeds drink() {
		final PotionKind pk = item.getPotionKind();
		ae.getInventory().removeOne(pk);
		switch (pk) {
		case HEALTH:
			ae.setHealth(ae.getFullHealth());
			game.writeInInfoPanel(game.getGlobal().messages.yourWoundsInstantlyHeal(), null);
			game.putStatusPanel(true, false);
			/* No need to redraw the info panel, it has been done already */
			return new RedrawNeeds(false, false, true, false);
		case FURY: {
			final Attributes attrs = ae.getAttributes();
			game.writeInInfoPanel(game.getGlobal().messages.forgettingAllYourWoundsYouEnterARagingFury(),
					null);
			attrs.addTemporaryEffect(TemporaryEffectKind.FURY,
					/* Use Fury.getDuration() */-1);
			/* Require to put lights */
			game.putMapsForPlayers(true);
			return new RedrawNeeds(true, true, false, false);
		}
		case LIFE: {
			final int nowFH = ae.getFullHealth();
			final int increase = 10;
			final int nextFH = nowFH + increase;
			/* Increase full health */
			ae.setFullHealth(nextFH);
			/* Restore full health */
			ae.setHealth(nextFH);
			final float ratio = 100 / nowFH;
			final int pourcent = Math.round(ratio * increase);
			game.writeInInfoPanel(game.getGlobal().messages.yourLifeIncreasesByFooPourcent(pourcent), null);
			game.putStatusPanel(true, false);
			/* No need to redraw the info panel, it has been done already */
			return new RedrawNeeds(false, false, true, false);
		}
		}
		throw Utils.newUnmatchedISE(item.getPotionKind());
	}

	@Override
	protected void removeFromInventory() {
		ae.getInventory().removeOne(item.getPotionKind());
	}

}
