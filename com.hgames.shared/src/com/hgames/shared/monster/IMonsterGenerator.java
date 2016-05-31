package com.hgames.shared.monster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.group.IGroup.GroupKind;
import com.hgames.shared.monster.Monsters.MonstersFactory;
import com.hgames.shared.team.Team;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * How to generate monsters.
 * 
 * @author smelC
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

	public void groupify(RNG stable, Collection<IAnimateElement> monsters);

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IMonsterGenerator {

		protected final MonstersFactory mf;

		protected Skeleton(MonstersFactory mf) {
			this.mf = mf;
		}

		@Override
		public void groupify(RNG stable, Collection<IAnimateElement> monsters) {
			defaultGroupify(stable, monsters);
		}

		protected MonsterAIState createMAS(boolean sleeping) {
			return new MonsterAIState(
					sleeping ? MonsterAIState.State.SLEEPING : MonsterAIState.State.WANDERING);
		}

		public static void defaultGroupify(RNG stable, Collection<IAnimateElement> monsters) {
			final EnumMap<GroupKind, Set<IAnimateElement>> kind2Candidates = new EnumMap<>(GroupKind.class);
			for (IAnimateElement ae : monsters) {
				if (ae.getGroup() != null)
					/*
					 * In a group already. This can happen when mixing
					 * IMonsterGenerators.
					 */
					continue;
				final MKind mkind = ae.getMonsterKind();
				final GroupKind gk = mkind.getGroupKind();
				if (gk == null)
					continue;
				Set<IAnimateElement> set = kind2Candidates.get(gk);
				if (set == null) {
					set = new HashSet<>(4);
					kind2Candidates.put(gk, set);
				}
				assert set != null;
				set.add(ae);
			}
			nextGroupKind: for (GroupKind key : kind2Candidates.keySet()) {
				final Set<IAnimateElement> set = kind2Candidates.get(key);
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
					final Set<IAnimateElement> sub = new HashSet<>(gsz);
					final Iterator<IAnimateElement> it = set.iterator();
					int nb = 0;
					while (it.hasNext() && nb < gsz) {
						final IAnimateElement next = it.next();
						sub.add(next);
						it.remove();
					}
					final IGroup group = new IGroup.Impl(sub);
					for (IAnimateElement ae : sub)
						ae.setGroup(group);
					Global.logIfDebug(SquidTags.GENERATION,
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
		 * For every MKind, there are as many repeats of this kind as its
		 * weight.
		 */
		/*
		 * Not final, because subclassers need to be initialized for
		 * 'likeliness' to be called, hence cannot do that in Constructor.
		 */
		private MKind[] distribution;

		protected AbstractRuleThemAll(MonstersFactory mf) {
			super(mf);
		}

		@Override
		public Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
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

			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++) {
				final int n = stable.nextInt(distribution.length);
				final MKind mkind = distribution[n];
				final IAnimateElement ae = mf.create(Team.MONSTERS, mkind, createMAS(/* awake */ false));
				result.add(ae);
			}
			return result;
		}

		/**
		 * This method should be state less, because it is called from the
		 * constructor.
		 * 
		 * @param mkind
		 * @return The likeliness of generating a monster of this kind.
		 */
		protected abstract int likeliness(MKind mkind);

	}

	/**
	 * @author smelC
	 */
	public class RuleThemAll extends AbstractRuleThemAll {

		protected EnumMap<MKind, Integer> weights;

		public RuleThemAll(MonstersFactory mf, EnumMap<MKind, Integer> weights) {
			super(mf);
			this.weights = weights;
		}

		@Override
		protected int likeliness(MKind mkind) {
			final Integer r = weights.get(mkind);
			if (r == null)
				return 0;
			else {
				if (r < 0) {
					if (Global.DEBUG)
						Global.errLog(SquidTags.GENERATION,
								"Unexpected state in " + getClass().getSimpleName() + "::likeliness(MKind)");
					/* recover */
					return 0;
				} else
					return r;
			}
		}

	}

	/**
	 * @author smelC
	 */
	public abstract class SingleMonsterGenerator implements IMonsterGenerator {

		@Override
		public final Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(1);
			result.add(getMonster(stable));
			return result;
		}

		@Override
		public void groupify(RNG stable, Collection<IAnimateElement> monsters) {
			/* Nothing to do: cannot groupify a single monster */
		}

		protected abstract IAnimateElement getMonster(RNG stable);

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
		public Collection<IAnimateElement> getMonsters(RNG stable, int nb) {
			final Collection<IAnimateElement> firsts = first.getMonsters(stable, nb);
			final Collection<IAnimateElement> snds = second.getMonsters(stable, nb);
			final Set<IAnimateElement> result = new HashSet<>(firsts.size() + snds.size());
			result.addAll(firsts);
			result.addAll(snds);
			return result;
		}

		@Override
		public void groupify(RNG stable, Collection<IAnimateElement> monsters) {
			IMonsterGenerator.Skeleton.defaultGroupify(stable, monsters);
		}

	}
}
