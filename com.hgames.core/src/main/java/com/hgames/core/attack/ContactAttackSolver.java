package com.hgames.core.attack;

import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.IAttacker.AttackerKind;
import com.hgames.core.attack.LightningSolver.LightningTrigger;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HEffect;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame.ColorFilterKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryWithParts;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MKind;
import com.hgames.core.move.MoveOption;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * What happens when a player/monster hits another player/monster.
 * 
 * @author smelC
 */
public class ContactAttackSolver<T> extends BinaryAttackSolverSkeleton<T> {

	protected final /* @Nullable */ MoveOption moption;

	/** Whether the first hand (the right one) must be done. */
	protected final boolean doFirstHand;

	/** Whether the second hand (the left one) must be done. */
	protected final boolean doSecondHand;

	private final ContactSpecialAttackSolver<T> special;

	/**
	 * Whether this is the root solver of not. The root solver is responsible for
	 * handling attacks that have a 1 to n correspondences (axes).
	 */
	protected final boolean root;

	private static final float[] HIT_BUF = new float[4];

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 */
	public ContactAttackSolver(Game<T> game, IAnimate attacker, IAnimate attacked, /* @Nullable */ MoveOption moption) {
		this(game, attacker, attacked, true, moption, true, true);
	}

	protected ContactAttackSolver(Game<T> game, IAnimate attacker, IAnimate attacked, boolean root,
			/* @Nullable */ MoveOption moption, boolean doFirstHand, boolean doSecondHand) {
		super(game, attacker, attacked);
		assert attacker.getLevel() == attacked.getLevel();
		this.moption = moption;
		this.root = root;
		this.special = new ContactSpecialAttackSolver<T>(this);
		this.doFirstHand = doFirstHand;
		this.doSecondHand = doSecondHand;
	}

	/**
	 * @param level
	 * @param damageDealt
	 *            The damages dealt if this is an attack or -1 if {@code item} is a
	 *            defense one.
	 * @return The damages sucked by vampirism
	 */
	public static int getSuckedDamages(int level, int damageDealt) {
		return Math.min(level, damageDealt == -1 ? level : damageDealt);
	}

	/**
	 * @param w
	 * @param level
	 * @return The additional damages that {@code w} does for each slaying
	 *         {@code level} when it is applicable.
	 */
	public static int getSlayingDamageIncrease(Weapon w, int level) {
		/* Each slaying level counts as a +3 vanilla level */
		return 0 < level ? level * 3 : 0;
	}

	public static final float SLAYING_DEFENSE_MULTIPLIER = 0.33f;

	public static final int SWORD_SPECIAL_DAMAGE_PER_LEVEL = 2;

	@Override
	public void solve() {
		final RNG detail = game.getGlobal().detailRNG;
		int nbHits = 0;
		if (doFirstHand) {
			final boolean fstHit = hits(detail, true);
			if (fstHit) {
				dealDamage(detail, getFirstWeapon(attacker), true, true);
				nbHits++;
			}
		}

		/* Test adjacency, in case pushed by force */
		/* Test deadness, in case it got killed by the first attack */
		if (doSecondHand && attacked.toCoord().isAdjacent(attacker.toCoord()) && !attacked.isDead()) {
			final Weapon secondWeapon = getSecondWeapon(attacker);
			if (secondWeapon != null) {
				final boolean sndHit = hits(detail, false);
				if (sndHit) {
					dealDamage(detail, secondWeapon, false, true);
					nbHits++;
				}
			}
		}

		if (1 <= nbHits && attacker.getMonsterKind().isOgre()) {
			final Attributes attrs = attacker.getAttributes();
			attrs.addTemporaryEffect(EffectKind.SLOWNESS, 1);
		}

		final IMessages msgs = game.getMessages();

		if (attacked.isDead()) {
			if (attacked.isPlayer())
				addInfo(msgs.youDie(), Colors.MESSAGES_REDISH);
			/* else do nothing, it is done by the caller */
		}

		if (doFirstHand)
			solveAxeSwing(true);
		if (doSecondHand)
			solveAxeSwing(false);
	}

