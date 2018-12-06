package com.hgames.core.attack;

import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HEffect;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame.ColorFilterKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.SpecialAttackKind;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MKind;
import com.hgames.core.move.MoveOption;
import com.hgames.core.sound.SoundKind;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
@SuppressWarnings("serial")
public abstract class BinaryAttackSolver<I extends ILevelIdentifier, T> extends IAttackSolver.Skeleton<I, T, IAnimate> {

	protected final IAnimate attacked;
	private /* @Nullable */ Boolean isAttackedVisible;

	protected /* @Nullable */ MoveOption moption;

	protected boolean useCritics = false;

	private boolean lastWeaponDamageUsedSlaying = false;

	public static final float SLAYING_DEFENSE_MULTIPLIER = 0.33f;
	/**
	 * The runic level to which {@link EffectKind#MASTER_OF_RATS_POISONOUS} is
	 * equivalent to.
	 */
	public static final int POISONOUS_LEVEL = 3;

	private static final Boolean DEBUG = Boolean.FALSE;

	protected BinaryAttackSolver(Game<I, T> game, IAnimate attacker, IAnimate attacked) {
		super(game, attacker);
		this.attacked = attacked;
	}

	public final boolean isAttackedVisible() {
		if (isAttackedVisible == null) {
			/* Need to compute it */
			final boolean bval = attacked.isPlayer() || (attacked.hasLevel()
					&& attacked.getLevel().getFovService().visibleByPlayersFOV(attacked.getX(), attacked.getY()));
			isAttackedVisible = Boolean.valueOf(bval);
			assert isAttackedVisible != null;
		}
		return isAttackedVisible.booleanValue();
	}

	public final boolean isAnyVisible() {
		return isAttackerVisible() || isAttackedVisible();
	}

	protected abstract /* @Nullable */ ContactSpecialAttackSolver<I, T> getSpecialSolver();

	protected int getWeaponDamage(/* @Nullable */ Weapon w) {
		/* rhs must be consistent with WeaponImpl.get{Min,Max}Damage */
		final boolean isRanged = w != null && w.getWeaponKind().isRangedWeapon();
		final int base = getWeaponSSDamage(w, true, !isRanged);

		/* fury bonus */
		/* If this is changed, so should fury's description */
		final int fbonus = isRanged ? 0 : attacker.getAttributes().getFuryLevel(true, true);
		/* blood lust multiplier */
		final int blbonus = (!isRanged && 0 < attacked.getAttributes().getLevel(EffectKind.BLOOD_LUST)) ? 1 : 0;
		/* paralysis||praying multiplier: paralyzed enemies takes thrice damages */
		final int pbonus = Animates.isParalyzed(attacked) || Animates.isPraying(attacked) ? 2 : 0;
		final int result = (1 + fbonus + pbonus + blbonus) * base;

		return result;
	}

	/** @return The damage with slaying and strenght counted (if requested) */
	protected int getWeaponSSDamage(/* @Nullable */ Weapon w, boolean slaying, boolean strength) {
		final int base = getWeaponRootDamage(w);
		/* slaying bonus */
		final int slayingBonus = (w == null || !slaying) ? 0 : getSlayingDamageBonus(w, attacked);
		assert 0 <= slayingBonus;
		/* strength bonus */
		final IInventory inventory = attacker.getInventory();
		final int strengthBonus = (inventory == null || !strength) ?
				0 : inventory.getSumOfWornRings(RingKind.STRENGTH);
		return base + slayingBonus + strengthBonus;
	}

	protected int getSlayingDamageBonus(/* @Nullable */ Weapon w, IAnimate hit) {
		lastWeaponDamageUsedSlaying = false;
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;
		final IRunic r = w.getRunicOfKind(weakness);
		final int runicLevel = r == null ? 0 : r.getLevel();
		if (runicLevel == 0)
			return 0;
		final IRNG stable = game.getStableRNG();
		final int proba = IRunic.Util.probability(game.getTitle(), weakness, runicLevel, Trigger.WEAPON);
		if (proba == 100 || stable.nextInt(101) <= proba) {
			lastWeaponDamageUsedSlaying = true;
			return getSlayingAttackOrDamageIncrease(runicLevel);
		} else
			return 0;
	}

