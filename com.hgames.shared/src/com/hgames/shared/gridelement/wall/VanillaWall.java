package com.hgames.shared.gridelement.wall;

import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;

/**
 * @author smelC
 */
public final class VanillaWall extends IMapCell.Wall {

	protected int foregroundColor;
	protected int bloodSpatter = 0;

	private static final long serialVersionUID = -2738408100720934907L;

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
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.VANILLA_WALL;
	}

	@Override
	public Object toIColorProvider() {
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
	public IColorProvider getFGColorProvider(Item phantom) {
		return this;
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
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
	public AllTerrainKind getTerrainKind() {
		return AllTerrainKind.WALL;
	}

	@Override
	protected boolean isVanilla() {
		return bloodSpatter == 0;
	}
}
