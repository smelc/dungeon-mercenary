package com.hgames.shared.monster;

import java.awt.Color;

import com.hgames.shared.color.Colors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.team.ITeam;

/**
 * Constants and helpers about monsters.
 * 
 * @author Clément Hurlin
 */
public class Monsters {

	private static final int GOBLIN_HEALTH = 15;
	private static final int KOBOLD_HEALTH = 10;
	private static final int ORC_HEALTH = 30;
	private static final int RAT_HEALTH = 5;
	private static final int RAT_LEADER_HEALTH = 7;
	private static final int TROLL_HEALTH = 50;

	private static final Color GOBLIN_COLOR = new Color(64, 202, 0);

	private static final Color KOBOLD_COLOR = new Color(126, 85, 39);

	private static final Color LEADER_COLOR = new Color(163, 0, 0);

	private static final Color RAT_COLOR = Colors.newUniform(115);
	private static final Color RAT_LEADER_COLOR = Colors.newUniform(76);

	private static final double SHORT_SIGHT_DISTANCE = 8;

	/**
	 * @return A goblin at (0, 0).
	 */
	public static IAnimateElement newGoblin(ITeam team, boolean leader) {
		return new IAnimateElement.Impl("goblin" + (leader ? " leader" : ""), 'g', 0, 0, GOBLIN_HEALTH,
				leader ? LEADER_COLOR : GOBLIN_COLOR, false, team, SHORT_SIGHT_DISTANCE);
	}

	/**
	 * @return A kobold at (0, 0).
	 */
	public static IAnimateElement newKobold(ITeam team) {
		return new IAnimateElement.Impl("kobold", 'k', 0, 0, KOBOLD_HEALTH, KOBOLD_COLOR, false, team,
				SHORT_SIGHT_DISTANCE);
	}

	/**
	 * @return A rat at (0, 0).
	 */
	public static IAnimateElement newRat(ITeam team, boolean leader) {
		return new IAnimateElement.Impl(leader ? "giant rat" : "rat", 'r', 0, 0, leader ? RAT_LEADER_HEALTH
				: RAT_HEALTH, leader ? RAT_LEADER_COLOR : RAT_COLOR, false, team, SHORT_SIGHT_DISTANCE);
	}
}
