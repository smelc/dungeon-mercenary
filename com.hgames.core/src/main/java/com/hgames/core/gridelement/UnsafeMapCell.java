package com.hgames.core.gridelement;

import java.util.Collection;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * Methods on {@link IMapCell} that should not make it to {@link IMapCell} and
 * that should not be called too much (prefer deconstructing instances).
 * 
 * @author smelC
 */
public class UnsafeMapCell {

	public static /* @Nullable */ IDoor getDoor(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return null;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return null;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.getDoor();
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static /* @Nullable */ Item getItem(/* @Nullable */ IMapCell mc) {
		if (mc == null) return null;
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return null;
		case FLOOR: return ((IMapCell.Floor) mc).getItem();
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static /* @Nullable */ Trap getTrap(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return null;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return null;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.getTrap();
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static /* @Nullable */ IAnimate getWalker(/* @Nullable */ IMapCell mc) {
		if (mc == null) return null;
		switch (mc.getMapCellKind()) {
		case CHASM: case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			return cof.getWalker();
		case WALL: return null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasBarrel(/* @Nullable */ IMapCell mc) {
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case CHASM: case WALL: return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.hasAttribute(FloorAttribute.BARREL);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasBuried(/* @Nullable */ IMapCell mc) {
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			return floor.getBuried() != null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasDoor(IMapCell mc) {
		return getDoor(mc) != null;
	}

	public static boolean hasItem(/* @Nullable */ IMapCell mc) {
		return getItem(mc) != null;
	}

	public static boolean hasTerrain(/* @Nullable */ IMapCell mc, FloorTerrain.Kind terrain) {
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			final FloorTerrain ft = floor.getLiquidOrPlant();
			return ft != null && ft.kind == terrain;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean hasWalker(IMapCell mc) {
		return getWalker(mc) != null;
	}

	/* If the type of cells is extended, all callers must be checked */
	public static boolean isFloor(/* @Nullable */ IMapCell mc) {
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case FLOOR: return true;
		case CHASM: case WALL: return false;
		default: return false;
		}
	}

	public static boolean isWall(/* @Nullable */ IMapCell mc, WallKind wallk) {
		if (mc == null) return false;
		switch (mc.getMapCellKind()) {
		case CHASM: case FLOOR: return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			return wall.getWallKind().equals(wallk);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean isWall(/* @Nullable */ IMapCell mc, /* @Nullable */ Collection<WallKind> kinds) {
		if (mc == null || kinds == null)
			return false;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			return false;
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) mc;
			return kinds.contains(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	public static boolean noBarrel(Level<?, ?> level, Zone zone) {
		for (Coord c : zone) {
			if (hasBarrel(level.getMapCellAt(c)))
				return false;
		}
		return true;
	}

	public static boolean noItem(Level<?, ?> level, Zone zone) {
		for (Coord c : zone) {
			if (hasItem(level.getMapCellAt(c)))
				return false;
		}
		return true;
	}
}
