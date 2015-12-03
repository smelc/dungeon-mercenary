package com.hgames.shared.monster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * How to generate monsters.
 * 
 * @author Clément Hurlin
 */
public interface IMonsterGenerator {

	/**
	 * @param stable
	 *            The RNG whose stability matters.
	 * @param nb
	 *            The desired number of monsters
	 * @return A collection of monsters, whose size is approximately {@code nb}.
	 */
	public Collection<IAnimateElement> getMonsters(RNG stable, int nb);

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton implements IMonsterGenerator {

		protected final MonstersFactory mf;

		protected Skeleton(MonstersFactory mf) {
			this.mf = mf;
		}

		protected MonsterAIState createMAS(boolean sleeping) {
			return new MonsterAIState(
					sleeping ? MonsterAIState.State.SLEEPING : MonsterAIState.State.WANDERING);
		}

		protected IAnimateElement newGoblin(boolean leader, boolean sleeping, boolean clairvoyant) {
			return mf.newGoblin(Monsters.MONSTERS_TEAM, false, createMAS(sleeping),
					new Attributes(null, clairvoyant));
		}

		protected IAnimateElement newGoblinNecromancer(boolean sleeping) {
			return mf.newGoblinNecromancer(Monsters.MONSTERS_TEAM, createMAS(sleeping));
		}

		protected IAnimateElement newKobold(boolean sleeping) {
			return mf.newKobold(Monsters.MONSTERS_TEAM, createMAS(sleeping));
		}

		protected IAnimateElement newRat(boolean leader, boolean sleeping) {
			return mf.newRat(Monsters.MONSTERS_TEAM, false, createMAS(sleeping));
		}
	}

	/**
	 * The standard implementation of {@link IMonsterGenerator}.
	 * 
	 * @author Clément Hurlin
	 */
	public static abstract class Impl extends IMonsterGenerator.Skeleton {

		/**
		 * An immutable list. Its size gives the bound to use on the RNG. It
		 * contains increasing successive naturals, i.e. it is of the form [0,
		 * 0, 1, 2, 2, 2]. When generating a monster, an index of this list is
		 * randomly chosen, and the natural at this index is given as
		 * {@link #generate(RNG, int, int, boolean)}'s second parameter.
		 */

		protected final int[] distribution;

		/**
		 * @param mf
		 * @param distribution
		 *            The distribution to generate monsters. Calls to
		 *            {@link #generate(RNG, int, int, boolean)} guarantee that
		 *            the first parameter will be less that the size of this
		 *            array.
		 * @throws IllegalStateException
		 *             If {@code distribution} is empty.
		 */
		public Impl(MonstersFactory mf, int... distribution) {
			super(mf);
			if (distribution.length == 0)
				throw new IllegalStateException("Distribution must not be empty");
			int len = 0;
			for (Integer i : distribution)
				len += i;
			this.distribution = new int[len];
			int toStore = 0;
			int nextIndex = 0;
			for (int i : distribution) {
				for (int j = 0; j < i; j++)
					this.distribution[nextIndex++] = toStore;
				toStore++;
			}
		}

		@Override
		public Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
			final List<IAnimateElement> result = new ArrayList<>(nb);
			int size = 0;
			while (size < nb) {
				int sz = stable.between(1, 5);
				if (sz == 4 && stable.nextInt(10) == 0) {
					/* 1/10 chance to get a larger number */
					sz++;
					if (stable.nextInt(10) == 0)
						/* 1/100 chance to get an even larger number */
						sz++;
				}
				result.addAll(generate(stable, distribution[stable.nextInt(distribution.length)], sz,
						getInitialSleepingState(stable)));
				size += sz;
			}
			return result;
		}

		/**
		 * @param detail
		 * @param idx
		 * @param nb
		 *            The number of monsters to create. It should not be > 9,
		 *            because it doesn't fit well for groups.
		 * @param sleeping
		 *            Whether the monster is initially sleeping.
		 */
		protected abstract List<IAnimateElement> generate(RNG detail, int idx, int nb, boolean sleeping);

		/**
		 * @param detail
		 * @return {@code true} if the monster must initially be sleeping.
		 */
		protected abstract boolean getInitialSleepingState(RNG detail);
	}

}
