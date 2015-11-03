package com.hgames.shared.attack;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.IAnimation;
import com.hgames.shared.IAnimation.AnimationKind;
import com.hgames.shared.IGame;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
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

	/** The amount of blood spatter caused by this attack. */
	protected int bloodSpatter = 0;

	protected boolean tellKill = true;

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

		if (hits && !attacked.isDead()) {
			final IWeapon secondWeapon = getSecondWeapon(attacker);
			if (secondWeapon != null) {
				final boolean sndHit = hits(stable, false);
				if (sndHit)
					dealDamage(stable, secondWeapon);
			}
		}
		/* else the attacked was killed by the first attack */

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

	@Override
	public int getBloodSpatter() {
		return bloodSpatter;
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
			damage = w.getDamage().deal(stable);

		final IMessages msgs = game.getGlobal().messages;

		{
			/* Handling of quietus */
			final IRunic quietus = w == null ? null : w.getRunicOfKind(IRunic.Kind.QUIETUS);
			if (quietus != null) {
				final int level = quietus.getLevel();
				final int probability = IRunic.Util.quietusProbality(level);
				if (stable.nextInt(101) <= probability) {
					/* Quietus triggers! */
					addAnimation(new IAnimation.OnAnimateElementAnimation(AnimationKind.QUIETUS, attacked));

					/* The qietus message will suffice */
					tellKill = false;

					addInfo(IColoredString.Impl.create(msgs.disappearsIntoTheVoid(attacked),
							game.getColorCenter().get(IRunic.Kind.QUIETUS.getColor())));

					/*
					 * Kill the attacker directly (do not use damage, we don't
					 * want some blood spatter.
					 */
					attacked.setHealth(0);
					return;
				}
			}
		}
		if (0 == damage)
			return;
		addInfo(IColoredString.Impl.create(msgs.dealtDamageWithTo(attacker, w, attacked), null));
		bloodSpatter += damage < 7 ? 1 : (damage / 7);
		final int before = attacked.getHealth();
		final int after = before - damage;
		attacked.setHealth(after);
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
					IRunic vanillaRunic = weapon.getRunicOfKind(IRunic.Kind.VANILLA);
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
