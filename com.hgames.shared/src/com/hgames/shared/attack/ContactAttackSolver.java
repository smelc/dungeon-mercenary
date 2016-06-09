package com.hgames.shared.attack;

import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IAnimation.AnimationKind;
import com.hgames.shared.IGame;
import com.hgames.shared.IGame.ColorFilterKind;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttacker.AttackerKind;
import com.hgames.shared.attack.LightningSolver.LightningTrigger;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.move.MoveOption;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * What happens when a player/monster hits another player/monster.
 * 
 * @author smelC
 */
public class ContactAttackSolver<T> extends IAttackSolver.Skeleton<T, IAnimateElement> {

	protected final IGame<T> game;
	protected final /* @Nullable */ MoveOption moption;

	protected final IAnimateElement attacked;

	protected boolean forceTriggered = false;

	/**
	 * Whether this is the root solver of not. The root solver is responsible
	 * for handling attacks that have a 1 to n correspondences (axes).
	 */
	protected final boolean root;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 */
	public ContactAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked,
			/* @Nullable */ MoveOption moption) {
		this(game, attacker, attacked, true, moption);
	}

	@SuppressWarnings("unchecked")
	private ContactAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked,
			boolean root, /* @Nullable */ MoveOption moption) {
		super(game, (Level<T>) attacker.getLevel(), attacker);
		assert attacker.getLevel() == attacked.getLevel();
		this.game = game;
		this.moption = moption;
		this.attacked = attacked;
		this.root = root;
	}

	/**
	 * @param level
	 * @return The distance to which a monster can be pushed back by force.
	 */
	public static int getForceFlyingDistance(int level) {
		return level * 2;
	}

	/**
	 * @param level
	 * @param damageDealt
	 *            The damages dealt if this is an attack or -1 if {@code item}
	 *            is a defense one.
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
	public static int getSlayingDamageIncrease(IWeapon w, int level) {
		/* Each slaying level counts as a +3 vanilla level */
		return 0 < level ? level * 3 : 0;
	}

	public static float SLAYING_DEFENSE_MULTIPLIER = 0.33f;

	/**
	 * Resolves the attack.
	 */
	@Override
	public void solve() {
		final RNG detail = game.getGlobal().detailRNG;
		final boolean hits = hits(detail, true);
		if (hits)
			dealDamage(detail, getFirstWeapon(attacker), true);

		if (!forceTriggered && !attacked.isDead()) {
			final IWeapon secondWeapon = getSecondWeapon(attacker);
			if (secondWeapon != null) {
				final boolean sndHit = hits(detail, false);
				if (sndHit)
					dealDamage(detail, secondWeapon, false);
			}
		}
		/* else the attacked was killed by the first attack */
		/* else if force triggered then the monster is not at contact anymore */

		final IMessages msgs = game.getGlobal().messages;

		if (attacked.isDead()) {
			if (attacked.isPlayer())
				addInfo(IColoredString.Impl.create(msgs.youDie(), game.getColorCenter().getMessagesRedish()));
			/* else do nothing, it is done by the caller */
		}

		solveAxeSwing(true);
		solveAxeSwing(false);
	}

	/**
	 * @param detail
	 * @param first
	 *            Whether it's the right hand weapon
	 *            {@link Inventory#getFirstWieldedWeapon()} or the left hand
	 *            weapon {@link Inventory#getSecondWieldedWeapon()}.
	 * @return Whether the attack hits.
	 */
	protected boolean hits(RNG detail, boolean first) {
		final Attributes attackedAttrs = attacked.getAttributes();
		if (!attackedAttrs.discovered) {
			/* #attacked wasn't discovered: he becomes discovered */
			attackedAttrs.discovered = true;
		}

		final Attributes attackerAttrs = attacker.getAttributes();

		final IWeapon dealer = first ? getFirstWeapon(attacker) : getSecondWeapon(attacker);

		final boolean hits;
		if (attackedAttrs.isParalyzed())
			/* Attacked element is paralyzed: auto hit */
			hits = true;
		else if (!attackerAttrs.discovered) {
			/* A ninja attacks you while being hidden: he automatically hits */
			addInfo(IColoredString.Impl.create(global.messages.theNinjaUnravelsHisHidingCloak(attacker),
					game.getColorCenter().getMessagesRedish()));
			/* That discovers him */
			attackerAttrs.discovered = true;
			hits = true;
		} else if (specialRequested(first) && specialApplies(dealer)
				&& detail.nextInt(101) <= getSpecialLikeliness(dealer)) {
			hits = true;
		} else {
			final float accuracy = getAccuracy(attacker, dealer, first, attacked);
			final float fstParrydMod = getHitModifier(getParryBonus(attacked, true));
			final float sndParrydMod = getHitModifier(getParryBonus(attacked, false));
			final float shielddMod = getHitModifier(getShieldDefense(attacked));
			final float armordMod = ARMOR_DECREASES_HIT_PROBABILITY
					? getHitModifier(getArmorDefense(attacked)) : 0;
			final float oneParryHitP = accuracy * (Math.max(0, 1 + fstParrydMod));
			final float twoParryHitP = accuracy * (Math.max(0, 1 + (fstParrydMod + sndParrydMod)));
			final float twoParryNShieldHitP = accuracy
					* (Math.max(0, 1 + (fstParrydMod + sndParrydMod + shielddMod)));
			final float finalHitProbability = accuracy
					* (Math.max(0, 1 + (fstParrydMod + sndParrydMod + shielddMod + armordMod)));
			assert finalHitProbability <= twoParryNShieldHitP;
			assert twoParryNShieldHitP <= twoParryHitP;
			assert twoParryHitP <= oneParryHitP;
			final IMessages messages = game.getGlobal().messages;
			if (Global.DEBUG) {
				if (attacked.isPlayer())
					Global.infoLog(Tags.GAME,
							"Probability of the " + messages.presentMonsterKind(attacker.getMonsterKind())
									+ " to hit you: " + finalHitProbability);
				else
					Global.infoLog(Tags.GAME,
							"Probability of you hitting the "
									+ messages.presentMonsterKind(attacked.getMonsterKind()) + ": "
									+ finalHitProbability);
			}
			final int roll = detail.nextInt(101);
			hits = roll <= finalHitProbability;
			if (!hits) {
				/* Attack doesn't hit, did parry or shield or armor helped ? */
				if (oneParryHitP <= roll) {
					addInfo(messages.parry(attacked, attacker,
							attacked.getInventory().getFirstWieldedWeapon()), null);
				} else if (twoParryHitP <= roll) {
					addInfo(messages.parry(attacked, attacker,
							attacked.getInventory().getSecondWieldedWeapon()), null);
				} else if (twoParryNShieldHitP <= roll) {
					/* Shield helped */
					handleArmorOrShieldRunics(detail, dealer, false);
				} else {
					/* Armor helped */
					assert roll < twoParryHitP;
					handleArmorOrShieldRunics(detail, dealer, true);
				}
			}
		}
		return hits;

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
	 * @param right
	 *            Whether this is the right hand weapon.
	 */
	protected void dealDamage(RNG detail, /* @Nullable */IWeapon w, boolean right) {
		final Trigger trigger = Trigger.WEAPON;

		if (w != null && specialRequested(right)) {
			/* The special capacity triggers */
			switch (w.getWeaponKind()) {
			case DAGGER:
				if (specialApplies(w)) {
					genericSpecialApplication();
					/* Triggers */
					attacked.kill();
					addKill(attacked);
					final HColorCenter<T> hcc = game.getColorCenter();
					final T redish = hcc.getMessagesRedish();
					final IMessages messages = game.getGlobal().messages;
					game.writeInInfoPanel(messages.slitThroatOf(attacker, attacked), redish);
					final Attributes attrs = attacker.getAttributes();
					if (attrs.hasEffect(TemporaryEffectKind.DASH_COOLDOWN)) {
						attrs.removeEffects(TemporaryEffectKind.DASH_COOLDOWN);
						game.writeInInfoPanel(messages.dashCoolDownAfterSpecialDaggerAttack(),
								hcc.get(RunicKind.FORCE.getColor()));
					}
					/* Previous message will suffice */
					doNotTellKill.add(attacked);
					/* Record animation */
					addAnimation(new IAnimation.Tint(attacked.getLevel(), 1, attacked.toCoord(),
							hcc.toIColor(redish)));
					return;
				}
				break;
			case AXE:
			case FALCHION:
			case GREAT_AXE:
			case HAMMER:
			case MONSTER_ONLY:
			case SWORD:
			case WARHAMMER:
				/* No special */
				break;
			}
		}

		handleQuietus(Item.Util.getLevel(w, RunicKind.QUIETUS), detail, trigger);
		if (attacked.isDead())
			/* No need to tell the kill message, quietus did it */
			return;

		final IMessages msgs = game.getGlobal().messages;

		final int base;
		final int sbonus;
		{
			/* vanilla bonus, can be negative */
			final int vbonus = w == null ? 0 : w.getVanillaLevel();
			/* slaying bonus */
			sbonus = w == null ? 0 : getSlayingDamageBonus(attacker, w, attacked);
			assert 0 <= sbonus;
			base = Math.max(1, getBaseDamage(detail, w) + vbonus + sbonus);
		}

		/* fury bonus */
		/* If this is changed, so should fury's description */
		final int fbonus = attacker.getAttributes().getFuryLevel();
		/* blood lust multiplier */
		final int blbonus = 0 < attacked.getAttributes().getLevel(TemporaryEffectKind.BLOOD_LUST) ? 1 : 0;
		/* paralysis multiplier: paralyzed enemies takes triple damages */
		final int pbonus = IAnimateElement.Util.isParalyzed(attacked) ? 3 : 0;
		final int damageToDeal = (1 + fbonus + pbonus + blbonus) * base;

		final int damageDealt;

		if (0 < damageToDeal) {
			/* else 'getSlayingDamageBonus' showed a message */
			damageDealt = doDamages(attacker, attacked, damageToDeal, false);
			final boolean kill = attacked.isDead();
			if (sbonus == 0) {
				addInfo(IColoredString.Impl.<T> create(msgs.dealtDamageWithTo(attacker, w, attacked, kill),
						null));
				/*
				 * Handle black spider business, after the
				 * "The spider stings you message"; so that
				 * "You become colorblind" is written after.
				 */
				if (0 < damageDealt && attacked.isPlayer()
						&& attacker.getAttackerKind() == AttackerKind.ANIMATE_ELEMENT) {
					if (attacker.getMonsterKind() == MKind.BLACK_SPIDER) {
						attacked.getAttributes().addTemporaryEffect(TemporaryEffectKind.MONOCHROMATISM, -1);
						igame.setColorFilter(ColorFilterKind.MONOCHROMATIC);
						addInfo(global.messages.youBecomeColorblind());
					}
				}
			} else {
				/*
				 * Not showing the "You slice the foo" message, because
				 * 'getSlayingDamageBonus' showed a message already
				 */
				if (attacked.isDead())
					addInfo(msgs.kills(attacker, attacked.getMonsterKind()));
			}
		} else
			damageDealt = 0;

		handleVampirism(Item.Util.getLevel(w, RunicKind.VAMPIRISM), detail, trigger, damageDealt, w);

		handleLightning(Item.Util.getLevel(w, RunicKind.LIGHTNING), detail, trigger);

		/*
		 * Paralysis gets resolved after its multiplying modifier. Yep,
		 * otherwise it would be overkill.
		 */
		handleParalysis(Item.Util.getLevel(w, RunicKind.PARALYSIS), detail, trigger);

		handlePoison(Item.Util.getLevel(w, RunicKind.POISON), detail, trigger);

		/*
		 * Because force is resolved after paralysis, it can send flying a
		 * paralyzed monster. Kickass!
		 */
		handleForce(Item.Util.getLevel(w, RunicKind.FORCE), detail, trigger, w);
	}

	/**
	 * @param detail
	 * @param w
	 *            The weapon whose blow is being blocked by {@link #attacked}'s
	 *            shield or armor.
	 */
	protected void handleArmorOrShieldRunics(RNG detail, /* @Nullable */IWeapon w, boolean armorOrShield) {
		final Inventory inventory = attacked.getInventory();
		final Item blocker = inventory == null ? null
				: (armorOrShield ? inventory.getWornArmor() : inventory.getSecondHand());
		if (blocker == null) {
			Global.errLog(Tags.GAME, "Unexpected state in " + ContactAttackSolver.class.getSimpleName()
					+ "handleShieldOrArmorRunics");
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
				handleForce(Item.Util.getLevel(blocker, RunicKind.FORCE), detail, trigger, blocker);
				continue;
			case LIGHTNING:
				handleLightning(Item.Util.getLevel(blocker, RunicKind.LIGHTNING), detail, trigger);
				continue;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_SLAYING:
				// case TROLL_SLAYING:
			case UNDEAD_SLAYING:
				final RunicKind weakness = attacker.getRace().getWeakness();
				if (weakness == now) {
					/*
					 * A monster with a weakness hits a shield or armor with the
					 * corresponding runics, he takes 33% damages per slaying
					 * level.
					 */
					final float multiplier = Item.Util.getLevel(blocker, now) * SLAYING_DEFENSE_MULTIPLIER;
					final int base = getBaseDamage(detail, w);
					final int damages = Math.round(multiplier * base);
					if (0 < damages) {
						doDamages(attacked, attacker, damages, true);
						addInfo(game.getGlobal().messages.theFooGrimacesAsHeHitsTheDefenseOfBlah(attacker,
								armorOrShield, attacked), null);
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
				handleVampirism(Item.Util.getLevel(blocker, RunicKind.VAMPIRISM), detail, trigger, -1,
						blocker);
				continue;
			case VANILLA:
				Global.errLog(Tags.GAME,
						getClass().getSimpleName() + ": Vanilla runic should have been filtered out");
				continue;
			}
		}
	}

	/**
	 * @param first
	 *            See {@link #hits(RNG, boolean)}.
	 */
	protected float getAccuracy(IAnimateElement hitter, /* @Nullable */IWeapon weapon, boolean first,
			IAnimateElement hit) {
		final int base = hitter.getRace().getAccuracy();

		final int enchant;
		if (weapon == null)
			/* Fists do not get enchants */
			enchant = 0;
		else {
			/* Handle vanilla runic and slaying runics */
			final IRunic vanillaRunic = weapon.getRunicOfKind(IRunic.RunicKind.VANILLA);
			final int positiveEnchant = getSlayingHitBonus(attacker, weapon, attacked)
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

	public static int getSpecialLikeliness(/* @Nullable */ IWeapon w) {
		if (w == null)
			/* Fists */
			return 0;
		else {
			final WeaponKind wk = w.getWeaponKind();
			final int vanilla = w.getVanillaLevel();
			int result = wk.getSpecialLikeness();
			if (0 < vanilla)
				result += vanilla * wk.getSpecialIncreasePerVanillaLevel();
			return Math.min(result, 100);
		}
	}

	@SuppressWarnings("deprecation")
	protected int getBaseDamage(RNG detail, /* @Nullable */IWeapon w) {
		if (w == null)
			/* Fists: 1-2 */
			return 1 + (detail.nextBoolean() ? 0 : 1);
		else
			return w.getDamage().deal(detail);
	}

	protected/* @Nullable */IWeapon getFirstWeapon(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		return inventory == null ? null : inventory.getFirstWieldedWeapon();
	}

	protected/* @Nullable */IWeapon getSecondWeapon(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		if (inventory == null)
			return null;
		else {
			final IWeapon first = inventory.getFirstWieldedWeapon();
			final IWeapon snd = inventory.getSecondWieldedWeapon();
			if (first == null && snd != null)
				Global.log(Tags.GAME,
						"Weird state: first weapon is null, but second weapon is not. Proceeding anyway.",
						true);
			return snd;
		}
	}

	protected int getShieldDefense(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		if (inventory == null)
			return 0;
		else {
			final Item secondHand = inventory.getSecondHand();
			if (secondHand == null)
				return 0;
			switch (secondHand.getItemKind()) {
			case SHIELD: {
				final Shield s = (Shield) secondHand;
				return s.getTotalDefense() * /* important */ SHIELD_ARMOR_PARRY_MULTIPLIER;
			}
			case BOMB:
			case ARMOR:
			case POTION:
			case RUNIC:
			case WEAPON:
				return 0;
			}
			throw Utils.newUnmatchedISE(secondHand.getItemKind());
		}
	}

	protected int getArmorDefense(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		final IArmor armor = inventory == null ? null : inventory.getWornArmor();
		if (armor == null)
			return 0;
		else {
			return (armor.getTotalDefense()) * /* important */ SHIELD_ARMOR_PARRY_MULTIPLIER;
		}
	}

	protected int getParryBonus(IAnimateElement e, boolean first) {
		final Inventory inventory = e.getInventory();
		if (inventory == null)
			return 0;
		else {
			final IWeapon w = first ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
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

	private int getSlayingHitBonus(IAnimateElement hitter, /* @Nullable */IWeapon w, IAnimateElement hit) {
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;
		final IRunic r = w.getRunicOfKind(weakness);
		return r == null ? 0
				: /* Each slaying level counts as 3 vanilla levels */ (r.getLevel() * 3);
	}

	private int getSlayingDamageBonus(IAnimateElement dealer, IWeapon w, IAnimateElement hit) {
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;

		final IRunic r = w.getRunicOfKind(weakness);
		final int level = r == null ? 0 : r.getLevel();
		if (0 < level) {
			addInfo(game.getGlobal().messages.yourFooGlowsAsYouHitTheBlah(dealer, w, weakness, hit), null);
			return getSlayingDamageIncrease(w, level);
		} else
			return 0;
	}

	private void handleQuietus(int level, RNG detail, Trigger trigger) {
		if (level == 0)
			/* No quietus */
			return;

		final boolean attack = trigger.isAttack();
		final IAnimateElement hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.QUIETUS))
			/* Nothing to do */
			return;

		final IAnimateElement dealer = attack ? attacker : attacked;

		/* Dividing by 2, because hey quietus is kickass */
		final int probability = IRunic.Util.probability(RunicKind.QUIETUS, level);
		if (detail.nextInt(101) <= probability) {
			/* Quietus triggers! */
			addAnimation(new IAnimation.Oriented(attacker.getLevel(), 0f, AnimationKind.ORIENTED, attacker,
					attacked, level));

			/* The quietus message will suffice */
			doNotTellKill.add(hit);

			final Global global = game.getGlobal();
			final T color = game.getColorCenter().get(IRunic.RunicKind.QUIETUS.getColor());

			IColoredString<T> msg = null;

			switch (trigger) {
			case ARMOR:
				msg = IColoredString.Impl.create(
						global.messages.landsABlowOnAndDisappearsIntoTheVoid(hit, true, dealer), color);
				break;
			case SHIELD:
				msg = IColoredString.Impl.create(
						global.messages.landsABlowOnAndDisappearsIntoTheVoid(hit, false, dealer), color);
				break;
			case WEAPON:
				msg = IColoredString.Impl.create(global.messages.disappearsIntoTheVoid(attacked), color);
				break;
			}

			if (msg != null)
				addInfo(msg);
			else
				Global.errLog(Tags.GAME,
						"Unexpected state in " + getClass().getSimpleName() + ".handleQuietus()");

			/* 'false': no blood spatter */
			doDamages(dealer, hit, hit.getHealth(), false);
		}
	}

	/**
	 * @param damageDealt
	 *            The damages dealt if this is an attack or -1 if {@code item}
	 *            is a defense one.
	 * @param item
	 *            The item causing vampirism.
	 */
	private void handleVampirism(final int level, RNG detail, Trigger trigger, int damageDealt, Item item) {
		if (damageDealt == 0)
			return;

		final boolean attack = trigger.isAttack();
		/* The one holding the vampirism blade or the vampirism shield/armor */
		final IAnimateElement suckingAE = attack ? attacker : attacked;
		final IAnimateElement suckedAE = attack ? attacked : attacker;

		if (suckedAE.isDead())
			return;
		final int sucked = getSuckedDamages(level, damageDealt);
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

		final int probability = IRunic.Util.probability(RunicKind.VAMPIRISM, level);
		if (probability < detail.nextInt(101))
			/* Doesn't trigger */
			return;

		final IMessages msgs = game.getGlobal().messages;
		if (suckedAE.getRace().isImmuneTo(RunicKind.VAMPIRISM)) {
			if (attack)
				addInfo(msgs.fooIsUnaffectedByBlah(suckedAE, RunicKind.VAMPIRISM, item, suckingAE));
			return;
		}

		final int effectivelySucked = Math.min(missing, sucked);
		/* Math.min here is just a precaution */
		suckingAE.setHealth(Math.min(fh, h + effectivelySucked));

		final IColor root = RunicKind.VAMPIRISM.getColor();
		final T color = game.getColorCenter().get(root);
		if (attack)
			addInfo(msgs.feelHealthierAsFooWeaponSucksUpTheBlahLife(suckingAE, (IWeapon) item, suckedAE),
					color);
		else
			addInfo(msgs.feelHealthierAsFooDefenseBlocksABlow(suckingAE, item, suckedAE), color);
		addAnimation(IAnimation.Sequence.createNineSparks(attacker.getLevel(), suckingAE.toCoord(), root,
				detail, Math.max(0, 9 - level)));
	}

	private void handleLightning(final int level, RNG detail, Trigger trigger) {
		if (level <= 0)
			/* Nothing to do */
			return;

		final LightningSolver<T> lsolver = new LightningSolver<T>(igame, getLevel(), attacker, level,
				attacked, trigger.toLightningTrigger());
		lsolver.solve();
		lsolver.pourInto(this);
	}

	/**
	 * Beware that this method can mute the inventory (=> land in water => rust)
	 * of a pushed back element.
	 * 
	 * @param trigger
	 *            {@code item}'s kind
	 * @param item
	 *            The item causing force
	 */
	private void handleForce(int level, RNG detail, Trigger trigger, Item item) {
		if (level == 0)
			return;

		final boolean adjacent = attacker.toCoord().isAdjacent(attacked.toCoord());
		if (!adjacent)
			return;

		final boolean attack = trigger.isAttack();
		final IAnimateElement hit = attack ? attacked : attacker;
		final IAnimateElement dealer = attack ? attacker : attacked;

		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.FORCE))
			return;

		final IMessages msgs = game.getGlobal().messages;

		final int probability = IRunic.Util.probability(RunicKind.FORCE, level);
		final Direction hitDirection = dealer.toCoord().toGoTo(hit.toCoord());
		final Level<?> lvl = dealer.getLevel();
		final IStackedGridElements[][] map = lvl.grid.map;
		if (detail.nextInt(101) <= probability) {
			final int flyingDistance = getForceFlyingDistance(level);

			int effectiveFlyingDistance = 0;
			Coord cur = hit.toCoord();
			final int mapWidth = map.length;
			final int mapHeight = mapWidth == 0 ? 0 : map[0].length;
			IAnimateElement crashedInto = null;
			boolean againstWall = false;
			for (int i = 0; i < flyingDistance; i++) {
				final Coord next = cur.translate(hitDirection);
				if (next.x < 0 || next.y < 0 || mapWidth <= next.x || mapHeight <= next.y)
					/* Off grid */
					break;
				final IStackedGridElements sge = map[next.x][next.y];
				if (sge.isWall()) {
					againstWall = true;
					break;
				}
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				if (stack.getWalker() != null) {
					crashedInto = stack.getWalker();
					break;
				}
				if (stack.getRider() != null) {
					/*
					 * Should not happen, because walker should not be null
					 */
					crashedInto = stack.getRider();
					break;
				}
				cur = next;
				effectiveFlyingDistance++;
			}

			if (0 < effectiveFlyingDistance) {
				/* Force triggers! */
				forceTriggered = true;

				final T forceColor = game.getColorCenter().get(IRunic.RunicKind.FORCE.getColor());

				addAnimation(new IAnimation.Force(lvl, 0f, dealer, hit.toCoord(), cur));

				final int flightDamages = (againstWall || crashedInto != null)
						? IRunic.Util.forceFlyingDamages(effectiveFlyingDistance) : 0;

				if (0 < flightDamages) {
					doDamages(dealer, hit, flightDamages, true);
					final boolean dies = hit.isDead();

					if (crashedInto != null)
						doDamages(hit, crashedInto, flightDamages, true);

					final boolean crashedIntoDies = crashedInto != null && crashedInto.isDead();

					addInfo(crashedInto == null ? msgs.crashesAgainstTheWall(dealer, hit, againstWall, dies)
							: msgs.crashesAgainstThe(dealer, hit, crashedInto, dies, crashedIntoDies),
							forceColor);
				} else {
					/*
					 * Monster is blown away, but doesn't take damages because
					 * he isn't stopped by something
					 */
					String msg = null;
					switch (trigger) {
					case ARMOR:
					case SHIELD:
						msg = msgs.blownAwayByArmorOrShieldForce(hit, dealer, item);
						break;
					case WEAPON:
						msg = msgs.blownAwayByWeapon(hit, dealer, (IWeapon) item);
						break;
					}
					if (msg == null)
						Global.errLog(Tags.GAME, "Unexpected item causing force: " + item);
					else
						addInfo(msg, forceColor);
				}

				if (!hit.isDead())
					lvl.move(game, hit, cur);
			}
		}
	}

	private void handleParalysis(int level, RNG detail, Trigger trigger) {
		if (level <= 0)
			return;
		final boolean attack = trigger.isAttack();
		final IAnimateElement hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.PARALYSIS))
			/* Nothing to do */
			return;
		final IAnimateElement dealer = attack ? attacker : attacked;

		final int roll = detail.nextInt(101);
		if (roll <= IRunic.Util.probability(RunicKind.PARALYSIS, level)) {
			/* Paralysis triggers! */
			hit.getAttributes().addTemporaryEffect(TemporaryEffectKind.PARALYSIS,
					IRunic.Util.getParalysisDuration(level));
			final IMessages msgs = game.getGlobal().messages;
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
					throw new IllegalStateException();
				}
				if (armorOrShield == null)
					throw Utils.newUnmatchedISE(trigger);
				addInfo(msgs.theFooHitsTheAmorPieceOfAndGetsParalysed(hit, dealer, armorOrShield), null);
			}
		}
	}

	private void handlePoison(int level, RNG detail, Trigger trigger) {
		final IAnimateElement hit = trigger.isAttack() ? attacked : attacker;
		final boolean affected = handlePoison(level, detail, hit, -1);
		if (affected)
			addInfo(game.getGlobal().messages.theFooLooksSick(hit), null);
	}

	/**
	 * @param level
	 * @param detail
	 * @param hit
	 * @param probability
	 *            Give {@code -1} to use {@code level} to compute the
	 *            probability.
	 * @return Whether the effect triggered. It is up to you to display a
	 *         message.
	 */
	public static boolean handlePoison(int level, RNG detail, IAnimateElement hit, int probability) {
		if (level <= 0)
			return false;

		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.POISON))
			/* Nothing to do */
			return false;

		final int proba = 0 <= probability ? probability : IRunic.Util.probability(RunicKind.POISON, level);
		final int roll = detail.nextInt(101);
		if (roll <= proba) {
			hit.getAttributes().addTemporaryEffect(TemporaryEffectKind.POISON, level);
			return true;
		} else
			return false;
	}

	private void solveAxeSwing(boolean firstHand) {
		if (!root)
			/* Avoids infinite recursion */
			return;

		final IWeapon w = firstHand ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		if (w == null || !w.getWeaponKind().isAxe())
			return;

		final Level<?> level = attacker.getLevel();

		final IStackedGridElements[][] map = level.grid.map;
		final Coord c = attacker.toCoord();

		for (Direction d : Direction.OUTWARDS) {
			assert d != Direction.NONE;
			final Coord adjacent = c.translate(d);
			if (!level.grid.isInGrid(adjacent)
					|| (d.isDiagonal() && level.grid.isDiagonalMoveStaticallyPossible(c.x, c.y, d) != null))
				continue;
			final IStackedGridElements sge = map[adjacent.x][adjacent.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stack stack = (IStackedGridElements.Stack) sge;
				final IAnimateElement walker = stack.getWalker();
				if (walker == null || walker == attacked)
					/* Nothing, or the target of the initial blow */
					continue;
				final IAnimateElement rider = stack.getRider();
				if (rider == attacked)
					continue;
				/* Attack rider if there's a choice */
				final IAnimateElement toAttack = rider == null ? walker : rider;
				/* Holds because we ruled out 'walker == null' above */
				assert toAttack != null;
				assert toAttack != attacked;
				/* Giving 'false' avoids infinite recursion */
				final IAttackSolver<T> ias = new ContactAttackSolver<T>(game, attacker, toAttack, false,
						moption);
				ias.solve();
				ias.pourInto(this);
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
	}

	private void genericSpecialApplication() {
		attacker.getAttributes().addTemporaryEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN, -1);
	}

	/* Must be coherent with 'hasSpecial' */
	private boolean specialApplies(/* @Nullable */IWeapon w) {
		if (w == null)
			return false;
		else {
			switch (w.getWeaponKind()) {
			case AXE:
			case FALCHION:
			case GREAT_AXE:
			case HAMMER:
			case MONSTER_ONLY:
			case SWORD:
			case WARHAMMER:
				return false;
			case DAGGER:
				if (!attacked.getMonsterKind().hasThroat())
					return false;
				if (attacker.getAttributes().hasEffect(TemporaryEffectKind.SPECIAL_ATTACK_COOLDOWN))
					/* Cooldowning */
					return false;
				return true;
			}
			throw Utils.newUnmatchedISE(w.getWeaponKind());
		}
	}

	/**
	 * @param right
	 *            Whether this is for the right hand.
	 */
	private boolean specialRequested(boolean right) {
		if (moption == null)
			return false;

		if (right) {
			/*
			 * Right-hand weapon. Special is requested if right-Alt is pushed or
			 * left-Alt but left-hand has no special.
			 */
			if (moption.rspecial)
				return true;
			else
				return moption.lspecial && !hasSpecial(attacker.getInventory().getSecondHand());
		} else {
			/*
			 * Left-hand weapon. Special is requested if left-Alt is pushed or
			 * right-Alt but right-hand has no special.
			 */
			if (moption.lspecial)
				return true;
			else
				return moption.rspecial && !hasSpecial(attacker.getInventory().getFirstHand());
		}
	}

	/* Must be coherent with 'specialApplies' */
	public static boolean hasSpecial(ItemWithRunics iwr) {
		if (iwr == null)
			return false;

		switch (iwr.getIWRKind()) {
		case ARMOR:
		case SHIELD:
			return false;
		case WEAPON:
			final IWeapon w = (IWeapon) iwr;
			return 0 < w.getWeaponKind().getSpecialLikeness();
		}
		throw Utils.newUnmatchedISE(iwr.getIWRKind());
	}

	/**
	 * @author smelC
	 */
	private static enum Trigger {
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
