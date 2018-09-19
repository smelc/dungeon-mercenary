package com.hgames.core.title;

import java.util.Collection;
import java.util.List;

import com.hgames.core.achievements.Achievement;
import com.hgames.core.ui.OryxTheme;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The implementation of {@link HTitle} for "Rogue Versus Evil"
 * 
 * @author smelC
 */
public class RVETitle extends SkeletalHTitle<RVETitle.RVELevelIdentifier> {

	private final List<RVELevelIdentifier> allLevelIDs;

	/**
	 * A fresh instance
	 */
	public RVETitle(boolean ascii) {
		super(ascii);
		final RVELevelIdentifier[] values = RVELevelIdentifier.values();
		this.allLevelIDs = Lists.<RVELevelIdentifier>newArrayListWithExpectedSize(values.length);
		for (RVELevelIdentifier value : values)
			this.allLevelIDs.add(value);
	}

	@Override
	public String achievementToGameJoltTrophyID(Achievement a) {
		return null;
	}

	@Override
	public void addConnections(RVELevelIdentifier levelID, boolean before, Collection<RVELevelIdentifier> acc,
			boolean after) {
		/* Nothing to do, levels are not connected */
	}

	@Override
	public boolean areConnected(RVELevelIdentifier levelID1, RVELevelIdentifier levelID2) {
		return levelID1.getLevelKind() == levelID2.getLevelKind() && Math.abs(levelID1.depth() - levelID2.depth()) <= 1;
	}

	@Override
	public boolean destroyFallingFrom(RVELevelIdentifier levelID) {
		switch (levelID) {
		case EVIL1:
		case EVIL2:
		case EVIL3:
			return false;
		case EVIL4:
			return true;
		case GNOLLS1:
			return false;
		case GNOLLS2:
			return true;
		case GOBLINS1:
		case GOBLINS2:
		case GOBLINS3:
			return false;
		case GOBLINS4:
			return true;
		case KOBOLDS1:
			return true;
		case OGRES1:
			return true;
		case ORCS1:
		case ORCS2:
			return true;
		case TROLLS1:
		case TROLLS2:
			return false;
		case TROLLS3:
			return true;
		case UNDEAD_EASY_1:
			return false;
		case UNDEAD_EASY_2:
			return true;
		case UNDEAD_HARD_1:
			/* Because those levels are inverted (they go up with the depth) */
			return true;
		case UNDEAD_HARD_2:
		case UNDEAD_HARD_3:
		case UNDEAD_HARD_4:
		case UNDEAD_HARD_5:
		case UNDEAD_HARD_6:
		case UNDEAD_HARD_7:
		case UNDEAD_HARD_8:
			/* Because those levels are inverted (they go up with the depth) */
			return false;
		}
		throw Exceptions.newUnmatchedISE(levelID);
	}

	@Override
	public boolean exists(RVELevelIdentifier levelID) {
		return true;
	}

	@Override
	public boolean fallIntoTheAbyss(RVELevelIdentifier levelID) {
		return destroyFallingFrom(levelID);
	}

	@Override
	public String getAcronym() {
		return "rve";
	}

	@Override
	public List<RVELevelIdentifier> getAllLevelIDs() {
		return allLevelIDs;
	}

	@Override
	public TitleKind getKind() {
		return TitleKind.RVE;
	}

	@Override
	public String getKongregateStatName(Achievement a) {
		return null;
	}

	@Override
	public String getName() {
		// return "Rogue Versus Evil" <- don't want to reveal the name until websites
		// are ready. Good names are precious.
		return "One Man Army: Unius Exercitus";
	}

	@Override
	public OryxTheme getOryxTheme() {
		return OryxTheme.TINY_DUNGEON;
	}

	@Override
	public Achievement trophyIDToGameJoltAchievement(String s) {
		return null;
	}

	@Override
	public boolean useBriefMessages() {
		return true;
	}

