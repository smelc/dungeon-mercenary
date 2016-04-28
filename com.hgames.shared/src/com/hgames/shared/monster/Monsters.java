package com.hgames.shared.monster;

import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.SpellBook;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.item.Inventories;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.monster.MonsterAIState.State;
import com.hgames.shared.team.ITeam;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * Constants and helpers about monsters.
 * 
 * @author smelC
 */
public class Monsters {

	private static final int CHAOS_DOG_HEALTH = 7;
	private static final int GOBLIN_HEALTH = 15;
	private static final int KOBOLD_HEALTH = 7;
	private static final int ORC_HEALTH = 30;
	private static final int BABY_DRAGON_HEALTH = ORC_HEALTH;
	private static final int SKELETON_HEALTH = GOBLIN_HEALTH;
	private static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	private static final int RAT_HEALTH = 5;
	private static final int RAT_LEADER_HEALTH = 7;
	// private static final int TROLL_HEALTH = 65;

	public static final ITeam MONSTERS_TEAM = new ITeam.Impl("monsters' team", true);

	/**
	 * @param dragon
	 *            The dragon's position.
	 * @return The dragon breath, oriented to the east.
	 */
	/* It this is changed, so should SpellKind.DRAGON_BREATH.getCastDistance() */
	public static Set<Coord> getDragonBreath(Coord dragon) {
		final Set<Coord> result = new HashSet<Coord>(6);
		Coord d = dragon.translate(Direction.RIGHT);
		result.add(d);
		d = d.translate(Direction.RIGHT);
		result.add(d);
		d = d.translate(Direction.RIGHT);
		/* At the middle of the cross */
		result.add(d);
		result.add(d.translate(Direction.UP));
		result.add(d.translate(Direction.DOWN));
		result.add(d.translate(Direction.RIGHT));
		return result;
	}

	/**
	 * @author smelC
	 */
	public static enum GolemKind {
		MUD;
	}

	/**
	 * @author smelC
	 */
	public static enum SpiderKind {
		BLACK, PINK, WHITE;

