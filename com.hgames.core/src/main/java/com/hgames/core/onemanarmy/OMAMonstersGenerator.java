package com.hgames.core.onemanarmy;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.generation.SkeletalMonstersGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class OMAMonstersGenerator extends SkeletalMonstersGenerator<OneManArmyLevelIdentifier> {

	private static final EnumSet<MKind> UNIQUES;

	static {
		UNIQUES = EnumSet.noneOf(MKind.class);
		UNIQUES.add(MKind.MASTER_OF_RATS);
	}

	private static final long serialVersionUID = -5680549991855270142L;

	@Override
	public IMonstersGenerator<MKind, IAnimate> getDepthSpecificGenerator(OneManArmyLevelIdentifier depth,
			boolean exotic) {
		switch (depth) {
		case FINAL_DUNGEON:
			break;
		case GNOLLS_DUNGEON:
			break;
		case GOBLIN_DUNGEON:
			break;
		case GOBLIN_ORCS_DUNGEON:
			break;
		case OGRES_DUNGEON:
			break;
		case RATS_DUNGEON: {
			final EnumMultiset<MKind> idents = EnumMultiset.noneOf(MKind.class);
			idents.multiAdd(MKind.RAT, 12);
			// idents.add(MKind.MASTER_OF_RATS);
			return MGGBuilder.list(idents);
		}
		case TROLLS_DUNGEON:
			break;
		}
		throw Exceptions.newUnmatchedISE(depth);
	}

	@Override
	public Set<MKind> getUniques() {
		return UNIQUES;
	}

	@Override
	public void configure(List<IAnimate> monsters, OneManArmyLevelIdentifier depth, DungeonGenerator dgen) {
		/* Nothing done for now */
		
	}

	@Override
	public Map<IAnimate, Zone> configure(IRNG stable, ArrayList<IAnimate> monsters, OneManArmyLevelIdentifier depth,
			DungeonGenerator dgen, DungeonPrepper prepper) {
		/* Nothing done for now */
		return null;
	}

}
