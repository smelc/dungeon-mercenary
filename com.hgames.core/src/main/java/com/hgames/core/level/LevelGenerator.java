package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.squidmath.IRNG;

/**
 * How to build a {@link Level} according to its depth. Starting depth is
 * {@link Level#STARTING_DEPTH}.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public interface LevelGenerator<T> extends Serializable {

	public void reinit(ITextMapsInAssetsLoader textMaploader, IRNG stable);

	/** A debug-only method */
	public boolean isInitialized();

	public ILevelBuildingInstructions getBuildingInstructions(HPool pool, int depth) throws UnbuildableLevel;

	/**
	 * @param depth
	 * @return The configuration of a grid at {@code depth}.
	 */
	public IGridConfiguration getGridConfig(int depth);

	/**
	 * @param depth
	 * @return The colors for a level at {@code depth}.
	 */
	public LevelColorsBuilder getGridColors(int depth);

	/**
	 * @param depth
	 * @return How to generate monsters
	 */
	public HMonstersGenerator getMonsterGenerator();

	/**
	 * @param depth
	 * @return How to generate items in a level at {@code depth}. {@code depth} may
	 *         be ignored (global generator).
	 */
	public IItemGenerator getItemGenerator(int depth);

	/**
	 * @return A number between {@code 0} (inclusive) and {@code 1} (inclusive),
	 *         indicating the ratio of torches to put. The number of torches will be
	 *         the number of walls adjacent to a walkable cell, times this number.
	 */
	public double getTorchDistribution(int depth);

	/**
	 * @return The distance to which the torches' light go.
	 */
	public double getTorchesRadius();

	/**
	 * @return The approximate desired number of monsters at {@code depth}.
	 */
	public int getNumberOfMonsters(int depth);

	public int getNumberOfChests(int depth);

	/**
	 * @param depth
	 * @return The number of corpses initially buried in
	 *         {@link com.hgames.core.gridelement.IMapCell.Floor} 's "below"
	 *         location.
	 */
	public int getNumberOfCorpses(int depth);

	/**
	 * @param depth
	 * @return The number of closed doors
	 */
	public int getNumberOfClosedDoors(int depth);

	public int getNumberOfBarrelsSpots(int depth);

	public /* @Nullable */ EnumMultiset<PoisonousAreaKind> getPoisonedAreas(int depth);

	public int getSizeOfPoisonousArea(int depth);

	public BarrelKind getBarrelKind();

	/**
	 * @return For every altar kind, the number of altars of this kind that must be
	 *         generated. Or null.
	 */
	public /* @Nullable */ EnumMultiset<Altar.AltarKind> getAltars();

	public EnumMap<ForgeKind, Integer> getForges(int depth);

	public List<Statue> getStableStatues(int depth);

	/**
	 * @param depth
	 * @param mk
	 * @return {@code true} if {@code mk} is considered dangerous at depth
	 *         {@code depth}. In this case, it is placed on an optional path, with a
	 *         reward.
	 */
	public boolean isDangerous(int depth, MKind mk);

	public IQuestGenerator getQuestGenerator();

	/**
	 * @param depth
	 * @return A freshly brewed list, or null
	 */
	public /* @Nullable */ ArrayList<SpecialRoomCreator<T>> getSpecialRoomCreators(int depth);

}
