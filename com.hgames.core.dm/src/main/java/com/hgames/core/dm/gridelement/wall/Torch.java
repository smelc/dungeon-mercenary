package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell.Wall;
import com.hgames.core.dm.monster.IGuardable;

/**
 * @author smelC
 */
public final class Torch extends Wall {

	protected boolean isLit;

	private static final long serialVersionUID = 8821674550902984235L;

	public Torch(boolean isLit) {
		this.isLit = isLit;
	}

	/**
	 * @return Whether {@code this} is lit.
	 */
	public boolean isLit() {
		return isLit;
	}

	public void setLit(boolean b) {
		isLit = b;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.TORCH;
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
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
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return cdc.config.getWall();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.TORCH;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	@Override
	public RawMapSymbol toRawMapSymbol() {
		return RawMapSymbol.WALL;
	}
}
