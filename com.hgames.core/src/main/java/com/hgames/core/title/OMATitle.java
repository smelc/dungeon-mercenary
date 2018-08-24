package com.hgames.core.title;

import java.util.Collection;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.ui.OryxTheme;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * The implementation of {@link HTitle} for "One Man Army: Unius Exercitus"
 * 
 * @author smelC
 */
public class OMATitle extends SkeletalHTitle<OMATitle.OneManArmyLevelIdentifier> {

	private final List<OneManArmyLevelIdentifier> allLevelIDs;

	/**
	 * A fresh instance
	 */
	public OMATitle() {
		final OneManArmyLevelIdentifier[] values = OneManArmyLevelIdentifier.values();
		this.allLevelIDs = Lists.<OneManArmyLevelIdentifier>newArrayListWithExpectedSize(values.length);
		for (OneManArmyLevelIdentifier value : values)
			this.allLevelIDs.add(value);
	}

	@Override
	public String achievementToGameJoltTrophyID(Achievement a) {
		return null;
	}

	@Override
	public void addConnections(OneManArmyLevelIdentifier levelID, boolean before, Collection<OneManArmyLevelIdentifier> acc,
			boolean after) {
		/* Nothing to do, levels are not connected */
	}

	@Override
	public boolean areConnected(OneManArmyLevelIdentifier levelID1, OneManArmyLevelIdentifier levelID2) {
		return false;
	}

	@Override
	public boolean destroyFallingFrom(OneManArmyLevelIdentifier levelID) {
		return true;
	}

	@Override
	public boolean exists(OneManArmyLevelIdentifier levelID) {
		return true;
	}

	@Override
	public boolean fallIntoTheAbyss(OneManArmyLevelIdentifier levelID) {
		/* Because levels are disconnected */
		return true;
	}

	@Override
	public String getAcronym() {
		return "oma";
	}

	@Override
	public List<OneManArmyLevelIdentifier> getAllLevelIDs() {
		return allLevelIDs;
	}

	@Override
	public TitleKind getKind() {
		return TitleKind.OMA;
	}

	@Override
	public String getKongregateStatName(Achievement a) {
		return null;
	}

	@Override
	public String getName() {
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
	 * Level identifiers for One Man Army
	 * 
	 * @author smelC
	 */
	public static enum OneManArmyLevelIdentifier implements ILevelIdentifier {
		// Do not rename me, names are used in i18n
		FINAL_DUNGEON, GNOLLS_DUNGEON, GOBLIN_DUNGEON, GOBLIN_ORCS_DUNGEON, OGRES_DUNGEON, RATS_DUNGEON, TROLLS_DUNGEON,;

		/**
		 * @return The next more difficult level or this itself if the most difficult
		 */
		public OneManArmyLevelIdentifier getMoreDifficult() {
			switch (this) {
			case FINAL_DUNGEON:
				return FINAL_DUNGEON;
			case GNOLLS_DUNGEON:
				return GOBLIN_ORCS_DUNGEON;
			case GOBLIN_DUNGEON:
				return GOBLIN_ORCS_DUNGEON;
			case GOBLIN_ORCS_DUNGEON:
				return OGRES_DUNGEON;
			case OGRES_DUNGEON:
				return TROLLS_DUNGEON;
			case RATS_DUNGEON:
				return GOBLIN_DUNGEON;
			case TROLLS_DUNGEON:
				return FINAL_DUNGEON;
			}
			throw Utils.newUnmatchedISE(this);
		}

	}

}