		public MKind toMKind() {
			switch (this) {
			case BLACK:
				return MKind.BLACK_SPIDER;
			case PINK:
				return MKind.PINK_SPIDER;
			case WHITE:
				return MKind.WHITE_SPIDER;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public static SpiderKind of(MKind mkind) {
			switch (mkind) {
			case BLACK_SPIDER:
				return SpiderKind.BLACK;
			case PINK_SPIDER:
				return SpiderKind.PINK;
			case WHITE_SPIDER:
				return SpiderKind.WHITE;
			default:
				throw new IllegalStateException(mkind + " doesn't correspond to a spider kind");
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static class MonstersFactory {

		protected final Global global;

		public MonstersFactory(Global global) {
			this.global = global;
		}

		public IAnimateElement create(ITeam team, MKind mkind, MonsterAIState mas) {
			switch (mkind) {
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
				return newDragon(team, mas, mkind.toDragonColor(), true);
			case CHAOS_DOG:
				return newChaosDog(team, mas);
			case GOBLIN:
				return newGoblin(team, false, mas);
			case GOBLIN_LEADER:
				return newGoblin(team, true, mas);
			case GOBLIN_NECROMANCER:
				return newGoblinNecromancer(team, mas);
			case GOBLIN_NINJA:
				return newGoblinNinja(team, false, mas);
			case MUD_GOLEM:
				return newGolem(team, GolemKind.MUD, mas);
			case KOBOLD:
				return newKobold(team, mas);
			case ORC:
				return newOrc(team, mas);
			case ORC_SHAMAN:
				return newOrcCaster(team, mas, true);
			case ORC_WITCH:
				return newOrcCaster(team, mas, false);
			case PLAYER:
				throw new IllegalStateException("A player cannot be created via the monsters factory");
			case RAT:
				return newRat(team, false, mas);
			case RAT_LEADER:
				return newRat(team, true, mas);
			case SKELETON:
				return newSkeleton(team, mas);
			case BLACK_SPIDER:
			case PINK_SPIDER:
			case WHITE_SPIDER:
				return newSpider(team, SpiderKind.of(mkind), mas);
			case URUK_HAI:
				return newUrukHai(team, mas);
			}
			throw Utils.newUnmatchedISE(mkind);
		}

		/**
		 * @param mkind
		 * @return A non-sleeping monster.
		 */
		public IAnimateElement createMonster(MKind mkind) {
			return createMonster(mkind, false);
		}

		/**
		 * @param mkind
		 * @param mas
		 * @return A monster
		 */
		public IAnimateElement createMonster(MKind mkind, MonsterAIState mas) {
			return create(Monsters.MONSTERS_TEAM, mkind, mas);
		}

		/**
		 * @param mkind
		 * @param sleeping
		 * @return An element in the monster's team.
		 */
		public IAnimateElement createMonster(MKind mkind, boolean sleeping) {
			return create(Monsters.MONSTERS_TEAM, mkind,
					new MonsterAIState(sleeping ? State.SLEEPING : State.WANDERING));
		}

		/** @return A dragon at {@code (0,0)}. */
		private IAnimateElement newDragon(ITeam team, MonsterAIState mas, DragonColor color, boolean baby) {
			final MKind mk = color.toMKind();
			final Attributes attrs = new Attributes(mk, SpellBook.createDragonSpellBook(), false);
			return build(IRace.DRAGON, team, color.toMKind(), BABY_DRAGON_HEALTH, mas, attrs,
					Inventories.getDragonInventory(color));
		}

		/** @return A chaos dog at (0, 0). */
		private IAnimateElement newChaosDog(ITeam team, MonsterAIState mas) {
			return build(IRace.DOG, team, MKind.CHAOS_DOG, CHAOS_DOG_HEALTH, mas, null,
					Inventories.KOBOLD_INVENTORY);
		}

		/** @return A goblin at (0, 0). */
		private IAnimateElement newGoblin(ITeam team, boolean leader, MonsterAIState mas) {
			final MKind mk = leader ? MKind.GOBLIN_LEADER : MKind.GOBLIN;
			return build(IRace.GOBLIN_OR_ORC, team, mk, GOBLIN_HEALTH, mas, null,
					Inventories.GOBLIN_INVENTORY);
		}

		/** @return A goblin at (0, 0). */
		private IAnimateElement newGoblinNinja(ITeam team, boolean leader, MonsterAIState mas) {
			return build(IRace.GOBLIN_OR_ORC, team, MKind.GOBLIN_NINJA, GOBLIN_HEALTH, mas, null,
					Inventories.GOBLIN_INVENTORY);
		}

		/** @return A goblin necromancer at (0, 0). */
		private IAnimateElement newGoblinNecromancer(ITeam team, MonsterAIState mas) {
			final MKind mkind = MKind.GOBLIN_NECROMANCER;
			final Attributes attrs = new Attributes(mkind, SpellBook.createGoblinNecromancerSpellBook(),
					/* clairvoyant */ true);
			return build(IRace.GOBLIN_OR_ORC, team, mkind, GOBLIN_HEALTH, mas, attrs,
					Inventories.GOBLIN_INVENTORY);
		}

		/** @return A golem at (0, 0). */
		private IAnimateElement newGolem(ITeam team, GolemKind gk, MonsterAIState mas) {
			MKind mk = null;
			switch (gk) {
			case MUD:
				mk = MKind.MUD_GOLEM;
				break;
			}
			if (mk == null)
				throw Utils.newUnmatchedISE(gk);
			return build(IRace.GOLEM, team, mk, ORC_HEALTH * 2, mas, null, Inventories.MUD_GOLEM_INVENTORY);
		}

		/** @return A kobold at (0, 0). */
		private IAnimateElement newKobold(ITeam team, MonsterAIState mas) {
			return build(IRace.VANILLA_MONSTER, team, MKind.KOBOLD, KOBOLD_HEALTH, mas, null,
					Inventories.KOBOLD_INVENTORY);
		}

		/** @return An orc at (0, 0). */
		private IAnimateElement newOrc(ITeam team, MonsterAIState mas) {
			return build(IRace.GOBLIN_OR_ORC, team, MKind.ORC, ORC_HEALTH, mas, null,
					Inventories.ORC_INVENTORY);
		}

		/** @return An orc shaman or witch at (0, 0). */
		private IAnimateElement newOrcCaster(ITeam team, MonsterAIState mas, boolean shaman) {
			final MKind mkind = shaman ? MKind.ORC_SHAMAN : MKind.ORC_WITCH;
			final Attributes attrs = new Attributes(mkind, SpellBook.createOrcSpellBook(true), false);
			return build(IRace.GOBLIN_OR_ORC, team, mkind, ORC_HEALTH, mas, attrs, Inventories.ORC_INVENTORY);
		}

		/** @return A rat at (0, 0). */
		private IAnimateElement newRat(ITeam team, boolean leader, MonsterAIState mas) {
			final MKind mk = leader ? MKind.RAT_LEADER : MKind.RAT;
			return build(IRace.RAT, team, mk, leader ? RAT_LEADER_HEALTH : RAT_HEALTH, mas, null,
					Inventories.RAT_INVENTORY);
		}

		/** @return A skeleton at (0, 0). */
		private IAnimateElement newSkeleton(ITeam team, MonsterAIState mas) {
			return build(IRace.DUMB_UNDEAD, team, MKind.SKELETON, SKELETON_HEALTH, mas, null,
					Inventories.SKELETON_INVENTORY);
		}

		/** @return A spider at (0, 0). */
		private IAnimateElement newSpider(ITeam team, SpiderKind sk, MonsterAIState mas) {
			return build(IRace.VANILLA_MONSTER, team, sk.toMKind(), SPIDER_HEALTH, mas, null,
					Inventories.SPIDER_INVENTORY);
		}

		/** @return An uruk hai at (0, 0). */
		private IAnimateElement newUrukHai(ITeam team, MonsterAIState mas) {
			return build(IRace.GOBLIN_OR_ORC, team, MKind.URUK_HAI, ORC_HEALTH, mas, null,
					Inventories.URUK_HAI_INVENTORY);
		}

		private IAnimateElement build(IRace race, ITeam team, MKind mkind, int health, MonsterAIState mas,
				/* @Nullable */ Attributes attrs, Inventory inventory) {
			final IAnimateElement ae = new IAnimateElement.Impl(race,
					global.messages.presentMonsterKind(mkind), mkind, health, team, mas, attrs);
			assert inventory != null;
			ae.setInventory(inventory);
			return ae;
		}
	}
}
