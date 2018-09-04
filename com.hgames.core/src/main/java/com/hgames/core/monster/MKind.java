package com.hgames.core.monster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.AnimateLightSourceKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.monster.IGuardable.GuardableKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;

import squidpony.squidmath.IRNG;

/**
 * The kind of monsters/players. Implementations of {@link IMonstersGenerator}
 * and {@link IMonstersGroupGenerator} is a convenience to use {@link MKind}s as
 * generators directly.
 * 
 * @author smelC
 */
public enum MKind implements IMonstersGenerator<MKind, IAnimate>, IMonstersGroupGenerator<MKind, IAnimate> {
	// Don't rename members, they are used in i18n
	/*
	 * When this enum is completed, think about completing
	 * Animate::isMostlyContactFighter.
	 */
	/** Archer with a bow of force, and that defends a reward */
	PINK_ARCHER,
	/** Dog with 150 speed and a dragon breath */
	CERBERUS,
	/** Dancer with a special move */
	CHAOS_DANCER, CHAOS_DOG, CHAOS_DWARF_HANDGUNNER, CHAOS_FAIRY, DEATH_MAGE,
	/** Usually an ally */
	FAIRY, GARGOYLE, WHITE_GHOST, GOBLIN, GOBLIN_ARCHER, GOBLIN_ASSASSIN, GOBLIN_KING, GOBLIN_MECHANIC, GOBLIN_NECROMANCER, GOBLIN_NINJA, GOBLIN_QUEEN, DRAGON_GREEN_BABY, DRAGON_BLUE_BABY, DRAGON_GREEN, DRAGON_BLUE, DRAGON_RED, DRAGON_BLACK, DRAGON_GOLD, GHOUL, KNIGHT, KNIGHT_BLUE, MUD_GOLEM, KOBOLD, KOBOLD_WIZARD, BOUNTY_HUNTRESS, LICH, OGRE, OGRE_SHAMAN, OGRE_ARTILLERYMAN, ORC, ORC_CROSSBOWMAN, ORC_SHAMAN, ORC_WITCH, PLAYER, RAT, MASTER_OF_RATS, SKELETON,
	/** Totem that makes nearby monster as if they drank a fury potion */
	TOTEM_FURY,
	/** Totems that makes nearby monsters regenerate */
	TOTEM_REGENERATION,
	/** Totem that makes you slower */
	TOTEM_SLOWNESS,
	/** Totem that makes nearby monster 100% faster */
	TOTEM_HASTE,
	/** Totem that makes nearby monster as if they had a +5 toughness ring */
	TOTEM_TOUGHNESS,
	/** Vanilla troll */
	TROLL,
	/** Usually an ally */
	UNICORN, MOUNTAIN_TROLL,
	/** Spiders */
	SPIDER_BLACK, SPIDER_EGG, SPIDER_GREEN, SPIDER_MOTHER, SPIDER_PINK, SPIDER_WHITE,
	// FIXME Rename into ORC_WARRIOR
	ORC_WARRIOR, YOUNG_VAMPIRE,
	POISON_WORM;

	public static final MKind[] BABY_DRAGON_KINDS;

	static {
		BABY_DRAGON_KINDS = new MKind[2];
		BABY_DRAGON_KINDS[0] = DRAGON_BLUE_BABY;
		BABY_DRAGON_KINDS[1] = DRAGON_GREEN_BABY;
	}

	public static final IColor ANIMATED_PURELY_BY_MAGIC_COLOR = RunicKind.LIGHTNING.getColor();

	@Override
	public void addMay(Collection<MKind> acc) {
		acc.add(this);
	}

	public boolean canBleed() {
		switch (this) {
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case DEATH_MAGE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case GHOUL:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_EGG:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case DRAGON_RED:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return true;
		case CHAOS_FAIRY:
		case GARGOYLE:
		case FAIRY:
		case MUD_GOLEM:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case WHITE_GHOST:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	@Override
	public void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc) {
		acc.add(factory.create(this));
	}

	@Override
	public void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc, int size) {
		acc.add(factory.create(this));
	}

