package com.hgames.core.gridelement.wall;

import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.monster.IGuardable;
import com.hgames.rhogue.generation.map.DungeonSymbol;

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
	 *            {@link ILevelColors#getWalls(com.hgames.core.level.colors.ILevelColors.Layer)}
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
		bloodSpatter = increaseBloodSpatter0(bloodSpatter);
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

	@Override
	protected boolean canBeOmittedFromSave() {
		return bloodSpatter == 0;
	}
}
