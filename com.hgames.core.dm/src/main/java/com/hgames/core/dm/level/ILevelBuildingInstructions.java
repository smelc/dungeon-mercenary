package com.hgames.core.dm.level;

import java.util.List;
import java.util.Map;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.wall.ForgeKind;
import com.hgames.core.dm.gridelement.wall.Altar.AltarKind;
import com.hgames.core.dm.level.IQuest.QuestKind;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.core.dm.monster.MKind;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface ILevelBuildingInstructions {

	public RawMap getRawMap();

	public int getWidth();

	public int getHeight();

	/** @return null if altars must be auto generated */
	public Map<Coord, AltarKind> getAltars();

	/** @return null if monsters must be auto generated */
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

		public boolean accepts(QuestKind qk) {
			switch (qk) {
			case ABANDONED_THRONE_ROOM:
			case CEMETERY:
			case FIRECAMP:
			case GOBLIN_KING:
			case GOBLIN_QUEEN:
				switch (this) {
				case DRAGONS_DEN:
				case GOBLIN_BRIDGE:
				case MASTER_OFFICE:
				case UNKNOWN_HANDWRITTEN:
					return false;
				case GENERATED:
					return true;
				}
				throw Utils.newUnmatchedISE(this);
			}
			throw Utils.newUnmatchedISE(qk);
		}
	}

	/**
	 * @author smelC
	 */
	public abstract class Skeleton implements ILevelBuildingInstructions {

		@Override
		public final int getWidth() {
			final RawMap rawMap = getRawMap();
			return rawMap.rawMap.length;
		}

		@Override
		public final int getHeight() {
			final RawMap rawMap = getRawMap();
			final int width = rawMap.rawMap.length;
			return width == 0 ? 0 : rawMap.rawMap[0].length;
		}

	}

}
