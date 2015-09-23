package com.hgames.shared.monster;

import java.awt.Color;

import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.color.Colors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.item.Inventories;
import com.hgames.shared.messages.IMessages;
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

	private static final Color CLAIRVOYANT_COLOR = new Color(0, 240, 255);
	private static final Color LEADER_COLOR = new Color(163, 0, 0);

	private static final Color RAT_COLOR = Colors.newUniform(115);
	private static final Color RAT_LEADER_COLOR = Colors.newUniform(76);

	public static final ITeam MONSTERS_TEAM = new ITeam.Impl("monsters' team", true);

	/**
	 * @author Clément Hurlin
	 */
	public static class MonstersFactory {

		protected final Global global;

		public MonstersFactory(Global global) {
			this.global = global;
		}

		/**
		 * @return A goblin at (0, 0).
		 */
		public IAnimateElement newGoblin(ITeam team, boolean leader, MonsterAIState mas, Attributes attrs) {
			final IMessages msg = global.messages;
			return new IAnimateElement.Impl(IRace.GOBLIN, leader ? msg.getGoblinLeader() : msg.getGoblin(),
					'g', 0, 0, GOBLIN_HEALTH, leader ? LEADER_COLOR : (attrs.clairvoyant ? CLAIRVOYANT_COLOR
							: GOBLIN_COLOR), false, team, mas, attrs);
		}

		/**
		 * @return A kobold at (0, 0).
		 */
		public IAnimateElement newKobold(ITeam team, MonsterAIState mas) {
			final IMessages msg = global.messages;
			return new IAnimateElement.Impl(IRace.VANILLA_MONSTER, msg.getKobold(), 'k', 0, 0, KOBOLD_HEALTH,
					KOBOLD_COLOR, false, team, mas, null);
		}

		/**
		 * @return A rat at (0, 0).
		 */
		public IAnimateElement newRat(ITeam team, boolean leader, MonsterAIState mas) {
			final IMessages msg = global.messages;
			final IAnimateElement rat = new IAnimateElement.Impl(IRace.RAT, leader ? msg.getBigRat()
					: msg.getRat(), 'r', 0, 0, leader ? RAT_LEADER_HEALTH : RAT_HEALTH,
					leader ? RAT_LEADER_COLOR : RAT_COLOR, false, team, mas, null);
			rat.setInventory(Inventories.RAT_INVENTORY);
			return rat;
		}
	}
}
