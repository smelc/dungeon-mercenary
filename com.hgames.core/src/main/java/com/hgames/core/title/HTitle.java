package com.hgames.core.title;

import com.hgames.core.achievements.Achievement;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.ui.OryxTheme;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.Title;

/**
 * @author smelC
 * 
 * @param <I>
 */
public interface HTitle<I extends ILevelIdentifier> extends Title<I> {

	/** @return The achievement's ID or null if not supported */
	public /* @Nullable */ String achievementToGameJoltTrophyID(Achievement a);

	/** @return Whether to destroy something falling from {@code levelID} */
	public boolean destroyFallingFrom(I levelID);

	/** @return Whether falling this level makes you fall into the abyss and die */
	public boolean fallIntoTheAbyss(I levelID);

	/**
	 * It's unlikely that new callers should be added
	 * 
	 * @return The level to use when starting a game. */
	public I getFirstLevel();

	public Foundry getFoundry();

	public HMonstersFactory getHatchery();

	public TitleKind getKind();

	public /* @Nullable */ String getKongregateStatName(Achievement a);

	public OryxTheme getOryxTheme();

	public boolean hasGameJoltAchievements();

	public boolean hasKongregateAchievements();

	public boolean showItemCharacter();

	public boolean showsInfoPanel();

	public boolean showsInventoryBar();

	public boolean showsPermanentInventoryPanel();

	public boolean stackItemsInInventoryBar();

	public boolean supportsAchievement(Achievement a);

	public boolean supportsHelp();

	/**
	 * Inverse of {@link #achievementToGameJoltTrophyID(Achievement)}
	 * 
	 * @return The achievement's ID or null if not supported
	 */
	public /* @Nullable */ Achievement trophyIDToGameJoltAchievement(String s);

	public boolean useBriefMessages();

	/** @return Whether items can rust */
	public boolean useRust();

	boolean useClasses();

	boolean useSpecialAttacks();

	boolean useVerticalStatusPanel();

	boolean useWorldMap();
}
