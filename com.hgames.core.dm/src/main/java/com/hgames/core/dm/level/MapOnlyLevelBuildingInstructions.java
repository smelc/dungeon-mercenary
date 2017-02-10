package com.hgames.core.dm.level;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.hgames.core.dm.gridelement.wall.ForgeKind;
import com.hgames.core.dm.gridelement.wall.Altar.AltarKind;
import com.hgames.core.dm.level.MapGenerator.RawMap;
import com.hgames.core.dm.monster.MKind;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class MapOnlyLevelBuildingInstructions extends ILevelBuildingInstructions.Skeleton {

	protected final RawMap rawMap;

	public MapOnlyLevelBuildingInstructions(RawMap rawMap) {
		this.rawMap = rawMap;
	}

	@Override
	public RawMap getRawMap() {
		return rawMap;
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
		/* Nothing to do */
	}

	@Override
	public boolean isDisposed() {
		return false;
	}
}
