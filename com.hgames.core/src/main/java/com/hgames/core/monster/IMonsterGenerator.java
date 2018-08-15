package com.hgames.core.monster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.team.Team;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;

import squidpony.squidmath.IRNG;

/**
 * How to generate monsters.
 * 
 * @author smelC
 */
@Deprecated
public interface IMonsterGenerator extends IMonstersGenerator<MKind, IAnimate> {

	/**
	 * @param stable
	 *            The RNG whose stability matters.
	 * @param nb
	 *            The desired number of monsters
	 * @return A collection of monsters, whose size is approximately {@code nb}.
	 */
	public Collection<IAnimate> getMonsters(IRNG stable, int nb);

	public void groupify(IRNG stable, Collection<IAnimate> monsters);

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IMonsterGenerator {

		protected final HMonstersFactory mf;

		protected Skeleton(HMonstersFactory mf) {
			this.mf = mf;
		}

		// Ensure compatibility between deprecated API and new API
		@Override
		public final void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc,
				int size) {
			acc.addAll(getMonsters(rng, size));
		}

		@Override
		public void groupify(IRNG stable, Collection<IAnimate> monsters) {
			defaultGroupify(stable, monsters);
		}

		protected AI createMAS(boolean sleeping) {
			return new AI(sleeping ? AI.AIState.SLEEPING : AI.AIState.WANDERING);
		}

		public static void defaultGroupify(IRNG stable, Collection<IAnimate> monsters) {
			final EnumMap<GroupKind, Set<IAnimate>> kind2Candidates = new EnumMap<>(GroupKind.class);
			for (IAnimate ae : monsters) {
				if (ae.getGroup() != null)
					/*
					 * In a group already. This can happen when mixing IMonsterGenerators.
					 */
					continue;
				final MKind mkind = ae.getMonsterKind();
				final GroupKind gk = mkind.getGroupKind();
				if (gk == null)
					continue;
				Set<IAnimate> set = kind2Candidates.get(gk);
				if (set == null) {
					set = new HashSet<>(4);
					kind2Candidates.put(gk, set);
				}
				assert set != null;
				set.add(ae);
			}
			nextGroupKind: for (GroupKind key : kind2Candidates.keySet()) {
				final Set<IAnimate> set = kind2Candidates.get(key);
				final int min = key.getMinSize();
				final int max = key.getMaxSize();
				final int proba = key.getProbability();
				while (true) {
					final int sz = set.size();
					if (sz < min)
						/* Not enough monsters to build a group */
						break;
					if (0 < stable.nextInt(proba))
						continue nextGroupKind;
					/* Let's build a group */
					final int gsz = Math.min(sz, stable.between(min, max + 1));
					assert gsz <= sz;
					assert min <= gsz;
					assert gsz <= max;
					final HashSet<IAnimate> sub = new HashSet<>(gsz);
					final Iterator<IAnimate> it = set.iterator();
					int nb = 0;
					while (it.hasNext() && nb < gsz) {
						final IAnimate next = it.next();
						sub.add(next);
						it.remove();
					}
					final IGroup group = new IGroup.Impl(sub);
					for (IAnimate ae : sub)
						ae.setGroup(group);
					Global.logIfDebug(Tags.GENERATION,
							"Created a " + key + " with " + sub.size() + " members: " + group, false);
				}
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static abstract class AbstractRuleThemAll extends Skeleton {

		/**
		 * For every MKind, there are as many repeats of this kind as its weight.
		 */
		/*
		 * Not final, because subclassers need to be initialized for 'likeliness' to be
		 * called, hence cannot do that in Constructor.
		 */
		private MKind[] distribution;

		protected AbstractRuleThemAll(HMonstersFactory mf) {
			super(mf);
		}

		@Override
		public Collection<IAnimate> getMonsters(IRNG stable, int nb) {
			if (distribution == null) {
				/* See constructor for why this is done now */
				final MKind[] mkinds = MKind.values();

				int size = 0;

				for (MKind mkind : mkinds)
					size += likeliness(mkind);

				this.distribution = new MKind[size];

				int i = 0;

				for (MKind mkind : mkinds) {
					final int chance = likeliness(mkind);
					for (int j = 0; j < chance; j++) {
						distribution[i] = mkind;
						i++;
					}
				}

				assert !Utils.hasNull(distribution);
			}

			final List<IAnimate> result = new ArrayList<IAnimate>(nb);
			for (int i = 0; i < nb; i++) {
				final int n = stable.nextInt(distribution.length);
				final MKind mkind = distribution[n];
				final IAnimate ae = mf.create(Team.MONSTERS, mkind, AIState.WANDERING);
				result.add(ae);
			}

			for (MKind mk : MKind.values()) {
				if (mk == MKind.PLAYER)
					continue;
				final int n = mustHave(mk);
				if (n == 0)
					continue;
				final int m = Math.abs(n);
				for (int i = 0; i < m; i++)
					result.add(mf.create(Team.MONSTERS, mk, AIState.WANDERING));
			}

			return result;
		}

		/**
		 * This method should be state less, because it is called from the constructor.
		 * 
		 * @param mkind
		 * @return The likeliness of generating a monster of this kind.
		 */
		protected abstract int likeliness(MKind mkind);

		/**
		 * The number of monsters of kind {@code mkind} that is ALWAYS added to the
		 * result of {@link #getMonsters(IRNG, int)}, independently of all other things.
		 * 
		 * @param mkind
		 * @return {@code 0} if no monster {@code mkind} must be put. Otherwise the
		 *         number.
		 */
		protected abstract int mustHave(MKind mkind);

	}

	/**
	 * @author smelC
	 */
	public abstract class RuleThemAll extends AbstractRuleThemAll {

		protected EnumMap<MKind, Integer> weights;

		public RuleThemAll(HMonstersFactory mf, EnumMap<MKind, Integer> weights) {
			super(mf);
			this.weights = weights;
		}

		@Override
		protected int likeliness(MKind mkind) {
			final Integer r = weights.get(mkind);
			if (r == null)
				return 0;
			else {
				if (r.intValue() < 0) {
					if (Global.DEBUG)
						Global.errLog(Tags.GENERATION,
								"Unexpected state in " + getClass().getSimpleName() + "::likeliness(MKind)");
					/* recover */
					return 0;
				} else
					return r.intValue();
			}
		}

	}

	/**
	 * @author smelC
	 */
	public abstract class SingleMonsterGenerator implements IMonsterGenerator {

		@Override
		public final Collection<IAnimate> getMonsters(IRNG stable, int nb) {
			final List<IAnimate> result = new ArrayList<IAnimate>(1);
			result.add(getMonster(stable));
			return result;
		}

		// Ensure compatibility between deprecated API and new API
		@Override
		public final void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc,
				int size) {
			acc.addAll(getMonsters(rng, size));
		}

		@Override
		public void groupify(IRNG stable, Collection<IAnimate> monsters) {
			/* Nothing to do: cannot groupify a single monster */
		}

		protected abstract IAnimate getMonster(IRNG stable);

	}

	/**
	 * @author smelC
	 */
	public class Union implements IMonsterGenerator {

		protected final IMonsterGenerator first;
		protected final IMonsterGenerator second;

		public Union(IMonsterGenerator first, IMonsterGenerator second) {
			this.first = first;
			this.second = second;
		}

		@Override
		public Collection<IAnimate> getMonsters(IRNG stable, int nb) {
			final Collection<IAnimate> firsts = first.getMonsters(stable, nb);
			final Collection<IAnimate> snds = second.getMonsters(stable, nb);
			final Set<IAnimate> result = new HashSet<>(firsts.size() + snds.size());
			result.addAll(firsts);
			result.addAll(snds);
			return result;
		}

		// Ensure compatibility between deprecated API and new API
		@Override
		public final void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc,
				int size) {
			acc.addAll(getMonsters(rng, size));
		}

		@Override
		public void groupify(IRNG stable, Collection<IAnimate> monsters) {
			IMonsterGenerator.Skeleton.defaultGroupify(stable, monsters);
		}

		@Override
		public void addMay(Collection<MKind> acc) {
			first.addMay(acc);
			second.addMay(acc);
		}

		@Override
		public boolean may(MKind u) {
			return first.may(u) || second.may(u);
		}
	}

