package com.hgames.core.monster;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.team.Team;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface HMonstersFactory
		extends com.hgames.rhogue.generation.monsters.group.IMonstersFactory<MKind, IAnimate> {

	/** This is the preferred method for building monsters. */
	public IAnimate create(Team team, MKind mkind, AIState ais);

	public IAnimate createRandomMonster(IRNG stable, AIState state);

}
