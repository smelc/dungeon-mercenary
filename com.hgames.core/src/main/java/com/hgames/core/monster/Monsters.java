package com.hgames.core.monster;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.Inventories;
import com.hgames.core.item.inventory.InventoryWithParts;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.RNG;

/**
 * Constants and helpers about monsters.
 * 
 * @author smelC
 */
public class Monsters {

	private static final int CHAOS_DOG_HEALTH = 7;
	private static final int CHAOS_FAIRY_HEALTH = 2;
	private static final int GOBLIN_HEALTH = 15;
	private static final int GOBLIN_KING_HEALTH = GOBLIN_HEALTH * 2;
	private static final int GOBLIN_QUEEN_HEALTH = (GOBLIN_HEALTH + GOBLIN_KING_HEALTH) / 2;
	private static final int KOBOLD_HEALTH = 7;
	private static final int OGRE_HEALTH = 65;
	private static final int ORC_HEALTH = 30;
	private static final int CHAOS_DANCER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	private static final int KNIGHT_HEALTH = ORC_HEALTH;
	private static final int GOLEM_HEALTH = ORC_HEALTH * 4;
	private static final int BABY_DRAGON_HEALTH = ORC_HEALTH;
	private static final int DRAGON_HEALTH = 150;
	private static final int SKELETON_HEALTH = GOBLIN_HEALTH;
	private static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	private static final int RAT_HEALTH = 5;
	private static final int RAT_LEADER_HEALTH = 7;
	private static final int YOUNG_VAMPIRE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	private static final int TOTEM_HEALTH = GOBLIN_HEALTH;
	private static final int TROLL_HEALTH = 65;

