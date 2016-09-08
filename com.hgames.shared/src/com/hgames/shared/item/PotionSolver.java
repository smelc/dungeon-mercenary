package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;

import squidpony.squidmath.Coord;

/**
 * What happens when something is done with a potion.
 * 
 * @author smelC
 */
public class PotionSolver<U> extends ItemSolver<U, Potion> {

	protected final PotionActionKind pak;

	public PotionSolver(Game<U> game, Potion potion, PotionActionKind pak) {
		super(game, game.getPlayers(true).get(0), potion);
		this.pak = pak;
	}

	@Override
	public final void solve() {
		try {
			solve0();
		} finally {
			game.getMenusManager().closeAnyMenu();
		}
	}

	@Override
	public void doThrow(Coord where) {
		Global.log(Tags.GAME, "Potions should not be thrown for the moment. This is a bug.", true);
	}

	/**
	 * @param ae
	 * @return The full health that {@code ae} would have it he drinks a life
	 *         potion
	 */
	public static int getLifePotionNextFullHealth(IAnimateElement ae) {
		final int nowFH = ae.getFullHealth();
		final int increase = 10;
		return nowFH + increase;
	}

	/**
	 * @param ae
	 * @return The life increase, in percents, if {@code ae} drinks a life
	 *         potion.
	 */
	public static int getLifePotionPercentIncrease(IAnimateElement ae) {
		final int nowFH = ae.getFullHealth();
		final int nextFH = getLifePotionNextFullHealth(ae);
		final int increase = nextFH - nowFH;
		return Math.round((100 * increase) / nowFH);
	}

	private final void solve0() {
		switch (pak) {
		case DRINK: {
			drink();
			return;
		}
		case DROP: {
			drop();
			return;
		}
		}
		throw Utils.newUnmatchedISE(pak);
	}

	protected void drink() {
		final PotionKind pk = item.getPotionKind();
		ae.getInventory().removeOne(pk);
		switch (pk) {
		case HEALTH:
			ae.setHealth(ae.getFullHealth());
			game.writeInInfoPanel(game.getGlobal().messages.yourWoundsInstantlyHeal(), null);
			game.putStatusPanel(ae, true, false);
			return;
		case FURY: {
			final Attributes attrs = ae.getAttributes();
			game.writeInInfoPanel(game.getGlobal().messages.forgettingAllYourWoundsYouEnterARagingFury(),
					null);
			attrs.addTemporaryEffect(TemporaryEffectKind.FURY,
					/* Use Fury.getDuration() */-1);
			/* To show status bar of fury */
			game.putStatusPanel(ae, true, false);
			/* Required to put lights */
			game.putMapsForPlayers(true);
			return;
		}
		case TELEPATHY: {
			final Attributes attrs = ae.getAttributes();
			final Global glo = game.getGlobal();
			game.writeInInfoPanel(glo.messages.youFeelNearbyCreaturesAndMagic(), null);
			attrs.addTemporaryEffect(TemporaryEffectKind.TELEPATHY,
					/* Use Telepathy.getDuration() */-1);
			final int level = attrs.getLevel(TemporaryEffectKind.TELEPATHY);
			if (level == 3) {
				/* Good for you :-) */
				attrs.telepathic = true;
				final HColorCenter<U> hcc = game.getColorCenter();
				if (ae.isPlayer()) {
					game.writeInInfoPanel(glo.messages.youBecomePermanentlyTelepathic(),
							hcc.get(PotionKind.TELEPATHY.toIColor()));
					game.getAchievementsCenter().recordAchievement(Achievement.PERMANENTLY_TELEPATHIC);
				}
				attrs.removeEffects(TemporaryEffectKind.TELEPATHY);
			}
			/* To show status bar of telepathy */
			game.putStatusPanel(ae, true, false);
			/* Required to put lights */
			game.putMapsForPlayers(true);
			return;
		}
		case LIFE: {
			final int nfh = getLifePotionNextFullHealth(ae);
			final int pourcent = getLifePotionPercentIncrease(ae);
			ae.setFullHealth(nfh);
			ae.setHealth(nfh);
			game.writeInInfoPanel(game.getGlobal().messages.yourHealthIncreasesFooPourcent(pourcent), null);
			boolean updateAll = false;
			for (TemporaryEffectKind tek : TemporaryEffectKind.values()) {
				final Attributes attrs = ae.getAttributes();
				if (tek.isRemovedByLifePotion() && attrs.hasEffect(tek)) {
					attrs.removeEffects(tek);

					switch (tek) {
					case BLOOD_LUST:
					case DASH_COOLDOWN:
					case ON_FIRE:
					case FURY:
					case PARALYSIS:
					case POISON:
					case PROTECTION:
					case SPECIAL_ATTACK_COOLDOWN:
					case TELEPATHY:
						continue;
					case MONOCHROMATISM:
						/* Extra stuff to do */
						game.setColorFilter(null);
						updateAll = true;
						continue;
					}

					throw Utils.newUnmatchedISE(tek);
				}
			}
			if (updateAll) {
				game.putStatusPanel(ae, true, true);
				game.putMapsForPlayers(true);
			} else
				game.putStatusPanel(ae, true, false);
			return;
		}
		}
		throw Utils.newUnmatchedISE(item.getPotionKind());
	}

	@Override
	/* Should be similar with DropSolver::removeFromInventory */
	protected Potion removeFromInventory() {
		final PotionKind pk = item.getPotionKind();
		ae.getInventory().removeOne(pk);
		/* Drop only one on the floor */
		return new Potion.Impl(pk, 1);
	}

}