	/**
	 * @param first
	 *            Whether it's the right hand weapon
	 *            {@link IInventory#getFirstWieldedWeapon()} or the left hand weapon
	 *            {@link IInventory#getSecondWieldedWeapon()}.
	 * @return Whether the attack hits.
	 */
	protected boolean hits(/* @Nullable */ Weapon weapon, boolean first) {
		final Attributes attackedAttrs = attacked.getAttributes();
		if (!attackedAttrs.discovered) {
			/* #attacked wasn't discovered: he becomes discovered */
			attackedAttrs.discovered = true;
		}

		final Attributes attackerAttrs = attacker.getAttributes();
		final IRNG stable = game.getStableRNG();
		final IMessages msgs = game.getMessages();

		final /* @Nullable */ ContactSpecialAttackSolver<I, T> special = getSpecialSolver();
		assert special == null || game.getTitle().useSpecialAttacks();

		final boolean autoHits;
		final boolean hits;
		if (attackedAttrs.hasEffect(EffectKind.PARALYSIS))
			/* Attacked element is paralyzed: auto hit */
			autoHits = true;
		else if (!attackerAttrs.discovered) {
			if (isAttackerVisible()) {
				addInfo(msgs.theNinjaUnravelsHisHidingCloak(attacker), Colors.MESSAGES_REDISH);
				/* He gets discovered, as he is visible */
				attackerAttrs.discovered = true;
			}
			/* A ninja attacks while being hidden: he automatically hits */
			autoHits = true;
		} else if (special != null && ContactSpecialAttackSolver.specialRequested(moption, attacker, first)
				&& special.specialApplies(weapon, true)) {
			if (stable.nextInt(101) <= getSpecialLikeliness(attacker.getInventory(), weapon)) {
				special.applySpecial(weapon);
				/* No further damage must be dealt */
				return false;
			} else {
				if (isAttackerVisible())
					addInfo(msgs.theFooMissesItsSpecialAttack(attacker, weapon));
				return false;
			}
		} else
			autoHits = false;

		if (autoHits)
			hits = true;
		else {
			final boolean rangedAttack = weapon != null && weapon.getWeaponKind().isRangedWeapon();
			final short attack = getAttack(attacker, attacked, weapon, null, null);
			final short evasion = getEvasion(attacked, rangedAttack, true, null, null); // Can be negative
			final short noShieldEvasion = getEvasion(attacked, rangedAttack, false, null, null); // Can be negative
			assert noShieldEvasion <= evasion;
			final short shieldContrib = (short) (evasion - noShieldEvasion);
			assert 0 <= shieldContrib;

			final int attackRoll = stable.nextInt(21);
			final int attackTotal = attackRoll + attack;
			final int defenseRoll = stable.nextInt(21);
			final int defenseTotal = defenseRoll + evasion;
			hits = attackTotal > defenseTotal;
			final boolean lastHitBlockedByShield = !hits && (attackTotal > (defenseTotal - shieldContrib));
			assert !(lastHitBlockedByShield && hits);
			assert !lastHitBlockedByShield || shieldContrib > 0;

			if (DEBUG.booleanValue()) {
				Global.infoLog(Tags.COMBAT, (attack + "+" + attackRoll) + " > " + (evasion + "+" + defenseRoll) + ": "
						+ (hits ? "PASS" : "FAIL"));
				if (lastHitBlockedByShield)
					Global.infoLog(Tags.COMBAT, "Shield helped");
			}
			if (lastHitBlockedByShield) {
				handleArmorOrShieldRunics(weapon, -1, false);
				if (isAttackedVisible()) {
					final boolean text = game.isBackendAsciiOrPixels() || !attacked.isPlayer();
					if (text) 
						addInfo(msgs.block(attacked, attacker, attacked.toCoord()));
					else {
						assert attacked.isPlayer();
						final StandaloneTileMachine machine =
							  StandaloneTileMachine.create(game.getTitle(), Tile.SWORDMAN_BLUE_BUCKLER);
						addAnimation(new IAnimation.Tint(attacked, /*unused*/ com.hgames.lib.color.Colors.WHITE, machine));
					}
				}
			}
		}
		if (isAnyVisible()) {
			if (hits) playHitSound();
			else 	  playMissSound();
		}
		return hits;
	}

