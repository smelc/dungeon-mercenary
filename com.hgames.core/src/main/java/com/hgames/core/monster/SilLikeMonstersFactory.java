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
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.item.weapon.Dices;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.item.weapon.WeaponImpl;
import com.hgames.core.monster.mkinds.SpiderKind;
import com.hgames.core.player.Players;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public class SilLikeMonstersFactory extends SkeletalMonstersFactory {

	private final EnumMap<MKind, Armor> kind2Armor;
	private final EnumMap<MKind, Weapon> kind2Weapon;

	private static final int IMMOBILE_EVASION = -5;

	private static final int FAIRY_HEALTH = 3;
	private static final int GOBLIN_HEALTH = 7;
	private static final int KOBOLD_HEALTH = 5;
	private static final int ORC_HEALTH = (GOBLIN_HEALTH * 2) + 1; // 15
	private static final int OGRE_HEALTH = ORC_HEALTH * 2; // 30
	private static final int TROLL_HEALTH = ORC_HEALTH + OGRE_HEALTH; // 45
	private static final int SPIDER_HEALTH = (GOBLIN_HEALTH + ORC_HEALTH) / 2;
	private static final int YOUNG_VAMPIRE_HEALTH = (ORC_HEALTH + OGRE_HEALTH) / 2;
	private static final int DRAGON_HEALTH = OGRE_HEALTH + TROLL_HEALTH; // 75

	private static final int GOBLIN_ATTACK = 2;
	private static final int GOBLIN_EVASION = 3;
	private static final int ORC_ATTACK = (GOBLIN_ATTACK * 2) + 1; // 5
	private static final int ORC_EVASION = GOBLIN_EVASION * 2; // 6

	private static final int FAIRY_ATTACK = ORC_EVASION;
	private static final int FAIRY_EVASION = FAIRY_ATTACK;

	private static final int SPIDER_ATTACK = ORC_ATTACK; // 5
	private static final int SPIDER_EVASION = ORC_EVASION + GOBLIN_EVASION; // 9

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
		case BANSHEE:
			attack = 0;
			evasion = 3;
			health = KOBOLD_HEALTH * 2;
			race = IRace.DUMB_UNDEAD;
			break;
		case BAT:
			attack = 1;
			evasion = 5;
			health = 3;
			race = IRace.BAT;
			break;
		case DRAGON_BLACK: case DRAGON_GOLD: case DRAGON_GREEN: case DRAGON_BLUE: case DRAGON_RED:
			attack = 20;
			evasion = 20;
			health = DRAGON_HEALTH;
			race = IRace.DRAGON;
			spellBook = SpellBook.createDragonSpellBook(mkind.toDragonColor(), false);
			break;
		case DRAGON_BLUE_BABY: case DRAGON_GREEN_BABY:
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
			attack = ORC_ATTACK;
			evasion = ORC_EVASION;
			health = SPIDER_HEALTH;
			race = IRace.HUMAN;
			break;
		case CHAOS_DOG:
			attack = GOBLIN_ATTACK;
			evasion = 5;
			health = KOBOLD_HEALTH;
			race = IRace.DOG;
			break;
		case CHAOS_DWARF_HANDGUNNER:
		case DWARF_HANDGUNNER:
		case DWARF_MINER:
			attack = ORC_ATTACK;
			evasion = ORC_EVASION;
			health = ORC_HEALTH;
			race = IRace.DWARF;
			break;
		case CHAOS_FAIRY:
			attack = FAIRY_ATTACK;
			evasion = FAIRY_EVASION;
			health = FAIRY_HEALTH;
			spellBook = SpellBook.createChaosFairySpellBook();
			race = IRace.VANILLA_MONSTER;
			break;
		case DEATH_MAGE:
			spellBook = SpellBook.createDeathMageSpellBook();
			break;
		case FAIRY:
			attack = FAIRY_ATTACK;
			evasion = FAIRY_EVASION;
			health = FAIRY_HEALTH;
			spellBook = SpellBook.createFairySpellBook();
			race = IRace.VANILLA_MONSTER;
			break;
		case GARGOYLE:
			race = IRace.VANILLA_MONSTER;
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
			if (mkind == MKind.GOBLIN_NECROMANCER)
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
		case HUMAN_ARCHER:
		case HUMAN_FIGHTER:
			attack = ORC_ATTACK;
			evasion = ORC_EVASION;
			health = Players.INITIAL_PLAYER_HEALTH;
			race = IRace.HUMAN;
			break;
		case HUMAN_DRUID:
		case HUMAN_MAGE:
		case HUMAN_PRIEST:
			attack = GOBLIN_ATTACK;
			evasion = GOBLIN_EVASION;
			health = Players.INITIAL_PLAYER_HEALTH;
			race = IRace.HUMAN;
			if (mkind == MKind.HUMAN_DRUID)
				spellBook = SpellBook.createHumanDruidSpellBook();
			else if (mkind == MKind.HUMAN_MAGE)
				spellBook = SpellBook.createHumanMageSpellBook();
			else {
				assert mkind == MKind.HUMAN_PRIEST;
				spellBook = SpellBook.createHumanPriestSpellBook();
			}
			break;
		case KNIGHT_BLUE:
		case KNIGHT:
			attack = 7;
			evasion = 7;
			health = ORC_HEALTH;
			race = IRace.HUMAN_KNIGHT;
			break;
		case KOBOLD: case KOBOLD_SPEARMAN: case KOBOLD_WINGED: case KOBOLD_WIZARD:
			attack = 1;
			evasion = 3;
			health = (short) (KOBOLD_HEALTH * (mkind == MKind.KOBOLD_WINGED ? 2 : 1));
			race = IRace.KOBOLD;
			if (mkind == MKind.KOBOLD_WINGED)
				spellBook = SpellBook.createKoboldWingedSpellBook();
			else if (mkind == MKind.KOBOLD_WIZARD)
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
			attack = ORC_ATTACK;
			health = ORC_HEALTH * 4;
			evasion = GOBLIN_EVASION;
			race = IRace.GOLEM;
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
			attack = ORC_ATTACK * 2;
			evasion = (short) (attack + 2);
			health = (SPIDER_HEALTH + ORC_HEALTH) / 2;
			race = IRace.HUMAN;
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
		case SKELETON_ARCHER:
			attack = 1;
			evasion = 0;
			health = GOBLIN_HEALTH - 2; // 5
			race = IRace.DUMB_UNDEAD;
			break;
		case SKELETON_GIANT:
			attack = 10;
			evasion = 10;
			health = DRAGON_HEALTH;
			race = IRace.GIANT_UNDEAD;
			break;
		case SKELETON_KING: // A bit stronger than SKELETON_WARRIOR
			attack = 8;
			evasion = 8;
			health = 18;
			race = IRace.DUMB_UNDEAD;
			break;
		case SKELETON_SORCERER:
			spellBook = SpellBook.createSkeletonSorcererSpellBook();
			//$FALL-THROUGH$
		case SKELETON_SOLDIER: // A bit stronger than SKELETON
			attack = 3;
			evasion = attack;
			health = GOBLIN_HEALTH + 2; // 9
			race = IRace.DUMB_UNDEAD;
			break;
		case SKELETON_WARRIOR: // A bit stronger than SKELETON_SOLDIER
			attack = 5;
			evasion = attack;
			health = GOBLIN_HEALTH + 6; // 13
			race = IRace.DUMB_UNDEAD;
			break;
		case SPIDER_MOTHER:
			attack = SPIDER_ATTACK * 2;
			evasion = SPIDER_EVASION * 2;
			health = SPIDER_HEALTH * 4;
			race = IRace.SPIDER;
			spellBook = SpellBook.createMotherOfSpidersSpellBook();
			break;
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_PINK:
		case SPIDER_WHITE:
			attack = SPIDER_ATTACK;
			evasion = SPIDER_EVASION;
			health = SPIDER_HEALTH;
			race = IRace.SPIDER;
			break;
		case SPIDER_EGG:
			attack = 0;
			evasion = IMMOBILE_EVASION;
			health = SPIDER_HEALTH / 3;
			race = IRace.SPIDER;
			break;
		case TREELING:
			attack = GOBLIN_ATTACK;
			evasion = GOBLIN_EVASION;
			health = ORC_HEALTH;
			race = IRace.VANILLA_MONSTER;
			break;
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			attack = 0;
			evasion = IMMOBILE_EVASION;
			health = GOBLIN_HEALTH;
			race = IRace.VANILLA_MONSTER;
			break;
		case MOUNTAIN_TROLL:
		case TROLL:
			attack = 15;
			evasion = 13;
			health = 45;
			race = IRace.TROLL;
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

		assert !mkind.isImmobile || evasion == IMMOBILE_EVASION;

		if (attack == -128 || evasion == -128 || health == -128 || race == null)  {
			Global.errLog(Tags.GENERATION, "Unmatched monster in " + getClass().getSimpleName() + ": " + mkind + ". Harmless until monster is spawned. Fixing it with dummy values.");
			if (attack == -128) attack = 0;
			if (evasion == -128) evasion = 0;
			if (health == -128) health = 1;
			if (race == null) race = IRace.VANILLA_MONSTER;
		}

		final Animate result = new Animate(race, mkind, health, attack, evasion, team, ai, attrs);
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

		addDrop(result);

		return result;
	}

	private void addDrop(IAnimate animate) {
		final MKind mkind = animate.getMonsterKind();

		switch (mkind) {
		case DWARF_MINER:
		case HUMAN_FIGHTER:
			animate.setDrop(animate.getInventory().getFirstWieldedWeapon().deepClone());
			break;
		case HUMAN_MAGE:
		case HUMAN_PRIEST:
		case HUMAN_DRUID:
			/* We cannot take a random spell from the spellbook, because it requires having a rng */
			final SpellKind sk;
			if (mkind == MKind.HUMAN_MAGE)
				sk = SpellKind.FIREBOLT;
			else if (mkind == MKind.HUMAN_PRIEST)
				sk = SpellKind.HEALTH;
			else {
				assert (mkind == MKind.HUMAN_DRUID);
				sk = SpellKind.PROTECTION;
			}
			assert animate.getAttributes().getSpellBook().hasSpell(sk);
			animate.setDrop(SpellImpl.newSpellForItemPlacement(sk));
			break;
			//$CASES-OMITTED$
		default:
			/* Do nothing */
			break;
		}
	}

	private void setArmorsAndWeapons(Foundry foundry) {
		/* To save allocations */
		final Dices zero = Dices.zero();
		final Dices oneD2 = Dices.oneD2();
		final Dices oneD3 = Dices.oneD3();
		final Dices oneD4 = Dices.oneD4();
		final Dices oneD5 = Dices.oneD5();
		final Dices twoD4 = Dices.twoD4();
		final Dices twoD5 = Dices.twoD5();
		final Dices oneD6 = Dices.oneD6();
		final Dices twoD6 = Dices.twoD6();

		for (MKind mkind : MKind.values()) {
			Dices armor = null;
			Weapon weapon = null;
			switch (mkind) {
			case PLAYER:
				/* Not concerned */
				continue;
			case BAT:
				armor = zero;
				weapon = createWeapon(oneD3);
				break;
			case DRAGON_BLACK:
			case DRAGON_BLUE:
			case DRAGON_GOLD:
			case DRAGON_GREEN:
			case DRAGON_RED:
				armor = Dices.manyD6_plus(2, (short) 2);
				weapon = createWeapon(Dices.manyD6(6), mkind.toDragonColor().toRunic(), 3);
				break;
			case DRAGON_BLUE_BABY:
			case DRAGON_GREEN_BABY:
				armor = oneD2;
				weapon = createWeapon(oneD6, mkind.toDragonColor().toRunic(), 1);
				break;
			case BOUNTY_HUNTRESS:
				break;
			case CERBERUS:
				armor = Dices.manyD4(3);
				weapon = createWeapon(Dices.manyD6(4));
				break;
			case CHAOS_DANCER:
				armor = zero;
				weapon = createWeapon(twoD4);
				break;
			case CHAOS_DOG:
				armor = zero;
				weapon = createWeapon(oneD4);
				break;
			case CHAOS_DWARF_HANDGUNNER:
			case DWARF_HANDGUNNER:
				armor = Dices.oneD4_plus((short) 2); // dwarf armor
				weapon = createWeapon(WeaponKind.MUSKET, twoD6);
				break;
			case DEATH_MAGE:
				armor = oneD2;
				weapon = createWeapon(oneD5, RunicKind.QUIETUS, 2);
				break;
			case DWARF_MINER:
				armor = Dices.oneD4_plus((short) 2); // dwarf armor
				weapon = createWeapon(WeaponKind.BATTLE_AXE, twoD6);
				break;
			case CHAOS_FAIRY:
			case FAIRY:
				armor = zero;
				weapon = createWeapon(oneD2);
				break;
			case GARGOYLE:
				armor = Dices.twoD4_plus((short) 2);
				weapon = createWeapon(twoD4);
				break;
			case GHOUL:
				armor = zero;
				weapon = createWeapon(oneD6, RunicKind.POISON, 2);
				break;
			case GOBLIN_ARCHER:
				armor = zero;
				weapon = createWeapon(WeaponKind.BOW, oneD4);
				break;
			case GOBLIN_ASSASSIN:
				armor = zero;
				weapon = createWeapon(twoD5, RunicKind.POISON, 4);
				break;
			case GOBLIN_NINJA:
				armor = zero;
				weapon = createWeapon(twoD4);
				break;
			case GOBLIN_NECROMANCER:
			case KOBOLD_WIZARD:
			case GOBLIN:
			case GOBLIN_MECHANIC:
				armor = zero;
				weapon = createWeapon(oneD6);
				break;
			case KOBOLD: case KOBOLD_WINGED: case KOBOLD_SPEARMAN:
				armor = zero;
				weapon = mkind == MKind.KOBOLD ? createWeapon(Dices.oneD4_plus((short) 1))
						: createWeapon(WeaponKind.SPEAR, foundry.getDamage(WeaponKind.SPEAR));
				break;
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
				armor = oneD4;
				break;
			case HUMAN_ARCHER:
				armor = oneD2;
				weapon = createWeapon(WeaponKind.LONG_BOW, Dices.twoD4_plus((short) 2));
				break;
			case HUMAN_FIGHTER:
				armor = oneD4;
				weapon = createWeapon(WeaponKind.BATTLE_HAMMER, Dices.twoD6_plus((short) 2));
				break;
			case HUMAN_DRUID:
			case HUMAN_MAGE:
			case HUMAN_PRIEST:
				armor = zero;
				weapon = createWeapon(WeaponKind.DAGGER, oneD6);
				break;
			case KNIGHT_BLUE:
			case KNIGHT:
			case LICH:
			case MASTER_OF_RATS:
			case MUD_GOLEM:
				break;
			case OGRE:
			case OGRE_ARTILLERYMAN:
			case OGRE_SHAMAN:
				armor = oneD4;
				break;
			case ORC:
				armor = oneD2;
				weapon = createWeapon(twoD6);
				break;
			case ORC_CROSSBOWMAN:
				armor = oneD2;
				weapon = createWeapon(WeaponKind.CROSSBOW, Dices.twoD4_plus((short) 2));
				break;
			case ORC_SHAMAN:
			case ORC_WARRIOR:
			case ORC_WITCH:
				armor = oneD2;
				break;
			case PINK_ARCHER:
				armor = oneD2;
				weapon = createWeapon(WeaponKind.CROSSBOW, Dices.twoD4_plus((short) 2));
				weapon = weapon.addToRunicKindLevel(RunicKind.FORCE, 4);
				break;
			case SPIDER_EGG:
			case SPIDER_PINK:
			case SPIDER_GREEN:
			case SPIDER_BLACK:
			case SPIDER_WHITE:
				armor = oneD4;
				switch (SpiderKind.of(mkind)) {
				case BLACK:
				case WHITE:
					weapon = createWeapon(Dices.manyD4(3));
					break;
				case EGG:
					weapon = createWeapon(zero);
					break;
				case GREEN:
					weapon = createWeapon(Dices.manyD4(3), RunicKind.POISON, 2);
					break;
				case MOTHER:
					assert false;
					break;
				case PINK:
					weapon = createWeapon(Dices.manyD4(3), RunicKind.PARALYSIS, 2);
					break;
				}
				break;
			case SPIDER_MOTHER: {
				final EnumMultiset<RunicKind> rset = EnumMultiset.noneOf(RunicKind.class);
				rset.multiAdd(RunicKind.POISON, 3);
				rset.multiAdd(RunicKind.PARALYSIS, 3);
				armor = oneD6;
				weapon = createWeapon(Dices.manyD4(4), rset);
			}
				break;
			case POISON_WORM:
				armor = zero;
				weapon = createWeapon(oneD3);
				break;
			case RAT:
				armor = zero;
				weapon = createWeapon(oneD2);
				break;
			case SKELETON:
			case SKELETON_SORCERER:
				armor = zero;
				weapon = createWeapon(oneD4);
				break;
			case SKELETON_ARCHER:
				armor = zero;
				weapon = createWeapon(WeaponKind.BOW, oneD3);
				break;
			case SKELETON_GIANT:
				armor = oneD6;
				weapon = createWeapon(Dices.manyD6(6)); // Like dragons
				break;
			case SKELETON_KING:
				armor = oneD4;
				weapon = createWeapon(twoD6);
				break;
			case SKELETON_SOLDIER:
				armor = zero;
				weapon = createWeapon(oneD6);
				break;
			case SKELETON_WARRIOR:
				armor = oneD2;
				weapon = createWeapon(twoD5);
				break;
			case TREELING:
				armor = Dices.oneD4_plus((short) 2);
				weapon = createWeapon(oneD6);
				break;
			case BANSHEE: case WHITE_GHOST:
				armor = zero;
				weapon = createWeapon(zero);
				break;
			case TOTEM_FURY:
			case TOTEM_HASTE:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_TOUGHNESS:
				armor = zero;
				weapon = createWeapon(zero);
				break;
			case MOUNTAIN_TROLL:
			case TROLL:
				armor = Dices.manyD4(3);
				weapon = createWeapon(Dices.manyD6(3));
				break;
			case UNICORN:
				armor = oneD2;
				break;
			case YOUNG_VAMPIRE:
				armor = Dices.manyD4(3);
				weapon = createWeapon(Dices.manyD6(3), RunicKind.VAMPIRISM, 4);
				break;
			}
			if (armor == null) {
				Global.errLog(Tags.GAME, "Unmatched monster armor in " + getClass().getSimpleName() + ": " + mkind);
				continue;
			}
			if (weapon == null) {
				Global.errLog(Tags.GAME, "Unmatched weapon armor in " + getClass().getSimpleName() + ": " + mkind);
				continue;
			}
			kind2Armor.put(mkind, ArmorImpl.create(ArmorKind.MONSTER_ONLY, armor));
			kind2Weapon.put(mkind, weapon);
		}
	}

	private static Weapon createWeapon(IDamage damage) {
		return createWeapon(WeaponKind.MONSTER_ONLY, damage);
	}

	private static Weapon createWeapon(WeaponKind wkind, IDamage damage) {
		return WeaponImpl.create(wkind, damage);
	}

	private static Weapon createWeapon(IDamage damage, RunicKind rk, int level) {
		assert level != 0;
		final IRunics runics = IRunics.Impl.of(rk, level);
		return new WeaponImpl(WeaponKind.MONSTER_ONLY, damage, 0, runics, false);
	}

	private static Weapon createWeapon(IDamage damage, EnumMultiset<RunicKind> rset) {
		assert !rset.isEmpty();
		final IRunics runics = IRunics.Impl.of(rset);
		return new WeaponImpl(WeaponKind.MONSTER_ONLY, damage, 0, runics, false);
	}

}