	/**
	 * Level identifiers
	 * 
	 * @author smelC
	 */
	public static enum RVELevelIdentifier implements ILevelIdentifier {
		/** KOBOLDS1 */
		KOBOLDS1,
		/** GNOLLS1 */
		GNOLLS1,
		/** GNOLLS2 */
		GNOLLS2,
		/** GOBLINS1 */
		GOBLINS1,
		/** GOBLINS2 */
		GOBLINS2,
		/** GOBLINS3 */
		GOBLINS3,
		/** GOBLINS4 */
		GOBLINS4,
		/** ORCS1 */
		ORCS1,
		/** ORCS2 */
		ORCS2,
		/** UNDEAD_EASY_1 */
		UNDEAD_EASY_1,
		/** UNDEAD_EASY_2 */
		UNDEAD_EASY_2,
		/** OGRES1 */
		OGRES1,
		/** TROLLS1 */
		TROLLS1,
		/** TROLLS2 */
		TROLLS2,
		/** TROLLS3 */
		TROLLS3,
		/** UNDEAD_HARD_1 */
		UNDEAD_HARD_1,
		/** UNDEAD_HARD_2 */
		UNDEAD_HARD_2,
		/** UNDEAD_HARD_3 */
		UNDEAD_HARD_3,
		/** UNDEAD_HARD_4 */
		UNDEAD_HARD_4,
		/** UNDEAD_HARD_5 */
		UNDEAD_HARD_5,
		/** UNDEAD_HARD_6 */
		UNDEAD_HARD_6,
		/** UNDEAD_HARD_7 */
		UNDEAD_HARD_7,
		/** UNDEAD_HARD_8 */
		UNDEAD_HARD_8,
		/** EVIL1 */
		EVIL1,
		/** EVIL2 */
		EVIL2,
		/** EVIL3 */
		EVIL3,
		/** EVIL4 */
		EVIL4;

