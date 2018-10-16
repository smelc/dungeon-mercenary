package com.hgames.core.title;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.ui.OryxTheme;
import com.hgames.lib.Exceptions;
import com.hgames.lib.Ints;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

/**
 * The implementation of {@link HTitle} for Dungeon Mercenary.
 * 
 * @author smelC
 */
public final class DMTitle extends SkeletalHTitle<IntegerLevelIdentifier>
		implements LinearTitle<IntegerLevelIdentifier> {

	private final List<IntegerLevelIdentifier> allLevelIDs;

	/** Please avoid adding references to this field */
	public static final int MAX_DEPTH = 14;
	/** Please avoid adding references to this field */
	public static final int STARTING_DEPTH = 1;

	public DMTitle(boolean ascii) {
		super(ascii);
		this.allLevelIDs = new ArrayList<IntegerLevelIdentifier>((MAX_DEPTH - STARTING_DEPTH) + 1);
		for (int i = STARTING_DEPTH; i <= MAX_DEPTH; i++)
			this.allLevelIDs.add(IntegerLevelIdentifier.get(Integer.valueOf(i)));
	}

	/* If you change this method, change 'trophyIDToGameJoltAchievement' too */
	@Override
	public /* @Nullable */ String achievementToGameJoltTrophyID(Achievement a) {
		/* Put me in the same order as the other method */
		switch (a) {
		case REACH_DEPTH_2:
			return "60593";
		case REACH_DEPTH_3:
			return "61194";
		case REACH_DEPTH_4:
			return "61195";
		case REACH_DEPTH_5:
			return "61196";
		case REACH_DEPTH_6:
			return "59133";
		case REACH_DEPTH_7:
			return "61198";
		case REACH_DEPTH_8:
			return "61199";
		case REACH_DEPTH_9:
			return "61200";
		case REACH_DEPTH_10:
			return "61201";
		case REACH_DEPTH_11:
			return "70108";
		case REACH_DEPTH_12:
			return "70109";
		case REACH_DEPTH_13:
			return "70110";
		case REACH_DEPTH_14:
			return "70111";
		case BARFLY:
			return "79141";
		case CHUCK_NORRIS:
			return "60592";
		case DWARF_DOOR_KNOCK:
			return "60619";
		case FRODO:
			return "61202";
		case GIMLI:
			return "61203";
		case ITS_A_TRAP:
			return "65476";
		case GKING_SLAYER:
			return "69283";
		case GQUEEN_SLAYER:
			return "69284";
		case DRAGON_SLAYER:
			return "70107";
		case PEASANT:
			return "79142";
		case PERMANENTLY_TELEPATHIC:
			return "61204";
		case PURIFIER:
			return "91241";
		case ROOKIE:
			return "79143";
		}
		Global.log(Tags.ACHIEVEMENTS, "Achievement has no GameJolt identifier: " + a, true);
		return null;
	}

	@Override
	public void addConnections(IntegerLevelIdentifier levelID, boolean before, Collection<IntegerLevelIdentifier> acc,
			boolean after) {
		assert acc != null;
		final int depth = levelID.getDepth().intValue();
		if (before && STARTING_DEPTH < depth)
			acc.add(IntegerLevelIdentifier.get(Integer.valueOf(depth - 1)));
		if (after && depth < MAX_DEPTH)
			acc.add(IntegerLevelIdentifier.get(Integer.valueOf(depth + 1)));
	}

	@Override
	public boolean areConnected(IntegerLevelIdentifier levelID1, IntegerLevelIdentifier levelID2) {
		return Math.abs(levelID1.getDepth().intValue() - levelID2.getDepth().intValue()) <= 1;
	}

	@Override
	public boolean destroyFallingFrom(IntegerLevelIdentifier levelID) {
		return isLast(levelID);
	}

	@Override
	public boolean exists(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		return Ints.inInterval(1, depth, MAX_DEPTH);
	}

	@Override
	public boolean fallIntoTheAbyss(IntegerLevelIdentifier levelID) {
		return isLast(levelID);
	}

	@Override
	public String getAcronym() {
		return "dm";
	}

	@Override
	public List<IntegerLevelIdentifier> getAllLevelIDs() {
		return allLevelIDs;
	}

	@Override
	public IntegerLevelIdentifier getFirst() {
		return IntegerLevelIdentifier.get(Integer.valueOf(1));
	}

	@Override
	public IntegerLevelIdentifier getFirstLevel() {
		return getFirst();
	}

	@Override
	public TitleKind getKind() {
		return TitleKind.DM;
	}

	@Override
	public /* @Nullable */ String getKongregateStatName(Achievement a) {
		// Must be consistent with
		// http://www.kongregate.com/games/hgames/dungeon-mercenary/
		switch (a) {
		case BARFLY:
			return "Barfly";
		case CHUCK_NORRIS:
			return "Chuck Norris";
		case DRAGON_SLAYER:
			return "Dragon Slayer";
		case DWARF_DOOR_KNOCK:
			return "Dwarf door knock";
		case FRODO:
			return "Frodo";
		case GIMLI:
			return "Gimli";
		case GKING_SLAYER:
			return "Goblin King Slayer";
		case GQUEEN_SLAYER:
			return "Goblin Queen Slayer";
		case ITS_A_TRAP:
			return "It's a trap";
		case PEASANT:
			return "Peasant";
		case PERMANENTLY_TELEPATHIC:
			return "Permanently telepathic";
		case PURIFIER:
			return "Purifier";
		case REACH_DEPTH_10:
		case REACH_DEPTH_11:
		case REACH_DEPTH_12:
		case REACH_DEPTH_13:
		case REACH_DEPTH_14:
		case REACH_DEPTH_2:
		case REACH_DEPTH_3:
		case REACH_DEPTH_4:
		case REACH_DEPTH_5:
		case REACH_DEPTH_6:
		case REACH_DEPTH_7:
		case REACH_DEPTH_8:
		case REACH_DEPTH_9:
			return null;
		case ROOKIE:
			return "Rookie";
		}
		throw Exceptions.newUnmatchedISE(a);
	}

	@Override
	public String getName() {
		return "Dungeon Mercenary";
	}

	@Override
	public IntegerLevelIdentifier getNext(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		if (depth == MAX_DEPTH)
			return null;
		assert depth < MAX_DEPTH;
		return IntegerLevelIdentifier.get(Integer.valueOf(depth + 1));
	}

	@Override
	public OryxTheme getOryxTheme() {
		return OryxTheme.SIXTEEN_BITS_FANTASY;
	}

	@Override
	public /* @Nullable */ IntegerLevelIdentifier getPrevious(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		if (depth == STARTING_DEPTH)
			return null;
		return IntegerLevelIdentifier.get(Integer.valueOf(depth - 1));
	}

	public Tier getTier(IntegerLevelIdentifier levelID) {
		final int depth = levelID.getDepth().intValue();
		final int third = MAX_DEPTH / 2;
		if (depth <= third)
			return Tier.FIRST;
		else if (depth <= 2 * third)
			return Tier.SECOND;
		else
			/* Baby you got it going on */
			return Tier.THIRD;
	}

	@Override
	public boolean isFirst(IntegerLevelIdentifier levelID) {
		return getFirst().equals(levelID);
	}

	@Override
	public boolean isLast(IntegerLevelIdentifier levelID) {
		return levelID.getDepth().intValue() == MAX_DEPTH;
	}

	@Override
	public boolean isStrictlyBefore(IntegerLevelIdentifier levelID1, IntegerLevelIdentifier levelID2) {
		return levelID1.getDepth().intValue() < levelID2.getDepth().intValue();
	}

	/* If you change this method, change 'achievementToGameJoltTrophyID' too */
	@Override
	public Achievement trophyIDToGameJoltAchievement(String s) {
		/* Put me in the same order as the other method */
		if ("79141".equals(s))
			return Achievement.BARFLY;
		else if (s.equals("60592"))
			return Achievement.CHUCK_NORRIS;
		else if (s.equals("60619"))
			return Achievement.DWARF_DOOR_KNOCK;
		else if (s.equals("61202"))
			return Achievement.FRODO;
		else if (s.equals("61203"))
			return Achievement.GIMLI;
		else if (s.equals("79142"))
			return Achievement.PEASANT;
		else if (s.equals("61204"))
			return Achievement.PERMANENTLY_TELEPATHIC;
		else if (s.equals("60593"))
			return Achievement.REACH_DEPTH_2;
		else if (s.equals("61194"))
			return Achievement.REACH_DEPTH_3;
		else if (s.equals("61195"))
			return Achievement.REACH_DEPTH_4;
		else if (s.equals("61196"))
			return Achievement.REACH_DEPTH_5;
		else if (s.equals("59133"))
			return Achievement.REACH_DEPTH_6;
		else if (s.equals("61198"))
			return Achievement.REACH_DEPTH_7;
		else if (s.equals("61199"))
			return Achievement.REACH_DEPTH_8;
		else if (s.equals("61200"))
			return Achievement.REACH_DEPTH_9;
		else if (s.equals("61201"))
			return Achievement.REACH_DEPTH_10;
		else if (s.equals("70108"))
			return Achievement.REACH_DEPTH_11;
		else if (s.equals("70109"))
			return Achievement.REACH_DEPTH_12;
		else if (s.equals("70110"))
			return Achievement.REACH_DEPTH_13;
		else if (s.equals("70111"))
			return Achievement.REACH_DEPTH_14;
		else if (s.equals("65476"))
			return Achievement.ITS_A_TRAP;
		else if (s.equals("69283"))
			return Achievement.GKING_SLAYER;
		else if (s.equals("69284"))
			return Achievement.GQUEEN_SLAYER;
		else if (s.equals("70107"))
			return Achievement.DRAGON_SLAYER;
		else if (s.equals("91241"))
			return Achievement.PURIFIER;
		else if ("79142".equals(s))
			return Achievement.ROOKIE;
		Global.log(Tags.ACHIEVEMENTS, "GameJolt identifier isn't mapped to an achievement: " + s, true);
		return null;
	}

	@Override
	public boolean useBriefMessages() {
		return false;
	}

	@Override
	public boolean useSpecialAttacks() {
		return true;
	}

	public enum Tier {
		FIRST, SECOND, THIRD
	}

}
