package com.hgames.andmyaxe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import squidpony.squidmath.RNG;

import com.hgames.shared.Game;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MonsterAIState;
import com.hgames.shared.monster.Monsters;

/**
 * The generator of monsters for the first three depths. It can generate five
 * monsters:
 * 
 * <ul>
 * <ol>
 * Rats (possibly groups with a leader)
 * </ol>
 * <ol>
 * Kobolds
 * </ol>
 * <ol>
 * Goblins (possibly groups with a leader)
 * </ol>
 * </ul>
 * 
 * @author Clément Hurlin
 */
public class FirstDepthsMonsterGenerator extends IMonsterGenerator.Impl {

	/** Bound: 3 */
	protected final int goblinLeaderProba;

	/** Bound: 3 */
	protected final int ratLeaderProba;

	/**
	 * @param depth
	 */
	public static IMonsterGenerator create(int depth) {
		switch (depth) {
		case Level.STARTING_DEPTH:
			return new FirstDepthsMonsterGenerator(3, 3, 0, 6, 1, 0, 1);
		case Level.STARTING_DEPTH + 1:
			return new FirstDepthsMonsterGenerator(3, 3, 1, 4, 2, 1, 2);
		case Level.STARTING_DEPTH + 2:
			return new FirstDepthsMonsterGenerator(3, 3, 2, 3, 3, 2, 2);
		default:
			return create(Level.STARTING_DEPTH + 2);
		}
	}

	/**
	 * All probabilities are applied on the sum of all of them.
	 * 
	 * @param kobold
	 *            The probability of creating a kobold.
	 * @param goblin
	 *            The probability of creating a goblin.
	 * @param goblinGroup
	 *            The probability of creating a goblin group.
	 * @param rat
	 *            The probability of creating a rat.
	 * @param ratGroup
	 *            The probability of creating a rat group.
	 * @param goblinLeaderInGroup
	 *            The probability of having a leader in a goblin group. Is does
	 *            not count in the sum and is tested againt a bound of 3 (i.e.
	 *            giving 3 means 100%) chance.
	 * @param ratLeaderInGroup
	 *            The probability of having a leader in a rat goblin group. Is
	 *            does not count in the sum and is tested againt a bound of 3
	 *            (i.e. giving 3 means 100%) chance.
	 */
	private FirstDepthsMonsterGenerator(int kobold, int goblin, int goblinGroup, int rat, int ratGroup,
			int goblinLeaderInGroup, int ratLeaderInGroup) {
		super(kobold, goblin, goblinGroup, rat, ratGroup);
		this.goblinLeaderProba = goblinLeaderInGroup;
		this.ratLeaderProba = ratLeaderInGroup;
	}

	@Override
	protected List<IAnimateElement> generate(RNG detail, int idx, int nb, boolean sleeping) {
		if (nb <= 0) {
			if (nb == 0)
				System.out.println("Unexpected but harmless state in generate(RNG, int, int)");
			else
				System.err.println("Unexpected state in generate(RNG, int, int)");
			return Collections.emptyList();
		}

		switch (idx) {
		case 0: {
			/* Kobold */
			final List<IAnimateElement> result = new ArrayList<>(nb);
			for (int i = 0; i < nb; i++)
				result.add(Monsters.newKobold(Game.MONSTERS_TEAM, createMAS(sleeping)));
			return result;
		}
		case 1:
			/* Goblin */
		case 2: {
			/* Goblin group */

			/* Groups never sleep */
			final boolean sleep = idx == 1 ? sleeping : false;

			final List<IAnimateElement> result = new ArrayList<>(nb);
			for (int i = 0; i < nb; i++)
				result.add(Monsters.newGoblin(Game.MONSTERS_TEAM, false, createMAS(sleep), Attributes.NONE));
			if (idx == 1)
				/* Goblin */
				return result;
			else {
				/* Goblin group */

				/* Add a leader ? */
				if (detail.nextInt(3) < goblinLeaderProba)
					/* FIXME CH Clairvoyance ? */
					result.add(Monsters
							.newGoblin(Game.MONSTERS_TEAM, true, createMAS(sleep), Attributes.NONE));

				IAnimateElement.Util.group(result);
				return result;
			}
		}
		case 3:
			/* Rat */
		case 4: {
			/* Rat group */

			final boolean sleep = idx == 3 ? sleeping : false;

			final List<IAnimateElement> result = new ArrayList<>(nb);
			for (int i = 0; i < nb; i++)
				result.add(Monsters.newRat(Game.MONSTERS_TEAM, false, createMAS(sleep)));

			if (idx == 3)
				/* Rat */
				return result;
			else {
				/* Rat group */

				/* Add a leader ? */
				if (detail.nextInt(3) < ratLeaderProba)
					result.add(Monsters.newRat(Game.MONSTERS_TEAM, true, createMAS(sleep)));

				IAnimateElement.Util.group(result);

				return result;
			}
		}
		default:
			/* Weird */
			System.out.println("Unexpected but harmless state");
			return generate(detail, detail.nextInt(5), nb, sleeping);
		}
	}

	protected MonsterAIState createMAS(boolean sleeping) {
		return new MonsterAIState(sleeping ? MonsterAIState.State.SLEEPING : MonsterAIState.State.WANDERING);
	}

	@Override
	protected boolean getInitialSleepingState(RNG detail) {
		/* 1/3 */
		return detail.nextInt(3) == 0;
	}

}
