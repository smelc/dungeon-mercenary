package com.hgames.core.gridelement.wall;

import com.hgames.core.Global;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.monster.IGuardable;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.DungeonSymbol;

/**
 * @author smelC
 */
public final class VanillaWall extends IMapCell.Wall {

	protected int bloodSpatter = 0;
	protected int foregroundColor;
	private int wallNeighborsBits = -1;

	private static final long serialVersionUID = -2738408100720934907L;

	/**
	 * @param foregroundColor
	 *            An index valid with
	 *            {@link ILevelColors#getWalls(com.hgames.core.level.colors.ILevelColors.Layer)}
	 *            when given FG. 0 is always valid.
	 */
	public VanillaWall(int foregroundColor) {
		this.foregroundColor = foregroundColor;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public FGColorProviderKind getFGColorProviderKind() {
		return bloodSpatter == 0 ? FGColorProviderKind.VANILLA_WALL : FGColorProviderKind.BLOOD_SPATTER;
	}

	public int getForegroundColor() {
		return foregroundColor;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return null;
	}

	@Override
	public char getSymbol() {
		return Constants.WALL;
	}

	@Override
	public int getWallNeighborsBits() {
		return wallNeighborsBits;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		stack.push(getWallTile());
		stack.pushBloodSpatter(bloodSpatter);
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.VANILLA;
	}

	@Override
	public void increaseBloodSpatter() {
		bloodSpatter = increaseBloodSpatter0(bloodSpatter);
	}

	public void setForegroundColor(int colorIdx) {
		this.foregroundColor = colorIdx;
	}

	public void setWallNeighborsBits(int bits) {
		this.wallNeighborsBits = bits;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		if (bloodSpatter == 0) {
			return this;
		} else {
			final IBloodSpatterColorProvider bscp = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
			bscp.setSource(FGColorProviderKind.VANILLA_WALL, this);
			return bscp;
		}
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	protected boolean canBeOmittedFromSave() {
		return bloodSpatter == 0;
	}

	private Tile getWallTile() {
		switch (wallNeighborsBits) {
		case 1:
			return Tile.WALL_BORDER_SOUTH_EAST_WEST;
		case 2:
			return Tile.WALL_BORDER_NORTH_EAST_WEST;
		case 3:
			return Tile.WALL_BORDER_EAST_WEST;
		case 4:
			return Tile.WALL_BORDER_SOUTH_EAST;
		case 21:
			return Tile.WALL_BORDER_SOUTH_NORTHWEST_EAST;
		case 41:
			return Tile.WALL_BORDER_SOUTH_NORTHEAST_WEST;
		case 70:
			return Tile.WALL_BORDER_NORTH_SOUTHWEST_EAST;
		case 87:
			return Tile.WALL_BORDER_EAST_WEST;
		case 95:
			return Tile.WALL_BORDER_NORTHEAST_SOUTHWEST_WEST;
		case 171:
			return Tile.WALL_BORDER_EAST_WEST;
		case 255:
			return Tile.BOULDER;
		default:
			Global.errLog(Tags.RENDER, "Unexpected value of wall neighbors bits: " + wallNeighborsBits);
			return Tile.BOULDER;
		}
	}
}
