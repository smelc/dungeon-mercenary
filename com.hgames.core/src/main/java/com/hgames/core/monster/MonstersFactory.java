package com.hgames.core.monster;

import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.Inventories;
import com.hgames.core.item.inventory.InventoryWithParts;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.Monsters.SpiderKind;
import com.hgames.core.team.Team;

import squidpony.squidmath.RNG;

/**
 * How to build monsters.
 * 
 * @author smelC
 */
public class MonstersFactory implements com.hgames.rhogue.generation.monsters.group.IMonstersFactory<MKind, IAnimate> {

	private static final MonstersFactory INSTANCE = new MonstersFactory();

	private MonstersFactory() {
		/* Nothing to do */
	}

	/** @return The instance to use. */
	public static MonstersFactory get() {
		return INSTANCE;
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

	/** This is the preferred method for building monsters. */
	public IAnimate create(Team team, MKind mkind, AIState ais) {
		return create(team, mkind, new AI(ais));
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
		case FAIRY:
			return newFairy(team, mas);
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
			return newMudGolem(team, mas);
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
		case BLACK_SPIDER:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return newSpider(team, SpiderKind.of(mkind), mas);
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
		case UNICORN:
			return newUnicorn(team, mas);
		case URUK_HAI:
			return newUrukHai(team, mas);
		case YOUNG_VAMPIRE:
			return newYoungVampire(team, mas);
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
		final IAnimate result = create(Team.MONSTERS, mkind, new AI(sleeping ? AIState.SLEEPING : AIState.WANDERING));
		assert result.getTeam() == Team.MONSTERS;
		return result;
	}

	/**
	 * @return A non-player awake monster in team {@link Team#MONSTERS}.
	 */
	public IAnimate createRandomMonster(RNG stable) {
		final IAnimate result = createWandering(MKind.getRandomMonster(stable));
		assert result.getTeam() == Team.MONSTERS;
		return result;
	}

	// FIXME CH Deprecate me, take AIState in parameter
	public IAnimate createWandering(Team team, MKind mkind) {
		return create(team, mkind, AIState.WANDERING);
	}

	/**
	 * @param mkind
	 * @return Some non-sleeping animate. FIXME CH Is that true for dragons ?
	 */
	// FIXME CH Deprecate me, take AIState in parameter
	public IAnimate createWandering(MKind mkind) {
		return create(mkind.getDefaultTeam(), mkind, AIState.WANDERING);
	}

	// Method below should NOT ignore the Team

	/** @return A dragon at {@code (0,0)}. */
	private IAnimate newDragon(Team team, AI mas, DragonColor color, boolean baby) {
		/* Adult dragons are always sleeping */
		mas.setSleeping();
		final MKind mk = color.toMKind(baby);
		final Attributes attrs = new Attributes(mk, SpellBook.createDragonSpellBook(color, baby));
		return build(IRace.DRAGON, team, mk, baby ? Monsters.BABY_DRAGON_HEALTH : Monsters.DRAGON_HEALTH, mas, attrs,
				Inventories.getDragonInventory(color, baby));
	}

	/** @return A chaos dancer at (0, 0). */
	private IAnimate newChaosDancer(Team team, AI mas) {
		return build(IRace.ELF, team, MKind.CHAOS_DANCER, Monsters.CHAOS_DANCER_HEALTH, mas, null,
				Inventories.CHAOS_DANCER_INVENTORY);
	}

	/** @return A chaos dog at (0, 0). */
	private IAnimate newChaosDog(Team team, AI mas) {
		return build(IRace.DOG, team, MKind.CHAOS_DOG, Monsters.CHAOS_DOG_HEALTH, mas, null,
				Inventories.KOBOLD_INVENTORY);
	}

	/** @return A chaos fairy at (0, 0). */
	private IAnimate newChaosFairy(Team team, AI mas) {
		final MKind mkind = MKind.CHAOS_FAIRY;
		final Attributes attrs = new Attributes(mkind, SpellBook.createChaosFairySpellBook());
		return build(IRace.VANILLA_MONSTER, team, mkind, Monsters.FAIRIES_HEALTH, mas, attrs,
				Inventories.FAIRIES_INVENTORY);
	}

	/** @return A fairy at (0, 0). */
	private IAnimate newFairy(Team team, AI mas) {
		final MKind mkind = MKind.FAIRY;
		final Attributes attrs = new Attributes(mkind, SpellBook.createFairySpellBook());
		return build(IRace.VANILLA_MONSTER, team, mkind, Monsters.FAIRIES_HEALTH, mas, attrs,
				Inventories.FAIRIES_INVENTORY);
	}

	/** @return A ghost at (0, 0). */
	private IAnimate newWhiteGhost(Team team, AI mas) {
		return build(IRace.VANILLA_MONSTER, team, MKind.WHITE_GHOST, 1, mas, null, Inventories.KOBOLD_INVENTORY);
	}

	/** @return A goblin at (0, 0). */
	private IAnimate newGoblin(Team team, boolean leader, AI mas) {
		final MKind mk = leader ? MKind.GOBLIN_LEADER : MKind.GOBLIN;
		return build(IRace.GOBLIN, team, mk, Monsters.GOBLIN_HEALTH, mas, null, Inventories.GOBLIN_INVENTORY);
	}

	/** @return A goblin assassin at (0, 0). */
	private IAnimate newGoblinAssassin(Team team, AI mas) {
		final MKind mk = MKind.GOBLIN_ASSASSIN;
		return build(IRace.GOBLIN, team, mk, Monsters.GOBLIN_HEALTH, mas, null, Inventories.GOBLIN_ASSASSIN_INVENTORY);
	}

	private IAnimate newGoblinKingOrQueen(Team team, boolean kingOrQueen, AI mas) {
		final MKind mk = kingOrQueen ? MKind.GOBLIN_KING : MKind.GOBLIN_QUEEN;
		return build(IRace.GOBLIN, team, mk, kingOrQueen ? Monsters.GOBLIN_KING_HEALTH : Monsters.GOBLIN_QUEEN_HEALTH,
				mas, null, Inventories.GOBLIN_INVENTORY);
	}

	/** @return A goblin at (0, 0). */
	private IAnimate newGoblinNinja(Team team, AI mas) {
		return build(IRace.GOBLIN, team, MKind.GOBLIN_NINJA, Monsters.GOBLIN_HEALTH, mas, null,
				Inventories.GOBLIN_INVENTORY);
	}

	/** @return A goblin necromancer at (0, 0). */
	private IAnimate newGoblinNecromancer(Team team, AI mas) {
		final MKind mkind = MKind.GOBLIN_NECROMANCER;
		final Attributes attrs = new Attributes(mkind, SpellBook.createGoblinNecromancerSpellBook());
		return build(IRace.GOBLIN, team, mkind, Monsters.GOBLIN_HEALTH, mas, attrs, Inventories.GOBLIN_INVENTORY);
	}

	/** @return A mud golem at (0, 0). */
	private IAnimate newMudGolem(Team team, AI mas) {
		return build(IRace.GOLEM, team, MKind.MUD_GOLEM, Monsters.GOLEM_HEALTH, mas, null,
				Inventories.MUD_GOLEM_INVENTORY);
	}

	/** @return A knight at (0, 0). */
	private IAnimate newKnight(Team team, AI mas) {
		return build(IRace.HUMAN_KNIGHT, team, MKind.KNIGHT, Monsters.KNIGHT_HEALTH, mas, null,
				Inventories.getKnightInventory(null));
	}

	/** @return A kobold at (0, 0). */
	private IAnimate newKobold(Team team, AI mas) {
		return build(IRace.KOBOLD, team, MKind.KOBOLD, Monsters.KOBOLD_HEALTH, mas, null, Inventories.KOBOLD_INVENTORY);
	}

	/** @return A kobold wizard at (0, 0). */
	private IAnimate newKoboldWizard(Team team, AI mas) {
		final MKind mkind = MKind.KOBOLD_WIZARD;
		final Attributes attrs = new Attributes(mkind, SpellBook.createKoboldWizardSpellBook());
		return build(IRace.KOBOLD, team, mkind, Monsters.KOBOLD_HEALTH, mas, attrs, Inventories.KOBOLD_INVENTORY);
	}

	/** @return An ogre at (0, 0). */
	private IAnimate newOgre(Team team, AI mas) {
		return build(IRace.OGRE, team, MKind.OGRE, Monsters.OGRE_HEALTH, mas, null, Inventories.OGRE_INVENTORY);
	}

	/** @return An ogre shaman at (0, 0). */
	private IAnimate newOgreShaman(Team team, AI mas) {
		final MKind mkind = MKind.OGRE_SHAMAN;
		final Attributes attrs = new Attributes(mkind, SpellBook.createOgreShamanSpellBook());
		return build(IRace.OGRE, team, mkind, Monsters.OGRE_HEALTH, mas, attrs, Inventories.OGRE_INVENTORY);
	}

	/** @return An orc at (0, 0). */
	private IAnimate newOrc(Team team, AI mas) {
		return build(IRace.ORC, team, MKind.ORC, Monsters.ORC_HEALTH, mas, null, Inventories.ORC_INVENTORY);
	}

	/** @return An orc shaman or witch at (0, 0). */
	private IAnimate newOrcCaster(Team team, AI mas, boolean shaman) {
		final MKind mkind = shaman ? MKind.ORC_SHAMAN : MKind.ORC_WITCH;
		final Attributes attrs = new Attributes(mkind, SpellBook.createOrcSpellBook(true));
		return build(IRace.ORC, team, mkind, Monsters.ORC_HEALTH, mas, attrs, Inventories.ORC_INVENTORY);
	}

	/** @return A rat at (0, 0). */
	private IAnimate newRat(Team team, boolean leader, AI mas) {
		final MKind mk = leader ? MKind.RAT_LEADER : MKind.RAT;
		return build(IRace.RAT, team, mk, leader ? Monsters.RAT_LEADER_HEALTH : Monsters.RAT_HEALTH, mas, null,
				Inventories.RAT_INVENTORY);
	}

	/** @return A skeleton at (0, 0). */
	private IAnimate newSkeleton(Team team, AI mas) {
		return build(IRace.DUMB_UNDEAD, team, MKind.SKELETON, Monsters.SKELETON_HEALTH, mas, null,
				Inventories.SKELETON_INVENTORY);
	}

	/** @return A totem at (0, 0). */
	private IAnimate newTotem(Team team, AI mas, TotemKind tk) {
		return build(IRace.VANILLA_MONSTER, team, tk.toMKind(), Monsters.TOTEM_HEALTH, mas, null,
				InventoryWithParts.EMPTY);
	}

	/** @return A troll at (0, 0). */
	private IAnimate newTroll(Team team, AI mas) {
		return build(IRace.TROLL, team, MKind.TROLL, Monsters.TROLL_HEALTH, mas, null, Inventories.TROLL_INVENTORY);
	}

	/** @return A mountain troll at (0, 0). */
	private IAnimate newMoutainTroll(Team team, AI mas) {
		return build(IRace.TROLL, team, MKind.MOUNTAIN_TROLL, Monsters.TROLL_HEALTH, mas, null,
				Inventories.MOUNTAIN_TROLL_INVENTORY);
	}

	/** @return A unicorn at (0, 0). */
	private IAnimate newUnicorn(Team team, AI mas) {
		return build(IRace.UNICORN, team, MKind.UNICORN, Monsters.HORSE_HEALTH, mas, null,
				Inventories.UNICORN_INVENTORY);
	}

	/** @return A young vampire at (0, 0). */
	private IAnimate newYoungVampire(Team team, AI mas) {
		final MKind mkind = MKind.YOUNG_VAMPIRE;
		final Attributes attrs = new Attributes(mkind, SpellBook.createVampireSpellBook(true));
		return build(IRace.SMART_UNDEAD, team, mkind, Monsters.YOUNG_VAMPIRE_HEALTH, mas, attrs,
				Inventories.YOUNG_VAMPIRE_INVENTORY);
	}

	/** @return A spider at (0, 0). */
	private IAnimate newSpider(Team team, SpiderKind sk, AI mas) {
		return build(IRace.SPIDER, team, sk.toMKind(), Monsters.SPIDER_HEALTH, mas, null, Inventories.SPIDER_INVENTORY);
	}

	/** @return An uruk hai at (0, 0). */
	private IAnimate newUrukHai(Team team, AI mas) {
		return build(IRace.ORC, team, MKind.URUK_HAI, Monsters.ORC_HEALTH, mas, null, Inventories.URUK_HAI_INVENTORY);
	}

	private IAnimate build(IRace race, Team team, MKind mkind, int health, AI mas, /* @Nullable */ Attributes attrs,
			IInventory inventory) {
		final IAnimate ae = new Animate(race, null, mkind, health, team, mas, attrs);
		assert inventory != null;
		ae.setInventory(inventory);
		return ae;
	}
}