	/**
	 * @param dealer
	 *            The weapon whose blow is being blocked by {@link #attacked}'s
	 *            shield or armor.
	 * @param damageDealt
	 *            The damage dealt or anything negative if the block is being
	 *            blocked by a shield.
	 */
	protected void handleArmorOrShieldRunics(/* @Nullable */Weapon dealer, int damageDealt, boolean armorOrShield) {
		assert (armorOrShield && 0 <= damageDealt) || (!armorOrShield && damageDealt < 0);
		final boolean rangedAttack = dealer != null && dealer.getWeaponKind().isRangedWeapon();
		if (rangedAttack && !attacker.toCoord().isAdjacent(attacked.toCoord()))
			/* Defensive runics do not apply remotely */
			return;

		final IInventory inventory = attacked.getInventory();
		final ItemWithRunics blocker = inventory == null ? null
				: (armorOrShield ? inventory.getWornArmor() : inventory.getSecondHand());
		if (blocker == null) {
			Global.errLog(Tags.GAME,
					"Unexpected state in " + getClass().getSimpleName() + "::handleShieldOrArmorRunics");
			return;
		}
		final Trigger trigger = armorOrShield ? Trigger.ARMOR : Trigger.SHIELD;
		final IRunics runics = blocker.getRunics();
		if (runics == null)
			return;
		for (IRunic runic : runics.getNonVanillaRunics()) {
			final RunicKind now = runic.getRunicKind();
			final int level = Item.Util.getLevel(blocker, now);
			switch (now) {
			case QUIETUS:
				handleQuietus(level, trigger);
				continue;
			case FORCE:
				handleForce(level, blocker);
				continue;
			case LIGHTNING:
				handleLightning(level, trigger);
				continue;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				final RunicKind weakness = attacker.getRace().getWeakness();
				if (weakness == now) {
					/*
					 * A monster with a weakness hits a shield or armor with the corresponding
					 * runics, he takes 33% damages per slaying level.
					 */
					final float multiplier = (blocker == null ? 0 : blocker.getLevel(now)) * SLAYING_DEFENSE_MULTIPLIER;
					final int base = getWeaponSSDamage(dealer, false, false);
					final int damages = Math.round(multiplier * base);
					if (0 < damages) {
						doDamages(attacked, attacker, damages, false);
						if (isAttackedVisible())
							addInfo(game.getMessages().theFooGrimacesAsHeHitsTheDefenseOfBlah(attacker, armorOrShield,
									attacked), null);
					}
				}
				continue;
			case PARALYSIS:
				handleParalysis(level, trigger);
				continue;
			case POISON:
				handlePoison(level, trigger);
				continue;
			case VAMPIRISM:
				handleVampirism(level, trigger, damageDealt, blocker);
				continue;
			case VANILLA:
				Global.errLog(Tags.GAME, getClass().getSimpleName() + ": Vanilla runic should have been filtered out");
				continue;
			}
			throw Exceptions.newUnmatchedISE(now);
		}
	}

	protected /* @Nullable */Weapon getFirstWeapon(IAnimate e) {
		final IInventory inventory = e.getInventory();
		return inventory == null ? null : inventory.getFirstWieldedWeapon();
	}

	protected /* @Nullable */Weapon getSecondWeapon(IAnimate e) {
		final IInventory inventory = e.getInventory();
		if (inventory == null)
			return null;
		else {
			final Weapon first = inventory.getFirstWieldedWeapon();
			final Weapon snd = inventory.getSecondWieldedWeapon();
			if (first == null && snd != null)
				Global.errLog(Tags.GAME,
						"Weird state: first weapon is null, but second weapon is not. Proceeding anyway.");
			return snd;
		}
	}

