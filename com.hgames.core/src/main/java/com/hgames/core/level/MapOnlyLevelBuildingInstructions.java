package com.hgames.core.level;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.monster.MKind;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class MapOnlyLevelBuildingInstructions extends ILevelBuildingInstructions.Skeleton {

	protected List<IAnimate> monsters;
	protected DungeonPrepper rawMap;

	/**
	 * @param monsters
	 *            The list of monsters. Not copied.
	 */
	public MapOnlyLevelBuildingInstructions(List<IAnimate> monsters) {
		this.monsters = monsters;
	}

	public void setDungeonPrepper(DungeonPrepper dc) {
		if (rawMap != null)
			Global.errLog(Tags.GENERATION, DungeonPrepper.class.getSimpleName() + " was set already");
		this.rawMap = dc;
	}

	@Override
	public DungeonPrepper getDungeonPrepper() {
		return rawMap;
	}

	@Override
	public List<IAnimate> getMonsters() {
		return monsters;
	}

	@Override
	public Map<Coord, AltarKind> getAltars() {
		return null;
	}

	@Override
	public Map<Coord, MKind> getAnimates() {
		return null;
	}

	@Override
	public Map<Coord, BarrelKind> getBarrels() {
		return null;
	}

	@Override
	public List<Coord> getBenchs() {
		/* Never auto generated */
		return Collections.emptyList();
	}

	@Override
	public List<Coord> getBookshelfs() {
		/* Never auto generated */
		return Collections.emptyList();
	}

	@Override
	public List<Coord> getChests(boolean openedOrClosed) {
		return null;
	}

	@Override
	public List<Coord> getGravas() {
		return Collections.emptyList();
	}

	@Override
	public Map<Coord, ForgeKind> getForges() {
		return null;
	}

	@Override
	public List<Coord> getTombs() {
		return null;
	}

	@Override
	public List<Coord> getTorches() {
		return null;
	}

	@Override
	public LevelKind getLevelKind() {
		return LevelKind.GENERATED;
	}

	@Override
	public void dispose() {
		monsters = null;
		if (rawMap != null) {
			/*
			 * Required, because DungeonGenerator isn't Serializable and DungeonPrepper is
			 * kept within Level
			 */
			rawMap.freeDungeonGenerator();
			rawMap = null;
		}
	}

	@Override
	public boolean isDisposed() {
		return monsters == null;
	}
}
