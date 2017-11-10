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
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class MapOnlyLevelBuildingInstructions extends ILevelBuildingInstructions.Skeleton {

	protected List<IAnimate> monsters;
	protected DungeonContainer rawMap;
	protected Map<IAnimate, Zone> placement;

	public MapOnlyLevelBuildingInstructions(List<IAnimate> monsters) {
		this.monsters = monsters;
	}

	public void setDungeon(DungeonContainer dc) {
		if (rawMap != null)
			Global.errLog(Tags.GENERATION, DungeonContainer.class.getSimpleName() + " was set already");
		this.rawMap = dc;
	}

	public void addPlacementInstruction(Map<IAnimate, Zone> map) {
		if (this.placement != null)
			Global.errLog(Tags.GENERATION, "Instructions for placing monsters are specified twice");
		this.placement = map;
	}

	@Override
	public DungeonContainer getRawMap() {
		return rawMap;
	}

	@Override
	public List<IAnimate> getMonsters() {
		return monsters;
	}

	@Override
	public /* @Nullable */ Zone getPlacingZone(IAnimate animate) {
		return placement == null ? null : placement.get(animate);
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
		rawMap = null;
		placement = null;
	}

	@Override
	public boolean isDisposed() {
		return monsters == null;
	}
}