		public int depth() {
			switch (this) {
			case EVIL1:
				return 1;
			case EVIL2:
				return 2;
			case EVIL3:
				return 3;
			case EVIL4:
				return 4;
			case GNOLLS1:
				return 1;
			case GNOLLS2:
				return 2;
			case GOBLINS1:
				return 1;
			case GOBLINS2:
				return 2;
			case GOBLINS3:
				return 3;
			case GOBLINS4:
				return 4;
			case KOBOLDS1:
				return 1;
			case OGRES1:
				return 1;
			case ORCS1:
				return 1;
			case ORCS2:
				return 2;
			case TROLLS1:
				return 1;
			case TROLLS2:
				return 2;
			case TROLLS3:
				return 3;
			case UNDEAD_EASY_1:
				return 1;
			case UNDEAD_EASY_2:
				return 2;
			case UNDEAD_HARD_1:
				return 1;
			case UNDEAD_HARD_2:
				return 2;
			case UNDEAD_HARD_3:
				return 3;
			case UNDEAD_HARD_4:
				return 4;
			case UNDEAD_HARD_5:
				return 5;
			case UNDEAD_HARD_6:
				return 6;
			case UNDEAD_HARD_7:
				return 7;
			case UNDEAD_HARD_8:
				return 8;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/**
		 * @return The less difficult level or this itself if the first in its raw. Used
		 *         to the find the level to go up too.
		 */
		public RVELevelIdentifier getLessDifficult() {
			switch (this) {
			case EVIL1:
				/* No previous level */
				return this;
			case EVIL2:
				return EVIL1;
			case EVIL3:
				return EVIL2;
			case EVIL4:
				return EVIL3;
			case GNOLLS1:
				/* No previous level */
				return this;
			case GNOLLS2:
				return GNOLLS1;
			case GOBLINS1:
				/* No previous level */
				return this;
			case GOBLINS2:
				return GOBLINS1;
			case GOBLINS3:
				return GOBLINS2;
			case GOBLINS4:
				return GOBLINS3;
			case KOBOLDS1:
				/* No previous level */
				return this;
			case OGRES1:
				/* No previous level */
				return this;
			case ORCS1:
				/* No previous level */
				return this;
			case ORCS2:
				return ORCS1;
			case TROLLS1:
				/* No previous level */
				return this;
			case TROLLS2:
				return TROLLS1;
			case TROLLS3:
				return TROLLS2;
			case UNDEAD_EASY_1:
				/* No previous level */
				return this;
			case UNDEAD_EASY_2:
				return UNDEAD_EASY_1;
			case UNDEAD_HARD_1:
				/* No previous level */
				return this;
			case UNDEAD_HARD_2:
				return UNDEAD_HARD_1;
			case UNDEAD_HARD_3:
				return UNDEAD_HARD_2;
			case UNDEAD_HARD_4:
				return UNDEAD_HARD_3;
			case UNDEAD_HARD_5:
				return UNDEAD_HARD_4;
			case UNDEAD_HARD_6:
				return UNDEAD_HARD_5;
			case UNDEAD_HARD_7:
				return UNDEAD_HARD_6;
			case UNDEAD_HARD_8:
				return UNDEAD_HARD_7;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		/**
		 * @return The next more difficult level or this itself if the most difficult.
		 *         Used to find the level to go down too.
		 */
		public RVELevelIdentifier getMoreDifficult() {
			switch (this) {
			case EVIL1:
				return EVIL2;
			case EVIL2:
				return EVIL3;
			case EVIL3:
				return EVIL4;
			case EVIL4:
				/* Do not use another dungeon */
				return EVIL4;
			case GNOLLS1:
				return GNOLLS2;
			case GNOLLS2:
				/* Do not use another dungeon */
				return GNOLLS2;
			case GOBLINS1:
				return GOBLINS2;
			case GOBLINS2:
				return GOBLINS3;
			case GOBLINS3:
				return GOBLINS4;
			case GOBLINS4:
				/* Do not use another dungeon */
				return GOBLINS4;
			case KOBOLDS1:
				/* Do not use another dungeon */
				return KOBOLDS1;
			case OGRES1:
				/* Do not use another dungeon */
				return OGRES1;
			case ORCS1:
				return ORCS2;
			case ORCS2:
				/* Do not use another dungeon */
				return ORCS2;
			case TROLLS1:
				return TROLLS2;
			case TROLLS2:
				return TROLLS3;
			case TROLLS3:
				/* Do not use another dungeon */
				return TROLLS3;
			case UNDEAD_EASY_1:
				return UNDEAD_EASY_2;
			case UNDEAD_EASY_2:
				/* Do not use another dungeon */
				return UNDEAD_EASY_2;
			case UNDEAD_HARD_1:
				return UNDEAD_HARD_2;
			case UNDEAD_HARD_2:
				return UNDEAD_HARD_3;
			case UNDEAD_HARD_3:
				return UNDEAD_HARD_4;
			case UNDEAD_HARD_4:
				return UNDEAD_HARD_5;
			case UNDEAD_HARD_5:
				return UNDEAD_HARD_6;
			case UNDEAD_HARD_6:
				return UNDEAD_HARD_7;
			case UNDEAD_HARD_7:
				return UNDEAD_HARD_8;
			case UNDEAD_HARD_8:
				/* Do not use another dungeon */
				return UNDEAD_HARD_8;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public OneManArmyLevelKind getLevelKind() {
			switch (this) {
			case EVIL1:
			case EVIL2:
			case EVIL3:
			case EVIL4:
				return OneManArmyLevelKind.EVIL;
			case GNOLLS1:
			case GNOLLS2:
				return OneManArmyLevelKind.GNOLLS;
			case GOBLINS1:
			case GOBLINS2:
			case GOBLINS3:
			case GOBLINS4:
				return OneManArmyLevelKind.GOBLINS;
			case KOBOLDS1:
				return OneManArmyLevelKind.KOBOLDS;
			case OGRES1:
				return OneManArmyLevelKind.OGRES;
			case ORCS1:
			case ORCS2:
				return OneManArmyLevelKind.ORCS;
			case TROLLS1:
			case TROLLS2:
			case TROLLS3:
				return OneManArmyLevelKind.TROLLS;
			case UNDEAD_EASY_1:
			case UNDEAD_EASY_2:
				return OneManArmyLevelKind.UNDEAD_EASY;
			case UNDEAD_HARD_1:
			case UNDEAD_HARD_2:
			case UNDEAD_HARD_3:
			case UNDEAD_HARD_4:
			case UNDEAD_HARD_5:
			case UNDEAD_HARD_6:
			case UNDEAD_HARD_7:
			case UNDEAD_HARD_8:
				return OneManArmyLevelKind.UNDEAD_EASY;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public RVEDungeonKind toDungeonKind() {
			switch (this) {
			case EVIL1:
			case EVIL2:
			case EVIL3:
			case EVIL4:
				return RVEDungeonKind.EVIL;
			case GNOLLS1:
			case GNOLLS2:
				return RVEDungeonKind.GNOLLS;
			case GOBLINS1:
			case GOBLINS2:
			case GOBLINS3:
			case GOBLINS4:
				return RVEDungeonKind.GOBLINS;
			case KOBOLDS1:
				return RVEDungeonKind.KOBOLDS;
			case OGRES1:
				return RVEDungeonKind.OGRES;
			case ORCS1:
			case ORCS2:
				return RVEDungeonKind.ORCS;
			case TROLLS1:
			case TROLLS2:
			case TROLLS3:
				return RVEDungeonKind.TROLLS;
			case UNDEAD_EASY_1:
			case UNDEAD_EASY_2:
				return RVEDungeonKind.UNDEAD_EASY;
			case UNDEAD_HARD_1:
			case UNDEAD_HARD_2:
			case UNDEAD_HARD_3:
			case UNDEAD_HARD_4:
			case UNDEAD_HARD_5:
			case UNDEAD_HARD_6:
			case UNDEAD_HARD_7:
			case UNDEAD_HARD_8:
				return RVEDungeonKind.UNDEAD_HARD;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

	public static enum RVEDungeonKind {
		EVIL, GNOLLS, GOBLINS, KOBOLDS, ORCS, OGRES, TROLLS, UNDEAD_EASY, UNDEAD_HARD;

		public RVELevelIdentifier toStartingLevel() {
			switch (this) {
			case EVIL:
				return RVELevelIdentifier.EVIL1;
			case GNOLLS:
				return RVELevelIdentifier.GNOLLS1;
			case GOBLINS:
				return RVELevelIdentifier.GOBLINS1;
			case KOBOLDS:
				return RVELevelIdentifier.KOBOLDS1;
			case OGRES:
				return RVELevelIdentifier.OGRES1;
			case ORCS:
				return RVELevelIdentifier.ORCS1;
			case TROLLS:
				return RVELevelIdentifier.TROLLS1;
			case UNDEAD_EASY:
				return RVELevelIdentifier.UNDEAD_EASY_1;
			case UNDEAD_HARD:
				return RVELevelIdentifier.UNDEAD_HARD_1;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public boolean isLastDungeon() {
			switch (this) {
			case EVIL:
				return true;
			case GNOLLS:
			case GOBLINS:
			case KOBOLDS:
			case OGRES:
			case ORCS:
			case TROLLS:
			case UNDEAD_EASY:
			case UNDEAD_HARD:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

	public static enum OneManArmyLevelKind {
		// Do not rename me, names are used in i18n
		KOBOLDS, GNOLLS, GOBLINS, ORCS, UNDEAD_EASY, OGRES, TROLLS, UNDEAD_HARD, EVIL
	}

}
