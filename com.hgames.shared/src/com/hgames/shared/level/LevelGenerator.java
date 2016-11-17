package com.hgames.shared.level;

import java.io.Serializable;
import java.util.EnumMap;

import com.hgames.shared.Game.UnbuildableLevel;
import com.hgames.shared.Global;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.wall.Altar;
import com.hgames.shared.gridelement.wall.ForgeKind;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.level.IQuest.QuestKind;
import com.hgames.shared.monster.IMonsterGenerator;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.persistent.ITextMapInAssetsLoader;
import com.hgames.shared.pool.HPool;

import squidpony.squidmath.RNG;

/**
 * How to build a {@link Level} according to its depth. Starting depth is
 * {@link Level#STARTING_DEPTH}.
 * 
 * @author smelC
 */
public interface LevelGenerator extends Serializable {

	public void reinit(ITextMapInAssetsLoader textMaploader, RNG stable, Global global);

	/** A debug-only method */
	public boolean isInitialized();

	public int getMapSize(HPool pool, int depth, boolean widthOrHeight);

	public ILevelBuildingInstructions getRawMap(HPool pool, RNG stable, int depth) throws UnbuildableLevel;

	/**
	 * @param depth
	 * @return The configuration of a grid at {@code depth}.
	 */
	public IGridConfiguration getGridConfig(int depth);

	/**
	 * @param depth
	 * @return The colors for a level at {@code depth}.
	 */
	public ILevelColors.Builder getGridColors(int depth);

	/**
	 * @param depth
	 * @return How to generate monsters in a level at {@code depth}.
	 */
	public IMonsterGenerator getMonsterGenerator(int depth);

	/**
	 * @param depth
	 * @return How to generate items in a level at {@code depth}.
	 */
	public IItemGenerator getItemGenerator(int depth);

	/**
	 * @return A number between {@code 0} (inclusive) and {@code 1} (inclusive),
	 *         indicating the ratio of torches to put. The number of torches
	 *         will be the number of walls adjacent to a walkable cell, times
	 *         this number.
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
	 *         {@link com.hgames.shared.gridelement.IMapCell.Floor} 's "below"
	 *         location.
	 */
	public int getNumberOfCorpses(int depth);

	/**
	 * @param depth
	 * @return The number of closed doors
	 */
	public int getNumberOfClosedDoors(int depth);

	public int getNumberOfBarrelsSpots(int depth);

	public BarrelKind getBarrelKind();

	/**
	 * @return For every altar kind, the number of altars of this kind that must
	 *         be generated.
	 */
	public EnumMap<Altar.AltarKind, Integer> getAltars();

	public EnumMap<ForgeKind, Integer> getForges(int depth);

	/**
	 * @param depth
	 * @param mk
	 * @return {@code true} if {@code mk} is considered dangerous at depth
	 *         {@code depth}. In this case, it is placed on an optional path,
	 *         with a reward.
	 */
	public boolean isDangerous(int depth, MKind mk);

	/**
	 * @param depth
	 * @return Whether to place a rack of items at the start.
	 */
	public boolean placeStartingRack(int depth);

	public boolean forceOneQuest(int depth, QuestKind qk);

	/**
	 * @param qk
	 * @return The probability of this quest (w.r.t. obtaining 0 on
	 *         {@link RNG#nextInt(int)}. Anything negative for "never".
	 */
	public int questProbability(int depth, QuestKind qk);

	public int numberDoneAlready(QuestKind qk);

	/**
	 * Callback done when {@code qk} was effectively generated.
	 * 
	 * @param qk
	 */
	public void generatedQuestCallback(QuestKind qk);

}
