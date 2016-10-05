package com.hgames.shared.gridelement.wall;

import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell.Wall;
import com.hgames.shared.gridelement.IMapCell.Wall.WallKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;

/**
 * @author smelC
 */
public class Torch extends Wall {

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
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.TORCH;
	}

	@Override
	public IColorProvider toIColorProvider() {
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
		return toIColorProvider();
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
		return gc.getWall();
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
	public AllTerrainKind getTerrainKind() {
		return AllTerrainKind.WALL;
	}

}
