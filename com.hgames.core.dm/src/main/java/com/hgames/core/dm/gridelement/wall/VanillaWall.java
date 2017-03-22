package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.ILevelColors;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.monster.IGuardable;

/**
 * @author smelC
 */
public final class VanillaWall extends IMapCell.Wall {

	protected int foregroundColor;
	protected int bloodSpatter = 0;

	private static final long serialVersionUID = -2738408100720934907L;

	/**
	 * @param foregroundColor
	 *            An index valid with
	 *            {@link ILevelColors#getWalls(com.hgames.core.dm.grid.ILevelColors.Layer)}
	 *            when given FG. 0 is always valid.
	 */
	public VanillaWall(int foregroundColor) {
		this.foregroundColor = foregroundColor;
	}

	public int getForegroundColor() {
		return foregroundColor;
	}

	public void setForegroundColor(int colorIdx) {
		this.foregroundColor = colorIdx;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.VANILLA_WALL;
	}

	@Override
	public Object toFGColorProvider() {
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
		return this;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.VANILLA;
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
		if (bloodSpatter < 10)
			bloodSpatter++;
	}

	@Override
	public RawMapSymbol toRawMapSymbol() {
		return RawMapSymbol.WALL;
	}

	@Override
	protected boolean isVanilla() {
		return bloodSpatter == 0;
	}
}
