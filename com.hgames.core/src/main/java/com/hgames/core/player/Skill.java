package com.hgames.core.player;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.backend.tiles.Tile;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.set.Sets;

/** Skills learnable by the player */
public enum Skill {
	/** Critical on 18-20 (requires {@link #EXPERT}) */
	ASSASSIN,
	/** +2 Damage (requires {@link STRONG}). */
	BRUTE,
	/** +2 to evasion */
	DODGE,
	// /** +4 Damage when attack is in same direction as move of previous turn */
	// CHARGE,
	/** Can wield two weapons simultaneously. Exclusive with {@link #STRONG}. */
	DOUBLE_WIELDER,
	/** Critical on 19-20. Exclusive with {@link #STRONG} */
	EXPERT,
	/** +2 to evasion (requires {@link #DODGE}) */
	EVASIVE,
	/** Dash distance 2 */
	FAST,
	/** Dash distance 3 (requires {@link #FAST}). Exclusive with {@link #STRONG}. */
	FAST_LIGHTING,
	// /** Free attack to an adjacent enemy after having killed one */
	// FOLLOW_THROUGH,
	/** +2 to evasion when wielding a shield */
	FOOT_SOLDIER,
	/** +2 to evasion and +2 to attack when wielding a shield and a sword (requires {@link #FOOT_SOLDIER}) */
	KNIGHT,
	/** Attack matches the opponent's attack */
	HEROISM,
	/** Inventory space +2 */
	HOARDER,
	/** 1/6 chance for spells not to use a charge when cast */
	MAGIC_INITIATE,
	/** 3/6 chance for spells not to use a charge when cast (requires {@link MAGIC_101}) */
	MAGIC_SORCERER,
	/** 5/6 chance for spells not to use a charge when cast (requires {@link MAGIC_SORCERER}) */
	MAGIC_WIZARD,
	/** +2 attack +2 damage with axes */
	MASTERY_AXE,
	/** +2 attack +2 damage with swords */
	MASTERY_SWORD,
	/** +2 attack */
	SOLDIER,
	/** +2 Damage.  Exclusive with {@link EXPERT}. */
	STRONG,
	/** Inventory space +2 (requires {@link HOARDER}) */
	SURVIVALIST,
	/** +2 attack (requires {@link SOLDIER}) */
	WARRIOR;
	/** Free attack on enemy moving on squares that are adjacent to you */
	// ZONE_OF_CONTROL

	public Tile toTile() {
		switch (this) {
		case ASSASSIN: return Tile.PSKILL_ASSASSIN;
		case BRUTE: return Tile.PSKILL_BRUTE;
		case DODGE: return Tile.PSKILL_DODGE;
		case DOUBLE_WIELDER: return Tile.PSKILL_DOUBLE_WIELDER;
		case EVASIVE: return Tile.PSKILL_EVASIVE;
		case EXPERT: return Tile.PSKILL_EXPERT;
		case FAST: return Tile.PSKILL_FAST;
		case FAST_LIGHTING: return Tile.PSKILL_FAST_LIGHTING;
		case FOOT_SOLDIER: return Tile.PSKILL_FOOT_SOLDIER;
		case HEROISM: return Tile.PSKILL_HEROISM;
		case HOARDER: return Tile.PSKILL_HOARDER;
		case KNIGHT: return Tile.PSKILL_KNIGHT;
		case MAGIC_INITIATE: return Tile.PSKILL_MAGIC_INITIATE;
		case MAGIC_SORCERER: return Tile.PSKILL_MAGIC_SORCERER;
		case MAGIC_WIZARD: return Tile.PSKILL_MAGIC_WIZARD;
		case MASTERY_AXE: return Tile.PSKILL_MASTERY_AXE;
		case MASTERY_SWORD: return Tile.PSKILL_MASTERY_SWORD;
		case SOLDIER: return Tile.PSKILL_SOLDIER;
		case STRONG: return Tile.PSKILL_STRONG;
		case SURVIVALIST: return Tile.PSKILL_SURVIVALIST;
		case WARRIOR: return Tile.PSKILL_WARRIOR;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public /*@Nullable*/ Skill requiredBy() {
		for (Skill other : Skill.values()) {
			if (other == this)
				continue;
			if (other.requires() == this)
				return other;
		}
		return null;
	}

	public Skill requires() {
		switch (this) {
		case ASSASSIN: return Skill.EXPERT;
		case BRUTE: return Skill.STRONG;
		case DODGE: return null;
		case DOUBLE_WIELDER: return null;
		case EVASIVE: return Skill.DODGE;
		case EXPERT: return null;
		case FAST: return null;
		case FAST_LIGHTING: return Skill.FAST;
		case FOOT_SOLDIER: return null;
		case HEROISM: return null;
		case HOARDER: return null;
		case KNIGHT: return Skill.FOOT_SOLDIER;
		case MAGIC_INITIATE: return null;
		case MAGIC_SORCERER: return Skill.MAGIC_INITIATE;
		case MAGIC_WIZARD: return Skill.MAGIC_SORCERER;
		case MASTERY_AXE: return null;
		case MASTERY_SWORD: return null;
		case SOLDIER: return null;
		case STRONG: return null;
		case SURVIVALIST: return Skill.HOARDER;
		case WARRIOR: return Skill.SOLDIER;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	private boolean requiredByTransitively(Skill other) {
		final Skill requiredBy = requiredBy();
		if (requiredBy == null)
			return false;
		return requiredBy == other || requiredBy.requiredByTransitively(other);
	}

	private boolean requiresTransitively(Skill other) {
		final Skill requires = requires();
		if (requires == null)
			return false;
		return requires == other || requires.requiresTransitively(other);
	}

	private boolean inLine(Skill other) {
		return requiredByTransitively(other) || requiresTransitively(other);
	}

	/**
	 * @return The skills by lines of necessity i.e. l[0][0] is required by l[0][1], etc.
	 */
	public static List<List<Skill>> byLines() {
		final List<List<Skill>> result = Lists.newArrayList();

		final Set<EnumSet<Skill>> partitions = Sets.newHashSet();
		boolean change = false;
		while (partitions.isEmpty() || change) {
			nextSkill: for (Skill skill : Skill.values()) {
				for (EnumSet<Skill> partition : partitions) {
					assert !partition.isEmpty();
					if (skill.inLine(partition.iterator().next())) {
						partition.add(skill);
						continue nextSkill;
					}
				}
				final EnumSet<Skill> eset = EnumSet.noneOf(Skill.class);
				eset.add(skill);
				partitions.add(eset);
			}
		}

		for (Set<Skill> partition : partitions)
			result.add(Lists.newArrayList(partition));

		final int sz = result.size();
		for (int i = 0; i < sz; i++) {
			final List<Skill> list = result.get(i);
			Collections.sort(list, new Comparator<Skill>() {
				@Override
				public int compare(Skill o1, Skill o2) {
					if (o2 == o1)
						return 0;
					if (o2.requiresTransitively(o1))
						/* o1 is smaller */
						return -1;
					assert o1.requiresTransitively(o2);
					return 1;
				}
			});
		}

		Collections.sort(result, new Comparator<List<Skill>>() {
			@Override
			public int compare(List<Skill> o1, List<Skill> o2) {
				if (o1.isEmpty() || o2.isEmpty()) { assert false; return Integer.compare(o1.size(), o2.size()); }
				return o1.get(0).compareTo(o2.get(0));
			}});

		return result;
	}
}
