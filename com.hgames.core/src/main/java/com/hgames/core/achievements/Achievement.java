package com.hgames.core.achievements;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.monster.MKind;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum Achievement {
	/* Do not rename members, names are use in i18n */
	/** Drink a potion */
	BARFLY,
	/** The achievement to kill a monster with fists */
	CHUCK_NORRIS,
	/** Kill a spider */
	FRODO,
	/** Kill a uruk hai */
	GIMLI,
	/** Walk on grass */
	PEASANT, PERMANENTLY_TELEPATHIC,
	/** Kill a monster */
	ROOKIE,
	/** Blast a door with a bomb */
	DWARF_DOOR_KNOCK,
	/** Kill a monster by blowing up a dynamite barrel */
	ITS_A_TRAP,
	/** Kill a goblin king */
	GKING_SLAYER,
	/** Kill a goblin queen */
	GQUEEN_SLAYER,
	/** Kill a dragon */
	DRAGON_SLAYER,
	/** Kill a lich */
	PURIFIER, REACH_DEPTH_2, REACH_DEPTH_3, REACH_DEPTH_4, REACH_DEPTH_5, REACH_DEPTH_6, REACH_DEPTH_7, REACH_DEPTH_8, REACH_DEPTH_9, REACH_DEPTH_10, REACH_DEPTH_11, REACH_DEPTH_12, REACH_DEPTH_13, REACH_DEPTH_14;

	public static Achievement getDepthReach(int nextDepth) {
		switch (nextDepth) {
		case 2:
			return REACH_DEPTH_2;
		case 3:
			return REACH_DEPTH_3;
		case 4:
			return REACH_DEPTH_4;
		case 5:
			return REACH_DEPTH_5;
		case 6:
			return REACH_DEPTH_6;
		case 7:
			return REACH_DEPTH_7;
		case 8:
			return REACH_DEPTH_8;
		case 9:
			return REACH_DEPTH_9;
		case 10:
			return REACH_DEPTH_10;
		case 11:
			return REACH_DEPTH_11;
		case 12:
			return REACH_DEPTH_12;
		case 13:
			return REACH_DEPTH_13;
		case 14:
			return REACH_DEPTH_14;
		default:
			return null;
		}
	}

	public AchievementDifficulty getDifficulty() {
		switch (this) {
		case BARFLY:
		case DWARF_DOOR_KNOCK:
		case CHUCK_NORRIS:
		case PERMANENTLY_TELEPATHIC:
		case ITS_A_TRAP:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case PEASANT:
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case ROOKIE:
			return AchievementDifficulty.BRONZE;
		case FRODO:
		case GIMLI:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
			return AchievementDifficulty.SILVER;
		case PURIFIER:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
			return AchievementDifficulty.GOLD;
		case DRAGON_SLAYER:
			return AchievementDifficulty.PLATINUM;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @return The depth to which this achievement corresponds, or something
	 *         negative if not a depth-related achievement.
	 */
	public int depth() {
		switch (this) {
		case BARFLY:
		case CHUCK_NORRIS:
		case FRODO:
		case GIMLI:
		case PEASANT:
		case PERMANENTLY_TELEPATHIC:
		case PURIFIER:
		case ROOKIE:
		case ITS_A_TRAP:
		case DWARF_DOOR_KNOCK:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case DRAGON_SLAYER:
			return -1;
		case REACH_DEPTH_2:
			return 2;
		case REACH_DEPTH_3:
			return 3;
		case REACH_DEPTH_4:
			return 4;
		case REACH_DEPTH_5:
			return 5;
		case REACH_DEPTH_6:
			return 6;
		case REACH_DEPTH_7:
			return 7;
		case REACH_DEPTH_8:
			return 8;
		case REACH_DEPTH_9:
			return 9;
		case REACH_DEPTH_10:
			return 10;
		case REACH_DEPTH_11:
			return 11;
		case REACH_DEPTH_12:
			return 12;
		case REACH_DEPTH_13:
			return 13;
		case REACH_DEPTH_14:
			return 14;
		}
		throw Utils.newUnmatchedISE(this);
	}

	/**
	 * @return Whether an achievement's description is shown to players that do not
	 *         have it.
	 */
	/* This method's implementation must be consistent with data on GameJolt */
	public boolean secret() {
		switch (this) {
		case CHUCK_NORRIS:
		case DWARF_DOOR_KNOCK:
			return true;
		case BARFLY:
		case FRODO:
		case GIMLI:
		case ITS_A_TRAP:
		case GKING_SLAYER:
		case GQUEEN_SLAYER:
		case DRAGON_SLAYER:
		case PEASANT:
		case PERMANENTLY_TELEPATHIC:
		case PURIFIER:
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
		case ROOKIE:
			return false;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public static /* @Nullable */ Achievement ofKill(MKind mk) {
		switch (mk) {
		case BLACK_SPIDER:
		case GREEN_SPIDER:
		case MOTHER_OF_SPIDERS:
		case PINK_SPIDER:
		case WHITE_SPIDER:
			return Achievement.FRODO;
		case URUK_HAI:
			return Achievement.GIMLI;
		case GOBLIN_KING:
			return Achievement.GKING_SLAYER;
		case GOBLIN_QUEEN:
			return Achievement.GQUEEN_SLAYER;
		case DRAGON_GREEN:
		case DRAGON_BLUE:
		case DRAGON_BLACK:
		case DRAGON_RED:
		case DRAGON_GOLD:
			return Achievement.DRAGON_SLAYER;
		case LICH:
			return Achievement.PURIFIER;
		case PINK_ARCHER:
		case CERBERUS:
		case CHAOS_DANCER:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case CHAOS_DOG:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case WHITE_GHOST:
		case DRAGON_BLUE_BABY:
		case DRAGON_GREEN_BABY:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_ASSASSIN:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case KNIGHT:
		case BLUE_KNIGHT:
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
		case SKELETON:
		case SPIDER_EGG:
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
		}
		throw Utils.newUnmatchedISE(mk);
	}

	public static List<Achievement> byDifficulty(/* @Nullable */ HTitle<?> title) {
		final Achievement[] all = Achievement.values();
		final int subsz = all.length / 4;

		final List<Achievement> bronze = new ArrayList<Achievement>(subsz);
		final List<Achievement> silver = new ArrayList<Achievement>(subsz);
		final List<Achievement> gold = new ArrayList<Achievement>(subsz);
		final List<Achievement> platinum = new ArrayList<Achievement>(subsz);

		for (Achievement a : all) {
			if (title != null && !title.supportsAchievement(a))
				continue;
			switch (a.getDifficulty()) {
			case BRONZE:
				bronze.add(a);
				continue;
			case SILVER:
				silver.add(a);
				continue;
			case GOLD:
				gold.add(a);
				continue;
			case PLATINUM:
				platinum.add(a);
				continue;
			}
			throw Exceptions.newUnmatchedISE(a.getDifficulty());
		}

		final List<Achievement> result = new ArrayList<Achievement>(all.length);
		result.addAll(bronze);
		result.addAll(silver);
		result.addAll(gold);
		result.addAll(platinum);

		return result;
	}

	public static EnumSet<Achievement> ofDifficulty(/* @Nullable */ HTitle<?> title, AchievementDifficulty difficulty) {
		final EnumSet<Achievement> result = EnumSet.noneOf(Achievement.class);
		for (Achievement a : Achievement.values()) {
			if (title != null && !title.supportsAchievement(a))
				continue;
			if (a.getDifficulty().equals(difficulty))
				result.add(a);
		}
		return result;
	}

	/**
	 * @author smelC
	 */
	public enum AchievementDifficulty {
		/* Do not rename members, names are use in i18n */
		BRONZE, SILVER, GOLD, PLATINUM
	}
}
