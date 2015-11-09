package com.hgames.shared.attack;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IAnimation;
import com.hgames.shared.IAnimation.AnimationKind;
import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * What happens when a player/monster hits another player/monster.
 * 
 * @author Clément Hurlin
 */
public class ContactAttackSolver<T> extends IAttackSolver.Skeleton<T> {

	protected final IGame<T> game;

	protected final IAnimateElement attacker;
	protected final IAnimateElement attacked;

	protected boolean tellKill = true;

	protected boolean forceTriggered = false;

	/**
	 * A fresh solver.
	 * 
	 * @param game
	 * @param attacker
	 * @param attacked
	 */
	public ContactAttackSolver(IGame<T> game, IAnimateElement attacker, IAnimateElement attacked) {
		this.game = game;
		this.attacker = attacker;
		this.attacked = attacked;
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
			else {
				if (tellKill && attacker.isPlayer())
					addInfo(IColoredString.Impl.create(msgs.youKill(attacked.getMonsterKind()), null));
			}
		}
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
		final float accuracy = attacker.getRace().getAccuracy() * 0.987f;
		int dMod = 1;
		{
			final int defense = getDefense(attacked);
			for (int i = 0; i < defense; i++)
				dMod *= 0.987;
		}
		final float hitProbability = accuracy * dMod;
		if (100 <= hitProbability)
			return true;
		else {
			final int i = stable.nextInt(101);
			return i <= hitProbability;
		}
	}

	protected void dealDamage(RNG stable, @Nullable IWeapon w) {
		final int damage;
		if (w == null)
			/* Fists: 1-2 */
			damage = 1 + (stable.nextBoolean() ? 0 : 1);
		else
			damage = 1; // FIXME CH Temporary to test force
						// w.getDamage().deal(stable);

		final IMessages msgs = game.getGlobal().messages;

		{
			/* Handling of quietus */
			final IRunic quietus = w == null ? null : w.getRunicOfKind(IRunic.RunicKind.QUIETUS);
			if (quietus != null) {
				final int level = quietus.getLevel();
				final int probability = IRunic.Util.geometricProbability(level);
				if (stable.nextInt(101) <= probability) {
					/* Quietus triggers! */
					addAnimation(new IAnimation.Standard(AnimationKind.QUIETUS, attacker, attacked, level));

					/* The qietus message will suffice */
					tellKill = false;

					addInfo(IColoredString.Impl.create(msgs.disappearsIntoTheVoid(attacked),
							game.getColorCenter().get(IRunic.RunicKind.QUIETUS.getColor())));

					/*
					 * Kill the attacker directly (do not use damage, we don't
					 * want some blood spatter.
					 */
					attacked.setHealth(0);
					return;
				}
			}
		}
		if (0 < damage) {
			addInfo(IColoredString.Impl.create(msgs.dealtDamageWithTo(attacker, w, attacked), null));
			doDamages(attacked, damage);
		}

		final boolean adjacent = attacker.toCoord().isAdjacent(attacked.toCoord());

		if (!attacked.isDead() && adjacent) {
			/* Handling of force */
			final IRunic force = w == null ? null : w.getRunicOfKind(IRunic.RunicKind.FORCE);
			if (force != null) {
				final int level = force.getLevel();
				final int probability = IRunic.Util.geometricProbability(level);
				final Direction hitDirection = attacker.toCoord().toGoTo(attacked.toCoord());
				final IStackedGridElements[][] map = game.getCurrentLevel().getGrid().getMap();
				if (stable.nextInt(101) <= probability) {
					final int flyingDistance = level * 3;

					int effectiveFlyingDistance = 0;
					Coord cur = attacked.toCoord();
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
							 * Should not happen, because walker should not be
							 * null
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

						addAnimation(new IAnimation.Force(attacker, attacked, cur));

						final int flightDamages = IRunic.Util.forceFlyingDamages(effectiveFlyingDistance);

						if (0 < flightDamages) {
							doDamages(attacked, flightDamages);
							final boolean dies = attacked.isDead();

							if (crashedInto != null)
								doDamages(crashedInto, flightDamages);

							final boolean crashedIntoDies = crashedInto != null && crashedInto.isDead();

							/* Killed by the impact */
							addInfo(crashedInto == null ? msgs.crashesAgainstTheWall(attacked, dies)
									: msgs.crashesAgainstThe(attacked, crashedInto, dies, crashedIntoDies),
									forceColor);
						} else
							addInfo(msgs.blownAwayByWeapon(attacked, w), forceColor);

						if (!attacked.isDead())
							game.getCurrentLevel().move(attacked, cur);
					}
				}
			}
		}
	}

	/**
	 * @param first
	 *            See {@link #hits(RNG, boolean)}.
	 */
	protected float getAccuracy(IAnimateElement e, @Nullable IWeapon weapon, boolean first) {
		final int base = e.getRace().getAccuracy();

		final float handModuloMultiplier;
		{
			float f = 1;
			if (weapon != null) {
				final int enchant;
				{
					IRunic vanillaRunic = weapon.getRunicOfKind(IRunic.RunicKind.VANILLA);
					enchant = vanillaRunic == null ? 0 : vanillaRunic.getLevel();
				}
				if (0 < enchant) {
					float m = 1.065f;
					for (int i = 0; i < enchant; i++)
						m *= 1.065;
					f += m;
				}
			}
			handModuloMultiplier = f;
		}

		final float multiplier;
		if (first)
			/* No malus */
			multiplier = handModuloMultiplier;
		else {
			/* Malus equivalent to -3 enchant */
			float i = 1.065f;
			for (int j = 0; j < 3; j++)
				i *= 1.065;
			multiplier = handModuloMultiplier - i;
		}
		return base * multiplier;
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

	protected int getDefense(IAnimateElement e) {
		final Inventory inventory = e.getInventory();
		if (inventory == null)
			return 0;
		else {
			final IArmor a = inventory.getWornArmor();
			return a == null ? 0 : a.getDefense();
		}
	}
}