	/**
	 * This method handles the bonuses of {@code w} (slaying) and the attacker
	 * (fury) and the paralysis of the attacked, i.e. stuff that are valid for a
	 * direct contact attack.
	 * 
	 * <p>
	 * Hence, effects of runics should very likely not go through this method.
	 * </p>
	 * 
	 * @param w
	 *            The weapon dealing the damages, or null.
	 */
	protected void dealDamage(/* @Nullable */Weapon w, boolean tellDamages) {
		final Trigger trigger = Trigger.WEAPON;

		handleQuietus(Item.Util.getLevel(w, RunicKind.QUIETUS), trigger);
		if (attacked.isDead())
			/* No need to tell the kill message, quietus did it */
			return;

		final Level<?, ?> attackedLevel = attacked.getLevel();
		assert attackedLevel != null;

		final IMessages msgs = game.getMessages();

		boolean critical = false;
		if (useCritics && w != null && attacker != null) {
			final short crit = Animates.critical(attacker, w, null, null);
			assert 0 <= crit && crit <= 20;
			final int roll = game.getStableRNG().nextInt(20 + 1);
			critical |= roll >= crit;
		}
		final int damageToDeal = getWeaponDamage(w) * (
				critical ? (2 + (w == null ? 0 : w.getWeaponKind().critical()))
				         : 1);
		final int damageDealt;

		if (0 < damageToDeal) {
			damageDealt = doDamages(attacker, attacked, damageToDeal, false);
			if (critical)
				addPInfo(attacker.toCoord(), game.getMessages().bundle_get("Critical"), Colors.MESSAGES_REDISH);
			if (lastDamagesWereReducedByArmor())
				handleArmorOrShieldRunics(w, damageDealt, true);
			final boolean kill = attacked.isDead();
			if (kill && w == null && attacker.isPlayer())
				game.getAchievementsCenter().recordAchievement(Achievement.CHUCK_NORRIS);
			if (isAnyVisible() && tellDamages) {
				final boolean slaying = lastWeaponDamageUsedSlaying;
				if (slaying)
					addInfo(msgs.yourFooGlowsAsYouHitTheBlah(attacker, w, attacked.getRace().getWeakness(), attacked),
							attacked.getRace().getWeakness().getColor());
				else if (game.isBackendAsciiOrPixels())
					addInfo(msgs.dealtDamageWithTo(attacker, w, attacked, kill));
				/* else the backend is pixels, damages were shown with red tinting */
				if (slaying && kill)
					addInfo(msgs.kills(attacker, attacked));
			}
			/*
			 * Handle black spider business, after the "The spider stings you message"; so
			 * that "You become colorblind" is written after.
			 */
			if (0 < damageDealt && attacked.isPlayer() && attacker.getAttackerKind() == AttackerKind.ANIMATE_ELEMENT) {
				if (attacker.getMonsterKind() == MKind.SPIDER_BLACK) {
					attacked.getAttributes().addTemporaryEffect(EffectKind.MONOCHROMATISM, -1);
					game.setColorFilter(ColorFilterKind.MONOCHROMATIC);
					addInfo(game.getMessages().youBecomeColorblind());
				}
			}
		} else
			damageDealt = 0;

		handleVampirism(Item.Util.getLevel(w, RunicKind.VAMPIRISM), trigger, damageDealt, w);

		handleLightning(Item.Util.getLevel(w, RunicKind.LIGHTNING), trigger);

		/*
		 * Paralysis gets resolved after its multiplying modifier. Yep, otherwise it
		 * would be overkill.
		 */
		handleParalysis(Item.Util.getLevel(w, RunicKind.PARALYSIS), trigger);

		handlePoison(Item.Util.getLevel(w, RunicKind.POISON), trigger);

		final boolean rangedAttack = w != null && w.getWeaponKind().isRangedWeapon();
		if (!rangedAttack)
			handlePoisonous(trigger);

		/*
		 * Because force is resolved after paralysis, it can send flying a paralyzed
		 * monster. Kickass!
		 */
		handleForce(Item.Util.getLevel(w, RunicKind.FORCE), w);
	}

	protected void handleQuietus(int quietusLevel, Trigger trigger) {
		if (quietusLevel == 0)
			/* No quietus */
			return;

		final boolean attack = trigger.isAttack();
		final IAnimate hit = attack ? attacked : attacker;
		final RunicKind rkind = RunicKind.QUIETUS;
		if (hit.isDead() || hit.isImmuneTo(rkind, true))
			/* Nothing to do */
			return;

		final IAnimate dealer = attack ? attacker : attacked;

		final HTitle<I> title = game.getTitle();
		final int probability = IRunic.Util.probability(title, rkind, quietusLevel, trigger);
		final IRNG stable = game.getStableRNG();
		if (stable.nextInt(101) <= probability) {
			/* Quietus triggers! */
			if (isAttackedVisible()) {
				addAnimation(IAnimation.Tint.create(attacker.getLevel(), attacked.toCoord(),
						rkind.getColor(), /* doesn't matter */ false));

				/* The quietus message will suffice */
				addDoNotTellKill(hit);

				final IMessages msgs = game.getMessages();
				final IColor color = rkind.getColor();

				addPInfo(hit.toCoord(), msgs.presentRunicKind(rkind), color);
			}

			doDamages(dealer, hit, hit.getHealth(), true);
		}
	}