	public Team getDefaultTeam() {
		switch (this) {
		case PLAYER:
			return Team.PLAYER;
		case WHITE_GHOST:
			return Team.NEUTRAL;
		case FAIRY:
		case UNICORN:
			return Team.PLAYER_ALLIES;
		case PINK_ARCHER:
		case DEATH_MAGE:
		case GOBLIN_ARCHER:
		case MASTER_OF_RATS:
		case SPIDER_MOTHER:
		case SPIDER_EGG:
		case CERBERUS:
		case DRAGON_BLACK:
		case SPIDER_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MOUNTAIN_TROLL:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case RAT:
		case DRAGON_RED:
		case SKELETON:
		case SPIDER_GREEN:
		case SPIDER_PINK:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case ORC_WARRIOR:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return Team.MONSTERS;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public GroupKind getGroupKind() {
		switch (this) {
		case PINK_ARCHER:
		case CERBERUS:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case WHITE_GHOST:
		case DRAGON_BLUE_BABY:
		case DRAGON_GREEN_BABY:
		case DRAGON_BLUE:
		case DRAGON_GREEN:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
		case FAIRY:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case GARGOYLE:
		case GHOUL:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MUD_GOLEM:
		case PLAYER:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_WHITE:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_EGG:
			return GroupKind.SPIDER_GROUP;
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
			return GroupKind.GOBLIN_GROUP;
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
			return GroupKind.OGRE_GROUP;
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case ORC_WARRIOR:
			return GroupKind.ORC_GROUP;
		case MASTER_OF_RATS:
		case RAT:
			return GroupKind.RAT_GROUP;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public /* @Nullable */ AnimateLightSourceKind getLightSourceKind() {
		switch (this) {
		case PINK_ARCHER:
			return AnimateLightSourceKind.PINK_ARCHER;
		case LICH:
			return AnimateLightSourceKind.LICH;
		case MASTER_OF_RATS:
			return AnimateLightSourceKind.MASTER_OF_RATS;
		case TOTEM_FURY:
			return AnimateLightSourceKind.TOTEM_FURY;
		case TOTEM_REGENERATION:
			return AnimateLightSourceKind.TOTEM_REGENERATION;
		case TOTEM_SLOWNESS:
			return AnimateLightSourceKind.TOTEM_SLOWNESS;
		case TOTEM_HASTE:
			return AnimateLightSourceKind.TOTEM_HASTE;
		case TOTEM_TOUGHNESS:
			return AnimateLightSourceKind.TOTEM_TOUGHNESS;
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case POISON_WORM:
		case RAT:
		case DRAGON_RED:
		case SKELETON:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_EGG:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
			return null;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public int getRegeneration() {
		switch (this) {
		case LICH:
		case TROLL:
		case POISON_WORM:
			return 1;
		case MOUNTAIN_TROLL:
			return 2;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case DRAGON_RED:
		case SKELETON:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_EGG:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
			return 0;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public ImpossibleSlithing getSlithingImpossibility() {
		switch (this) {
		case WHITE_GHOST:
		case POISON_WORM:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case SPIDER_EGG:
			return ImpossibleSlithing.NO_THROAT;
		case RAT:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_PINK:
		case SPIDER_WHITE:
			return ImpossibleSlithing.TOO_SMALL;
		case CERBERUS:
		case SPIDER_MOTHER:
		case DRAGON_BLUE:
		case DRAGON_GREEN:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case TROLL:
		case MOUNTAIN_TROLL:
			return ImpossibleSlithing.TOO_TALL;
		case PINK_ARCHER:
		case DEATH_MAGE:
		case DRAGON_BLUE_BABY:
		case DRAGON_GREEN_BABY:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MASTER_OF_RATS:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case SKELETON:
		case UNICORN:
		case YOUNG_VAMPIRE:
		case ORC_WARRIOR:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @return The symbol to display for this kind.
	 */
	public char getSymbol() {
		// Monsters are classified by the symbol
		switch (this) {
		case PINK_ARCHER:
			return 'à'; // (GRAVE-CONSISTENCY)
		case CHAOS_DANCER:
			return 'ç';
		case CERBERUS:
			return 'C';
		case DRAGON_GREEN_BABY:
		case DRAGON_BLUE_BABY:
			return 'đ';
		case DRAGON_BLUE:
		case DRAGON_GREEN:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
			return 'Đ';
		case CHAOS_DOG:
			return 'd';
		case CHAOS_DWARF_HANDGUNNER:
			return 'ẁ'; // (GRAVE-CONSISTENCY)
		case CHAOS_FAIRY:
		case FAIRY:
			return 'f';
		case GARGOYLE:
			return 'ģ';
		case GHOUL:
			return 'ġ';
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
			return 'g';
		case MUD_GOLEM:
			return 'G';
		case BOUNTY_HUNTRESS:
			return 'h';
		case KNIGHT:
		case KNIGHT_BLUE:
			return 'κ';
		case KOBOLD:
		case KOBOLD_WIZARD:
			return 'k';
		case LICH:
			return 'L';
		case OGRE:
			return 'O';
		case OGRE_ARTILLERYMAN:
			return 'Ò'; // (GRAVE-CONSISTENCY)
		case OGRE_SHAMAN:
			return 'O';
		case ORC_CROSSBOWMAN:
			return 'ò'; // (GRAVE-CONSISTENCY)
		/* Note that 'õ' should not be used, because it is the symbol of rings */
		case ORC_SHAMAN:
			return 'o';
		case ORC:
		case ORC_WITCH:
		case ORC_WARRIOR:
			return 'o';
		case DEATH_MAGE:
		case MASTER_OF_RATS:
		case PLAYER:
			return Constants.AT;
		case RAT:
			return 'r';
		case SKELETON:
			return 's';
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			return '‡';
		case TROLL:
		case MOUNTAIN_TROLL:
			return 'T';
		case UNICORN:
			return 'Ú';
		case YOUNG_VAMPIRE:
			return 'V';
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_PINK:
		case SPIDER_WHITE:
			return 'ş';
		case SPIDER_MOTHER:
			return 'Ş';
		case SPIDER_EGG:
			return '•'; // doesn't render :-( 'ѳ';
		case POISON_WORM:
			return 'w';
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @return Whether this monster is animated purely by magic. Means that it's
	 *         instakilled by negation potions and immune to poison, quietus, and
	 *         vampirism (see {@link Animate#isImmuneTo(RunicKind)}).
	 */
	public boolean isAnimatedPurelyByMagic() {
		switch (this) {
		case GARGOYLE:
		case WHITE_GHOST:
		case MUD_GOLEM:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			return true;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MASTER_OF_RATS:
		case MOUNTAIN_TROLL:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case DRAGON_RED:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case YOUNG_VAMPIRE:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_EGG:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case POISON_WORM:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isDragon() {
		return toDragonColor() != null;
	}

	/** @return Whether this cannot move */
	public boolean isImmobile() {
		switch (this) {
		case SPIDER_EGG:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			return true;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case MOUNTAIN_TROLL:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case DRAGON_RED:
		case SKELETON:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return false;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public boolean isInterestedInGuarding(/* @Nullable */IGuardable guardable) {
		if (guardable == null)
			return false;

		final GuardableKind gk = guardable.getGuardableKind();

		switch (this) {
		case CERBERUS:
		case DRAGON_BLUE:
		case DRAGON_GREEN:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
		case CHAOS_DWARF_HANDGUNNER:
		case GARGOYLE:
		case GOBLIN:
		case GOBLIN_MECHANIC:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case OGRE_SHAMAN:
		case SPIDER_MOTHER:
			switch (gk) {
			case CHEST:
				return ((Chest) guardable).getItem() != null;
			case CORPSE:
				return false;
			}
			throw Exceptions.newUnmatchedISE(gk);
		case GOBLIN_NECROMANCER:
			switch (gk) {
			case CHEST:
				return false;
			case CORPSE:
				return true;
			}
			throw Exceptions.newUnmatchedISE(gk);
		case PINK_ARCHER:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case WHITE_GHOST:
		case DRAGON_GREEN_BABY:
		case DRAGON_BLUE_BABY:
		case GHOUL:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_NINJA:
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MASTER_OF_RATS:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case ORC_WARRIOR:
		case PLAYER:
		case RAT:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case YOUNG_VAMPIRE:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_EGG:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case POISON_WORM:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public boolean isNinja() {
		return this == GOBLIN_NINJA;
	}

	public boolean isOgre() {
		return getGroupKind() == GroupKind.OGRE_GROUP;
	}

	@Override
	public boolean may(MKind u) {
		return this == u;
	}

	/** @return The change of being a prisoner. 0 if cannot be one. */
	public int prisonerWeight() {
		switch (this) {
		/* Monsters that are 'unique' are supposed to be here */
		case PINK_ARCHER: /* Kinda unique */
		case CERBERUS: /* Kinda unique */
		case CHAOS_DOG:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_QUEEN:
		case LICH:
		case MASTER_OF_RATS: /* Kinda unique */
		case MUD_GOLEM:
		case PLAYER:
		case POISON_WORM:
		case RAT:
		case SKELETON:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_EGG:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case WHITE_GHOST:
		case YOUNG_VAMPIRE:
			return 0;
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GOBLIN:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KOBOLD:
		case MOUNTAIN_TROLL:
		case OGRE:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case DRAGON_RED:
		case UNICORN:
		case ORC_WARRIOR:
			return 1;
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
			/* Because those are very good for support and kinda powerful */
			return 2;
		case CHAOS_DWARF_HANDGUNNER:
		case GOBLIN_ARCHER:
		case OGRE_ARTILLERYMAN:
		case ORC_CROSSBOWMAN:
			/* Because those are very good for support, but not too powerful */
			return 3;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public /* @Nullable */ DeathEffectKind toDeathEffectKind() {
		switch (this) {
		case POISON_WORM:
			return DeathEffectKind.POISON_SPLASH_5;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case SPIDER_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case KNIGHT_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case SPIDER_GREEN:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MASTER_OF_RATS:
		case SPIDER_MOTHER:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case SPIDER_PINK:
		case PLAYER:
		case RAT:
		case DRAGON_RED:
		case SKELETON:
		case SPIDER_EGG:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
			/* No effect */
			return null;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	/** @return null if it's not a dragon */
	public /* @Nullable */ DragonColor toDragonColor() {
		switch (this) {
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
			return DragonColor.GREEN;
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
			return DragonColor.BLUE;
		case DRAGON_BLACK:
			return DragonColor.BLACK;
		case DRAGON_RED:
			return DragonColor.RED;
		case DRAGON_GOLD:
			return DragonColor.GOLD;
		case PINK_ARCHER:
		case CERBERUS:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case WHITE_GHOST:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case SPIDER_BLACK:
		case SPIDER_EGG:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_WHITE:
		case SKELETON:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public /* @Nullable */ FMKind toFlyingKind() {
		switch (this) {
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLUE_BABY:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case DEATH_MAGE:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GREEN_BABY:
		case GHOUL:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case BOUNTY_HUNTRESS:
		case MUD_GOLEM:
		case LICH:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case SKELETON:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_EGG:
		case SPIDER_WHITE:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case MOUNTAIN_TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		case GARGOYLE:
			return FMKind.GARGOYLE;
		case WHITE_GHOST:
			return FMKind.WHITE_GHOST;
		case CHAOS_FAIRY:
			return FMKind.CHAOS_FAIRY;
		case FAIRY:
			return FMKind.FAIRY;
		case DRAGON_BLUE:
		case DRAGON_GREEN:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
			return FMKind.DRAGON;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public MoverKind toMoverKind() {
		switch (this) {
		case CERBERUS:
		case SPIDER_BLACK:
		case DRAGON_BLUE_BABY:
		case KNIGHT_BLUE:
		case BOUNTY_HUNTRESS:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case DEATH_MAGE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GREEN_BABY:
		case SPIDER_GREEN:
		case KNIGHT:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case LICH:
		case MASTER_OF_RATS:
		case SPIDER_MOTHER:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PINK_ARCHER:
		case SPIDER_PINK:
		case PLAYER:
		case POISON_WORM:
		case RAT:
		case SKELETON:
		case SPIDER_EGG:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
			return MoverKind.WALKER;
		case DRAGON_BLACK:
		case DRAGON_BLUE:
		case CHAOS_FAIRY:
		case FAIRY:
		case GARGOYLE:
		case DRAGON_GOLD:
		case DRAGON_GREEN:
		case DRAGON_RED:
			return MoverKind.FLYER;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public /* @Nullable */ Tile toTile() {
		switch (this) {
		case CERBERUS:
		case CHAOS_DANCER:
		case DRAGON_BLUE_BABY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN_MECHANIC:
		case MOUNTAIN_TROLL:
		case OGRE_ARTILLERYMAN:
		case PINK_ARCHER:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case TROLL:
			// (MISSING-TILE)
			return Tile.EYED_CIRCLE;
		case BOUNTY_HUNTRESS:
			return Tile.MONSTER_BOUNTY_HUNTRESS;
		case CHAOS_DOG:
			return Tile.MONSTER_CHAOS_DOG;
		case CHAOS_DWARF_HANDGUNNER:
			return Tile.MONSTER_CHAOS_DWARF_HANDGUNNER;
		case DEATH_MAGE:
			return Tile.MONSTER_DEATH_MAGE;
		case DRAGON_BLACK:
			return Tile.MONSTER_DRAGON_BLACK;
		case DRAGON_BLUE:
			return Tile.MONSTER_DRAGON_BLUE;
		case DRAGON_GOLD:
			return Tile.MONSTER_DRAGON_GOLD;
		case DRAGON_GREEN:
			return Tile.MONSTER_DRAGON_GREEN;
		case DRAGON_RED:
			return Tile.MONSTER_DRAGON_RED;
		case FAIRY:
			return Tile.MONSTER_FAIRY;
		case CHAOS_FAIRY:
			return Tile.MONSTER_FAIRY_CHAOS;
		case GOBLIN:
			return Tile.MONSTER_GOBLIN;
		case GOBLIN_ARCHER:
			return Tile.MONSTER_GOBLIN_ARCHER;
		case GOBLIN_ASSASSIN:
			return Tile.MONSTER_GOBLIN_ASSASSIN;
		case GOBLIN_KING:
			return Tile.MONSTER_GOBLIN_KING;
		case GOBLIN_NECROMANCER:
			return Tile.MONSTER_GOBLIN_NECROMANCER;
		case GOBLIN_NINJA:
			return Tile.MONSTER_GOBLIN_NINJA;
		case GOBLIN_QUEEN:
			return Tile.MONSTER_GOBLIN_QUEEN;
		case DRAGON_GREEN_BABY:
			return Tile.MONSTER_DRAGON_GREEN_BABY;
		case KNIGHT:
			return Tile.MONSTER_KNIGHT;
		case KNIGHT_BLUE:
			return Tile.MONSTER_KNIGHT_BLUE;
		case KOBOLD:
			return Tile.MONSTER_KOBOLD;
		case KOBOLD_WIZARD:
			return Tile.MONSTER_KOBOLD_WIZARD;
		case LICH:
			return Tile.MONSTER_LICH;
		case MASTER_OF_RATS:
			return Tile.MONSTER_MASTER_OF_RATS;
		case MUD_GOLEM:
			return Tile.MONSTER_MUD_GOLEM;
		case OGRE:
			return Tile.MONSTER_OGRE;
		case OGRE_SHAMAN:
			return Tile.MONSTER_OGRE_SHAMAN;
		case ORC:
			return Tile.MONSTER_ORC;
		case ORC_CROSSBOWMAN:
			return Tile.MONSTER_ORC_CROSSBOWMAN;
		case ORC_SHAMAN:
			return Tile.MONSTER_ORC_SHAMAN;
		case ORC_WARRIOR:
			return Tile.MONSTER_ORC_WARRIOR;
		case ORC_WITCH:
			return Tile.MONSTER_ORC_WITCH;
		case PLAYER:
			return Tile.MONSTER_SWORDMAN_BLUE;
		case POISON_WORM:
			return Tile.MONSTER_POISON_BLOB;
		case RAT:
			return Tile.MONSTER_RAT;
		case SKELETON:
			return Tile.MONSTER_SKELETON;
		case SPIDER_BLACK:
			return Tile.MONSTER_SPIDER_BLACK;
		case SPIDER_EGG:
			return Tile.MONSTER_SPIDER_EGG;
		case SPIDER_GREEN:
			return Tile.MONSTER_SPIDER_GREEN;
		case SPIDER_MOTHER:
			return Tile.MONSTER_SPIDER_MOTHER;
		case SPIDER_PINK:
			return Tile.MONSTER_SPIDER_PINK;
		case SPIDER_WHITE:
			return Tile.MONSTER_SPIDER_WHITE;
		case UNICORN:
			return Tile.MONSTER_UNICORN;
		case WHITE_GHOST:
			return Tile.MONSTER_GHOST;
		case YOUNG_VAMPIRE:
			return Tile.MONSTER_VAMPIRE;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public /* @Nullable */ TotemKind toTotemKind() {
		switch (this) {
		case TOTEM_FURY:
			return TotemKind.FURY;
		case TOTEM_REGENERATION:
			return TotemKind.REGENERATION;
		case TOTEM_SLOWNESS:
			return TotemKind.SLOWNESS;
		case TOTEM_HASTE:
			return TotemKind.HASTE;
		case TOTEM_TOUGHNESS:
			return TotemKind.TOUGHNESS;
		case PINK_ARCHER:
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case KNIGHT:
		case KNIGHT_BLUE:
		case KOBOLD:
		case KOBOLD_WIZARD:
		case LICH:
		case MOUNTAIN_TROLL:
		case BOUNTY_HUNTRESS:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case PLAYER:
		case RAT:
		case MASTER_OF_RATS:
		case DRAGON_RED:
		case SKELETON:
		case TROLL:
		case UNICORN:
		case ORC_WARRIOR:
		case WHITE_GHOST:
		case SPIDER_BLACK:
		case SPIDER_GREEN:
		case SPIDER_MOTHER:
		case SPIDER_PINK:
		case SPIDER_EGG:
		case SPIDER_WHITE:
		case YOUNG_VAMPIRE:
		case POISON_WORM:
			return null;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	// Implementation of IMonstersGenerator

	/**
	 * @return A list without doublons (not a to have allocation-less iteration).
	 */
	public static List<MKind> getAnimatedPurelyByMagic() {
		final List<MKind> result = new ArrayList<MKind>();
		for (MKind mk : MKind.values())
			if (mk.isAnimatedPurelyByMagic())
				result.add(mk);
		return result;
	}

	// Implementation of MonstersGroupGenerator

	/**
	 * @param rng
	 * @return A monster whose default team is {@link Team#PLAYER_ALLIES}.
	 */
	public static /* @Nullable */ MKind getRandomByDefaultAlly(IRNG rng) {
		final EnumSet<MKind> possibles = EnumSet.noneOf(MKind.class);
		for (MKind mk : MKind.values()) {
			if (mk.getDefaultTeam() == Team.PLAYER_ALLIES)
				possibles.add(mk);
		}
		if (possibles.isEmpty())
			return null;
		final MKind[] array = possibles.toArray(new MKind[possibles.size()]);
		return rng.getRandomElement(array);
	}

	/**
	 * @param rng
	 * @return A monster whose default team is {@link Team#MONSTERS}.
	 */
	public static MKind getRandomMonster(IRNG rng) {
		while (true) {
			final MKind mk = rng.getRandomElement(MKind.values());
			if (mk.getDefaultTeam() == Team.MONSTERS)
				return mk;
		}
	}

	/**
	 * The enum of flying monsters.
	 * 
	 * @author smelC
	 */
	@Deprecated
	@SuppressWarnings("hiding")
	public static enum FMKind {
		DRAGON, CHAOS_FAIRY, FAIRY, GARGOYLE, WHITE_GHOST;
	}
}
