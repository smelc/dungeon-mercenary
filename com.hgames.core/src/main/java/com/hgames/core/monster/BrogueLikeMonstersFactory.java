package com.hgames.core.monster;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.inventory.BrogueLikeInventories;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryWithParts;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.monster.mkinds.KnightKind;
import com.hgames.core.monster.mkinds.SpiderKind;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.core.player.Players;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

/**
 * How to build monsters.
 * 
 * @author smelC
 */
@Deprecated
public final class BrogueLikeMonstersFactory extends SkeletalMonstersFactory implements HMonstersFactory {

	static final int CERBERUS_HEALTH = 90;
	static final int CHAOS_DOG_HEALTH = 7;
	static final int FAIRIES_HEALTH = 2;
	static final int GARGOYLE_HEALTH = 45;
	static final int GHOUL_HEALTH = 22;
	static final int GOBLIN_HEALTH = 15;
	static final int GOBLIN_KING_HEALTH = GOBLIN_HEALTH * 2;
	static final int GOBLIN_QUEEN_HEALTH = (GOBLIN_HEALTH + GOBLIN_KING_HEALTH) / 2;
	static final int KOBOLD_HEALTH = 7;
	static final int OGRE_HEALTH = 65;
	static final int ORC_HEALTH = 30;
	static final int CHAOS_DWARF_HEALTH = ORC_HEALTH;
	static final int CHAOS_DANCER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	static final int PINK_ARCHER_HEALTH = (CHAOS_DANCER_HEALTH + ORC_HEALTH) / 2;
	static final int KNIGHT_HEALTH = ORC_HEALTH;
	static final int GOLEM_HEALTH = ORC_HEALTH * 4;
	static final int HORSE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	static final int BABY_DRAGON_HEALTH = ORC_HEALTH;
	static final int DRAGON_HEALTH = 150;
	static final int SKELETON_HEALTH = GOBLIN_HEALTH;
	static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	static final int MAGE_HUNTRESS_HEALTH = SPIDER_HEALTH;
	static final int RAT_HEALTH = 5;
	static final int YOUNG_VAMPIRE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	static final int LICH_HEALTH = YOUNG_VAMPIRE_HEALTH;
	static final int TOTEM_HEALTH = GOBLIN_HEALTH;
	static final int TROLL_HEALTH = 65;
	static final int WORM_HEALTH = KOBOLD_HEALTH;