	/**
	 * @param damageDealt
	 *            The damages dealt if this is an attack or -1 if {@code item} is a
	 *            defense one.
	 * @param item
	 *            The item causing vampirism.
	 */
	protected void handleVampirism(final int vampirismLevel, Trigger trigger, int damageDealt, Item item) {
		if (damageDealt == 0)
			return;

		final boolean attack = trigger.isAttack();
		/* The one holding the vampirism blade or the vampirism shield/armor */
		final IAnimate suckingAE = attack ? attacker : attacked;
		final IAnimate suckedAE = attack ? attacked : attacker;

		if (suckedAE.isDead())
			return;
		final int sucked = getSuckedDamages(vampirismLevel, damageDealt);
		if (sucked == 0)
			return;

		final int fh = suckingAE.getFullHealth();
		final int h = suckingAE.getHealth();
		final int missing = fh - h;

		if (missing == 0)
			/* Sucker is at full life, no need to suck anything */
			return;
		else if (missing < 0) {
			Global.errLog(Tags.COMBAT,
					"Unexpected state in " + getClass().getSimpleName() + " when applying vampirism");
			return;
		}

		final int probability = IRunic.Util.probability(game.getTitle(), RunicKind.VAMPIRISM, vampirismLevel, trigger);
		final IRNG stable = game.getStableRNG();
		if (probability < stable.nextInt(101))
			/* Doesn't trigger */
			return;

		final IMessages msgs = game.getMessages();
		final boolean ascii = game.isBackendAsciiOrPixels();
		final HTitle<I> title = game.getTitle();

		if (suckedAE.isImmuneTo(RunicKind.VAMPIRISM, true)) {
			if (visibleByPlayersFOV(suckedAE)) {
				if (ascii)
					addInfo(msgs.fooIsUnaffectedByBlah(suckedAE, RunicKind.VAMPIRISM, item, suckingAE));
				else
					addAnimation(new IAnimation.Tint(suckedAE, StandaloneTileMachine.forVampirised(title, false)));
			}
			return;
		}

		final int effectivelySucked = Math.min(missing, sucked);
		/* Math.min here is just a precaution */
		suckingAE.setHealth(Math.min(fh, h + effectivelySucked));

		final IColor vcolor = RunicKind.VAMPIRISM.getColor();

		if (visibleByPlayersFOV(suckingAE)) {
			if (ascii)
				addInfo(attack ? msgs.feelHealthierAsFooWeaponSucksUpTheBlahLife(suckingAE, (Weapon) item, suckedAE)
						: msgs.feelHealthierAsFooDefenseBlocksABlow(suckingAE, item, suckedAE), vcolor);
		}

		final Level<?, ?> level = suckingAE.getLevel();
		if (level == null) return;

		final IAnimation go = visibleByPlayersFOV(suckedAE) ?
				(ascii ? IAnimation.Tint.create(level, suckedAE.toCoord(), vcolor, false)
					: new IAnimation.Tint(suckedAE, StandaloneTileMachine.forVampirised(title, true)))
				: null;
		final IAnimation back = visibleByPlayersFOV(suckingAE) ?
				(ascii ? IAnimation.Tint.create(level, suckingAE.toCoord(), vcolor, false)
					: new IAnimation.Tint(suckingAE, StandaloneTileMachine.forVampiriser(title)))
				: null;
		/* create returns null if both 'go' and 'back' are null, intended */
		addAnimation(IAnimation.Sequence.create(go, back));
	}

	protected void handleLightning(final int lightningLevel, Trigger trigger) {
		if (lightningLevel <= 0)
			/* Nothing to do */
			return;

		final LightningSolver<I, T> lsolver = new LightningSolver<I, T>(game, attacker, lightningLevel, attacked,
				trigger.toLightningTrigger());
		lsolver.solve();
		lsolver.pourInto(this);
	}

