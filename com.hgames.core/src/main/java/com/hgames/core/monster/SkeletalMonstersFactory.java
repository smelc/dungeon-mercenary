package com.hgames.core.monster;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.team.Team;

import squidpony.squidmath.IRNG;

/**
 * Skeletal class providing default implememtations of methods of
 * {@link HMonstersFactory}
 * 
 * @author smelC
 */
public abstract class SkeletalMonstersFactory implements HMonstersFactory {

	/**
	 * Deprecated, because it is bad practice to call this too general method,
	 * prefer calling a method that takes the team/AI state in parameter.
	 */
	@Override
	@Deprecated
	public final IAnimate create(MKind identifier) {
		return create(identifier.getDefaultTeam(), identifier, AIState.WANDERING);
	}

	@Override
	public final IAnimate create(Team team, MKind mkind, AIState ais) {
		return create0(team, mkind, ais);
	}

	/** @return A monster in team {@link Team#MONSTERS}. */
	@Override
	public final IAnimate createRandomMonster(IRNG stable, AIState state) {
		final MKind mkind = MKind.getRandomMonster(stable);
		final IAnimate result = create0(mkind.getDefaultTeam(), mkind, state);
		assert result.getTeam() == Team.MONSTERS;
		return result;
	}

	protected final IAnimate create0(Team team, MKind mkind, AIState ais) {
		final IAnimate result = create1(team, mkind, new AI(ais));
		assert result.getTeam().equals(team);
		assert result.getMonsterKind().equals(mkind);
		assert result.getAI().getState().equals(ais);
		return result;
	}

	protected abstract IAnimate create1(Team team, MKind mkind, AI mas);

}