	/**
	 * A generator that doesn't assign probabilities to monster kinds, but generated
	 * groups of monsters, using a specified size for each monster kind. This
	 * generator hence ignores the second argument of
	 * {@link #getMonsters(IRNG, int)}.
	 * 
	 * @author smelC
	 */
	public static abstract class ByNumber extends IMonsterGenerator.Skeleton {

		protected ByNumber(HMonstersFactory mf) {
			super(mf);
		}

		@Override
		public ArrayList<IAnimate> getMonsters(IRNG stable, int __) {
			final ArrayList<IAnimate> result = new ArrayList<>(16);
			for (MKind mk : MKind.values()) {
				final int min = getSize(mk, true);
				final int max = getSize(mk, false);
				if (max < min) {
					Global.errLog(Tags.GENERATION, "Maximum size of group of " + mk + " (" + max
							+ " is smaller than the minimum size (" + min);
					continue;
				}
				if (max == 0)
					/* No need to query the rng */
					continue;
				final int nb = stable.between(min, max + 1);
				for (int i = 1; i <= nb; i++)
					result.add(mf.create(mk));
			}
			return result;
		}

		/**
		 * @param min
		 *            Whether the minimum (inclusive) number of monsters of
		 *            {@code mkind} is requested, or the maximum (inclusive) number.
		 * @return The number of monster of {@code mkind}.
		 */
		protected abstract int getSize(MKind mkind, boolean min);

	}
}