	/**
	 * Beware that this method can mute the inventory (=> land in water => rust) of
	 * a pushed back element.
	 * 
	 * @param item
	 *            The item causing force
	 * @param trigger
	 *            {@code item}'s kind
	 */
	protected void handleForce(final int forceLevel, ItemWithRunics item) {
		if (0 < forceLevel) {
			final ForceSolver<I, T> fsolver = new ForceSolver<I, T>(game, attacker, item, attacked.toCoord()) {
				@Override
				protected int getProbability(int forceLevel_) {
					switch (trigger.getIWRKind()) {
					case ARMOR:
					case SHIELD:
					case WEAPON:
						final Trigger trig = trigger.getIWRKind().toTrigger();
						assert trig != null;
						return IRunic.Util.probability(game.getTitle(), RunicKind.FORCE, forceLevel_, trig);
					case RING:
						return 0;
					case SPELL:
						return 100;
					}
					throw Exceptions.newUnmatchedISE(trigger.getIWRKind());
				}
			};
			fsolver.solve();
			fsolver.pourInto(this);
		}
	}

	protected final void handleParalysis(int paralysisLevel, Trigger trigger) {
		final boolean attack = trigger.isAttack();
		final IAnimate hit = attack ? attacked : attacker;
		final IAnimate dealer = attack ? attacker : attacked;
		super.handleParalysis(dealer, paralysisLevel, hit, /* use paralysisLevel */ -1, trigger);
	}

	protected final void handlePoison(int poisonLevel, Trigger trigger) {
		super.handlePoison(poisonLevel, trigger.isAttack() ? attacked : attacker, -1, trigger);
	}

	protected final void handlePoisonous(Trigger trigger) {
		final Attributes attrs = attacker.getAttributes();
		if (attrs == null)
			return;
		final HEffect effect = attrs.getEffect(EffectKind.MASTER_OF_RATS_POISONOUS);
		if (effect == null)
			return;
		handlePoison(POISONOUS_LEVEL, trigger);
	}

	protected void playHitSound() {
		/* Do nothing */
	}

	protected void playMissSound() {
		/* Do nothing */
	}

	protected void playAttackedSound() {
		if (attacked == null) return;
		boolean monsterHit = false;
		switch (attacked.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
			monsterHit = true;
			break;
		case PLAYER:
		case PLAYER_ALLIES:
			break;
		}
		game.getScreen().playSoundKind(game.getDetailRNG(),
				monsterHit ? SoundKind.MONSTER_IS_HIT : SoundKind.PLAYER_OR_ALLY_IS_HIT);
	}


	protected void addPlayerDeathInfoIfAny() {
		if (attacked.isDead() && attacked.isPlayer())
			addInfo(game.getMessages().youDie(), Colors.MESSAGES_REDISH);
	}

	/** @return The damage dealt by {@code w}, the vanilla boost being considered */
	private int getWeaponRootDamage(/* @Nullable */Weapon w) {
		final IRNG stable = game.getStableRNG();
		if (w == null)
			/* Fists: 1-2 */
			return 1 + (stable.nextBoolean() ? 0 : 1);
		else {
			/* Can be negative */
			final int vanilla = w.getLevel(RunicKind.VANILLA);
			return Math.max(1, vanilla + w.getDamage().deal(stable));
		}
	}

	/**
	 * @param attacker
	 * @param attacked
	 * @param weapon
	 * @param rangedAttack
	 * @param buf
	 *            Where to record the modifiers
	 * @return
	 */
	public static short getAttack(IAnimate attacker, /* @Nullable */ IAnimate attacked, Weapon weapon,
			/*@Nullable*/ List<Pair<Short, String>> buf, /*@Nullable*/ IMessages msgs) {
		assert buf == null == (msgs == null);
		short result = attacker.getAttack(); 
		if (buf != null && 0 != result)
			buf.add(Pair.of(Short.valueOf(result), msgs.bundle_get("stat_base")));
		final boolean ranged = weapon != null && weapon.getWeaponKind().isRangedWeapon();
		if (!ranged && weapon != null && attacked != null) {
			final RunicKind weakness = attacked.getRace().getWeakness();
			if (weakness != null) {
				assert weakness.isSlaying();
				final IRunic runic = weapon.getRunicOfKind(weakness);
				if (runic != null) {
					final int level = runic.getLevel();
					assert 0 <= level;
					if (0 < level) {
						final short mod = (short) getSlayingAttackOrDamageIncrease(level);
						if (buf != null) {
							final String text = msgs.bundle_get("runic_" + weakness.name());
							buf.add(Pair.of(Short.valueOf(mod), text));
						}
						result += mod;
					}
				}
			}
		}
		return result;
	}

