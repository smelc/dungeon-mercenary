package com.hgames.core.dm.item.potion;

import java.util.Set;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.PathChoosingSolver;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.achievements.Achievement;
import com.hgames.core.dm.animations.statuspanel.HealthPotionAnimation;
import com.hgames.core.dm.animations.statuspanel.LifePotionAnimation;
import com.hgames.core.dm.attack.SpellBook;
import com.hgames.core.dm.effect.EffectKind;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.Attributes;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.ThrowableItemSolver;
import com.hgames.core.dm.item.potion.Potion.PotionActionKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.scheduling.PotionSpillEvent;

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
				game.getExtras().maybeSuggestPossibleUseOfShortcut(pak.toShortcutSuggestionKind(), item);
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
	public final PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
		switch (item.getPotionKind()) {
		case FURY:
		case HEALTH:
		case LIFE:
		case TELEPATHY:
			return PathChoosingSolver.ThrowableOrSpellTarget.ALLY_OR_ITSELF;
		case NEGATION:
			return PathChoosingSolver.ThrowableOrSpellTarget.ENEMY;
		}
		throw Utils.newUnmatchedISE(item.getPotionKind());
	}

	@Override
	public final boolean rayIsOnlyStoppedByWalls() {
		/* Thrown potions are stopped by usual things (animates, barrels) */
		return false;
	}

	@Override
	public final Direction[] getAffectedDirections() {
		return Direction.OUTWARDS;
	}

	@Override
	public final Set<Coord> getAffectedArea(Coord impactPoint) {
		return null;
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelThrow();
	}

	@Override
	public boolean requiresConfirmationWhenAppliedAtItself() {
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

	@Override
	public PathChoosingSolverKind getPathChoosingSolverKind() {
		return PathChoosingSolverKind.POTION_THROWER;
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
				game.putMapsForPlayersOnScreen();
			}
			setConsumeTurn();
			/* otherwise it'll be done once globally */
			return;
		}
		case THROW:
			assert !solveSpill;
			game.togglePathChoosingMode(this);
			return;
		case DROP: {
			assert !solveSpill;
			drop();
			return;
		}
		}
		throw Utils.newUnmatchedISE(pak);
	}

	private void drink() {
		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Solving drink of " + item + " on " + ae);
		final PotionKind pk = item.getPotionKind();
		final IMessages messages = game.getGlobal().messages;
		if (solveSpill)
			game.getMessageService().write(messages.thePotionSpillsOnTheFoo(ae, pk));
		else {
			if (ae.isPlayer())
				game.getAchievementsCenter().recordAchievement(Achievement.BARFLY);
			ae.getInventory().removeOne(pk);
		}
		switch (pk) {
		case HEALTH:
			final int currentHealth = ae.getHealth();
			final int fullHealth = ae.getFullHealth();
			final boolean hasEffect = currentHealth < fullHealth;
			ae.setHealth(fullHealth);
			if (visibleByPlayers(ae)) {
				game.getMessageService().write(messages.theFooLooksHealthier(ae, false, hasEffect));
				if (hasEffect)
					game.getAnimationsPerformer().enqueueStatusPanelAnimation(
							new HealthPotionAnimation(ae, currentHealth, fullHealth));
			}
			return;
		case FURY: {
			final Attributes attrs = ae.getAttributes();
			if (visibleByPlayers(ae))
				game.getMessageService().write(messages.forgettingAllHisWoundsTheFooEntersARagingFury(ae));
			attrs.addTemporaryEffect(EffectKind.FURY,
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
					level.remove(game, ae, true, null, false);
				if (visibleByPlayers(ae))
					game.getMessageService().write(
							messages.theFooIsKilledByTheNegationPotion(ae, !solveSpill),
							PotionKind.NEGATION.getIColor());
			} else {
				final Attributes attrs = ae.getAttributes();
				boolean tekEffect = false;
				for (EffectKind tek : EffectKind.values()) {
					if (tek.isRemovedByNegationPotion() && attrs.hasEffect(tek)) {
						removeEffectAndExtraIfAny(attrs, tek);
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
					game.getMessageService().write(messages.thePotionHasNoEffect(ae));
				if (visibleByPlayers(ae)) {
					if (spellEffect)
						game.getMessageService().write(messages.theFooSeemsToHaveForgottenSomething(ae),
								PotionKind.NEGATION.getIColor());
					else if (!tekEffect)
						game.getMessageService().write(messages.thePotionHasNoEffect(ae));
				}
			}
			return;
		}
		case TELEPATHY: {
			final Attributes attrs = ae.getAttributes();
			attrs.addTemporaryEffect(EffectKind.TELEPATHY,
					/* Use Telepathy.getDuration() */-1);
			final boolean player = ae.isPlayer();
			if (player)
				game.getMessageService().write(messages.youFeelNearbyCreaturesAndMagic());
			final int level = attrs.getLevel(EffectKind.TELEPATHY);
			if (level == 3) {
				/* Good for you :-) */
				attrs.addLastingEffect(EffectKind.PERMANENTLY_TELEPATHIC);
				if (player) {
					game.getMessageService().write(messages.youBecomePermanentlyTelepathic(),
							PotionKind.TELEPATHY.getIColor());
					game.getAchievementsCenter().recordAchievement(Achievement.PERMANENTLY_TELEPATHIC);
				}
				attrs.removeEffect(EffectKind.TELEPATHY);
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

			for (EffectKind tek : EffectKind.values()) {
				final Attributes attrs = ae.getAttributes();
				if (tek.isRemovedByLifePotion())
					removeEffectAndExtraIfAny(attrs, tek);
			}

			final boolean anim;
			if (ae.isPlayer()) {
				game.getMessageService().write(messages.yourHealthIncreasesFooPourcent(pourcent));
				anim = true;
			} else if (visibleByPlayers(ae)) {
				game.getMessageService().write(messages.theFooLooksHealthier(ae, true, !atFullHealth));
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

	private void removeEffectAndExtraIfAny(Attributes attrs, EffectKind tek) {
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
		case STONE_HEART:
		case PERMANENTLY_TELEPATHIC:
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
