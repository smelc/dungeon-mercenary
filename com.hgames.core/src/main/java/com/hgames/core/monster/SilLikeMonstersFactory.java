package com.hgames.core.monster;

import java.util.EnumMap;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.armor.ArmorImpl;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryBuilder;
import com.hgames.core.item.weapon.Dices;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.item.weapon.WeaponImpl;
import com.hgames.core.player.Players;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class SilLikeMonstersFactory extends SkeletalMonstersFactory {

	private final EnumMap<MKind, Armor> kind2Armor;
	private final EnumMap<MKind, Weapon> kind2Weapon;

	private static final int IMMOBILE_EVASION = -5;
	private static final int GOBLIN_HEALTH = 7;
	private static final int KOBOLD_HEALTH = 5;
	private static final int ORC_HEALTH = (GOBLIN_HEALTH * 2) + 1; // 15
	private static final int OGRE_HEALTH = ORC_HEALTH * 2; // 30
	private static final int TROLL_HEALTH = ORC_HEALTH + OGRE_HEALTH; // 45
	private static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	private static final int YOUNG_VAMPIRE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;

	private static final int GOBLIN_ATTACK = 2;
	private static final int GOBLIN_EVASION = 3;
	private static final int ORC_ATTACK = (GOBLIN_ATTACK * 2) + 1;
	private static final int ORC_EVASION = (GOBLIN_EVASION * 2) + 1;

	public SilLikeMonstersFactory(Foundry foundry) {
		this.kind2Armor = new EnumMap<MKind, Armor>(MKind.class);
		this.kind2Weapon = new EnumMap<MKind, Weapon>(MKind.class);

		setArmorsAndWeapons(foundry);
	}

	@Override
	protected IAnimate create1(Team team, MKind mkind, AI ai) {
		IRace race = null;
		short attack = -128;
		short evasion = -128;
		short health = -128;
		SpellBook spellBook = null;

		switch (mkind) {
		case DRAGON_BLACK:
		case DRAGON_GOLD:
		case DRAGON_GREEN:
		case DRAGON_BLUE:
		case DRAGON_RED:
			attack = 20;
			evasion = 20;
			health = OGRE_HEALTH + TROLL_HEALTH;
			race = IRace.DRAGON;
			spellBook = SpellBook.createDragonSpellBook(mkind.toDragonColor(), false);
			break;
		case DRAGON_BLUE_BABY:
		case DRAGON_GREEN_BABY:
			attack = 5;
			evasion = 5;
			health = 20;
			race = IRace.DRAGON;
			spellBook = SpellBook.createDragonSpellBook(mkind.toDragonColor(), true);
			break;
		case BOUNTY_HUNTRESS:
			spellBook = SpellBook.createMageHuntressSpellBook();
			break;
		case CERBERUS:
			attack = 18;
			evasion = 20;
			health = TROLL_HEALTH;
			race = IRace.DOG;
			spellBook = SpellBook.createCerberusSpellBook();
			break;
		case CHAOS_DANCER:
			break;
		case CHAOS_DOG:
			attack = 2;
			evasion = 5;
			health = KOBOLD_HEALTH;
			race = IRace.DOG;
			break;
		case CHAOS_DWARF_HANDGUNNER:
			attack = ORC_ATTACK;
			evasion = ORC_EVASION;
			health = ORC_HEALTH;
			break;
		case CHAOS_FAIRY:
			spellBook = SpellBook.createChaosFairySpellBook();
			break;
		case DEATH_MAGE:
			spellBook = SpellBook.createDeathMageSpellBook();
			break;
		case FAIRY:
		case GARGOYLE:
			break;
		case GHOUL:
			attack = 4;
			evasion = 4;
			health = GOBLIN_HEALTH + ORC_HEALTH;
			race = IRace.DUMB_UNDEAD;
			break;
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
			attack = GOBLIN_ATTACK;
			evasion = GOBLIN_EVASION;
			health = GOBLIN_HEALTH;
			race = IRace.GOBLIN;
			spellBook = SpellBook.createGoblinNecromancerSpellBook();
			break;
		case GOBLIN_ASSASSIN:
			attack = GOBLIN_ATTACK * 3;
			evasion = GOBLIN_EVASION * 3;
			health = GOBLIN_HEALTH;
			race = IRace.GOBLIN;
			break;
		case GOBLIN_KING:
			attack = GOBLIN_ATTACK * 3;
			evasion = GOBLIN_EVASION * 3;
			health = GOBLIN_HEALTH * 3;
			race = IRace.GOBLIN;
			break;
		case GOBLIN_NINJA:
			attack = GOBLIN_ATTACK + 2;
			evasion = GOBLIN_EVASION + 2;
			health = GOBLIN_HEALTH;
			race = IRace.GOBLIN;
			break;
		case GOBLIN_QUEEN:
			attack = GOBLIN_ATTACK * 2;
			evasion = GOBLIN_EVASION * 2;
			health = GOBLIN_HEALTH * 2;
			race = IRace.GOBLIN;
			break;
		case KNIGHT_BLUE:
		case KNIGHT:
			attack = 7;
			evasion = 7;
			health = ORC_HEALTH;
			race = IRace.HUMAN_KNIGHT;
			break;
		case KOBOLD:
		case KOBOLD_WIZARD:
			attack = 1;
			evasion = 3;
			health = KOBOLD_HEALTH;
			race = IRace.KOBOLD;
			spellBook = SpellBook.createKoboldWizardSpellBook();
			break;
		case LICH:
			attack = 10;
			evasion = 10;
			health = YOUNG_VAMPIRE_HEALTH;
			race = IRace.SMART_UNDEAD;
			spellBook = SpellBook.createLichSpellBook();
			break;
		case MASTER_OF_RATS:
			attack = 4;
			evasion = 4;
			health = Players.INITIAL_PLAYER_HEALTH;
			race = IRace.HUMAN;
			spellBook = SpellBook.createMasterOfRatsSpellBook();
			break;
		case MUD_GOLEM:
			break;
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
			attack = 10;
			evasion = 8;
			health = OGRE_HEALTH;
			race = IRace.OGRE;
			if (mkind == MKind.OGRE_SHAMAN)
				spellBook = SpellBook.createOgreShamanSpellBook();
			break;
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case ORC_WARRIOR:
			attack = ORC_ATTACK;
			evasion = ORC_EVASION;
			health = ORC_HEALTH;
			race = IRace.ORC;
			if (mkind == MKind.ORC_SHAMAN || mkind == MKind.ORC_WITCH)
				spellBook = SpellBook.createOrcSpellBook(mkind == MKind.ORC_SHAMAN);
			break;
		case PINK_ARCHER:
			break;
		case PLAYER:
			Global.errLog(Tags.GAME, "A player should not be built through a monsters factory");
			return null;
		case POISON_WORM:
			break;
		case RAT:
			attack = 0;
			evasion = 0;
			health = 1;
			race = IRace.RAT;
			break;
		case SKELETON:
			attack = 1;
			evasion = 0;
			health = GOBLIN_HEALTH - 2;
			race = IRace.DUMB_UNDEAD;
			break;
		case SPIDER_MOTHER:
			attack = 12;
			evasion = 16;
			health = SPIDER_HEALTH * 4;
			race = IRace.SPIDER;
			spellBook = SpellBook.createMotherOfSpidersSpellBook();
			break;
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_PINK:
		case SPIDER_WHITE:
			attack = 3;
			evasion = 8;
			health = SPIDER_HEALTH;
			race = IRace.SPIDER;
			break;
		case SPIDER_EGG:
			attack = 0;
			evasion = IMMOBILE_EVASION;
			health = SPIDER_HEALTH / 3;
			race = IRace.SPIDER;
			break;
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			attack = 0;
			evasion = IMMOBILE_EVASION;
			break;
		case MOUNTAIN_TROLL:
		case TROLL:
			attack = 15;
			evasion = 13;
			health = 45;
			break;
		case UNICORN:
			race = IRace.UNICORN;
			spellBook = SpellBook.createUnicornSpellBook();
			break;
		case WHITE_GHOST:
			attack = 0;
			evasion = 0;
			health = 1;
			race = IRace.VANILLA_MONSTER;
			break;
		case YOUNG_VAMPIRE:
			attack = 15;
			evasion = 18;
			health = YOUNG_VAMPIRE_HEALTH;
			race = IRace.SMART_UNDEAD;
			spellBook = SpellBook.createVampireSpellBook(true);
			break;
		}

		final Attributes attrs = spellBook == null ? null : Attributes.create(mkind, spellBook);

		assert !mkind.isImmobile() || evasion == IMMOBILE_EVASION;

		if (attack == -128 || evasion == -128 || health == -128)
			throw Exceptions.newUnmatchedISE(mkind);
		if (race == null)
			throw Exceptions.newUnmatchedISE(mkind);

		final Animate result = new Animate(race, null, mkind, health, attack, evasion, team, ai, attrs);
		final InventoryBuilder ibuilder = new InventoryBuilder();
		{
			final Armor armor = kind2Armor.get(mkind);
			if (armor != null)
				ibuilder.addArmor(armor);
		}
		{
			final Weapon weapon = kind2Weapon.get(mkind);
			if (weapon != null)
				ibuilder.addWeapon(weapon);
		}
		final IInventory inventory = ibuilder.buildSimpleTight();
		result.setInventory(inventory);
		return result;
	}

	private void setArmorsAndWeapons(Foundry foundry) {
		/* To save allocations */
		final Dices zero = Dices.zero();
		final Dices oneD2 = Dices.oneD2();
		final Dices oneD4 = Dices.oneD4();
		final Dices oneD6 = Dices.oneD6();

		for (MKind mkind : MKind.values()) {
			Dices armor = null;
			Weapon weapon = null;
			switch (mkind) {
			case PLAYER:
				/* Not concerned */
				continue;
			case DRAGON_BLACK:
			case DRAGON_BLUE:
			case DRAGON_GOLD:
			case DRAGON_GREEN:
			case DRAGON_RED:
				armor = Dices.manyD6(2);
				weapon = createWeapon(Dices.manyD6(6), mkind.toDragonColor().toRunic(), 3);
				break;
			case DRAGON_BLUE_BABY:
			case DRAGON_GREEN_BABY:
				armor = oneD2;
				weapon = createWeapon(oneD6, mkind.toDragonColor().toRunic(), 1);
				break;
			case BOUNTY_HUNTRESS:
			case CERBERUS:
			case CHAOS_DANCER:
			case CHAOS_DOG:
			case CHAOS_DWARF_HANDGUNNER:
			case CHAOS_FAIRY:
			case DEATH_MAGE:
			case FAIRY:
			case GARGOYLE:
				break;
			case GHOUL:
				armor = zero;
				weapon = createWeapon(oneD6, RunicKind.POISON, 2);
				break;
			case GOBLIN_ARCHER:
			case GOBLIN_ASSASSIN:
			case GOBLIN_NINJA:
			case GOBLIN_NECROMANCER:
			case KOBOLD_WIZARD:
				armor = zero;
				break;
			case GOBLIN:
			case GOBLIN_MECHANIC:
				armor = zero;
				weapon = createWeapon(oneD6);
				break;
			case KOBOLD:
				armor = zero;
				break;
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
				armor = oneD4;
				break;
			case KNIGHT_BLUE:
			case KNIGHT:
			case LICH:
			case MASTER_OF_RATS:
			case SPIDER_MOTHER:
			case MUD_GOLEM:
				break;
			case OGRE:
			case OGRE_ARTILLERYMAN:
			case OGRE_SHAMAN:
				armor = oneD4;
				break;
			case ORC:
			case ORC_CROSSBOWMAN:
			case ORC_SHAMAN:
			case ORC_WITCH:
				armor = oneD2;
				break;
			case PINK_ARCHER:
			case SPIDER_PINK:
			case SPIDER_GREEN:
			case SPIDER_BLACK:
				armor = oneD4;
				break;
			case POISON_WORM:
			case RAT:
			case SKELETON:
			case WHITE_GHOST:
				armor = zero;
				break;
			case SPIDER_EGG:
			case TOTEM_FURY:
			case TOTEM_HASTE:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_TOUGHNESS:
				break;
			case MOUNTAIN_TROLL:
			case TROLL:
				armor = Dices.manyD4(3);
				break;
			case UNICORN:
			case ORC_WARRIOR:
			case SPIDER_WHITE:
			case YOUNG_VAMPIRE:
				break;
			}
			if (armor == null) {
				Global.errLog(Tags.GAME, "Unmatched monster in " + getClass().getSimpleName() + ": " + mkind);
				continue;
			}
			kind2Armor.put(mkind, ArmorImpl.create(ArmorKind.MONSTER_ONLY, armor));
			kind2Weapon.put(mkind, weapon);
		}
	}

	private static Weapon createWeapon(IDamage damage) {
		return WeaponImpl.create(WeaponKind.MONSTER_ONLY, damage);
	}

	private static Weapon createWeapon(IDamage damage, RunicKind rk, int level) {
		assert level != 0;
		final IRunics runics = IRunics.Impl.of(rk, level);
		return new WeaponImpl(WeaponKind.MONSTER_ONLY, damage, 0, runics, false);
	}

}
