package com.hgames.shared.andmyaxe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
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
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * The level generator for {@code and my axe}.
 * 
 * @author Clément Hurlin
 */
public class AMALevelGenerator implements LevelGenerator {

	protected final RNG stable;

	protected final MonstersFactory mf;

	public AMALevelGenerator(RNG stable, Global g) {
		this.stable = stable;
		this.mf = new MonstersFactory(g);
	}

	@Override
	public IGridConfiguration getGridConfig(int depth) {
		return IGridConfiguration.DEFAULT_CONFIG;
	}

	@Override
	public ILevelColors.Builder getGridColors(int depth) {
		return new GreyCastleGridColors();
	}

	@Override
	public double getTorchDistribution() {
		return 0.025;
	}

	@Override
	public double getTorchesRadius() {
		return 12;
	}

	@Override
	public int getWaterPercentage() {
		return 0;
	}

	@Override
	public int getGrassPercentage(int depth) {
		int result = 15;
		if (2 <= depth && depth <= 4)
			result += (depth - 1) * 5;
		return result;
	}

	@Override
	public int getDoorsPercentage(int depth) {
		int result = 50;
		if (2 <= depth && depth <= 4)
			result -= (depth - 1) * 10;
		return result;
	}

	@Override
	public long getDecorationWaitingTime(int depth) {
		return 1000L;
	}

	@Override
	public IMonsterGenerator getMonsterGenerator(int depth) {
		if (Level.STARTING_DEPTH == depth)
			return new IMonsterGenerator.Skeleton(mf) {
				@Override
				public Collection<IAnimateElement> getMonsters(RNG detail, int nb) {
					final List<IAnimateElement> result = new ArrayList<IAnimateElement>(8);

					/* Three non sleeping rats and a sleeping rat */
					for (int i = 0; i < 4; i++)
						result.add(newRat(false, i == 3));
					/* A non-sleeping leader */
					result.add(newRat(true, true));

					/* Two kobolds */
					result.add(newKobold(false));
					result.add(newKobold(true));

					/* A non-leader sleeping non-clairvoyant goblin */
					result.add(newGoblin(false, true, false));

					return result;
				}
			};
		else if (Level.STARTING_DEPTH < depth && depth <= Level.STARTING_DEPTH + 3)
			return FirstDepthsMonsterGenerator.create(mf, depth);
		else
			throw new IllegalStateException("No monster generator for depth " + depth);
	}

	@Override
	public IItemGenerator getItemGenerator(int depth) {
		return new IItemGenerator() {

			// protected final IRunicsGenerator runicsGen = new
			// IRunicsGenerator.Impl();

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
				/* There's a potion of health per level */
				result.add(Potions.newPotion(PotionKind.HEALTH, 1));
				/* That's it for now */
				return result;
			}

			@Override
			public Collection<IRunic> getRunics(RNG stable, int nb) {
				final List<IRunic> result = new ArrayList<IRunic>(nb);
				final RunicKind[] values = IRunic.RunicKind.values();
				for (int i = 0; i < nb; i++)
					result.add(new IRunic.Impl(1, stable.getRandomElement(values)));
				return result;
			}

			@Override
			public @Nullable Item getItemForChest(RNG stable) {
				final Collection<? extends Item> c;
				final int p = stable.nextInt(10);
				/* FIXME Temporary to test shields */
				switch (p) {
				// case 0:
				// c = getRunics(stable, 1);
				// break;
				// case 1:
				// c = getWeapons(stable, 1);
				// break;
				// case 2:
				// break;
				default:
					c = getShields(stable, 1);
					// c = getPotions(stable, 1);
					break;
				}
				return c.isEmpty() ? null : c.iterator().next();
			}

			protected IWeapon generateWeapon(RNG stable) {
				final IWeapon.WeaponCategory low;
				final IWeapon.WeaponCategory high;
				/*
				 * At a given, weapons can only be generated within two
				 * categories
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
				if (stable.nextInt(101) <= sk.getRunicsLikeliness())
					runics = new IRunics.Impl(getRunics(stable, 1));
				else
					runics = null;
				return new Shield.Impl(sk, runics);
			}
		};
	}

	@Override
	public int getNumberOfMonsters(int depth) {
		if (depth == Level.STARTING_DEPTH)
			return 8;
		else if (depth == Level.STARTING_DEPTH + 1)
			return 10;
		else
			return 12;
	}

	@Override
	public int getNumberOfChests(int depth) {
		return stable.nextInt(4);
	}

	@Override
	public boolean placeStartingRack(int depth) {
		return depth == Level.STARTING_DEPTH;
	}

}
