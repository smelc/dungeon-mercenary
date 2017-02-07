package com.hgames.shared.item;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.achievements.Achievement;
import com.hgames.shared.animations.statuspanel.HealthPotionAnimation;
import com.hgames.shared.animations.statuspanel.LifePotionAnimation;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.attack.SpellBook;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IAnimate.Attributes;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.scheduling.PotionSpillEvent;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * What happens when something is done with a potion.
 * 
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
public class PotionSolver<U> extends ThrowableItemSolver<U, Potion> {

	protected final PotionActionKind pak;
	protected final boolean solveSpill;

	/**
	 * This constructor should only be called directly when solving a spill
	 * event (i.e. with solveSpill true).
	 * 
	 * @param game
	 * @param actor
	 *            The animate doing stuff with {@code potion}.
	 * @param potion
	 * @param pak
	 *            The action being done.
	 * @param solveSpill
	 *            true if potion is being thrown.
	 */
	public PotionSolver(Game<U> game, IAnimate actor, Potion potion, PotionActionKind pak, boolean solveSpill,
			boolean shouldSuggestPanelShortcut) {
		super(game, actor, potion, shouldSuggestPanelShortcut);
		this.pak = pak;
		this.solveSpill = solveSpill;
	}

	@Override
	public final void solve() {
		switch (pak) {
		case DRINK:
		case DROP:
			if (shouldSuggestPanelShortcut)
				game.extras.maybeSuggestPossibleUseOfShortcut(pak.toShortcutSuggestionKind());
			break;
		case THROW:
			/*
			 * We'll build a ThrowSolver that will handle
			 * 'shouldSuggestPanelShortcut' on its own.
			 */
			break;
		}

		try {
			solve0();
		} finally {
			switch (pak) {
			case DRINK:
			case DROP:
				if (ae.isPlayer())
					game.getMenusManager().closeAnyMenu();
				break;
			case THROW:
				break;
			}
		}
	}

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		Global.errLog(Tags.GAME, "I should not be called, because I'm a non-throw potion solver");
	}

	@Override
	public final boolean mayAffect(IMapCell mc) {
		return PotionSpillEvent.mayAffect(game, item, mc);
	}

	@Override
	public final ThrowableOrSpellTarget getTargetKind() {
		switch (item.getPotionKind()) {
		case FURY:
		case HEALTH:
		case LIFE:
		case TELEPATHY:
			return ThrowableOrSpellTarget.ALLY_OR_ITSELF;
		case NEGATION:
			return ThrowableOrSpellTarget.ENEMY;
		}
		throw Utils.newUnmatchedISE(item.getPotionKind());
	}

	@Override
	public final boolean throwOrBeamIsOnlyStoppedByWalls() {
		/* Thrown potions are stopped by usual things (animates, barrels) */
		return false;
	}

	@Override
	public final Direction[] getAffectedDirections() {
		return Direction.OUTWARDS;
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelThrow();
	}

	@Override
	public boolean requiresConfirmationWhenCastOrThrownAtItself() {
		switch (item.getPotionKind()) {
		case FURY:
		case HEALTH:
		case LIFE:
		case NEGATION:
		case TELEPATHY:
			return true;
		}
		throw Utils.newUnmatchedISE(item.getPotionKind());
	}

	/**
	 * @param ae
	 * @return The full health that {@code ae} would have if he drinks a life
	 *         potion.
	 */
	public static int getLifePotionNextFullHealth(IAnimate ae) {
		final int nowFH = ae.getFullHealth();
		final int increase = 10;
		return nowFH + increase;
	}

	/**
	 * @param ae
	 * @return The life increase, in percents, if {@code ae} drinks a life
	 *         potion.
	 */
	public static int getLifePotionPercentIncrease(IAnimate ae) {
		final int nowFH = ae.getFullHealth();
		final int nextFH = getLifePotionNextFullHealth(ae);
		final int increase = nextFH - nowFH;
		return Math.round((100 * increase) / nowFH);
	}

	private final void solve0() {
		switch (pak) {
		case DRINK: {
			drink();
			if (!solveSpill) {
				game.putStatusPanel(ae, true, true);
				game.putMapsForPlayers(true);
			}
			/* otherwise it'll be done once globally */
			return;
		}
		case THROW:
			assert !solveSpill;
			game.toggleThrowMode(this);
			return;
		case DROP: {
			assert !solveSpill;
			drop();
			return;
		}
		}
		throw Utils.newUnmatchedISE(pak);
	}

	protected void drink() {
		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Solving drink of " + item + " on " + ae);
		final PotionKind pk = item.getPotionKind();
		final IMessages messages = game.getGlobal().messages;
		if (solveSpill)
			game.writeInInfoPanel(messages.thePotionSpillsOnTheFoo(ae, pk));
		else
			ae.getInventory().removeOne(pk);
		switch (pk) {
		case HEALTH:
			final int currentHealth = ae.getHealth();
			final int fullHealth = ae.getFullHealth();
			final boolean hasEffect = currentHealth < fullHealth;
			ae.setHealth(fullHealth);
			if (visibleByPlayers(ae)) {
				game.writeInInfoPanel(messages.theFooLooksHealthier(ae, false, hasEffect), null);
				if (hasEffect)
					game.getAnimationsPerformer().enqueueStatusPanelAnimation(
							new HealthPotionAnimation(ae, currentHealth, fullHealth));
			}
			return;
		case FURY: {
			final Attributes attrs = ae.getAttributes();
			if (visibleByPlayers(ae))
				game.writeInInfoPanel(messages.forgettingAllHisWoundsTheFooEntersARagingFury(ae), null);
			attrs.addTemporaryEffect(TemporaryEffectKind.FURY,
					/* Use Fury.getDuration() */-1);
			return;
		}
		case NEGATION: {
			if (ae.getMonsterKind().isAnimatedPurelyByMagic()) {
				final Level<?> level = ae.getLevel();
				ae.kill();
				if (level == null)
					Global.errLog(Tags.GAME, "Killing a level-less monster with a negation potion: " + ae);
				else
					level.remove(ae, true, null, false);
				if (visibleByPlayers(ae))
					game.writeInInfoPanel(messages.theFooIsKilledByTheNegationPotion(ae, !solveSpill),
							game.getColorCenter().get(PotionKind.NEGATION.getIColor()));
			} else {
				final Attributes attrs = ae.getAttributes();
				boolean tekEffect = false;
				for (TemporaryEffectKind tek : TemporaryEffectKind.values()) {
					if (tek.isRemovedByNegationPotion() && attrs.hasEffect(tek)) {
						removeEffect(attrs, tek);
						tekEffect |= true;
					}
				}
				boolean spellEffect = false;
				final SpellBook spellBook = attrs.getSpellBook();
				final boolean player = ae.isPlayer();
				if (spellBook != null) {
					for (SpellKind sk : SpellKind.values()) {
						if (sk.isRemovedByNegationPotion(player))
							spellEffect |= spellBook.removeSpell(sk);
					}
				}
				if (player && !tekEffect && !spellEffect)
					game.writeInInfoPanel(messages.thePotionHasNoEffect(ae), null);
				if (visibleByPlayers(ae)) {
					if (spellEffect)
						game.writeInInfoPanel(messages.theFooSeemsToHaveForgottenSomething(ae),
								game.getColorCenter().get(PotionKind.NEGATION.getIColor()));
					else if (!tekEffect)
						game.writeInInfoPanel(messages.thePotionHasNoEffect(ae), null);
				}
			}
			return;
		}
		case TELEPATHY: {
			final Attributes attrs = ae.getAttributes();
			attrs.addTemporaryEffect(TemporaryEffectKind.TELEPATHY,
					/* Use Telepathy.getDuration() */-1);
			final boolean player = ae.isPlayer();
			if (player)
				game.writeInInfoPanel(messages.youFeelNearbyCreaturesAndMagic());
			final int level = attrs.getLevel(TemporaryEffectKind.TELEPATHY);
			if (level == 3) {
				/* Good for you :-) */
				attrs.telepathic = true;
				final HColorCenter<U> hcc = game.getColorCenter();
				if (player) {
					game.writeInInfoPanel(messages.youBecomePermanentlyTelepathic(),
							hcc.get(PotionKind.TELEPATHY.getIColor()));
					game.getAchievementsCenter().recordAchievement(Achievement.PERMANENTLY_TELEPATHIC);
				}
				attrs.removeEffect(TemporaryEffectKind.TELEPATHY);
			}
			return;
		}
		case LIFE: {
			final int currentFH = ae.getFullHealth();
			final int nfh = getLifePotionNextFullHealth(ae);
			final int pourcent = getLifePotionPercentIncrease(ae);
			final boolean atFullHealth = ae.getHealth() == currentFH;
			ae.setFullHealth(nfh);
			ae.setHealth(nfh);

			for (TemporaryEffectKind tek : TemporaryEffectKind.values()) {
				final Attributes attrs = ae.getAttributes();
				if (tek.isRemovedByLifePotion())
					removeEffect(attrs, tek);
			}

			final boolean anim;
			if (ae.isPlayer()) {
				game.writeInInfoPanel(messages.yourHealthIncreasesFooPourcent(pourcent), null);
				anim = true;
			} else if (visibleByPlayers(ae)) {
				game.writeInInfoPanel(messages.theFooLooksHealthier(ae, true, !atFullHealth), null);
				anim = true;
			} else
				anim = false;

			if (anim)
				game.getAnimationsPerformer()
						.enqueueStatusPanelAnimation(new LifePotionAnimation(ae, currentFH, nfh));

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

	private void removeEffect(Attributes attrs, TemporaryEffectKind tek) {
		if (!attrs.hasEffect(tek))
			return;
		attrs.removeEffect(tek);

		switch (tek) {
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case ON_FIRE:
		case FURY:
		case PARALYSIS:
		case POISON:
		case PROTECTION:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case TELEPATHY:
			return;
		case MONOCHROMATISM:
			/* Extra stuff to do */
			game.setColorFilter(null);
			return;
		}
		throw Utils.newUnmatchedISE(tek);
	}

}
