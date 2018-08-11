package com.hgames.core.onemanarmy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.generation.SkeletalMonsterGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class OMAMonstersGenerator extends SkeletalMonsterGenerator<OneManArmyLevelIdentifier> {

	private static final long serialVersionUID = -5680549991855270142L;

	@Override
	public IMonstersGenerator<MKind, IAnimate> getDepthSpecificGenerator(OneManArmyLevelIdentifier depth,
			boolean exotic) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Set<MKind> getUniques() {
		// TODO OMA
		return Collections.emptySet();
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