	public static void groupify(RNG stable, Collection<IAnimate> monsters) {
		final EnumMap<GroupKind, Set<IAnimate>> kind2Candidates = new EnumMap<>(GroupKind.class);
		for (IAnimate ae : monsters) {
			if (ae.getGroup() != null)
				/*
				 * In a group already. This can happen when mixing IMonsterGenerators.
				 */
				continue;
			final MKind mkind = ae.getMonsterKind();
			final GroupKind gk = mkind.getGroupKind();
			if (gk == null)
				continue;
			Set<IAnimate> set = kind2Candidates.get(gk);
			if (set == null) {
				set = new HashSet<>(4);
				kind2Candidates.put(gk, set);
			}
			assert set != null;
			set.add(ae);
		}
		nextGroupKind: for (GroupKind key : kind2Candidates.keySet()) {
			final Set<IAnimate> set = kind2Candidates.get(key);
			final int min = key.getMinSize();
			final int max = key.getMaxSize();
			final int proba = key.getProbability();
			while (true) {
				final int sz = set.size();
				if (sz < min)
					/* Not enough monsters to build a group */
					break;
				if (0 < stable.nextInt(proba))
					continue nextGroupKind;
				/* Let's build a group */
				final int gsz = Math.min(sz, stable.between(min, max + 1));
				assert gsz <= sz;
				assert min <= gsz;
				assert gsz <= max;
				final Set<IAnimate> sub = new HashSet<>(gsz);
				final Iterator<IAnimate> it = set.iterator();
				int nb = 0;
				while (it.hasNext() && nb < gsz) {
					final IAnimate next = it.next();
					sub.add(next);
					it.remove();
				}
				final IGroup group = new IGroup.Impl(sub);
				for (IAnimate ae : sub)
					ae.setGroup(group);
				Global.logIfDebug(Tags.GENERATION, "Created a " + key + " with " + sub.size() + " members: " + group,
						false);
			}
		}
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
			case BLACK_DRAGON:
			case BLUE_BABY_DRAGON:
			case BLUE_DRAGON:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_FAIRY:
			case GOBLIN:
			case GOBLIN_ASSASSIN:
			case GOBLIN_KING:
			case GOBLIN_LEADER:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case GOLD_DRAGON:
			case GREEN_BABY_DRAGON:
			case GREEN_DRAGON:
			case KNIGHT:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MOUNTAIN_TROLL:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PLAYER:
			case RAT:
			case RAT_LEADER:
			case RED_DRAGON:
			case SKELETON:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
			case TROLL:
			case URUK_HAI:
			case WHITE_GHOST:
			case YOUNG_VAMPIRE:
				return null;
			}
			throw Exceptions.newUnmatchedISE(mkind);
		}
	}

	/**
	 * @author smelC
	 */
	// FIXME CH Extract me to my own file
	public static class MonstersFactory
			implements com.hgames.rhogue.generation.monsters.group.IMonstersFactory<MKind, IAnimate> {

		// FIXME CH This is bad practice to store the RNG
		private final /* @Nullable */ RNG stable;

		public MonstersFactory(RNG stable) {
			this.stable = stable;
		}

		/**
		 * Deprecated, because it is bad practice to call this too general method,
		 * prefer calling a method that takes the team/AI state in parameter.
		 */
		@Override
		@Deprecated
		public IAnimate create(MKind identifier) {
			// FIXME CH Handle that some monsters are always sleeping initially.
			return createWandering(identifier);
		}

		public IAnimate create(Team team, MKind mkind, AI mas) {
			switch (mkind) {
			case GREEN_BABY_DRAGON:
			case BLUE_BABY_DRAGON:
				return newDragon(team, mas, mkind.toDragonColor(), true);
			case GREEN_DRAGON:
			case BLUE_DRAGON:
			case BLACK_DRAGON:
			case RED_DRAGON:
			case GOLD_DRAGON:
				return newDragon(team, mas, mkind.toDragonColor(), false);
			case CHAOS_DANCER:
				return newChaosDancer(team, mas);
			case CHAOS_DOG:
				return newChaosDog(team, mas);
			case CHAOS_FAIRY:
				return newChaosFairy(team, mas);
			case WHITE_GHOST:
				return newWhiteGhost(team, mas);
			case GOBLIN:
				return newGoblin(team, false, mas);
			case GOBLIN_ASSASSIN:
				return newGoblinAssassin(team, mas);
			case GOBLIN_KING:
				return newGoblinKingOrQueen(team, true, mas);
			case GOBLIN_LEADER:
				return newGoblin(team, true, mas);
			case GOBLIN_NECROMANCER:
				return newGoblinNecromancer(team, mas);
			case GOBLIN_NINJA:
				return newGoblinNinja(team, mas);
			case GOBLIN_QUEEN:
				return newGoblinKingOrQueen(team, false, mas);
			case KNIGHT:
				return newKnight(team, mas);
			case MUD_GOLEM:
				return newGolem(team, GolemKind.MUD, mas);
			case KOBOLD:
				return newKobold(team, mas);
			case KOBOLD_WIZARD:
				return newKoboldWizard(team, mas);
			case OGRE:
				return newOgre(team, mas);
			case OGRE_SHAMAN:
				return newOgreShaman(team, mas);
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
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
				return newTotem(team, mas, mkind.toTotemKind());
			case TROLL:
				return newTroll(team, mas);
			case MOUNTAIN_TROLL:
				return newMoutainTroll(team, mas);
			case YOUNG_VAMPIRE:
				return newYoungVampire(team, mas);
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
		 * @param mas
		 * @return A monster. Maybe sleeping, maybe not.
		 */
		public IAnimate createMonster(MKind mkind, AI mas) {
			assert mkind.getDefaultTeam() == Team.MONSTERS;
			final IAnimate result = create(mkind.getDefaultTeam(), mkind, mas);
			assert result.getTeam() == Team.MONSTERS;
			return result;
		}

		/**
		 * @param mkind
		 * @param sleeping
		 * @return An element in the monster's team.
		 */
		public IAnimate createMonster(MKind mkind, boolean sleeping) {
			assert mkind.getDefaultTeam() == Team.MONSTERS;
			final IAnimate result = create(Team.MONSTERS, mkind,
					new AI(sleeping ? AIState.SLEEPING : AIState.WANDERING));
			assert result.getTeam() == Team.MONSTERS;
			return result;
		}

		/**
		 * @return A non-player awake monster in team {@link Team#MONSTERS}.
		 */
		public IAnimate createRandomMonster() {
			final IAnimate result = createWandering(MKind.getRandomMonster(stable));
			assert result.getTeam() == Team.MONSTERS;
			return result;
		}

		// FIXME CH Deprecate me, take AIState in parameter
		public IAnimate createWandering(Team team, MKind mkind) {
			return create(team, mkind, new AI(AIState.WANDERING));
		}

		/**
		 * @param mkind
		 * @return Some non-sleeping animate. FIXME CH Is that true for dragons ?
		 */
		// FIXME CH Deprecate me, take AIState in parameter
		public IAnimate createWandering(MKind mkind) {
			return create(mkind.getDefaultTeam(), mkind, new AI(AIState.WANDERING));
		}

		// Method below should NOT ignore the Team

		/** @return A dragon at {@code (0,0)}. */
		private IAnimate newDragon(Team team, AI mas, DragonColor color, boolean baby) {
			/* Adult dragons are always sleeping */
			mas.setSleeping();
			final MKind mk = color.toMKind(baby);
			final Attributes attrs = new Attributes(mk, SpellBook.createDragonSpellBook(color, baby));
			return build(IRace.DRAGON, team, mk, baby ? BABY_DRAGON_HEALTH : DRAGON_HEALTH, mas, attrs,
					Inventories.getDragonInventory(color, baby));
		}

		/** @return A chaos dancer at (0, 0). */
		private IAnimate newChaosDancer(Team team, AI mas) {
			return build(IRace.ELF, team, MKind.CHAOS_DANCER, CHAOS_DANCER_HEALTH, mas, null,
					Inventories.CHAOS_DANCER_INVENTORY);
		}

		/** @return A chaos dog at (0, 0). */
		private IAnimate newChaosDog(Team team, AI mas) {
			return build(IRace.DOG, team, MKind.CHAOS_DOG, CHAOS_DOG_HEALTH, mas, null, Inventories.KOBOLD_INVENTORY);
		}

		/** @return A chaos fairy at (0, 0). */
		private IAnimate newChaosFairy(Team team, AI mas) {
			final MKind mkind = MKind.CHAOS_FAIRY;
			final Attributes attrs = new Attributes(mkind, SpellBook.createChaosFairySpellBook());
			return build(IRace.VANILLA_MONSTER, team, mkind, CHAOS_FAIRY_HEALTH, mas, attrs,
					Inventories.CHAOS_FAIRY_INVENTORY);
		}

		/** @return A ghost at (0, 0). */
		private IAnimate newWhiteGhost(Team team, AI mas) {
			return build(IRace.VANILLA_MONSTER, team, MKind.WHITE_GHOST, 1, mas, null, Inventories.KOBOLD_INVENTORY);
		}

		/** @return A goblin at (0, 0). */
		private IAnimate newGoblin(Team team, boolean leader, AI mas) {
			final MKind mk = leader ? MKind.GOBLIN_LEADER : MKind.GOBLIN;
			return build(IRace.GOBLIN, team, mk, GOBLIN_HEALTH, mas, null, Inventories.GOBLIN_INVENTORY);
		}

		/** @return A goblin assassin at (0, 0). */
		private IAnimate newGoblinAssassin(Team team, AI mas) {
			final MKind mk = MKind.GOBLIN_ASSASSIN;
			return build(IRace.GOBLIN, team, mk, GOBLIN_HEALTH, mas, null, Inventories.GOBLIN_ASSASSIN_INVENTORY);
		}

		private IAnimate newGoblinKingOrQueen(Team team, boolean kingOrQueen, AI mas) {
			final MKind mk = kingOrQueen ? MKind.GOBLIN_KING : MKind.GOBLIN_QUEEN;
			return build(IRace.GOBLIN, team, mk, kingOrQueen ? GOBLIN_KING_HEALTH : GOBLIN_QUEEN_HEALTH, mas, null,
					Inventories.GOBLIN_INVENTORY);
		}

		/** @return A goblin at (0, 0). */
		private IAnimate newGoblinNinja(Team team, AI mas) {
			return build(IRace.GOBLIN, team, MKind.GOBLIN_NINJA, GOBLIN_HEALTH, mas, null,
					Inventories.GOBLIN_INVENTORY);
		}

		/** @return A goblin necromancer at (0, 0). */
		private IAnimate newGoblinNecromancer(Team team, AI mas) {
			final MKind mkind = MKind.GOBLIN_NECROMANCER;
			final Attributes attrs = new Attributes(mkind, SpellBook.createGoblinNecromancerSpellBook());
			return build(IRace.GOBLIN, team, mkind, GOBLIN_HEALTH, mas, attrs, Inventories.GOBLIN_INVENTORY);
		}

		/** @return A golem at (0, 0). */
		private IAnimate newGolem(Team team, GolemKind gk, AI mas) {
			MKind mk = null;
			switch (gk) {
			case MUD:
				mk = MKind.MUD_GOLEM;
				break;
			}
			if (mk == null)
				throw Utils.newUnmatchedISE(gk);
			return build(IRace.GOLEM, team, mk, GOLEM_HEALTH, mas, null, Inventories.MUD_GOLEM_INVENTORY);
		}

		/** @return A knight at (0, 0). */
		private IAnimate newKnight(Team team, AI mas) {
			return build(IRace.HUMAN_KNIGHT, team, MKind.KNIGHT, KNIGHT_HEALTH, mas, null,
					Inventories.getKnightInventory(stable));
		}

		/** @return A kobold at (0, 0). */
		private IAnimate newKobold(Team team, AI mas) {
			return build(IRace.KOBOLD, team, MKind.KOBOLD, KOBOLD_HEALTH, mas, null, Inventories.KOBOLD_INVENTORY);
		}

		/** @return A kobold wizard at (0, 0). */
		private IAnimate newKoboldWizard(Team team, AI mas) {
			final MKind mkind = MKind.KOBOLD_WIZARD;
			final Attributes attrs = new Attributes(mkind, SpellBook.createKoboldWizardSpellBook());
			return build(IRace.KOBOLD, team, mkind, KOBOLD_HEALTH, mas, attrs, Inventories.KOBOLD_INVENTORY);
		}

		/** @return An ogre at (0, 0). */
		private IAnimate newOgre(Team team, AI mas) {
			return build(IRace.OGRE, team, MKind.OGRE, OGRE_HEALTH, mas, null, Inventories.OGRE_INVENTORY);
		}

		/** @return An ogre shaman at (0, 0). */
		private IAnimate newOgreShaman(Team team, AI mas) {
			final MKind mkind = MKind.OGRE_SHAMAN;
			final Attributes attrs = new Attributes(mkind, SpellBook.createOgreShamanSpellBook());
			return build(IRace.OGRE, team, mkind, OGRE_HEALTH, mas, attrs, Inventories.OGRE_INVENTORY);
		}

		/** @return An orc at (0, 0). */
		private IAnimate newOrc(Team team, AI mas) {
			return build(IRace.ORC, team, MKind.ORC, ORC_HEALTH, mas, null, Inventories.ORC_INVENTORY);
		}

		/** @return An orc shaman or witch at (0, 0). */
		private IAnimate newOrcCaster(Team team, AI mas, boolean shaman) {
			final MKind mkind = shaman ? MKind.ORC_SHAMAN : MKind.ORC_WITCH;
			final Attributes attrs = new Attributes(mkind, SpellBook.createOrcSpellBook(true));
			return build(IRace.ORC, team, mkind, ORC_HEALTH, mas, attrs, Inventories.ORC_INVENTORY);
		}

		/** @return A rat at (0, 0). */
		private IAnimate newRat(Team team, boolean leader, AI mas) {
			final MKind mk = leader ? MKind.RAT_LEADER : MKind.RAT;
			return build(IRace.RAT, team, mk, leader ? RAT_LEADER_HEALTH : RAT_HEALTH, mas, null,
					Inventories.RAT_INVENTORY);
		}

		/** @return A skeleton at (0, 0). */
		private IAnimate newSkeleton(Team team, AI mas) {
			return build(IRace.DUMB_UNDEAD, team, MKind.SKELETON, SKELETON_HEALTH, mas, null,
					Inventories.SKELETON_INVENTORY);
		}

		/** @return A totem at (0, 0). */
		private IAnimate newTotem(Team team, AI mas, TotemKind tk) {
			return build(IRace.VANILLA_MONSTER, team, tk.toMKind(), TOTEM_HEALTH, mas, null, InventoryWithParts.EMPTY);
		}

		/** @return A troll at (0, 0). */
		private IAnimate newTroll(Team team, AI mas) {
			return build(IRace.TROLL, team, MKind.TROLL, TROLL_HEALTH, mas, null, Inventories.TROLL_INVENTORY);
		}

		/** @return A mountain troll at (0, 0). */
		private IAnimate newMoutainTroll(Team team, AI mas) {
			return build(IRace.TROLL, team, MKind.MOUNTAIN_TROLL, TROLL_HEALTH, mas, null,
					Inventories.MOUNTAIN_TROLL_INVENTORY);
		}

		/** @return A young vampire at (0, 0). */
		private IAnimate newYoungVampire(Team team, AI mas) {
			final MKind mkind = MKind.YOUNG_VAMPIRE;
			final Attributes attrs = new Attributes(mkind, SpellBook.createVampireSpellBook(true));
			return build(IRace.SMART_UNDEAD, team, mkind, YOUNG_VAMPIRE_HEALTH, mas, attrs,
					Inventories.YOUNG_VAMPIRE_INVENTORY);
		}

		/** @return A spider at (0, 0). */
		private IAnimate newSpider(Team team, SpiderKind sk, AI mas) {
			return build(IRace.SPIDER, team, sk.toMKind(), SPIDER_HEALTH, mas, null, Inventories.SPIDER_INVENTORY);
		}

		/** @return An uruk hai at (0, 0). */
		private IAnimate newUrukHai(Team team, AI mas) {
			return build(IRace.ORC, team, MKind.URUK_HAI, ORC_HEALTH, mas, null, Inventories.URUK_HAI_INVENTORY);
		}

		private IAnimate build(IRace race, Team team, MKind mkind, int health, AI mas, /* @Nullable */ Attributes attrs,
				IInventory inventory) {
			final IAnimate ae = new Animate(race, null, mkind, health, team, mas, attrs);
			assert inventory != null;
			ae.setInventory(inventory);
			return ae;
		}
	}
}