	@Override
	protected IAnimate create1(Team team, MKind mkind, AI mas) {
		switch (mkind) {
		case PINK_ARCHER:
			return newPinkArcher(team, mas);
		case CERBERUS:
			return newCerberus(team, mas);
		case DRAGON_GREEN_BABY:
		case DRAGON_BLUE_BABY:
			return newDragon(team, mas, mkind.toDragonColor(), true);
		case DRAGON_GREEN:
		case DRAGON_BLUE:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
			return newDragon(team, mas, mkind.toDragonColor(), false);
		case CHAOS_DANCER:
			return newChaosDancer(team, mas);
		case CHAOS_DOG:
			return newChaosDog(team, mas);
		case CHAOS_DWARF_HANDGUNNER:
			return newChaosDwarfHandgunner(team, mas);
		case CHAOS_FAIRY:
			return newChaosFairy(team, mas);
		case DEATH_MAGE:
			return newDeathMage(team, mas);
		case FAIRY:
			return newFairy(team, mas);
		case GARGOYLE:
			return newGargoyle(team, mas);
		case GHOUL:
			return newGhoul(team, mas);
		case WHITE_GHOST:
			return newWhiteGhost(team, mas);
		case GOBLIN:
			return newGoblin(team, mas);
		case GOBLIN_ARCHER:
			return newGoblinArcher(team, mas);
		case GOBLIN_ASSASSIN:
			return newGoblinAssassin(team, mas);
		case GOBLIN_KING:
			return newGoblinKingOrQueen(team, true, mas);
		case GOBLIN_MECHANIC:
			return newGoblinMechanic(team, mas);
		case GOBLIN_NECROMANCER:
			return newGoblinNecromancer(team, mas);
		case GOBLIN_NINJA:
			return newGoblinNinja(team, mas);
		case GOBLIN_QUEEN:
			return newGoblinKingOrQueen(team, false, mas);
		case KNIGHT:
			return newKnight(team, mas, KnightKind.VANILLA);
		case KNIGHT_BLUE:
			return newKnight(team, mas, KnightKind.BLUE);
		case BOUNTY_HUNTRESS:
			return newMageHuntress(team, mas);
		case MUD_GOLEM:
			return newMudGolem(team, mas);
		case KOBOLD:
		case KOBOLD_SPEARMAN:
			return newKobold(team, mas);
		case KOBOLD_WIZARD:
			return newKoboldWizard(team, mas);
		case LICH:
			return newLich(team, mas);
		case OGRE:
			return newOgre(team, mas);
		case OGRE_ARTILLERYMAN:
			return newOgreArtilleryman(team, mas);
		case OGRE_SHAMAN:
			return newOgreShaman(team, mas);
		case ORC:
			return newOrc(team, mas);
		case ORC_CROSSBOWMAN:
			return newOrcCrossbowman(team, mas);
		case ORC_SHAMAN:
			return newOrcCaster(team, mas, true);
		case ORC_WITCH:
			return newOrcCaster(team, mas, false);
		case PLAYER:
			Global.errLog(Tags.GENERATION, "A player cannot be created via the monsters factory");
			return null;
		case MASTER_OF_RATS:
			return newMasterOfRats(team, mas);
		case RAT:
			return newRat(team, mas);
		case SKELETON:
			return newSkeleton(team, mas);
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_EGG:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_WHITE:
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
		case ORC_WARRIOR:
			return newUrukHai(team, mas);
		case YOUNG_VAMPIRE:
			return newYoungVampire(team, mas);
		case POISON_WORM:
			return newPoisonWorm(team, mas);
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	// Method below should NOT ignore the Team, nor the AI

	private IAnimate newPinkArcher(Team team, AI mas) {
		return build(IRace.HUMAN, team, MKind.PINK_ARCHER, BrogueLikeMonstersFactory.PINK_ARCHER_HEALTH, mas, null,
				BrogueLikeInventories.getPinkArcherInventory());
	}

	private IAnimate newCerberus(Team team, AI mas) {
		final MKind mkind = MKind.CERBERUS;
		final Attributes attrs = new Attributes(mkind, SpellBook.createCerberusSpellBook());
		return build(IRace.DOG, team, mkind, BrogueLikeMonstersFactory.CERBERUS_HEALTH, mas, attrs,
				BrogueLikeInventories.CERBERUS_INVENTORY);
	}

	private IAnimate newDragon(Team team, AI mas, DragonColor color, boolean baby) {
		final MKind mk = color.toMKind(baby);
		final Attributes attrs = new Attributes(mk, SpellBook.createDragonSpellBook(color, baby));
		return build(IRace.DRAGON, team, mk, baby ? BrogueLikeMonstersFactory.BABY_DRAGON_HEALTH : BrogueLikeMonstersFactory.DRAGON_HEALTH, mas, attrs,
				BrogueLikeInventories.getDragonInventory(color, baby));
	}

	private IAnimate newChaosDancer(Team team, AI mas) {
		return build(IRace.ELF, team, MKind.CHAOS_DANCER, BrogueLikeMonstersFactory.CHAOS_DANCER_HEALTH, mas, null,
				BrogueLikeInventories.CHAOS_DANCER_INVENTORY);
	}

	private IAnimate newChaosDog(Team team, AI mas) {
		return build(IRace.DOG, team, MKind.CHAOS_DOG, BrogueLikeMonstersFactory.CHAOS_DOG_HEALTH, mas, null,
				BrogueLikeInventories.KOBOLD_INVENTORY);
	}

	private IAnimate newChaosDwarfHandgunner(Team team, AI mas) {
		return build(IRace.DWARF, team, MKind.CHAOS_DWARF_HANDGUNNER, BrogueLikeMonstersFactory.CHAOS_DWARF_HEALTH, mas, null,
				BrogueLikeInventories.CHAOS_DWARF_INVENTORY);
	}

	/** @return A chaos fairy at (0, 0). */
	private IAnimate newChaosFairy(Team team, AI mas) {
		final MKind mkind = MKind.CHAOS_FAIRY;
		final Attributes attrs = new Attributes(mkind, SpellBook.createChaosFairySpellBook());
		return build(IRace.VANILLA_MONSTER, team, mkind, BrogueLikeMonstersFactory.FAIRIES_HEALTH, mas, attrs,
				BrogueLikeInventories.FAIRIES_INVENTORY);
	}

	/** @return A death mage at (0, 0). */
	private IAnimate newDeathMage(Team team, AI mas) {
		final MKind mkind = MKind.DEATH_MAGE;
		final Attributes attrs = new Attributes(mkind, SpellBook.createDeathMageSpellBook());
		return build(IRace.VANILLA_MONSTER, team, mkind, Players.INITIAL_PLAYER_HEALTH, mas, attrs,
				BrogueLikeInventories.getDeathMageInventory());
	}

	private IAnimate newFairy(Team team, AI mas) {
		final MKind mkind = MKind.FAIRY;
		final Attributes attrs = new Attributes(mkind, SpellBook.createFairySpellBook());
		return build(IRace.VANILLA_MONSTER, team, mkind, BrogueLikeMonstersFactory.FAIRIES_HEALTH, mas, attrs,
				BrogueLikeInventories.FAIRIES_INVENTORY);
	}

	private IAnimate newGargoyle(Team team, AI mas) {
		return build(IRace.GARGOYLE, team, MKind.GARGOYLE, BrogueLikeMonstersFactory.GARGOYLE_HEALTH, mas, null,
				BrogueLikeInventories.GOBLIN_INVENTORY);
	}

	private IAnimate newGhoul(Team team, AI mas) {
		return build(IRace.DUMB_UNDEAD, team, MKind.GHOUL, BrogueLikeMonstersFactory.GHOUL_HEALTH, mas, null,
				BrogueLikeInventories.GHOUL_INVENTORY);
	}

	private IAnimate newWhiteGhost(Team team, AI mas) {
		return build(IRace.VANILLA_MONSTER, team, MKind.WHITE_GHOST, 1, mas, null,
				BrogueLikeInventories.KOBOLD_INVENTORY);
	}

	private IAnimate newGoblin(Team team, AI mas) {
		return build(IRace.GOBLIN, team, MKind.GOBLIN, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, null,
				BrogueLikeInventories.GOBLIN_INVENTORY);
	}

	private IAnimate newGoblinMechanic(Team team, AI mas) {
		return build(IRace.GOBLIN, team, MKind.GOBLIN_MECHANIC, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, null,
				BrogueLikeInventories.getGoblinMechanicInventory());
	}

	private IAnimate newGoblinArcher(Team team, AI mas) {
		final MKind mk = MKind.GOBLIN_ARCHER;
		return build(IRace.GOBLIN, team, mk, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, null,
				BrogueLikeInventories.GOBLIN_ARCHER_INVENTORY);
	}

	private IAnimate newGoblinAssassin(Team team, AI mas) {
		final MKind mk = MKind.GOBLIN_ASSASSIN;
		return build(IRace.GOBLIN, team, mk, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, null,
				BrogueLikeInventories.GOBLIN_ASSASSIN_INVENTORY);
	}

	private IAnimate newGoblinKingOrQueen(Team team, boolean kingOrQueen, AI mas) {
		final MKind mk = kingOrQueen ? MKind.GOBLIN_KING : MKind.GOBLIN_QUEEN;
		return build(IRace.GOBLIN, team, mk, kingOrQueen ? BrogueLikeMonstersFactory.GOBLIN_KING_HEALTH : BrogueLikeMonstersFactory.GOBLIN_QUEEN_HEALTH,
				mas, null, BrogueLikeInventories.getGoblinLordInventory(kingOrQueen));
	}

	/** @return A goblin at (0, 0). */
	private IAnimate newGoblinNinja(Team team, AI mas) {
		return build(IRace.GOBLIN, team, MKind.GOBLIN_NINJA, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, null,
				BrogueLikeInventories.GOBLIN_INVENTORY);
	}

	/** @return A goblin necromancer at (0, 0). */
	private IAnimate newGoblinNecromancer(Team team, AI mas) {
		final MKind mkind = MKind.GOBLIN_NECROMANCER;
		final Attributes attrs = new Attributes(mkind, SpellBook.createGoblinNecromancerSpellBook());
		return build(IRace.GOBLIN, team, mkind, BrogueLikeMonstersFactory.GOBLIN_HEALTH, mas, attrs,
				BrogueLikeInventories.GOBLIN_INVENTORY);
	}

	/** @return A mud golem at (0, 0). */
	private IAnimate newMudGolem(Team team, AI mas) {
		return build(IRace.GOLEM, team, MKind.MUD_GOLEM, BrogueLikeMonstersFactory.GOLEM_HEALTH, mas, null,
				BrogueLikeInventories.MUD_GOLEM_INVENTORY);
	}

	/** @return A knight at (0, 0). */
	private IAnimate newKnight(Team team, AI mas, KnightKind kk) {
		Attributes attrs = null;
		switch (kk) {
		case BLUE:
			attrs = new Attributes(kk.toMKind(), SpellBook.createBlueKnightSpellBook());
			break;
		case VANILLA:
			break;
		}
		return build(IRace.HUMAN_KNIGHT, team, kk.toMKind(), BrogueLikeMonstersFactory.KNIGHT_HEALTH, mas, attrs,
				BrogueLikeInventories.getKnightInventory(kk));
	}

	/** @return A mage huntress at (0, 0). */
	private IAnimate newMageHuntress(Team team, AI mas) {
		final MKind mkind = MKind.BOUNTY_HUNTRESS;
		final Attributes attrs = new Attributes(mkind, SpellBook.createMageHuntressSpellBook());
		return build(IRace.HUMAN, team, mkind, BrogueLikeMonstersFactory.MAGE_HUNTRESS_HEALTH, mas, attrs,
				BrogueLikeInventories.getBountyHuntressInventory());
	}

	private IAnimate newKobold(Team team, AI mas) {
		return build(IRace.KOBOLD, team, MKind.KOBOLD, BrogueLikeMonstersFactory.KOBOLD_HEALTH, mas, null,
				BrogueLikeInventories.KOBOLD_INVENTORY);
	}

	private IAnimate newKoboldWizard(Team team, AI mas) {
		final MKind mkind = MKind.KOBOLD_WIZARD;
		final Attributes attrs = new Attributes(mkind, SpellBook.createKoboldWizardSpellBook());
		return build(IRace.KOBOLD, team, mkind, BrogueLikeMonstersFactory.KOBOLD_HEALTH, mas, attrs,
				BrogueLikeInventories.KOBOLD_INVENTORY);
	}

	private IAnimate newLich(Team team, AI mas) {
		final MKind mkind = MKind.LICH;
		final Attributes attrs = new Attributes(mkind, SpellBook.createLichSpellBook());
		return build(IRace.SMART_UNDEAD, team, mkind, BrogueLikeMonstersFactory.LICH_HEALTH, mas, attrs,
				BrogueLikeInventories.getLichInventory());
	}

	private IAnimate newOgre(Team team, AI mas) {
		return build(IRace.OGRE, team, MKind.OGRE, BrogueLikeMonstersFactory.OGRE_HEALTH, mas, null,
				BrogueLikeInventories.OGRE_INVENTORY);
	}

	private IAnimate newOgreArtilleryman(Team team, AI mas) {
		return build(IRace.OGRE, team, MKind.OGRE_ARTILLERYMAN, BrogueLikeMonstersFactory.OGRE_HEALTH, mas, null,
				BrogueLikeInventories.OGRE_ARTILLERYMAN_INVENTORY);
	}

	private IAnimate newOgreShaman(Team team, AI mas) {
		final MKind mkind = MKind.OGRE_SHAMAN;
		final Attributes attrs = new Attributes(mkind, SpellBook.createOgreShamanSpellBook());
		return build(IRace.OGRE, team, mkind, BrogueLikeMonstersFactory.OGRE_HEALTH, mas, attrs, BrogueLikeInventories.OGRE_INVENTORY);
	}

	/** @return An orc at (0, 0). */
	private IAnimate newOrc(Team team, AI mas) {
		return build(IRace.ORC, team, MKind.ORC, BrogueLikeMonstersFactory.ORC_HEALTH, mas, null, BrogueLikeInventories.ORC_INVENTORY);
	}

	/** @return An orc crossbowman at (0, 0). */
	private IAnimate newOrcCrossbowman(Team team, AI mas) {
		return build(IRace.ORC, team, MKind.ORC_CROSSBOWMAN, BrogueLikeMonstersFactory.ORC_HEALTH, mas, null,
				BrogueLikeInventories.ORC_CROSSBOWMAN_INVENTORY);
	}

	/** @return An orc shaman or witch at (0, 0). */
	private IAnimate newOrcCaster(Team team, AI mas, boolean shaman) {
		final MKind mkind = shaman ? MKind.ORC_SHAMAN : MKind.ORC_WITCH;
		final Attributes attrs = new Attributes(mkind, SpellBook.createOrcSpellBook(true));
		IInventory inventory = BrogueLikeInventories.ORC_INVENTORY;
		if (!shaman) {
			/* A witch */
			inventory = inventory.shallowClone();
			if (!inventory.acceptsAdditionals(ItemKind.BOMB, 1))
				inventory = inventory.ensureSpace(ItemKind.BOMB, 1);
			final int added = inventory.addBombs(BombKind.POISON, 1);
			assert added == 1;
		}
		return build(IRace.ORC, team, mkind, BrogueLikeMonstersFactory.ORC_HEALTH, mas, attrs, inventory);
	}

	/** @return A rat at (0, 0). */
	private IAnimate newRat(Team team, AI mas) {
		final MKind mk = MKind.RAT;
		return build(IRace.RAT, team, mk, BrogueLikeMonstersFactory.RAT_HEALTH, mas, null, BrogueLikeInventories.RAT_INVENTORY);
	}

	/** @return A master of rats at (0, 0). */
	private IAnimate newMasterOfRats(Team team, AI mas) {
		final MKind mk = MKind.MASTER_OF_RATS;
		final Attributes attrs = new Attributes(mk, SpellBook.createMasterOfRatsSpellBook());
		return build(IRace.HUMAN, team, mk, Players.INITIAL_PLAYER_HEALTH, mas, attrs,
				BrogueLikeInventories.MASTER_OF_RATS_INVENTORY);
	}

	/** @return A skeleton at (0, 0). */
	private IAnimate newSkeleton(Team team, AI mas) {
		return build(IRace.DUMB_UNDEAD, team, MKind.SKELETON, BrogueLikeMonstersFactory.SKELETON_HEALTH, mas, null,
				BrogueLikeInventories.SKELETON_INVENTORY);
	}

	/** @return A totem at (0, 0). */
	private IAnimate newTotem(Team team, AI mas, TotemKind tk) {
		return build(IRace.VANILLA_MONSTER, team, tk.toMKind(), BrogueLikeMonstersFactory.TOTEM_HEALTH, mas, null,
				InventoryWithParts.EMPTY);
	}

	/** @return A troll at (0, 0). */
	private IAnimate newTroll(Team team, AI mas) {
		return build(IRace.TROLL, team, MKind.TROLL, BrogueLikeMonstersFactory.TROLL_HEALTH, mas, null,
				BrogueLikeInventories.TROLL_INVENTORY);
	}

	/** @return A mountain troll at (0, 0). */
	private IAnimate newMoutainTroll(Team team, AI mas) {
		return build(IRace.TROLL, team, MKind.MOUNTAIN_TROLL, BrogueLikeMonstersFactory.TROLL_HEALTH, mas, null,
				BrogueLikeInventories.MOUNTAIN_TROLL_INVENTORY);
	}

	/** @return A unicorn at (0, 0). */
	private IAnimate newUnicorn(Team team, AI mas) {
		final MKind mk = MKind.UNICORN;
		final Attributes attrs = new Attributes(mk, SpellBook.createUnicornSpellBook());
		return build(IRace.UNICORN, team, mk, BrogueLikeMonstersFactory.HORSE_HEALTH, mas, attrs,
				BrogueLikeInventories.UNICORN_INVENTORY);
	}

	/** @return A young vampire at (0, 0). */
	private IAnimate newYoungVampire(Team team, AI mas) {
		final MKind mkind = MKind.YOUNG_VAMPIRE;
		final Attributes attrs = new Attributes(mkind, SpellBook.createVampireSpellBook(true));
		return build(IRace.SMART_UNDEAD, team, mkind, BrogueLikeMonstersFactory.YOUNG_VAMPIRE_HEALTH, mas, attrs,
				BrogueLikeInventories.YOUNG_VAMPIRE_INVENTORY);
	}

	private IAnimate newPoisonWorm(Team team, AI mas) {
		final MKind mkind = MKind.POISON_WORM;
		return build(IRace.WORM, team, mkind, BrogueLikeMonstersFactory.WORM_HEALTH, mas, null,
				BrogueLikeInventories.POISON_WORM_INVENTORY);
	}

	/** @return A spider at (0, 0). */
	private IAnimate newSpider(Team team, SpiderKind sk, AI mas) {
		switch (sk) {
		case EGG:
			return build(IRace.SPIDER, team, sk.toMKind(), BrogueLikeMonstersFactory.SPIDER_HEALTH / 3, mas, null,
					BrogueLikeInventories.SPIDER_EGG_INVENTORY);
		case MOTHER: {
			final MKind mk = sk.toMKind();
			final Attributes attrs = new Attributes(mk, SpellBook.createMotherOfSpidersSpellBook());
			return build(IRace.SPIDER, team, mk, BrogueLikeMonstersFactory.SPIDER_HEALTH * 3, mas, attrs,
					BrogueLikeInventories.MOTHER_OF_SPIDERS_INVENTORY);
		}
		case BLACK:
		case WHITE:
			return build(IRace.SPIDER, team, sk.toMKind(), BrogueLikeMonstersFactory.SPIDER_HEALTH, mas, null,
					BrogueLikeInventories.SPIDER_INVENTORY);
		case GREEN:
			return build(IRace.SPIDER, team, sk.toMKind(), BrogueLikeMonstersFactory.SPIDER_HEALTH, mas, null,
					BrogueLikeInventories.GREEN_SPIDER_INVENTORY);
		case PINK:
			return build(IRace.SPIDER, team, sk.toMKind(), BrogueLikeMonstersFactory.SPIDER_HEALTH, mas, null,
					BrogueLikeInventories.PINK_SPIDER_INVENTORY);
		}
		throw Exceptions.newUnmatchedISE(sk);
	}

	/** @return An uruk hai at (0, 0). */
	private IAnimate newUrukHai(Team team, AI mas) {
		return build(IRace.ORC, team, MKind.ORC_WARRIOR, BrogueLikeMonstersFactory.ORC_HEALTH, mas, null,
				BrogueLikeInventories.URUK_HAI_INVENTORY);
	}

	private IAnimate build(IRace race, Team team, MKind mkind, int health, AI mas, /* @Nullable */ Attributes attrs,
			IInventory inventory) {
		final IAnimate ae = new Animate(race, mkind, health, (short) 0, (short) 0, team, mas, attrs);
		assert inventory != null;
		ae.setInventory(inventory);
		return ae;
	}
}