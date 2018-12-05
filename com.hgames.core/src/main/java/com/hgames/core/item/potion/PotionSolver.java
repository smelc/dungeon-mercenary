package com.hgames.core.item.potion;

import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.statuspanel.HealthPotionAnimation;
import com.hgames.core.animations.statuspanel.LifeOrStoneHeartPotionAnimation;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.AnimateLightSourceKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.ThrowableItemSolver;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.scheduling.PotionSpillEvent;
import com.hgames.core.sound.Sounds;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * What happens when something is done with a potion. This class provides both
 * the implementation for what happens when drinking a potion and a potion spill
 * (throw). For spilling, it delegates to a gdx-dependant subclass, that in
 * turns delegate to {@link PotionSpillEvent}, that in turns delegates to this
 * class with {@link #solveSpill} being {@code true} ({@link #pak} being
 * {@link PotionActionKind#DRINK}).
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public class PotionSolver<I extends ILevelIdentifier, T> extends ThrowableItemSolver<I, T, Potion> {

	protected final PotionActionKind pak;
	protected final boolean solveSpill;

	/**
	 * This constructor should only be called directly when solving a spill event
	 * (i.e. with solveSpill true).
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
	public PotionSolver(Game<I, T> game, IAnimate actor, Potion potion, PotionActionKind pak, boolean solveSpill,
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
			 * We'll build a ThrowSolver that will handle 'shouldSuggestPanelShortcut' on
			 * its own.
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
	public final boolean mayAffect(IMapCell mc, Coord coord) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) ae.getLevel();
		assert level != null;
		return level == null ? false : PotionSpillEvent.mayAffect(game, level, item, mc, coord);
	}

	@Override
	public final PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
		switch (item) {
		case FURY:
		case HEALTH:
		case LIFE:
		case MANY_COLORS:
		case POISON_IMMUNITY:
		case STONE_HEART:
		case TELEPATHY:
			return PathChoosingSolver.ThrowableOrSpellTarget.ALLY_OR_ITSELF;
		case NEGATION:
			return PathChoosingSolver.ThrowableOrSpellTarget.ENEMY;
		}
		throw Utils.newUnmatchedISE(item);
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
	public boolean requiresConfirmationWhenAppliedAt(IAnimate animate) {
		switch (item) {
		case FURY:
		case HEALTH:
		case LIFE:
		case POISON_IMMUNITY:
		case TELEPATHY:
		case STONE_HEART:
			/* Because it is positive */
			return ae.getTeam().adversaries(animate.getTeam());
		case NEGATION:
			/* Because it is negative */
			return ae.getTeam().allies(animate.getTeam(), true);
		case MANY_COLORS:
			/* Because it is ambiguous */
			return false;
		}
		throw Utils.newUnmatchedISE(item);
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
		return ae.getFullHealth() + LIFE_POTION_LIFE_INCREASE;
	}

	/**
	 * @param ae
	 * @return The full health that {@code ae} would have if he drinks a heart of
	 *         stone potion.
	 */
	public static int getStoneHeartPotionFullHealth(IAnimate ae) {
		return ae.getFullHealth() + STONE_HEART_POTION_LIFE_INCREASE;
	}

	public static final int POISON_IMMUNITY_DURATION = 16;
	private static final int LIFE_POTION_LIFE_INCREASE = 10;
	private static final int STONE_HEART_POTION_LIFE_INCREASE = 25;

	/**
	 * @param ae
	 * @return The life increase, in percents, if {@code ae} drinks a life potion.
	 */
	public static int getLifePotionPercentIncrease(IAnimate ae) {
		final int nowFH = ae.getFullHealth();
		final int nextFH = getLifePotionNextFullHealth(ae);
		final int increase = nextFH - nowFH;
		return Math.round((100 * increase) / nowFH);
	}

	/**
	 * @param ae
	 * @return The life increase, in percents, if {@code ae} drinks a stone heart
	 *         potion.
	 */
	public static int getStoneHeartPotionPercentIncrease(IAnimate ae) {
		final int nowFH = ae.getFullHealth();
		final int nextFH = getStoneHeartPotionFullHealth(ae);
		final int increase = nextFH - nowFH;
		return Math.round((100 * increase) / nowFH);
	}

	private final void solve0() {
		switch (pak) {
		case DRINK: {
			drinkOrSpill();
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

	private void drinkOrSpill() {
		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Solving " + (solveSpill ? "spill" : "drink") + " of " + item + " on " + ae);
		final IMessages messages = game.getMessages();
		final IMessageService ms = game.getMessageService();
		final boolean drinkOrSpill = !solveSpill;
		final boolean killedByNegation = item == Potion.NEGATION && ae.getMonsterKind().isAnimatedPurelyByMagic;
		final boolean visible = visibleByPlayers(ae);
		if (solveSpill) {
			if (visible) {
				if (!killedByNegation)
					ms.write(messages.thePotionSpillsOnTheFoo(ae, item));
				/* else another message written below */

				game.getScreen().playSound(Sounds.sfx100v2_misc_21);
			}
		} else {
			if (ae.isPlayer())
				game.getAchievementsCenter().recordAchievement(Achievement.BARFLY);
			ae.getInventory().removeOne(item);
		}
		switch (item) {
		case FURY: {
			assert !killedByNegation;
			final Attributes attrs = ae.getAttributes();
			if (visibleByPlayers(ae)) {
				if (!solveSpill)
					ms.write(messages.forgettingAllHisWoundsTheFooEntersARagingFury(ae, drinkOrSpill));
				/* else a message was written above */
			}
			attrs.addTemporaryEffect(EffectKind.FURY, /* FURY.getDuration() will be used */-1);
			return;
		}
		case HEALTH: {
			final int currentHealth = ae.getHealth();
			final int fullHealth = ae.getFullHealth();
			final boolean hasEffect = currentHealth < fullHealth;
			ae.setHealth(fullHealth);
			if (visibleByPlayers(ae)) {
				ms.write(messages.theFooLooksHealthier(ae, Boolean.FALSE, hasEffect));
				if (hasEffect)
					game.getAnimationsPerformer()
							.enqueueStatusPanelAnimation(new HealthPotionAnimation(ae, currentHealth, fullHealth));
			}
			return;
		}
		case LIFE: {
			if (Animates.drankStoneHeart(ae)) {
				ms.write(messages.thePotionHasNoEffect(item, ae));
				return;
			}

			final int currentFH = ae.getFullHealth();
			final int nfh = getLifePotionNextFullHealth(ae);
			final int pourcent = getLifePotionPercentIncrease(ae);
			final boolean atFullHealth = ae.getHealth() == currentFH;
			ae.setFullHealth(nfh);
			ae.setHealth(nfh);

			final Attributes attrs = ae.getAttributes();
			for (EffectKind tek : EffectKind.values()) {
				if (tek.isRemovedByLifePotion())
					removeEffectAndExtraIfAny(attrs, tek);
			}

			final boolean anim;
			if (ae.isPlayer()) {
				ms.write(messages.yourHealthIncreasesFooPourcent(pourcent));
				anim = true;
			} else if (visibleByPlayers(ae)) {
				ms.write(messages.theFooLooksHealthier(ae, Boolean.TRUE, !atFullHealth));
				anim = true;
			} else
				anim = false;

			if (anim)
				game.getAnimationsPerformer()
						.enqueueStatusPanelAnimation(new LifeOrStoneHeartPotionAnimation(ae, currentFH, nfh, true));
			return;
		}
		case MANY_COLORS: {
			final boolean hasAlready = Animates.isOfManyColors(ae);
			ae.getAttributes().addTemporaryEffect(EffectKind.MANY_COLORS, /* Rely on EffectKind::getDuration() */ -1);
			if (visible) {
				final Level<?, ?> level = ae.getLevel();
				assert level != null;
				if (level != null) {
					final IAnimation anim = IAnimation.Sequence.createNineCircleGradient(ae.getLevel(), ae.toCoord(),
							Colors.BLACK, Colors.WHITE, false);
					game.getAnimationsPerformer().enqueueAnimation(anim);
				}
				ms.write(messages.theFooBecomesOfManyColors(ae, hasAlready, !solveSpill));
			}
			return;
		}
		case NEGATION: {
			if (killedByNegation) {
				@SuppressWarnings("unchecked")
				final Level<I, T> level = (Level<I, T>) ae.getLevel();
				ae.kill();
				if (level == null)
					Global.errLog(Tags.GAME, "Killing a level-less monster with a negation potion: " + ae);
				else
					level.remove(game, ae, true, null, false);
				if (visibleByPlayers(ae))
					ms.write(messages.theFooIsKilledByTheNegationPotion(ae, !solveSpill), Potion.NEGATION.getIColor());
			} else {
				final Attributes attrs = ae.getAttributes();
				final boolean player = ae.isPlayer();
				boolean tekEffect = false;
				{
					for (EffectKind tek : EffectKind.values()) {
						if (tek.isRemovedByNegationPotion(false) && attrs.hasEffect(tek)) {
							removeEffectAndExtraIfAny(attrs, tek);
							tekEffect |= true;
						}
					}
				}
				boolean lightEffect = false;
				{
					final AnimateLightSourceKind alsk = ae.getMonsterKind().getLightSourceKind();
					if (alsk != null && alsk.isRemovedByNegation() && !Animates.isNegated(ae)) {
						lightEffect |= true;
						attrs.addLastingEffect(EffectKind.NEGATED);
						/* Light source was cleared, update environment accordingly: */
						ae.getLevel().getFovService().requestColorLightsUpdate(game, ae);
					}
				}
				boolean spellEffect = false;
				if (player) {
					/* Players' spells are in its Inventory */
					final IInventory inventory = ae.getInventory();
					final List<Spell> spells = inventory == null ? null : inventory.getSpells();
					if (spells != null) {
						final int nbs = spells.size();
						for (int i = 0; i < nbs; i++) {
							final Spell spell = spells.get(i);
							if (spell == null || spell.isBlank())
								continue;
							spell.drain();
							spellEffect |= true;
						}
					}
				} else {
					/* Monsters' spells are in SpellBook */
					final SpellBook spellBook = attrs.getSpellBook();
					if (spellBook != null) {
						for (SpellKind sk : SpellKind.values()) {
							if (sk.isDrainedByNegationPotion(player))
								spellEffect |= spellBook.drainSpell(sk);
						}
					}
				}
				final boolean someEffect = tekEffect || lightEffect || spellEffect;
				if (player && !someEffect)
					ms.write(messages.thePotionHasNoEffect(item, ae));
				if (visibleByPlayers(ae)) {
					if (spellEffect) {
						ms.write(
								player ? messages.theFooSpellsAreDrained(ae)
										: messages.theFooSeemsToHaveForgottenSomething(ae),
								Potion.NEGATION.getIColor());
					} else if (lightEffect)
						ms.write(messages.theFooAuraFades(ae));
					else if (!tekEffect)
						ms.write(messages.thePotionHasNoEffect(item, ae));
				}
			}
			return;
		}
		case POISON_IMMUNITY: {
			final Attributes attrs = ae.getAttributes();
			boolean effect = attrs.removeEffect(EffectKind.MASTER_OF_RATS_POISONOUS);
			effect |= attrs.removeEffect(EffectKind.POISONED);
			if (visibleByPlayers(ae))
				ms.write(messages.theFooDrinksThePoisonImmunityPotion(ae, drinkOrSpill, effect));
			attrs.addTemporaryEffect(EffectKind.POISON_IMMUNE, POISON_IMMUNITY_DURATION);
			return;
		}
		case TELEPATHY: {
			final Attributes attrs = ae.getAttributes();
			attrs.addTemporaryEffect(EffectKind.TELEPATHY, /* Use Telepathy.getDuration() */-1);
			final boolean player = ae.isPlayer();
			if (player)
				game.getMessageService().write(messages.youFeelNearbyCreaturesAndMagic());
			final int level = attrs.getLevel(EffectKind.TELEPATHY);
			if (level == 3) {
				/* Good for you :-) */
				attrs.addLastingEffect(EffectKind.PERMANENTLY_TELEPATHIC);
				if (player) {
					game.getMessageService().write(messages.youBecomePermanentlyTelepathic(),
							Potion.TELEPATHY.getIColor());
					game.getAchievementsCenter().recordAchievement(Achievement.PERMANENTLY_TELEPATHIC);
				}
				attrs.removeEffect(EffectKind.TELEPATHY);
			}
			return;
		}
		case STONE_HEART: {
			final Attributes attrs = ae.getAttributes();
			if (attrs != null && attrs.hasEffect(EffectKind.STONE_HEART)) {
				ms.write(messages.thePotionHasNoEffect(item, ae));
				return;
			}

			final int currentFH = ae.getFullHealth();
			final int nfh = getStoneHeartPotionFullHealth(ae);
			final int pourcent = getStoneHeartPotionPercentIncrease(ae);
			final boolean atFullHealth = ae.getHealth() == currentFH;
			ae.setFullHealth(nfh);
			ae.setHealth(nfh);

			attrs.addLastingEffect(EffectKind.STONE_HEART);

			final boolean anim;
			if (ae.isPlayer()) {
				ms.write(messages.theFooDrinksTheStoneHeartPotion(ae, drinkOrSpill));
				ms.write(messages.yourHealthIncreasesFooPourcent(pourcent));
				anim = true;
			} else if (visibleByPlayers(ae)) {
				ms.write(messages.theFooDrinksTheStoneHeartPotion(ae, drinkOrSpill));
				ms.write(messages.theFooLooksHealthier(ae, Boolean.TRUE, !atFullHealth));
				anim = true;
			} else
				anim = false;

			if (anim)
				game.getAnimationsPerformer()
						.enqueueStatusPanelAnimation(new LifeOrStoneHeartPotionAnimation(ae, currentFH, nfh, false));
			return;
		}
		}
		throw Utils.newUnmatchedISE(item);
	}

	private void removeEffectAndExtraIfAny(Attributes attrs, EffectKind tek) {
		if (!attrs.hasEffect(tek))
			return;
		attrs.removeEffect(tek);

		switch (tek) {
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case ON_FIRE:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case NEGATED:
		case PARALYSIS:
		case POISONED:
		case PROTECTION:
		case RELOADING:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case PERMANENTLY_TELEPATHIC:
		case POISON_IMMUNE:
		case MASTER_OF_RATS_POISONOUS:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			/* Nothing extra to do */
			return;
		case MONOCHROMATISM:
			/* Extra stuff to do */
			game.setColorFilter(null);
			return;
		}
		throw Exceptions.newUnmatchedISE(tek);
	}

}
