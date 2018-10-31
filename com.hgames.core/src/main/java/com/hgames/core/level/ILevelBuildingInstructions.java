package com.hgames.core.level;

import java.util.List;
import java.util.Map;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.item.Item;
import com.hgames.core.monster.MKind;

import squidpony.squidmath.Coord;

/**
 * Recent terrain additions (poisonous areas, statues) haven't been integrated
 * in this interface. For those {@link Level} relies
 * on {@link LevelKind#acceptsQuests()} instead.
 * 
 * @author smelC
 */
public interface ILevelBuildingInstructions {

	/** @return The monsters to put or null if determined differently. */
	public /* @Nullable */ List<IAnimate> getMonsters();

	public DungeonPrepper getDungeonPrepper();

	public int getWidth();

	public int getHeight();

	/** @return null if altars must be auto generated */
	public Map<Coord, AltarKind> getAltars();

	/** @return null if monsters must be generated in another manner. */
	public Map<Coord, MKind> getAnimates();

	/** @return null if benchs must be auto generated */
	public List<Coord> getBenchs();

	/** @return null if bookshelfs must be auto generated */
	public List<Coord> getBookshelfs();

	/** @return null for both Boolean if chests must be auto generated */
	public List<Coord> getChests(boolean openedOrClosed);

	/** @return null if barrels must be auto generated */
	public Map<Coord, BarrelKind> getBarrels();

	/** @return null if forges must be auto generated */
	public Map<Coord, ForgeKind> getForges();

	/** @return The items to put randomly in the level */
	public List<Item> getItems();

	/** @return null if tombs should be auto generated */
	public List<Coord> getTombs();

	/**
	 * @return The gravas to generate. Should not be null (auto generation isn't
	 *         supported).
	 */
	public List<Coord> getGravas();

	/** @return null if torches should be auto generated */
	public /* @Nullable */ List<Coord> getTorches();

	public LevelKind getLevelKind();

	public void dispose();

	public boolean isDisposed();

	/**
	 * @author smelC
	 */
	public static enum LevelKind {
		GENERATED, UNKNOWN_HANDWRITTEN, GOBLIN_BRIDGE, MASTER_OFFICE, DRAGONS_DEN;

		/**
		 * @return Whether this level accepts quests, but also altars, forges, etc.
		 *         Everything fancy.
		 */
		public boolean acceptsQuests() {
			switch (this) {
			case GENERATED:
				/* Put quests in generated levels */
				return true;
			case DRAGONS_DEN:
			case GOBLIN_BRIDGE:
			case MASTER_OFFICE:
			case UNKNOWN_HANDWRITTEN:
				/* Don't put quests in manual levels */
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public abstract class Skeleton implements ILevelBuildingInstructions {

		@Override
		public final int getWidth() {
			final DungeonPrepper rawMap = getDungeonPrepper();
			return rawMap.getDungeon().getWidth();
		}

		@Override
		public final int getHeight() {
			final DungeonPrepper rawMap = getDungeonPrepper();
			return rawMap.getDungeon().getHeight();
		}

	}

}
