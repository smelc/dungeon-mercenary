package com.hgames.shared.monster;

import com.hgames.shared.Global;
import com.hgames.shared.IRace;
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
			// leader ? LEADER_COLOR : (attrs.clairvoyant ? CLAIRVOYANT_COLOR :
			// GOBLIN_COLOR)
			final IMessages msg = global.messages;
			return new IAnimateElement.Impl(IRace.GOBLIN, leader ? msg.getGoblinLeader() : msg.getGoblin(),
					leader ? MKind.GOBLIN_LEADER : MKind.GOBLIN, GOBLIN_HEALTH, team, mas, attrs);
		}

		/**
		 * @return A kobold at (0, 0).
		 */
		public IAnimateElement newKobold(ITeam team, MonsterAIState mas) {
			final IMessages msg = global.messages;
			return new IAnimateElement.Impl(IRace.VANILLA_MONSTER, msg.getKobold(), MKind.KOBOLD,
					KOBOLD_HEALTH, team, mas, null);
		}

		/**
		 * @return A rat at (0, 0).
		 */
		public IAnimateElement newRat(ITeam team, boolean leader, MonsterAIState mas) {
			final IMessages msg = global.messages;
			// leader ? RAT_LEADER_COLOR : RAT_COLOR
			final IAnimateElement rat = new IAnimateElement.Impl(IRace.RAT, leader ? msg.getBigRat()
					: msg.getRat(), leader ? MKind.RAT_LEADER : MKind.RAT, leader ? RAT_LEADER_HEALTH
					: RAT_HEALTH, team, mas, null);
			rat.setInventory(Inventories.RAT_INVENTORY);
			return rat;
		}
	}
}
