package com.hgames.core.monster;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.RNG;

/**
 * Constants and helpers about monsters.
 * 
 * @author smelC
 */
public class Monsters {

	static final int CHAOS_DOG_HEALTH = 7;
	static final int FAIRIES_HEALTH = 2;
	static final int GOBLIN_HEALTH = 15;
	static final int GOBLIN_KING_HEALTH = GOBLIN_HEALTH * 2;
	static final int GOBLIN_QUEEN_HEALTH = (GOBLIN_HEALTH + GOBLIN_KING_HEALTH) / 2;
	static final int KOBOLD_HEALTH = 7;
	static final int OGRE_HEALTH = 65;
	static final int ORC_HEALTH = 30;
	static final int CHAOS_DANCER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	static final int KNIGHT_HEALTH = ORC_HEALTH;
	static final int GOLEM_HEALTH = ORC_HEALTH * 4;
	static final int HORSE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	static final int BABY_DRAGON_HEALTH = ORC_HEALTH;
	static final int DRAGON_HEALTH = 150;
	static final int SKELETON_HEALTH = GOBLIN_HEALTH;
	static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	static final int RAT_HEALTH = 5;
	static final int YOUNG_VAMPIRE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	static final int TOTEM_HEALTH = GOBLIN_HEALTH;
	static final int TROLL_HEALTH = 65;
	static final int WORM_HEALTH = KOBOLD_HEALTH;

	public static void groupify(RNG stable, Collection<IAnimate> monsters) {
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

	/**
	 * @author smelC
	 */
	public static enum SpiderKind {
		BLACK, EGG, MOTHER, PINK, WHITE;

		public MKind toMKind() {
			switch (this) {
			case BLACK:
				return MKind.BLACK_SPIDER;
			case EGG:
				return MKind.SPIDER_EGG;
			case MOTHER:
				return MKind.MOTHER_OF_SPIDERS;
			case PINK:
				return MKind.PINK_SPIDER;
			case WHITE:
				return MKind.WHITE_SPIDER;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static SpiderKind of(MKind mkind) {
			switch (mkind) {
			case BLACK_SPIDER:
				return SpiderKind.BLACK;
			case SPIDER_EGG:
				return SpiderKind.EGG;
			case MOTHER_OF_SPIDERS:
				return SpiderKind.MOTHER;
			case PINK_SPIDER:
				return SpiderKind.PINK;
			case WHITE_SPIDER:
				return SpiderKind.WHITE;
			case BLACK_DRAGON:
			case BLUE_BABY_DRAGON:
			case BLUE_DRAGON:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_FAIRY:
			case DEATH_MAGE:
			case FAIRY:
			case GOBLIN:
			case GOBLIN_ARCHER:
			case GOBLIN_ASSASSIN:
			case GOBLIN_KING:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case GOLD_DRAGON:
			case GREEN_BABY_DRAGON:
			case GREEN_DRAGON:
			case KNIGHT:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MOUNTAIN_TROLL:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PLAYER:
			case RAT:
			case MASTER_OF_RATS:
			case RED_DRAGON:
			case SKELETON:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
			case TROLL:
			case UNICORN:
			case URUK_HAI:
			case WHITE_GHOST:
			case YOUNG_VAMPIRE:
			case POISON_WORM:
			case WOLF:
				return null;
			}
			throw Exceptions.newUnmatchedISE(mkind);
		}
	}
}
