package com.hgames.shared.andmyaxe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IRunicsGenerator;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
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
	public int getGrassPercentage() {
		return 15;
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

			protected final IRunicsGenerator runicsGen = new IRunicsGenerator.Impl();

			@Override
			public Collection<IWeapon> getWeapons(RNG stable, int nb) {
				final List<IWeapon> result = new ArrayList<IWeapon>(nb);
				for (int i = 0; i < nb; i++) {
					final IRunics runics = runicsGen.generate(stable);
					IWeapon weapon = Weapons.getRandom(stable);
					if (runics != null)
						weapon = (IWeapon) weapon.addRunics(runics);
					result.add(weapon);
				}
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
				switch (p) {
				case 0:
					c = getRunics(stable, 1);
					break;
				case 1:
				case 2:
					c = getWeapons(stable, 1);
					break;
				default:
					c = getPotions(stable, 1);
					break;
				}
				return c.isEmpty() ? null : c.iterator().next();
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
