package com.hgames.shared.monster;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.attack.SpellBook;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.item.Inventories;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.team.ITeam;

/**
 * Constants and helpers about monsters.
 * 
 * @author Clément Hurlin
 */
public class Monsters {

	private static final int CHAOS_DOG_HEALTH = 7;
	private static final int GOBLIN_HEALTH = 15;
	private static final int KOBOLD_HEALTH = 7;
	private static final int ORC_HEALTH = 30;
	private static final int SKELETON_HEALTH = GOBLIN_HEALTH;
	private static final int RAT_HEALTH = 5;
	private static final int RAT_LEADER_HEALTH = 7;
	// private static final int TROLL_HEALTH = 65;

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
		 * @return A chaos dog at (0, 0).
		 */
		public IAnimateElement newChaosDog(ITeam team, MonsterAIState mas) {
			return build(IRace.DOG, team, MKind.CHAOS_DOG, CHAOS_DOG_HEALTH, mas, Attributes.newEmpty(),
					Inventories.KOBOLD_INVENTORY);
		}

		/**
		 * @return A goblin at (0, 0).
		 */
		public IAnimateElement newGoblin(ITeam team, boolean leader, MonsterAIState mas,
				@Nullable Attributes attrs) {
			final MKind mk = leader ? MKind.GOBLIN_LEADER : MKind.GOBLIN;
			return build(IRace.GOBLIN_OR_ORC, team, mk, GOBLIN_HEALTH, mas,
					attrs == null ? Attributes.newEmpty() : attrs, Inventories.GOBLIN_INVENTORY);
		}

		/**
		 * @return A goblin at (0, 0).
		 */
		public IAnimateElement newGoblinNecromancer(ITeam team, MonsterAIState mas) {
			final Attributes attrs = new Attributes(SpellBook.createGoblinNecromancerSpellBook(),
					/* clairvoyant */ true);
			return build(IRace.GOBLIN_OR_ORC, team, MKind.GOBLIN_NECROMANCER, GOBLIN_HEALTH, mas, attrs,
					Inventories.GOBLIN_INVENTORY);
		}

		/**
		 * @return A kobold at (0, 0).
		 */
		public IAnimateElement newKobold(ITeam team, MonsterAIState mas) {
			return build(IRace.VANILLA_MONSTER, team, MKind.KOBOLD, KOBOLD_HEALTH, mas, null,
					Inventories.KOBOLD_INVENTORY);
		}

		/**
		 * @return An orc at (0, 0).
		 */
		public IAnimateElement newOrc(ITeam team, MonsterAIState mas) {
			return build(IRace.GOBLIN_OR_ORC, team, MKind.ORC, ORC_HEALTH, mas, null,
					Inventories.ORC_INVENTORY);
		}

		/**
		 * @return An orc shaman at (0, 0).
		 */
		public IAnimateElement newOrcShaman(ITeam team, MonsterAIState mas) {
			final Attributes attrs = new Attributes(SpellBook.createOrcSpellBook(true), false);
			return build(IRace.GOBLIN_OR_ORC, team, MKind.ORC_SHAMAN, ORC_HEALTH, mas, attrs,
					Inventories.ORC_INVENTORY);
		}

		/**
		 * @return An orc witch at (0, 0).
		 */
		public IAnimateElement newOrcWitch(ITeam team, MonsterAIState mas) {
			final Attributes attrs = new Attributes(SpellBook.createOrcSpellBook(false), false);
			return build(IRace.GOBLIN_OR_ORC, team, MKind.ORC_WITCH, ORC_HEALTH, mas, attrs,
					Inventories.ORC_INVENTORY);
		}

		/**
		 * @return A rat at (0, 0).
		 */
		public IAnimateElement newRat(ITeam team, boolean leader, MonsterAIState mas) {
			final MKind mk = leader ? MKind.RAT_LEADER : MKind.RAT;
			return build(IRace.RAT, team, mk, leader ? RAT_LEADER_HEALTH : RAT_HEALTH, mas, null,
					Inventories.RAT_INVENTORY);
		}

		/**
		 * @return A skeleton at (0, 0).
		 */
		public IAnimateElement newSkeleton(ITeam team, MonsterAIState mas) {
			return build(IRace.DUMB_UNDEAD, team, MKind.SKELETON, SKELETON_HEALTH, mas, null,
					Inventories.SKELETON_INVENTORY);
		}

		protected IAnimateElement build(IRace race, ITeam team, MKind mkind, int health, MonsterAIState mas,
				@Nullable Attributes attrs, Inventory inventory) {
			final IAnimateElement ae = new IAnimateElement.Impl(race,
					global.messages.presentMonsterKind(mkind), mkind, health, team, mas, attrs);
			assert inventory != null;
			ae.setInventory(inventory);
			return ae;
		}
	}
}
