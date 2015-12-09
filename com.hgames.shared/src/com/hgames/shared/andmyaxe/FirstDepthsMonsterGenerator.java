package com.hgames.shared.andmyaxe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.Monsters;
import com.hgames.shared.monster.Monsters.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * The generator of monsters for depths 2 to 3. It can generate rats (possibly
 * groups with a leader), kobolds, goblins (possibly groups with a leader), and
 * chaotic dogs.
 * 
 * @author Clément Hurlin
 * 
 * @see AMALevelGenerator
 * @see SecondMonsterGenerator The generator that follows.
 */
public class FirstDepthsMonsterGenerator extends IMonsterGenerator.Impl {

	/** Bound: 3 */
	protected final int goblinLeaderProba;

	/** Bound: 3 */
	protected final int ratLeaderProba;

	/**
	 * @param depth
	 */
	public static IMonsterGenerator create(MonstersFactory mf, int depth) {
		switch (depth) {
		case Level.STARTING_DEPTH + 1:
			return new FirstDepthsMonsterGenerator(mf, 3, 3, 0, 6, 1, 1, 0, 0, 1);
		case Level.STARTING_DEPTH + 2:
			return new FirstDepthsMonsterGenerator(mf, 3, 3, 1, 4, 2, 1, 0, 1, 2);
		case Level.STARTING_DEPTH + 3:
			return new FirstDepthsMonsterGenerator(mf, 3, 3, 2, 3, 3, 2, 1, 2, 2);
		default:
			return create(mf, Level.STARTING_DEPTH + 3);
		}
	}

	/**
	 * All probabilities are applied on the sum of all of them.
	 * 
	 * @param mf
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
	 * @param chaosDog
	 *            THe probability of creating a chaos dog.
	 * @param goblinNecro
	 *            THe probability of creating a goblin necromancer
	 * @param goblinLeaderInGroup
	 *            The probability of having a leader in a goblin group. Is does
	 *            not count in the sum and is tested againt a bound of 3 (i.e.
	 *            giving 3 means 100%) chance.
	 * @param ratLeaderInGroup
	 *            The probability of having a leader in a rat goblin group. Is
	 *            does not count in the sum and is tested againt a bound of 3
	 *            (i.e. giving 3 means 100%) chance.
	 */
	private FirstDepthsMonsterGenerator(MonstersFactory mf, int kobold, int goblin, int goblinGroup, int rat,
			int ratGroup, int chaosDog, int goblinNecro, int goblinLeaderInGroup, int ratLeaderInGroup) {
		super(mf, kobold, goblin, goblinGroup, rat, ratGroup, chaosDog, goblinNecro);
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
			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++)
				result.add(mf.newKobold(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
			return result;
		}
		case 1:
			/* Goblin */
		case 2: {
			/* Goblin group */

			/* Groups never sleep */
			final boolean sleep = idx == 1 ? sleeping : false;

			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++)
				result.add(
						mf.newGoblin(Monsters.MONSTERS_TEAM, false, createMAS(sleep), Attributes.newEmpty()));
			if (idx == 1)
				/* Goblin */
				return result;
			else {
				/* Goblin group */

				/* Add a leader ? */
				if (detail.nextInt(3) < goblinLeaderProba)
					/* FIXME CH Clairvoyance ? */
					result.add(mf.newGoblin(Monsters.MONSTERS_TEAM, true, createMAS(sleep),
							Attributes.newEmpty()));

				IAnimateElement.Util.group(result);
				return result;
			}
		}
		case 3:
			/* Rat */
		case 4: {
			/* Rat group */

			final boolean sleep = idx == 3 ? sleeping : false;

			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++)
				result.add(mf.newRat(Monsters.MONSTERS_TEAM, false, createMAS(sleep)));

			if (idx == 3)
				/* Rat */
				return result;
			else {
				/* Rat group */

				/* Add a leader ? */
				if (detail.nextInt(3) < ratLeaderProba)
					result.add(mf.newRat(Monsters.MONSTERS_TEAM, true, createMAS(sleep)));

				IAnimateElement.Util.group(result);

				return result;
			}
		}
		case 5: {
			/* Chaos dog */
			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++)
				result.add(mf.newChaosDog(Monsters.MONSTERS_TEAM,
						createMAS(/* chaos dogs never sleep */ false)));
			return result;
		}
		case 6: {
			/* Goblin necromancer */
			final List<IAnimateElement> result = new ArrayList<IAnimateElement>(nb);
			for (int i = 0; i < nb; i++)
				result.add(mf.newGoblinNecromancer(Monsters.MONSTERS_TEAM, createMAS(sleeping)));
			return result;
		}
		default:
			/* Weird */
			System.out.println("Unexpected but harmless state");
			return generate(detail, detail.nextInt(5), nb, sleeping);
		}
	}

	@Override
	protected boolean getInitialSleepingState(RNG detail) {
		/* 1/3 */
		return detail.nextInt(3) == 0;
	}

}
