package com.hgames.andmyaxe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import squidpony.squidmath.RNG;

import com.google.common.collect.ImmutableList;
import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.grid.IGridColors;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.IRunicsGenerator;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Weapons;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.ui.Game;

/**
 * The entry point.
 * 
 * @author Clément Hurlin
 */
public class Main {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		final Global global = new Global();

		final MonstersFactory mf = new MonstersFactory(global);

		final LevelGenerator lg = new LevelGenerator() {

			@Override
			public IGridConfiguration getGridConfig(int depth) {
				return IGridConfiguration.DEFAULT_CONFIG;
			}

			@Override
			public IGridColors getGridColors(int depth) {
				return AMAColors.GRAY_CASTLE_THEME;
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
			public long getDecorationWaitingTime(int depth) {
				return 1000L;
			}

			@Override
			public IMonsterGenerator getMonsterGenerator(int depth) {
				if (Level.STARTING_DEPTH == depth)
					return new IMonsterGenerator.Skeleton(mf) {
						@Override
						public Collection<IAnimateElement> getMonsters(RNG detail, int nb) {
							final List<IAnimateElement> result = new ArrayList<>(8);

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
					public Collection<Item> getItems(RNG stable, int nb) {
						/*
						 * FIXME CH. Change that when adding other items than
						 * weapons.
						 */
						return new ArrayList<Item>(getWeapons(stable, nb));
					}

					@Override
					public Collection<IWeapon> getWeapons(RNG stable, int nb) {
						final List<IWeapon> result = new ArrayList<>(nb);
						for (int i = 0; i < nb; i++) {
							final IRunics runics = runicsGen.generate(stable);
							IWeapon weapon = Weapons.getRandom(stable);
							if (runics != null)
								weapon = weapon.addRunics(runics);
							result.add(weapon);
						}
						return result;
					}

				};
			}

			@Override
			public int getNumberOfMonsters(int depth) {
				if (depth == Level.STARTING_DEPTH)
					return 8;
				else if (depth == Level.STARTING_DEPTH + 1)
					return 12;
				else
					return 16;
			}

			@Override
			public boolean placeStartingRack(int depth) {
				return depth == Level.STARTING_DEPTH;
			}

		};

		new Game("And My Axe!", global, lg, ImmutableList.<IPlayerInput> of(new IPlayerInput.Impl(
				IRace.DWARF, "tchoubitchou"))).go();
	}

}
