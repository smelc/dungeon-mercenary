package com.hgames.shared.andmyaxe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.item.Weapons;
import com.hgames.shared.level.Level;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class AMAItemGenerator implements IItemGenerator {

	protected final int depth;
	/**
	 * How many times {@code depth} has been visited already. {@code 0} if it is
	 * being visited for the first time.
	 */
	protected final int seenTheseTimes;

	protected boolean health = false;
	protected boolean life = false;

	AMAItemGenerator(int depth, int seenTheseTimes) {
		this.depth = depth;
		this.seenTheseTimes = seenTheseTimes;
	}

	@Override
	public Collection<IWeapon> getWeapons(RNG stable, int nb) {
		final List<IWeapon> result = new ArrayList<IWeapon>(nb);
		for (int i = 0; i < nb; i++)
			result.add(generateWeapon(stable));
		return result;
	}

	@Override
	public Collection<Shield> getShields(RNG stable, int nb) {
		final List<Shield> result = Utils.<Shield> newArrayListWithCapacity(nb);
		for (int i = 0; i < nb; i++)
			result.add(generateShield(stable));
		return result;
	}

	@Override
	public Collection<Potion> getPotions(RNG stable, int nb) {
		final List<Potion> result = new ArrayList<Potion>(nb);
		int dones = 0;
		if (seenTheseTimes == 0 && !life && dones < nb) {
			/* There's always a potion of life at level 1 */
			/* Otherwise 1/3 chance to have a potion of life */
			if (depth == Level.STARTING_DEPTH || stable.nextInt(3) == 0) {
				result.add(Potions.newPotion(PotionKind.LIFE, 1));
				dones++;
				life |= true;
			}
		}

		if (!health && dones < nb) {
			/* There's always potion of health per level */
			result.add(Potions.newPotion(PotionKind.HEALTH, 1));
			dones++;
			health |= true;
		}

		final PotionKind[] values = PotionKind.getRandomOnes();

		while (dones < nb) {
			result.add(Potions.newPotion(stable.getRandomElement(values), 1));
			dones++;
		}

		return result;
	}

	@Override
	public Collection<IRunic> getRunics(RNG stable, int nb) {
		final List<IRunic> result = new ArrayList<IRunic>(nb);
		for (int i = 0; i < nb; i++)
			result.add(new IRunic.Impl(1, stable.nextBoolean() ? RunicKind.VANILLA
					: stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
		return result;
	}

	@Override
	public @Nullable Item getItemForChest(RNG stable) {
		final Collection<? extends Item> c;
		final int p = stable.nextInt(10);
		switch (p) {
		case 0:
			c = getRunics(stable, 1);
			break;
		case 2:
		case 3:
			c = getWeapons(stable, 1);
			break;
		case 4:
		case 5:
			c = getShields(stable, 1);
			break;
		default:
			c = getPotions(stable, 1);
			break;
		}
		return c.isEmpty() ? null : c.iterator().next();
	}

	protected IWeapon generateWeapon(RNG stable) {
		final IWeapon.WeaponCategory low;
		final IWeapon.WeaponCategory high;
		/*
		 * At a given, weapons can only be generated within two categories
		 */
		final int span = Level.MAX_DEPTH / 2;
		if (depth <= span) {
			low = IWeapon.WeaponCategory.LIGHT;
			high = IWeapon.WeaponCategory.MIDDLE;
		} else {
			low = IWeapon.WeaponCategory.MIDDLE;
			high = IWeapon.WeaponCategory.HEAVY;
		}
		/* The chance per level, since 'low's start */
		final int lowBucket = (100 / span);
		final int nbBuckets = (span - (depth / (low == IWeapon.WeaponCategory.LIGHT ? 1 : 2))) + 1;
		final int lowChance = lowBucket * nbBuckets;

		final IWeapon.WeaponCategory got;
		final int roll = stable.nextInt(101);
		if (roll <= lowChance)
			got = low;
		else if (roll == 100)
			got = IWeapon.WeaponCategory.HEAVY;
		else
			got = high;

		final IWeapon result = Weapons.getRandom(stable, got);

		int i = 0;
		final int runicLikeliness = result.getWeaponKind().getRunicsLikeliness();
		while (i < 3 && stable.nextInt(101) <= runicLikeliness)
			i++;
		if (i == 0)
			return result;
		else
			return (IWeapon) result.addRunics(new IRunics.Impl(getRunics(stable, i)));
	}

	protected Shield generateShield(RNG stable) {
		final int roll = stable.nextInt(101);
		final ShieldKind sk;
		if (roll <= 33)
			sk = ShieldKind.MIDDLE_SHIELD;
		else {
			final float bucket = 66 / Level.MAX_DEPTH;
			final float lowSize = Level.MAX_DEPTH - depth;
			final float lowChance = bucket * lowSize;
			sk = (roll <= 33 + lowChance) ? ShieldKind.LIGHT_SHIELD : ShieldKind.HEAVY_SHIELD;
		}
		final IRunics runics;
		if (stable.nextInt(101) <= sk.getRunicsLikeliness()) {
			final Collection<IRunic> cr = getRunics(stable, 1);
			runics = cr.isEmpty() ? null : new IRunics.Impl(cr.iterator().next());
		} else
			runics = null;
		return new Shield.Impl(sk, runics);
	}
}