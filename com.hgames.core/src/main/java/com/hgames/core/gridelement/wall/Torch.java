package com.hgames.core.gridelement.wall;

import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.monster.IGuardable;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

/**
 * @author smelC
 */
public final class Torch extends Wall {

	protected boolean isLit;

	private static final long serialVersionUID = 8821674550902984235L;

	public Torch(boolean isLit) {
		this.isLit = isLit;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.TORCH;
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
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.TORCH;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	/**
	 * @return Whether {@code this} is lit.
	 */
	public boolean isLit() {
		return isLit;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) {
			stack.push(getWallTile(), false);
			stack.push(Tile.TORCH, false);
		}
	}

	public void setLit(boolean b) {
		isLit = b;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return cdc.config.getWall();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}
}
