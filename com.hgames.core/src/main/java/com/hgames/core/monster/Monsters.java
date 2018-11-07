package com.hgames.core.monster;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.IRNG;

/**
 * Constants and helpers about monsters.
 * 
 * @author smelC
 */
public class Monsters {

	/**
	 * Groups all members of {@code monsters} together
	 * 
	 * @param monsters
	 */
	public static void groupify(Collection<IAnimate> monsters) {
		if (monsters == null) return;
		final int sz = monsters.size();
		if (sz <= 1) /* Nothing to do */ return;
		final HashSet<IAnimate> members = new HashSet<IAnimate>(sz);
		members.addAll(monsters);
		final IGroup group = new IGroup.Impl(members);
		for (IAnimate monster : monsters) monster.setGroup(group);
	}

	public static void groupify(IRNG stable, Collection<IAnimate> monsters) {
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
				final HashSet<IAnimate> sub = new HashSet<IAnimate>(gsz);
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
				Global.logIfDebug(Tags.GENERATION, "Created a " + key + " with " + sub.size() + " members: " + group,
						false);
			}
		}
	}
}
