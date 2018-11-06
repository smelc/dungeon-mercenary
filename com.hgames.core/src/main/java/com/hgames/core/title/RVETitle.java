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
		if (before) {
			final RVELevelIdentifier other = levelID.getLessDifficult();
			if (!other.equals(levelID)) acc.add(other);
		}
		if (after) {
			final RVELevelIdentifier other = levelID.getMoreDifficult();
			if (!other.equals(levelID)) acc.add(other);
		}
	}

	@Override
	public boolean areConnected(RVELevelIdentifier levelID1, RVELevelIdentifier levelID2) {
		return levelID1.getLevelKind() == levelID2.getLevelKind() && Math.abs(levelID1.depthInDungeon() - levelID2.depthInDungeon()) <= 1;
	}

	@Override
	public boolean destroyFallingFrom(RVELevelIdentifier levelID) {
		return levelID.getMoreDifficult() == levelID;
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
	public RVELevelIdentifier getFirstLevel() {
		assert false : "First level should be taken from world map in RVE";
		return RVELevelIdentifier.RATS1;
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

	@Override
	public boolean useSpecialAttacks() {
		return false;
	}

	/**
	 * Level identifiers
	 * 
	 * @author smelC
	 */
	public static enum RVELevelIdentifier implements ILevelIdentifier {
		/** RATS1 */
		RATS1,
		/** KOBOLDS1 */
		KOBOLDS1,
		/** KOBOLDS2 */
		KOBOLDS2,
		/** KOBOLDS3 */
		KOBOLDS3,
		/** GOBLINS1 */
		GOBLINS1,
		/** GOBLINS2 */
		GOBLINS2,
		/** ORCS1 */
		ORCS1,
		/** ORCS2 */
		ORCS2,
		/** UNDEAD_EASY_1 */
		UNDEAD_EASY1,
		/** UNDEAD_EASY_2 */
		UNDEAD_EASY2,
		/** OGRES_N_TROLLS */
		OGRES_N_TROLLS1, OGRES_N_TROLLS2, OGRES_N_TROLLS3,
		/** UNDEAD_HARD_1 */
		UNDEAD_HARD1,
		/** UNDEAD_HARD_2 */
		UNDEAD_HARD2,
		/** UNDEAD_HARD_3 */
		UNDEAD_HARD3,
		/** UNDEAD_HARD_4 */
		UNDEAD_HARD4,
		/** UNDEAD_HARD_5 */
		UNDEAD_HARD5,
		/** UNDEAD_HARD_6 */
		UNDEAD_HARD6,
		/** UNDEAD_HARD_7 */
		UNDEAD_HARD7,
		/** UNDEAD_HARD_8 */
		UNDEAD_HARD8,
		/** EVIL1 */
		EVIL1,
		/** EVIL2 */
		EVIL2,
		/** EVIL3 */
		EVIL3,
		/** EVIL4 */
		EVIL4;

		public int depthInDungeon() {
			switch (this) {
			case EVIL1:
				return 1;
			case EVIL2:
				return 2;
			case EVIL3:
				return 3;
			case EVIL4:
				return 4;
			case GOBLINS1:
				return 1;
			case GOBLINS2:
				return 2;
			case KOBOLDS1:
				return 1;
			case KOBOLDS2:
				return 2;
			case KOBOLDS3:
				return 3;
			case OGRES_N_TROLLS1:
				return 1;
			case OGRES_N_TROLLS2:
				return 2;
			case OGRES_N_TROLLS3:
				return 3;
			case ORCS1:
				return 1;
			case ORCS2:
				return 2;
			case RATS1:
				return 1;
			case UNDEAD_EASY1:
				return 1;
			case UNDEAD_EASY2:
				return 2;
			case UNDEAD_HARD1:
				return 1;
			case UNDEAD_HARD2:
				return 2;
			case UNDEAD_HARD3:
				return 3;
			case UNDEAD_HARD4:
				return 4;
			case UNDEAD_HARD5:
				return 5;
			case UNDEAD_HARD6:
				return 6;
			case UNDEAD_HARD7:
				return 7;
			case UNDEAD_HARD8:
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
			case GOBLINS1:
				/* No previous level */
				return this;
			case GOBLINS2:
				return GOBLINS1;
			case KOBOLDS1:
				/* No previous level */
				return this;
			case KOBOLDS2:
				return KOBOLDS1;
			case KOBOLDS3:
				return KOBOLDS2;
			case ORCS1:
				/* No previous level */
				return this;
			case ORCS2:
				return ORCS1;
			case OGRES_N_TROLLS1:
				/* No previous level */
				return this;
			case OGRES_N_TROLLS2:
				return OGRES_N_TROLLS1;
			case OGRES_N_TROLLS3:
				return OGRES_N_TROLLS2;
			case RATS1:
				/* No previous level */
				return this;
			case UNDEAD_EASY1:
				/* No previous level */
				return this;
			case UNDEAD_EASY2:
				return UNDEAD_EASY1;
			case UNDEAD_HARD1:
				/* No previous level */
				return this;
			case UNDEAD_HARD2:
				return UNDEAD_HARD1;
			case UNDEAD_HARD3:
				return UNDEAD_HARD2;
			case UNDEAD_HARD4:
				return UNDEAD_HARD3;
			case UNDEAD_HARD5:
				return UNDEAD_HARD4;
			case UNDEAD_HARD6:
				return UNDEAD_HARD5;
			case UNDEAD_HARD7:
				return UNDEAD_HARD6;
			case UNDEAD_HARD8:
				return UNDEAD_HARD7;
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
			case GOBLINS1:
				return GOBLINS2;
			case GOBLINS2:
				/* Do not use another dungeon */
				return GOBLINS2;
			case KOBOLDS1:
				return KOBOLDS2;
			case KOBOLDS2:
				return KOBOLDS3;
			case KOBOLDS3:
				/* Do not use another dungeon */
				return KOBOLDS3;
			case OGRES_N_TROLLS1:
				return OGRES_N_TROLLS2;
			case OGRES_N_TROLLS2:
				return OGRES_N_TROLLS3;
			case OGRES_N_TROLLS3:
				/* Do not use another dungeon */
				return OGRES_N_TROLLS3;
			case ORCS1:
				return ORCS2;
			case ORCS2:
				/* Do not use another dungeon */
				return ORCS2;
			case RATS1:
				/* Do not use another dungeon */
				return RATS1;
			case UNDEAD_EASY1:
				return UNDEAD_EASY2;
			case UNDEAD_EASY2:
				/* Do not use another dungeon */
				return UNDEAD_EASY2;
			case UNDEAD_HARD1:
				return UNDEAD_HARD2;
			case UNDEAD_HARD2:
				return UNDEAD_HARD3;
			case UNDEAD_HARD3:
				return UNDEAD_HARD4;
			case UNDEAD_HARD4:
				return UNDEAD_HARD5;
			case UNDEAD_HARD5:
				return UNDEAD_HARD6;
			case UNDEAD_HARD6:
				return UNDEAD_HARD7;
			case UNDEAD_HARD7:
				return UNDEAD_HARD8;
			case UNDEAD_HARD8:
				/* Do not use another dungeon */
				return UNDEAD_HARD8;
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
			case GOBLINS1:
			case GOBLINS2:
				return OneManArmyLevelKind.GOBLINS;
			case KOBOLDS1:
			case KOBOLDS2:
			case KOBOLDS3:
				return OneManArmyLevelKind.KOBOLDS;
			case OGRES_N_TROLLS1:
			case OGRES_N_TROLLS2:
			case OGRES_N_TROLLS3:
				return OneManArmyLevelKind.OGRES_N_TROLLS;
			case ORCS1:
			case ORCS2:
				return OneManArmyLevelKind.ORCS;
			case RATS1:
				return OneManArmyLevelKind.RATS;
			case UNDEAD_EASY1:
			case UNDEAD_EASY2:
				return OneManArmyLevelKind.UNDEAD_EASY;
			case UNDEAD_HARD1:
			case UNDEAD_HARD2:
			case UNDEAD_HARD3:
			case UNDEAD_HARD4:
			case UNDEAD_HARD5:
			case UNDEAD_HARD6:
			case UNDEAD_HARD7:
			case UNDEAD_HARD8:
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
			case GOBLINS1:
			case GOBLINS2:
				return RVEDungeonKind.GOBLINS;
			case KOBOLDS1:
			case KOBOLDS2:
			case KOBOLDS3:
				return RVEDungeonKind.KOBOLDS;
			case OGRES_N_TROLLS1:
			case OGRES_N_TROLLS2:
			case OGRES_N_TROLLS3:
				return RVEDungeonKind.OGRES_N_TROLLS;
			case ORCS1:
			case ORCS2:
				return RVEDungeonKind.ORCS;
			case RATS1:
				return RVEDungeonKind.RATS;
			case UNDEAD_EASY1:
			case UNDEAD_EASY2:
				return RVEDungeonKind.UNDEAD_EASY;
			case UNDEAD_HARD1:
			case UNDEAD_HARD2:
			case UNDEAD_HARD3:
			case UNDEAD_HARD4:
			case UNDEAD_HARD5:
			case UNDEAD_HARD6:
			case UNDEAD_HARD7:
			case UNDEAD_HARD8:
				return RVEDungeonKind.UNDEAD_HARD;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

	public static enum RVEDungeonKind {
		EVIL, GOBLINS, KOBOLDS, ORCS, OGRES_N_TROLLS, RATS, UNDEAD_EASY, UNDEAD_HARD;

		public RVELevelIdentifier toStartingLevel() {
			switch (this) {
			case EVIL:
				return RVELevelIdentifier.EVIL1;
			case GOBLINS:
				return RVELevelIdentifier.GOBLINS1;
			case KOBOLDS:
				return RVELevelIdentifier.KOBOLDS1;
			case OGRES_N_TROLLS:
				return RVELevelIdentifier.OGRES_N_TROLLS1;
			case ORCS:
				return RVELevelIdentifier.ORCS1;
			case RATS:
				return RVELevelIdentifier.RATS1;
			case UNDEAD_EASY:
				return RVELevelIdentifier.UNDEAD_EASY1;
			case UNDEAD_HARD:
				return RVELevelIdentifier.UNDEAD_HARD1;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public boolean isLastDungeon() {
			switch (this) {
			case EVIL:
				return true;
			case GOBLINS:
			case KOBOLDS:
			case OGRES_N_TROLLS:
			case ORCS:
			case RATS:
			case UNDEAD_EASY:
			case UNDEAD_HARD:
				return false;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}

	public static enum OneManArmyLevelKind {
		// Do not rename me, names are used in i18n
		KOBOLDS, GOBLINS, ORCS, UNDEAD_EASY, OGRES_N_TROLLS, RATS, UNDEAD_HARD, EVIL
	}

}