	/**
	 * @param animate
	 * @param againstRangedAttack
	 * @param buf
	 *            Where to record the modifiers. Won't contain any 0.
	 * @return
	 */
	public static short getEvasion(IAnimate animate, boolean againstRangedAttack, boolean considerShield,
			/* @Nullable */ List<Pair<Short, String>> buf, /* @Nullable */ IMessages msgs) {
		assert buf == null == (msgs == null);
		short evasion = animate.getEvasion();
		if (evasion != 0 && buf != null)
			buf.add(Pair.of(Short.valueOf(evasion), msgs.bundle_get("stat_base")));
		final IInventory inventory = animate.getInventory();
		/* Shield always contributes evasion, no matter if attack is ranged or not */
		final ItemWithRunics secondHand = inventory.getSecondHand();
		if (considerShield && secondHand != null && secondHand instanceof Shield) {
			final Shield shield = (Shield) secondHand;
			final ShieldKind shieldKind = shield.getShieldKind();
			final short mod = (short) (againstRangedAttack ? shieldKind.getRangedEvasion() : shieldKind.getDefense());
			evasion += mod;
			if (buf != null && mod != 0)
				buf.add(Pair.of(Short.valueOf(mod), msgs.bundle_get("shield")));
		}
		if (!againstRangedAttack) {
			/* Parry contributes evasion */
			if (inventory != null) {
				final Weapon weapon1 = inventory.getFirstWieldedWeapon();
				final Weapon weapon2 = inventory.getSecondWieldedWeapon();
				if (weapon1 != null) {
					final short mod = (short) weapon1.getParry();
					evasion += mod;
					if (buf != null && mod != 0) {
						final String text = msgs.bundle_get("weapon") + (weapon2 == null ? "" : " #1");
						buf.add(Pair.of(Short.valueOf(mod), text));
					}
				}
				if (weapon2 != null) {
					final short mod = (short) weapon2.getParry();
					evasion += mod;
					if (buf != null && mod != 0) {
						final String text = msgs.bundle_get("weapon") + " #2";
						buf.add(Pair.of(Short.valueOf(mod), text));
					}
				}
			}
		}
		return evasion;
	}

	/**
	 * @param level
	 * @return The modifier to attack/additional damage that a runic does for each
	 *         slaying {@code level} when it is applicable.
	 */
	public static int getSlayingAttackOrDamageIncrease(int level) {
		/* Each slaying level contributes two damage */
		return 0 < level ? level * 2 : 0;
	}

	/**
	 * @param level
	 * @param damageDealt
	 *            The damages dealt or -1 if unknown (for descriptions) or
	 *            irrelevant (shield block)
	 * @return The damages sucked by vampirism
	 */
	public static int getSuckedDamages(int level, int damageDealt) {
		return Math.min(level, damageDealt < 0 ? level : damageDealt);
	}

	public static int getSpecialLikeliness(IInventory dealer, /* @Nullable */ Weapon w) {
		if (w == null)
			/* Fists */
			return 0;
		final WeaponKind wk = w.getWeaponKind();
		if (!wk.hasSpecialAttack())
			return 0;
		final SpecialAttackKind sak = wk.toSpecialAttackKind();
		assert sak != null;
		int result = sak.getSpecialLikeness();
		result += getSpecialLikelinessBoostContribution(sak);
		result += getSpecialLikelinessDexterityContribution(dealer);
		return Math.min(result, 100);
	}

	public static int getSpecialLikelinessBoostContribution(/* @Nullable */ SpecialAttackKind sak) {
		return sak == null ? 0 : sak.getSpecialIncreasePerVanillaLevel();
	}

	public static int getSpecialLikelinessDexterityContribution(IInventory dealer) {
		int result = 0;
		final List<Ring> rings = dealer.getWornRings();
		if (rings != null) {
			final int nbr = rings.size();
			for (int i = 0; i < nbr; i++) {
				final Ring ring = rings.get(i);
				if (ring != null && ring.getRingKind() == RingKind.DEXTERITY)
					result += ring.getSpecialAttackSuccessBonus();
			}
		}
		return result;
	}
}
