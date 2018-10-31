package com.hgames.core.level;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.hgames.core.game.Game.UnbuildableLevel;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.gridelement.floor.TrapKind;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.level.colors.LevelColorsBuilder;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.pool.HPool;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * How to build a {@link Level} according to its depth.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public interface LevelGenerator<I extends ILevelIdentifier, T> extends Serializable {

	/**
	 * @return For every altar kind, the number of altars of this kind that must be
	 *         generated. Or null.
	 */
	public /* @Nullable */ EnumMultiset<Altar.AltarKind> getAltars(IRNG stable);

	public ILevelBuildingInstructions getBuildingInstructions(HPool pool, IRNG stable, I depth) throws UnbuildableLevel;

	/**
	 * @return The item to put in monsters (that get dropped when killed) at depth
	 *         {@code I} or null. If the monsters cannot be placed the items are put
	 *         randomly in the level.
	 */
	public /*@Nullable*/ List<Item> getDrops(IRNG stable, I depth);

	/** @return The forges to put, or null */
	public EnumMap<ForgeKind, Integer> getForges(IRNG stable, I depth);

	/**
	 * @param depth
	 * @return The colors for a level at {@code depth}.
	 */
	public LevelColorsBuilder getGridColors(I depth);

	/**
	 * @param depth
	 * @return The configuration of a grid at {@code depth}.
	 */
	public IGridConfiguration getGridConfig(I depth);

	/**
	 * @param depth
	 * @return How to generate items in a level at {@code depth}. {@code depth} may
	 *         be ignored (global generator).
	 */
	public IItemGenerator<I> getItemGenerator(I depth);

	/**
	 * @param depth
	 * @return How to generate monsters
	 */
	public HMonstersGenerator<I> getMonsterGenerator();

	public BarrelKind getNextBarrelKind(IRNG stable);

	public int getNumberOfBarrelsSpots(IRNG stable, I depth);

	public int getNumberOfChests(IRNG stable, I depth);

	/**
	 * @param depth
	 * @return The number of closed doors
	 */
	public int getNumberOfClosedDoors(IRNG stable, I depth);

	/**
	 * @param depth
	 * @return The number of corpses initially buried in
	 *         {@link com.hgames.core.gridelement.IMapCell.Floor} 's "below"
	 *         location.
	 */
	public int getNumberOfCorpses(IRNG stable, I depth);

	/** @return The approximate desired number of monsters at {@code depth}. */
	public int getNumberOfMonsters(IRNG stable, I depth);

	/** @return The quests generator to use */
	public IQuestGenerator<I> getQuestGenerator();

	public int getSizeOfPoisonousArea(IRNG stable, I depth);

	/**
	 * @param depth
	 * @return A freshly brewed list, or null
	 */
	public /* @Nullable */ ArrayList<SpecialRoomCreator<I, T>> getSpecialRoomCreators(IRNG stable, I depth);

	public List<Statue> getStableStatues(IRNG stable, I depth);

	/**
	 * @return A number between {@code 0} (inclusive) and {@code 1} (inclusive),
	 *         indicating the ratio of torches to put. The number of torches will be
	 *         the number of walls adjacent to a walkable cell, times this number.
	 */
	public double getTorchDistribution(I depth);

	/**
	 * @return The distance to which the torches' light go.
	 */
	public double getTorchesRadius();

	/**
	 * @return The probability against which a floor or wall is tainted (0 is rolled
	 *         against this value, if the value is > 0).
	 */
	public int getTaintingProbability(I depth);

	public /*@Nullable*/ EnumMultiset<TrapKind> getTraps(IRNG stable, I depth);

	/**
	 * @param depth
	 * @return The probability (on 100) of a trap being initially revealed
	 */
	public int getTrapKnowledgeProbability(I depth);

	/**
	 * @param depth
	 * @param mk
	 * @return {@code true} if {@code mk} is considered dangerous at depth
	 *         {@code depth}. In this case, it is placed on an optional path, with a
	 *         reward.
	 */
	public boolean isDangerous(I depth, MKind mk);

	/** A debug-only method */
	public boolean isInitialized();

	/**
	 * @return Whether this generator should be saved or recreated upon resuming a
	 *         game.
	 */
	public boolean isSaved();

	public void reinit(HTitle<I> title, ITextMapsInAssetsLoader textMaploader);

}