	/**
	 * @param detail
	 * @param first
	 *            Whether it's the right hand weapon
	 *            {@link InventoryWithParts#getFirstWieldedWeapon()} or the left
	 *            hand weapon {@link InventoryWithParts#getSecondWieldedWeapon()}.
	 * @return Whether the attack hits.
	 */
	protected boolean hits(RNG detail, boolean first) {
		final Attributes attackedAttrs = attacked.getAttributes();
		if (!attackedAttrs.discovered) {
			/* #attacked wasn't discovered: he becomes discovered */
			attackedAttrs.discovered = true;
		}

		final Attributes attackerAttrs = attacker.getAttributes();

		final Weapon dealer = first ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		final IMessages msgs = game.getMessages();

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
		} else if (ContactSpecialAttackSolver.specialRequested(moption, attacker, first)
				&& special.specialApplies(dealer, true)) {
			if (detail.nextInt(101) <= getSpecialLikeliness(attacker.getInventory(), dealer)) {
				special.applySpecial(dealer, first);
				/* No further damage must be dealt */
				return false;
			} else {
				if (isAttackerVisible())
					addInfo(msgs.theFooMissesItsSpecialAttack(attacker, dealer));
				return false;
			}
		} else
			autoHits = false;

		if (autoHits)
			hits = true;
		else {
			final float finalHitProbability = getHitProbability(attacker, dealer, first, attacked);
			final float accuracy = HIT_BUF[0];
			final float oneParryHitP = HIT_BUF[1];
			final float twoParryHitP = HIT_BUF[2];
			final float twoParryNShieldHitP = HIT_BUF[3];
			final IMessages messages = game.getMessages();
			if (Global.DEBUG) {
				if (attacked.isPlayer())
					Global.infoLog(Tags.GAME,
							"Probability of the " + messages.presentMonsterKind(attacker.getMonsterKind())
									+ " to hit you: " + finalHitProbability);
				else if (attacker.isPlayer())
					Global.infoLog(Tags.GAME, "Probability of you hitting the "
							+ messages.presentMonsterKind(attacked.getMonsterKind()) + ": " + finalHitProbability);
			}
			final int roll = detail.nextInt(101);
			hits = roll <= finalHitProbability;
			if (!hits) {
				/* Attack doesn't hit, did parry or shield or armor helped ? */
				if (oneParryHitP < accuracy && oneParryHitP <= roll) {
					if (isAttackedVisible())
						addInfo(messages.parry(attacked, attacker, attacked.getInventory().getFirstWieldedWeapon()),
								null);
				} else if (twoParryHitP < oneParryHitP && twoParryHitP <= roll) {
					if (isAttackedVisible())
						addInfo(messages.parry(attacked, attacker, attacked.getInventory().getSecondWieldedWeapon()),
								null);
				} else if (twoParryNShieldHitP < twoParryHitP && twoParryNShieldHitP <= roll) {
					/* Shield helped */
					if (isAnyVisible())
						addInfo(messages.block(attacked, attacker));
					handleArmorOrShieldRunics(detail, dealer, false);
				} else if (finalHitProbability < twoParryNShieldHitP) {
					/* Armor helped */
					assert ARMOR_DECREASES_HIT_PROBABILITY;
					assert roll < twoParryHitP;
					handleArmorOrShieldRunics(detail, dealer, true);
				}
			}
		}
		return hits;
	}

	public static float getHitProbability(IAnimate attacker, Weapon dealer, boolean first, IAnimate attacked) {
		final float accuracy = getAccuracy(attacker, dealer, first, attacked) + getEvasionMalus(attacked);
		HIT_BUF[0] = accuracy;
		final float fstParrydMod = getHitModifier(getParryBonus(attacked, true));
		final float sndParrydMod = getHitModifier(getParryBonus(attacked, false));
		final float shielddMod = getHitModifier(getShieldDefense(attacked));
		final float armordMod = ARMOR_DECREASES_HIT_PROBABILITY ? getHitModifier(getArmorDefense(attacked)) : 0;
		final float oneParryHitP = accuracy * (Math.max(0, 1 + fstParrydMod));
		HIT_BUF[1] = oneParryHitP;
		final float twoParryHitP = accuracy * (Math.max(0, 1 + (fstParrydMod + sndParrydMod)));
		HIT_BUF[2] = twoParryHitP;
		final float twoParryNShieldHitP = accuracy * (Math.max(0, 1 + (fstParrydMod + sndParrydMod + shielddMod)));
		HIT_BUF[3] = twoParryNShieldHitP;
		final float finalHitProbability = accuracy
				* (Math.max(0, 1 + (fstParrydMod + sndParrydMod + shielddMod + armordMod)));
		assert finalHitProbability <= twoParryNShieldHitP;
		assert twoParryNShieldHitP <= twoParryHitP;
		assert twoParryHitP <= oneParryHitP;
		return Math.min(100, finalHitProbability);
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
	 * @param detail
	 * @param w
	 *            The weapon dealing the damages.
	 * @param right
	 *            Whether this is the right hand weapon.
	 */
	protected void dealDamage(RNG detail, /* @Nullable */Weapon w, boolean right, boolean tellDamages) {
		final Trigger trigger = Trigger.WEAPON;

		handleQuietus(Item.Util.getLevel(w, RunicKind.QUIETUS), detail, trigger);
		if (attacked.isDead())
			/* No need to tell the kill message, quietus did it */
			return;

		final Level<?> attackedLevel = attacked.getLevel();
		assert attackedLevel != null;

		final IMessages msgs = game.getMessages();

		final int base;
		final int sbonus;
		{
			/* vanilla bonus, can be negative */
			final int vbonus = w == null ? 0 : w.getVanillaLevel();
			/* slaying bonus */
			sbonus = w == null ? 0 : getSlayingDamageBonus(attacker, w, attacked);
			assert 0 <= sbonus;
			base = Math.max(1, getDamage(detail, w) + vbonus + sbonus);
		}

		/* fury bonus */
		/* If this is changed, so should fury's description */
		final int fbonus = attacker.getAttributes().getFuryLevel(true, true);
		/* blood lust multiplier */
		final int blbonus = 0 < attacked.getAttributes().getLevel(EffectKind.BLOOD_LUST) ? 1 : 0;
		/* paralysis multiplier: paralyzed enemies takes triple damages */
		final int pbonus = Animates.isParalyzed(attacked) ? 3 : 0;
		final int damageToDeal = (1 + fbonus + pbonus + blbonus) * base;

		final int damageDealt;

		if (0 < damageToDeal) {
			damageDealt = doDamages(attacker, attacked, damageToDeal, false);
			if (lastDamagesWereReducedByArmor())
				handleArmorOrShieldRunics(detail, w, true);
			final boolean kill = attacked.isDead();
			if (kill && w == null && attacker.isPlayer())
				game.getAchievementsCenter().recordAchievement(Achievement.CHUCK_NORRIS);
			if (sbonus == 0) {
				if (tellDamages && isAnyVisible())
					addInfo(msgs.dealtDamageWithTo(attacker, w, attacked, kill));
			} else {
				/*
				 * Not showing the "You slice the foo" message, because 'getSlayingDamageBonus'
				 * showed a message already
				 */
				/* Do not honor 'tellDamages': intended */
				if (attacked.isDead() && isAnyVisible())
					addInfo(msgs.kills(attacker, attacked.getMonsterKind()));
			}
			/*
			 * Handle black spider business, after the "The spider stings you message"; so
			 * that "You become colorblind" is written after.
			 */
			if (0 < damageDealt && attacked.isPlayer() && attacker.getAttackerKind() == AttackerKind.ANIMATE_ELEMENT) {
				if (attacker.getMonsterKind() == MKind.BLACK_SPIDER) {
					attacked.getAttributes().addTemporaryEffect(EffectKind.MONOCHROMATISM, -1);
					game.setColorFilter(ColorFilterKind.MONOCHROMATIC);
					addInfo(global.messages.youBecomeColorblind());
				}
			}
		} else
			damageDealt = 0;

		handleVampirism(Item.Util.getLevel(w, RunicKind.VAMPIRISM), detail, trigger, damageDealt, w);

		handleLightning(Item.Util.getLevel(w, RunicKind.LIGHTNING), trigger);

		/*
		 * Paralysis gets resolved after its multiplying modifier. Yep, otherwise it
		 * would be overkill.
		 */
		handleParalysis(Item.Util.getLevel(w, RunicKind.PARALYSIS), detail, trigger);

		handlePoison(Item.Util.getLevel(w, RunicKind.POISON), detail, trigger);

		handlePoisonous(detail, trigger);

		/*
		 * Because force is resolved after paralysis, it can send flying a paralyzed
		 * monster. Kickass!
		 */
		handleForce(Item.Util.getLevel(w, RunicKind.FORCE), trigger, w);
	}

	/**
	 * @param detail
	 * @param w
	 *            The weapon whose blow is being blocked by {@link #attacked}'s
	 *            shield or armor.
	 */
	protected void handleArmorOrShieldRunics(RNG detail, /* @Nullable */Weapon w, boolean armorOrShield) {
		final IInventory inventory = attacked.getInventory();
		final ItemWithRunics blocker = inventory == null ? null
				: (armorOrShield ? inventory.getWornArmor() : inventory.getSecondHand());
		if (blocker == null) {
			Global.errLog(Tags.GAME,
					"Unexpected state in " + ContactAttackSolver.class.getSimpleName() + "handleShieldOrArmorRunics");
			return;
		}
		final Trigger trigger = armorOrShield ? Trigger.ARMOR : Trigger.SHIELD;
		final IRunics runics = blocker.getRunics();
		if (runics == null)
			return;
		for (IRunic runic : runics.getNonVanillaRunics()) {
			final RunicKind now = runic.getRunicKind();
			switch (now) {
			case QUIETUS:
				handleQuietus(Item.Util.getLevel(blocker, RunicKind.QUIETUS), detail, trigger);
				continue;
			case FORCE:
				handleForce(Item.Util.getLevel(blocker, RunicKind.FORCE), trigger, blocker);
				continue;
			case LIGHTNING:
				handleLightning(Item.Util.getLevel(blocker, RunicKind.LIGHTNING), trigger);
				continue;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
				// case TROLL_SLAYING:
			case UNDEAD_SLAYING:
				final RunicKind weakness = attacker.getRace().getWeakness();
				if (weakness == now) {
					/*
					 * A monster with a weakness hits a shield or armor with the corresponding
					 * runics, he takes 33% damages per slaying level.
					 */
					final float multiplier = Item.Util.getLevel(blocker, now) * SLAYING_DEFENSE_MULTIPLIER;
					final int base = getDamage(detail, w);
					final int damages = Math.round(multiplier * base);
					if (0 < damages) {
						doDamages(attacked, attacker, damages, true);
						if (isAttackedVisible())
							addInfo(game.getMessages().theFooGrimacesAsHeHitsTheDefenseOfBlah(attacker, armorOrShield,
									attacked), null);
					}
				}
				continue;
			case PARALYSIS:
				handleParalysis(Item.Util.getLevel(blocker, RunicKind.PARALYSIS), detail, trigger);
				continue;
			case POISON:
				handlePoison(Item.Util.getLevel(blocker, RunicKind.POISON), detail, trigger);
				continue;
			case VAMPIRISM:
				handleVampirism(Item.Util.getLevel(blocker, RunicKind.VAMPIRISM), detail, trigger, -1, blocker);
				continue;
			case VANILLA:
				Global.errLog(Tags.GAME, getClass().getSimpleName() + ": Vanilla runic should have been filtered out");
				continue;
			}
		}
	}

	/**
	 * @param first
	 *            See {@link #hits(RNG, boolean)}.
	 */
	protected static float getAccuracy(IAnimate hitter, /* @Nullable */Weapon weapon, boolean first,
			IAnimate attacked) {
		final int base = hitter.getRace().getAccuracy();

		final int enchant;
		if (weapon == null)
			/* Fists do not get enchants */
			enchant = 0;
		else {
			/* Handle vanilla runic and slaying runics */
			final IRunic vanillaRunic = weapon.getRunicOfKind(IRunic.RunicKind.VANILLA);
			final int positiveEnchant = getSlayingHitBonus(weapon, attacked)
					+ (vanillaRunic == null ? 0 : vanillaRunic.getLevel());
			/* Malus equivalent to -3 enchant for left hand with a weapon */
			final int negativeEnchant = first ? 0 : 3;
			enchant = positiveEnchant - negativeEnchant;
		}

		float modifier = 1;
		final int bound = Math.abs(enchant);
		/* Loop isn't entered if 'enchant' == 0 */
		for (int i = 0; i < bound; i++)
			modifier *= (enchant < 0) ? 0.987f : 1.065f;
		return base * modifier;
	}

	/**
	 * @param defense
	 * @return A 0 or negative float.
	 */
	public static float getHitModifier(int defense) {
		float diff = 1;
		for (int i = 0; i < defense; i++)
			diff *= 0.987;
		return diff - 1;
	}

	public static int getSpecialLikeliness(IInventory dealer, /* @Nullable */ Weapon w) {
		if (w == null)
			/* Fists */
			return 0;
		else {
			final WeaponKind wk = w.getWeaponKind();
			int result = wk.getSpecialLikeness();
			result += getSpecialLikelinessBoostContribution(w);
			result += getSpecialLikelinessDexterityContribution(dealer);
			return Math.min(result, 100);
		}
	}

	public static int getSpecialLikelinessBoostContribution(/* @Nullable */ Weapon w) {
		return w == null ? 0 : w.getVanillaLevel() * w.getWeaponKind().getSpecialIncreasePerVanillaLevel();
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

	protected int getDamage(RNG detail, /* @Nullable */ Weapon w) {
		final int base = getRingLessDamage(detail, w);
		final IInventory inventory = attacker.getInventory();
		return base + (inventory == null ? 0 : inventory.getStrength());
	}

	@SuppressWarnings("deprecation")
	protected int getRingLessDamage(RNG detail, /* @Nullable */Weapon w) {
		if (w == null)
			/* Fists: 1-2 */
			return 1 + (detail.nextBoolean() ? 0 : 1);
		else
			return w.getDamage().deal(detail);
	}

	protected/* @Nullable */Weapon getFirstWeapon(IAnimate e) {
		final IInventory inventory = e.getInventory();
		return inventory == null ? null : inventory.getFirstWieldedWeapon();
	}

	protected/* @Nullable */Weapon getSecondWeapon(IAnimate e) {
		final IInventory inventory = e.getInventory();
		if (inventory == null)
			return null;
		else {
			final Weapon first = inventory.getFirstWieldedWeapon();
			final Weapon snd = inventory.getSecondWieldedWeapon();
			if (first == null && snd != null)
				Global.log(Tags.GAME, "Weird state: first weapon is null, but second weapon is not. Proceeding anyway.",
						true);
			return snd;
		}
	}

	protected static int getShieldDefense(IAnimate e) {
		final IInventory inventory = e.getInventory();
		if (inventory == null)
			return 0;
		else {
			final ItemWithRunics secondHand = inventory.getSecondHand();
			if (secondHand == null)
				return 0;
			switch (secondHand.getIWRKind()) {
			case SHIELD: {
				final Shield s = (Shield) secondHand;
				return s.getTotalDefense() * /* important */ SHIELD_ARMOR_PARRY_MULTIPLIER;
			}
			case ARMOR:
			case RING:
			case SPELL:
			case WEAPON:
				return 0;
			}
			throw Utils.newUnmatchedISE(secondHand.getItemKind());
		}
	}

	protected static int getArmorDefense(IAnimate e) {
		final IInventory inventory = e.getInventory();
		final Armor armor = inventory == null ? null : inventory.getWornArmor();
		if (armor == null)
			return 0;
		else {
			return (armor.getTotalDefense()) * /* important */ SHIELD_ARMOR_PARRY_MULTIPLIER;
		}
	}

	protected static int getParryBonus(IAnimate e, boolean first) {
		final IInventory inventory = e.getInventory();
		if (inventory == null)
			return 0;
		else {
			final Weapon w = first ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
			if (w == null)
				return 0;
			else {
				final int parry = w.getParry();
				/*
				 * The weapon must have some parry to trigger the vanilla bonus
				 */
				final int vanillaLevel = 0 == parry ? 0 : Item.Util.getLevel(w, RunicKind.VANILLA);
				final int sum = parry + vanillaLevel;
				return sum <= 0 ? 0 : (sum * /* important */ SHIELD_ARMOR_PARRY_MULTIPLIER);
			}
		}
	}

	private static int getEvasionMalus(IAnimate hit) {
		final IInventory inventory = hit.getInventory();
		if (inventory == null)
			return 0;
		final Armor armor = inventory.getWornArmor();
		return armor == null ? 0 : armor.getArmorKind().getEvasionMalus();
	}

	private static int getSlayingHitBonus(/* @Nullable */Weapon w, IAnimate hit) {
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;
		final IRunic r = w.getRunicOfKind(weakness);
		return r == null ? 0 : /* Each slaying level counts as 3 vanilla levels */ (r.getLevel() * 3);
	}

	private int getSlayingDamageBonus(IAnimate dealer, Weapon w, IAnimate hit) {
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;

		final IRunic r = w.getRunicOfKind(weakness);
		final int runicLevel = r == null ? 0 : r.getLevel();
		if (0 < runicLevel) {
			if (isAttackerVisible())
				addInfo(game.getMessages().yourFooGlowsAsYouHitTheBlah(dealer, w, weakness, hit), null);
			return getSlayingDamageIncrease(w, runicLevel);
		} else
			return 0;
	}

	private void handleQuietus(int quietusLevel, RNG detail, Trigger trigger) {
		if (quietusLevel == 0)
			/* No quietus */
			return;

		final boolean attack = trigger.isAttack();
		final IAnimate hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.QUIETUS))
			/* Nothing to do */
			return;

		final IAnimate dealer = attack ? attacker : attacked;

		final int probability = IRunic.Util.probability(RunicKind.QUIETUS, quietusLevel);
		if (detail.nextInt(101) <= probability) {
			/* Quietus triggers! */
			if (isAttackedVisible()) {
				addAnimation(IAnimation.Tint.create(attacker.getLevel(), attacked.toCoord(),
						RunicKind.QUIETUS.getColor(), /* doesn't matter */ false));

				/* The quietus message will suffice */
				doNotTellKill.add(hit);

				final IMessages msgs = game.getMessages();
				final IColor color = IRunic.RunicKind.QUIETUS.getColor();

				IColoredString<IColor> msg = null;
				switch (trigger) {
				case ARMOR:
					msg = IColoredString.Impl.create(msgs.landsABlowOnAndDisappearsIntoTheVoid(hit, true, dealer),
							color);
					break;
				case SHIELD:
					msg = IColoredString.Impl.create(msgs.landsABlowOnAndDisappearsIntoTheVoid(hit, false, dealer),
							color);
					break;
				case WEAPON:
					msg = IColoredString.Impl.create(msgs.disappearsIntoTheVoid(attacked), color);
					break;
				}

				addInfo(msg);
			}

			/* 'false': no blood spatter */
			doDamages(dealer, hit, hit.getHealth(), false);
		}
	}

	/**
	 * @param damageDealt
	 *            The damages dealt if this is an attack or -1 if {@code item} is a
	 *            defense one.
	 * @param item
	 *            The item causing vampirism.
	 */
	void handleVampirism(final int vampirismLevel, RNG detail, Trigger trigger, int damageDealt, Item item) {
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
			/* Sucker is full life, no need to suck anything */
			return;
		else if (missing < 0) {
			Global.errLog(Tags.COMBAT,
					"Unexpected state in " + getClass().getSimpleName() + " when applying vampirism");
			return;
		}

		final int probability = IRunic.Util.probability(RunicKind.VAMPIRISM, vampirismLevel);
		if (probability < detail.nextInt(101))
			/* Doesn't trigger */
			return;

		final IMessages msgs = game.getMessages();
		if (suckedAE.getRace().isImmuneTo(RunicKind.VAMPIRISM)) {
			if (attack && visibleByPlayersFOV(suckedAE))
				addInfo(msgs.fooIsUnaffectedByBlah(suckedAE, RunicKind.VAMPIRISM, item, suckingAE));
			return;
		}

		final int effectivelySucked = Math.min(missing, sucked);
		/* Math.min here is just a precaution */
		suckingAE.setHealth(Math.min(fh, h + effectivelySucked));

		final IColor vcolor = RunicKind.VAMPIRISM.getColor();
		if (visibleByPlayersFOV(suckingAE)) {
			if (attack)
				addInfo(msgs.feelHealthierAsFooWeaponSucksUpTheBlahLife(suckingAE, (Weapon) item, suckedAE), vcolor);
			else
				addInfo(msgs.feelHealthierAsFooDefenseBlocksABlow(suckingAE, item, suckedAE), vcolor);
			final Level<?> level = suckingAE.getLevel();
			if (level != null) {
				final IAnimation anim = IAnimation.Sequence.create(
						IAnimation.Tint.create(level, suckedAE.toCoord(), vcolor, false),
						IAnimation.Tint.create(level, suckingAE.toCoord(), vcolor, false));
				addAnimation(anim);
			}
		}
	}

	private void handleLightning(final int lightningLevel, Trigger trigger) {
		if (lightningLevel <= 0)
			/* Nothing to do */
			return;

		final LightningSolver<T> lsolver = new LightningSolver<T>(game, attacker, lightningLevel, attacked,
				trigger.toLightningTrigger());
		lsolver.solve();
		lsolver.pourInto(this);
	}

	/**
	 * Beware that this method can mute the inventory (=> land in water => rust) of
	 * a pushed back element.
	 * 
	 * @param trigger
	 *            {@code item}'s kind
	 * @param item
	 *            The item causing force
	 */
	private void handleForce(int forceLevel, Trigger trigger, ItemWithRunics item) {
		if (0 < forceLevel) {
			final ForceSolver<T> fsolver = new ForceSolver<T>(game, attacker, item, attacked.toCoord()) {
				@Override
				protected int getProbability(int forceLevel_) {
					return IRunic.Util.probability(RunicKind.FORCE, forceLevel_);
				}
			};
			fsolver.solve();
			fsolver.pourInto(this);
		}
	}

	private void handleParalysis(int paralysisLevel, RNG detail, Trigger trigger) {
		if (paralysisLevel <= 0)
			return;
		final boolean attack = trigger.isAttack();
		final IAnimate hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.PARALYSIS))
			/* Nothing to do */
			return;
		final IAnimate dealer = attack ? attacker : attacked;

		final int roll = detail.nextInt(101);
		if (roll <= IRunic.Util.probability(RunicKind.PARALYSIS, paralysisLevel)) {
			/* Paralysis triggers! */
			hit.getAttributes().addTemporaryEffect(EffectKind.PARALYSIS,
					IRunic.Util.getParalysisDuration(paralysisLevel));
			final IMessages msgs = game.getMessages();
			if (visibleByPlayersFOV(hit)) {
				if (attack)
					addInfo(msgs.theFooIsParalysed(hit), null);
				else {
					Boolean armorOrShield = null;
					switch (trigger) {
					case ARMOR:
						armorOrShield = true;
						break;
					case SHIELD:
						armorOrShield = false;
						break;
					case WEAPON:
						Global.errLog(Tags.GAME, "Unexpected case in handling of paralysis");
						assert false;
						break;
					}
					if (armorOrShield != null)
						addInfo(msgs.theFooHitsTheAmorPieceOfAndGetsParalysed(hit, dealer, armorOrShield), null);
				}
			}
		}
	}

	private void handlePoison(int poisonLevel, RNG detail, Trigger trigger) {
		final IAnimate hit = trigger.isAttack() ? attacked : attacker;
		final boolean affected = handlePoison(poisonLevel, detail, hit, -1);
		if (affected) {
			if (visibleByPlayersFOV(hit)) {
				final IMessages msgs = game.getMessages();
				addInfo(msgs.theFooLooksSick(hit), null);
			}
			wakeUp(hit);
		}
	}

	/**
	 * The runic level to which {@link EffectKind#MASTER_OF_RATS_POISONOUS} is
	 * equivalent to.
	 */
	public static final int POISONOUS_LEVEL = 3;

	private void handlePoisonous(RNG detail, Trigger trigger) {
		final Attributes attrs = attacker.getAttributes();
		if (attrs == null)
			return;
		final HEffect effect = attrs.getEffect(EffectKind.MASTER_OF_RATS_POISONOUS);
		if (effect == null)
			return;
		handlePoison(POISONOUS_LEVEL, detail, trigger);
	}

	/**
	 * <b>It is the callers' responsibility to wake up 'hit' if affected.</b>
	 * 
	 * @param level
	 * @param detail
	 * @param hit
	 * @param probability
	 *            Give {@code -1} to use {@code level} to compute the probability.
	 * @return Whether the effect triggered. It is up to you to display a message.
	 */
	public static boolean handlePoison(int level, RNG detail, IAnimate hit, int probability) {
		if (level <= 0)
			return false;

		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.POISON))
			/* Nothing to do */
			return false;

		final int proba = 0 <= probability ? probability : IRunic.Util.probability(RunicKind.POISON, level);
		final int roll = proba == 100 ? 100 : detail.nextInt(101);
		if (roll <= proba) {
			hit.getAttributes().addTemporaryEffect(EffectKind.POISONED, level);
			// It'd be better to wake up 'hit' here than in callers
			return true;
		} else
			return false;
	}

	private void solveAxeSwing(boolean firstHand) {
		if (!root)
			/* Avoids infinite recursion */
			return;

		final Weapon w = firstHand ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		if (w == null)
			return;

		switch (w.getWeaponKind()) {
		case AXE:
		case GREAT_AXE:
			break;
		case BOW:
		case DAGGER:
		case FALCHION:
		case HAMMER:
		case MONSTER_ONLY:
		case SWORD:
		case WARHAMMER:
			/* Not an axe */
			return;
		}

		final Level<?> attackerLevel = attacker.getLevel();

		final IMapCell[][] map = attackerLevel.grid.map;
		final Coord c = attacker.toCoord();

		for (Direction d : Direction.OUTWARDS) {
			assert d != Direction.NONE;
			final Coord adjacent = c.translate(d);
			if (!attackerLevel.grid.isInGrid(adjacent)
					|| (d.isDiagonal() && attackerLevel.grid.isDiagonalMoveStaticallyPossible(c.x, c.y, d) != null))
				continue;
			final IMapCell sge = map[adjacent.x][adjacent.y];
			switch (sge.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
				final IAnimate walker = stack.getWalker();
				if (walker == null || walker == attacked)
					/* Nothing, or the target of the initial blow */
					continue;
				final IAnimate toAttack = walker;
				assert toAttack != null;
				assert toAttack != attacked;
				/* Giving 'false' avoids infinite recursion */
				final IAttackSolver ias = new ContactAttackSolver<T>(game, attacker, toAttack, false, moption,
						doFirstHand, doSecondHand);
				ias.solve();
				ias.pourInto(this);
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
	}

	/* Must be coherent with 'ContactSpecialAttackSolver::specialApplies' */
	public static boolean hasSpecial(ItemWithRunics iwr) {
		if (iwr == null)
			return false;

		switch (iwr.getIWRKind()) {
		case ARMOR:
		case RING:
		case SHIELD:
		case SPELL:
			return false;
		case WEAPON:
			final Weapon w = (Weapon) iwr;
			return 0 < w.getWeaponKind().getSpecialLikeness();
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}

	/**
	 * @param moption
	 * @param attacker
	 * @param wk
	 * @return Whether a special attack with a weapon of kind {@code wk} is being
	 *         requested.
	 */
	public static boolean specialAttackRequested(/* @Nullable */ MoveOption moption, IAnimate attacker, WeaponKind wk) {
		if (moption == null || (!moption.lspecial && !moption.rspecial))
			/* Quick dispatch */
			return false;
		final IInventory inventory = attacker.getInventory();
		if (inventory == null)
			return false;
		final Weapon first = inventory.getFirstWieldedWeapon();
		if (first != null && first.getWeaponKind() == wk
				&& ContactSpecialAttackSolver.specialRequested(moption, attacker, true))
			return true;
		final Weapon second = inventory.getSecondWieldedWeapon();
		if (second != null && second.getWeaponKind() == wk
				&& ContactSpecialAttackSolver.specialRequested(moption, attacker, false))
			return true;
		return false;
	}

	/**
	 * @author smelC
	 */
	static enum Trigger {
		ARMOR, SHIELD, WEAPON;

		boolean isAttack() {
			switch (this) {
			case ARMOR:
			case SHIELD:
				return false;
			case WEAPON:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}

		LightningTrigger toLightningTrigger() {
			switch (this) {
			case ARMOR:
				return LightningTrigger.ARMOR;
			case SHIELD:
				return LightningTrigger.SHIELD;
			case WEAPON:
				return LightningTrigger.WEAPON;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
