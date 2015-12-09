package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IAnimation.AnimationKind;
import com.hgames.shared.IGame;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeaponDamage;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * What happens when a player/monster hits another player/monster.
 * 
 * @author Clément Hurlin
 */
public class ContactAttackSolver<T> extends IAttackSolver.Skeleton<T> {

	protected final IGame<T> game;

	protected final IAnimateElement attacked;

	protected boolean forceTriggered = false;

	/**
	 * Whether this is the root solver of not. The root solver is responsible
	 * for handling attacks that have a 1 to n correspondances (axes).
	 */
	protected final boolean root;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 */
	public ContactAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked) {
		this(game, attacker, attacked, true);
	}

	private ContactAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked,
			boolean root) {
		super(game.getGlobal(), attacker);
		this.game = game;
		this.attacked = attacked;
		this.root = root;
	}

	/**
	 * Resolves the attack.
	 */
	@Override
	public void solve() {
		final RNG stable = game.getStableRNG();
		final boolean hits = hits(stable, true);
		if (hits)
			dealDamage(stable, getFirstWeapon(attacker));

		if (!forceTriggered && !attacked.isDead()) {
			final IWeapon secondWeapon = getSecondWeapon(attacker);
			if (secondWeapon != null) {
				final boolean sndHit = hits(stable, false);
				if (sndHit)
					dealDamage(stable, secondWeapon);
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
	 * @param stable
	 * @param first
	 *            Whether it's the right hand weapon
	 *            {@link Inventory#getFirstWieldedWeapon()} or the left hand
	 *            weapon {@link Inventory#getSecondWieldedWeapon()}.
	 * @return Whether the attack hits.
	 */
	protected boolean hits(RNG stable, boolean first) {
		final boolean hits;
		if (attacked.getAttributes().isParalyzed())
			/* Death is on the way */
			hits = true;
		else {
			final IWeapon dealer = first ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
			final float accuracy = getAccuracy(attacker, dealer, first, attacked);
			final float oneParrydMod = Math.max(0, 1 - getHitModifier(getParryBonus(attacked, true)));
			final float twoParrydMod = Math.max(0,
					oneParrydMod - getHitModifier(getParryBonus(attacked, false)));
			final float totaldMod = Math.max(0, twoParrydMod - getHitModifier(getShieldDefense(attacked)));
			assert totaldMod <= twoParrydMod;
			assert twoParrydMod <= oneParrydMod;
			final float oneParryHitP = accuracy * oneParrydMod;
			final float twoParryHitP = accuracy * twoParrydMod;
			final float finalHitProbability = accuracy * totaldMod;
			assert finalHitProbability <= twoParryHitP;
			assert twoParryHitP <= oneParryHitP;
			final int roll = stable.nextInt(101);
			hits = roll <= finalHitProbability;
			if (!hits) {
				/* Attack doesn't hit, did parry or shield helped ? */
				if (oneParryHitP <= roll) {
					addInfo(game.getGlobal().messages.parry(attacked, attacker,
							attacked.getInventory().getFirstWieldedWeapon()), null);
				} else if (twoParryHitP <= roll) {
					addInfo(game.getGlobal().messages.parry(attacked, attacker,
							attacked.getInventory().getSecondWieldedWeapon()), null);
				} else {
					assert roll < twoParryHitP;
					/* Shield helped */
					handleShieldRunics(stable, dealer);
				}
			}
		}
		return hits;
	}

	protected void dealDamage(RNG stable, @Nullable IWeapon w) {
		handleQuietus(Item.Util.getLevel(w, RunicKind.QUIETUS), stable, true);
		if (attacked.isDead())
			/* No need to tell the kill message, quietus did it */
			return;

		final IMessages msgs = game.getGlobal().messages;

		final int base = getBaseDamage(stable, w);
		/* slaying multiplier */
		final float smultiplier = w == null ? 0 : getSlayingDamageMultiplier(attacker, w, attacked);
		/* paralysis multiplier: paralyzed enemies takes triple damages */
		final int pmultiplier = IAnimateElement.Util.isParalyzed(attacked) ? 3 : 0;
		final int damage = Math.round(((1 + pmultiplier) + smultiplier) * base);

		if (0 < damage) {
			if (smultiplier == 0)
				addInfo(IColoredString.Impl.<T> create(msgs.dealtDamageWithTo(attacker, w, attacked), null));
			/* else 'getSlayingDamageMultiplier' showed a message */
			doDamages(attacker, attacked, damage, true);
		}

		handleLightning(Item.Util.getLevel(w, RunicKind.LIGHTNING), stable, true);

		/*
		 * Paralysis gets resolved after its multiplying modifier. Yep,
		 * otherwise it would be overkill.
		 */
		handleParalysis(Item.Util.getLevel(w, RunicKind.PARALYSIS), stable, true);

		handlePoison(Item.Util.getLevel(w, RunicKind.POISON), stable, true);

		/*
		 * Because force is resolved after paralysis, it can send flying a
		 * paralyzed monster. Kickass!
		 */
		handleForce(Item.Util.getLevel(w, RunicKind.FORCE), stable, true, w);
	}

	/**
	 * @param stable
	 * @param w
	 *            The weapon whose blow is being blocked by {@link #attacked}'s
	 *            shield.
	 */
	protected void handleShieldRunics(RNG stable, @Nullable IWeapon w) {
		final Inventory inventory = attacked.getInventory();
		final Item secondHand = inventory == null ? null : inventory.getSecondHand();
		if (inventory == null || secondHand == null || secondHand.getItemKind() != ItemKind.SHIELD) {
			Global.log(Tags.GAME, "Unexpected state in " + ContactAttackSolver.class.getSimpleName()
					+ "handleShieldRunics");
			return;
		}
		final Shield shield = (Shield) secondHand;
		final IRunics runics = shield.getRunics();
		if (runics == null)
			return;
		for (IRunic runic : runics.getNonVanillaRunics()) {
			final RunicKind now = runic.getRunicKind();
			switch (now) {
			case QUIETUS:
				handleQuietus(Item.Util.getLevel(shield, RunicKind.QUIETUS), stable, false);
				continue;
			case FORCE:
				handleForce(Item.Util.getLevel(shield, RunicKind.FORCE), stable, false, shield);
				continue;
			case LIGHTNING:
				handleLightning(Item.Util.getLevel(shield, RunicKind.LIGHTNING), stable, false);
				continue;
			case DRAGON_SLAYING:
			case ORC_N_GOBS_SLAYING:
			case TROLL_SLAYING:
			case UNDEAD_SLAYING:
				final RunicKind weakness = attacker.getRace().getWeakness();
				if (weakness == now) {
					/*
					 * A monster with a weakness hit a shield with the
					 * corresponding runics, he takes damages.
					 */
					final float multiplier = getSlayingDamageMultiplier(Item.Util.getLevel(shield, now));
					final int base = getBaseDamage(stable, w);
					final int damages = Math.round(multiplier * base);
					if (0 < damages) {
						doDamages(attacked, attacker, damages, true);
						addInfo(game.getGlobal().messages.theFooGrimacesAsHeHitsTheShieldOfBlah(attacker,
								attacked), null);
					}
				}
				continue;
			case PARALYSIS:
				handleParalysis(Item.Util.getLevel(shield, RunicKind.PARALYSIS), stable, false);
				continue;
			case POISON:
				handlePoison(Item.Util.getLevel(shield, RunicKind.POISON), stable, false);
				continue;
			case VAMPIRISM:
				Global.log(Tags.GAME, "TODO: Implement me: runic " + runic.getRunicKind() + " for shields");
				continue;
			case VANILLA:
				Global.log(Tags.GAME, "Vanilla runic should have been filtered out");
				continue;
			}
		}
	}

	/**
	 * @param first
	 *            See {@link #hits(RNG, boolean)}.
	 */
	protected float getAccuracy(IAnimateElement hitter, @Nullable IWeapon weapon, boolean first,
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

	protected float getHitModifier(int defense) {
		float diff = 1;
		for (int i = 0; i < defense; i++)
			diff *= 0.987;
		return Math.max(0, 1 - diff);
	}

	protected int getBaseDamage(RNG stable, @Nullable IWeapon w) {
		if (w == null)
			/* Fists: 1-2 */
			return 1 + (stable.nextBoolean() ? 0 : 1);
		else
			return w.getDamage().deal(stable);
	}

	protected @Nullable IWeapon getFirstWeapon(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		return inventory == null ? null : inventory.getFirstWieldedWeapon();
	}

	protected @Nullable IWeapon getSecondWeapon(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		if (inventory == null)
			return null;
		else {
			final IWeapon first = inventory.getFirstWieldedWeapon();
			final IWeapon snd = inventory.getSecondWieldedWeapon();
			if (first == null && snd != null)
				System.out.println(
						"Weird state: first weapon is null, but second weapon is not. Proceeding anyway.");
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
				final int vanillaLevel = Item.Util.getLevel(s, RunicKind.VANILLA);
				return (s.getDefense() + vanillaLevel) * /* important */ 10;
			}
			case ARMOR:
			case POTION:
			case RUNIC:
			case WEAPON:
				return 0;
			}
			throw Utils.newUnmatchedISE(secondHand.getItemKind());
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
				return sum <= 0 ? 0 : (sum * /* important */ 10);
			}
		}
	}

	private int getSlayingHitBonus(IAnimateElement hitter, @Nullable IWeapon w, IAnimateElement hit) {
		if (w == null)
			return 0;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 0;
		final IRunic r = w.getRunicOfKind(weakness);
		return r == null ? 0
				: /* Each slaying level counts as 3 vanilla levels */ (r.getLevel() * 3);
	}

	private float getSlayingDamageMultiplier(IAnimateElement dealer, @Nullable IWeapon w,
			IAnimateElement hit) {
		if (w == null)
			return 1f;
		final RunicKind weakness = hit.getRace().getWeakness();
		if (weakness == null)
			return 1f;

		final IRunic r = w.getRunicOfKind(weakness);
		final int level = r == null ? 0 : r.getLevel();
		if (0 < level) {
			addInfo(game.getGlobal().messages.yourFooGlowsAsYouHitTheBlah(dealer, w, weakness, hit), null);
			return getSlayingDamageMultiplier(level);
		} else
			return 1f;
	}

	private float getSlayingDamageMultiplier(int level) {
		float result = 1;
		for (int i = 0; i < level; i++)
			/* +33% per level of enchantment */
			result += 0.3;
		return result;
	}

	/**
	 * @param attack
	 *            {@code true} if {@link #attacker} is attacking
	 *            {@link #attacked} with a quietus weapon. {@code false} if
	 *            {@link #attacked} is parrying {@link #attacker}'s hit with a
	 *            quietus shield.
	 */
	private void handleQuietus(int level, RNG stable, boolean attack) {
		if (level == 0)
			/* No quietus */
			return;

		final IAnimateElement hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.QUIETUS))
			/* Nothing to do */
			return;

		final IAnimateElement dealer = attack ? attacker : attacked;

		final int probability = IRunic.Util.arithmeticProbability(level);
		if (stable.nextInt(101) <= probability) {
			/* Quietus triggers! */
			addAnimation(new IAnimation.Oriented(0f, AnimationKind.ORIENTED, attacker, attacked, level));

			/* The qietus message will suffice */
			doNotTellKill.add(hit);

			final Global global = game.getGlobal();
			final T color = game.getColorCenter().get(IRunic.RunicKind.QUIETUS.getColor());

			if (attack)
				/* weapon */
				addInfo(IColoredString.Impl.create(global.messages.disappearsIntoTheVoid(attacked), color));
			else
				/* shield */
				addInfo(IColoredString.Impl.create(
						global.messages.landsABlowOnShieldAndDisappearsIntoTheVoid(hit, dealer), color));

			/* 'false': no blood spatter */
			doDamages(dealer, hit, hit.getHealth(), false);
		}
	}

	private void handleLightning(final int level, RNG stable, boolean attack) {
		final IAnimateElement aeHit = attack ? attacked : attacker;

		if (aeHit.isDead() || aeHit.getRace().isImmuneTo(RunicKind.LIGHTNING))
			return;

		final IAnimateElement dealer = attack ? attacker : attacked;

		final Set<IAnimateElement> hit = new HashSet<IAnimateElement>();
		final Level<?> curLevel = game.getCurrentLevel();
		final IMessages messages = game.getGlobal().messages;

		final IColor c = IRunic.RunicKind.LIGHTNING.getColor();
		final T tc = game.getColorCenter().get(c);

		final IStackedGridElements[][] map = curLevel.grid.getMap();
		final int width = map.length;
		final int height = width == 0 ? 0 : map[0].length;

		final List<IAnimation> animations = new ArrayList<IAnimation>(2);

		int max = level;
		int roll = -1;

		while (roll < max && stable.nextInt(101) <= IRunic.Util.arithmeticProbability(level)) {
			roll++;
			/* Lightning triggers! */
			IAnimateElement additional = null;
			if (hit.isEmpty()) {
				/* First roll */
				additional = aeHit;
			} else {
				/*
				 * Search for an element adjacent to an element already hit
				 */
				for (IAnimateElement hitAlready : hit) {
					final Iterator<Coord> it = new SquidIterators.AroundCounterClockWise(width, height,
							hitAlready.toCoord());
					while (it.hasNext()) {
						final Coord next = it.next();
						final IStackedGridElements sge = map[next.x][next.y];
						if (sge.isWall())
							continue;
						final IAnimateElement walker = ((IStackedGridElements.Stackable) sge).getWalker();
						if (walker != null && !hit.contains(walker) && walker != dealer) {
							additional = walker;
							break;
						}
					}
				}
			}

			if (additional == null || additional.isDead())
				/* Found no additional target */
				break;
			final boolean added = hit.add(additional);
			assert added;

			/* The damages: 1 + level D10 */
			final int damages = new IWeaponDamage.Dices(1, 10, level).deal(stable);
			assert 0 < damages;
			doDamages(dealer, aeHit, damages, true);
			animations.add(new IAnimation.Tint(0f, additional.toCoord(), c));
			addInfo(IColoredString.Impl.create(messages.isHitByALightning(additional, additional.isDead()),
					tc));
		}

		addAnimation(IAnimation.Sequence.create(animations));
	}

	/**
	 * @param attack
	 *            Whether this is an attack or a shield with force.
	 * @param item
	 *            The item causing force
	 */
	private void handleForce(int level, RNG stable, boolean attack, Item item) {
		if (level == 0)
			return;

		final boolean adjacent = attacker.toCoord().isAdjacent(attacked.toCoord());
		if (!adjacent)
			return;

		final IAnimateElement hit = attack ? attacked : attacker;
		final IAnimateElement dealer = attack ? attacker : attacked;

		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.FORCE))
			return;

		final IMessages msgs = game.getGlobal().messages;

		final int probability = IRunic.Util.arithmeticProbability(level);
		final Direction hitDirection = dealer.toCoord().toGoTo(hit.toCoord());
		final IStackedGridElements[][] map = game.getCurrentLevel().grid.getMap();
		if (stable.nextInt(101) <= probability) {
			final int flyingDistance = level * 3;

			int effectiveFlyingDistance = 0;
			Coord cur = hit.toCoord();
			final int mapWidth = map.length;
			final int mapHeight = mapWidth == 0 ? 0 : map[0].length;
			IAnimateElement crashedInto = null;
			for (int i = 0; i < flyingDistance; i++) {
				final Coord next = cur.translate(hitDirection);
				if (next.x < 0 || next.y < 0 || mapWidth <= next.x || mapHeight <= next.y)
					/* Off grid */
					break;
				final IStackedGridElements sge = map[next.x][next.y];
				if (sge.isWall()) {
					break;
				}
				final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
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

				addAnimation(new IAnimation.Force(0f, dealer, hit, cur));

				final int flightDamages = IRunic.Util.forceFlyingDamages(effectiveFlyingDistance);

				if (0 < flightDamages) {
					doDamages(dealer, hit, flightDamages, true);
					final boolean dies = hit.isDead();

					if (crashedInto != null)
						doDamages(hit, crashedInto, flightDamages, true);

					final boolean crashedIntoDies = crashedInto != null && crashedInto.isDead();

					/* Killed by the impact */
					addInfo(crashedInto == null ? msgs.crashesAgainstTheWall(hit, dies)
							: msgs.crashesAgainstThe(hit, crashedInto, dies, crashedIntoDies), forceColor);
				} else {
					if (item instanceof IWeapon)
						addInfo(msgs.blownAwayByWeapon(hit, (IWeapon) item), forceColor);
					else if (item instanceof Shield)
						addInfo(msgs.blownAwayByShieldForce(hit, dealer, (Shield) item), forceColor);
					else
						Global.log(Tags.GAME, "Unexpected item causing force: " + item);
				}

				if (!hit.isDead())
					game.getCurrentLevel().move(hit, cur);
			}
		}
	}

	private void handleParalysis(int level, RNG stable, boolean attack) {
		if (level <= 0)
			return;
		final IAnimateElement hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.PARALYSIS))
			/* Nothing to do */
			return;
		final IAnimateElement dealer = attack ? attacker : attacked;

		final int roll = stable.nextInt(101);
		if (roll <= IRunic.Util.arithmeticProbability(level)) {
			/* Paralysis triggers! */
			hit.getAttributes().addTemporaryEffect(TemporaryEffectKind.PARALYSIS,
					IRunic.Util.getParalysisDuration(level));
			final IMessages msgs = game.getGlobal().messages;
			if (attack)
				addInfo(msgs.theFooIsParalysed(hit), null);
			else
				addInfo(msgs.theFooHitsTheShieldOfAndGetsParalysed(hit, dealer), null);
		}
	}

	private void handlePoison(int level, RNG stable, boolean attack) {
		if (level <= 0)
			return;

		final IAnimateElement hit = attack ? attacked : attacker;
		if (hit.isDead() || hit.getRace().isImmuneTo(RunicKind.PARALYSIS))
			/* Nothing to do */
			return;

		final int roll = stable.nextInt(101);
		if (roll <= IRunic.Util.arithmeticProbability(level)) {
			hit.getAttributes().addTemporaryEffect(TemporaryEffectKind.POISON, level);
			addInfo(game.getGlobal().messages.theFooLooksSick(hit), null);
		}
	}

	private void solveAxeSwing(boolean firstHand) {
		if (!root)
			/* Avoids infinite recursion */
			return;

		final IWeapon w = firstHand ? getFirstWeapon(attacker) : getSecondWeapon(attacker);
		if (w == null || !w.getWeaponKind().isAxe())
			return;

		final Level<?> level = game.getCurrentLevel();
		if (level == null)
			/* Weird */
			return;

		final IStackedGridElements[][] map = level.grid.getMap();
		final Coord c = attacker.toCoord();

		for (Direction d : Direction.values()) {
			if (d == Direction.NONE)
				continue;
			final Coord adjacent = c.translate(d);
			if (!level.grid.isInGrid(adjacent))
				continue;
			final IStackedGridElements sge = map[adjacent.x][adjacent.y];
			switch (sge.getKind()) {
			case STACKABLE:
				final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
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
				final IAttackSolver<T> ias = new ContactAttackSolver<T>(game, attacker, toAttack, false);
				ias.solve();
				ias.pourInto(this);
				continue;
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getKind());
		}
	}
}
