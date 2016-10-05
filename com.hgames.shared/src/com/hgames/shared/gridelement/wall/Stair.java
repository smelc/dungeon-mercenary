package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell.Wall;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;

/**
 * @author smelC
 */
public final class Stair extends Wall {

	private final StairKind stairKind;

	private static final long serialVersionUID = 2876375429401170211L;

	public Stair(StairKind stairKind) {
		this.stairKind = stairKind;
	}

	public StairKind getStairKind() {
		return stairKind;
	}

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.ITEM;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

	@Override
	public IColorProvider getFGColorProvider(Item phantom) {
		return this;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.STAIR;
	}

	@Override
	public char getSymbol() {
		switch (stairKind) {
		case DOWN:
			return Constants.STAIR_DOWN;
		case ARCH:
			return Constants.ARCH;
		case ESCAPE:
			return Constants.ESCAPE;
		case UP:
			return Constants.STAIR_UP;
		}
		throw Utils.newUnmatchedISE(stairKind);
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
		return getSymbol();
	}

	@Override
	public final Wall.WallKind getWallKind() {
		return Wall.WallKind.STAIR;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public AllTerrainKind getTerrainKind() {
		switch (stairKind) {
		case ARCH:
		case UP:
			return AllTerrainKind.STAIR_UP;
		case DOWN:
		case ESCAPE:
			return AllTerrainKind.STAIR_DOWN;
		}
		throw Utils.newUnmatchedISE(stairKind);
	}

	public enum StairKind {
		ARCH, DOWN, UP, ESCAPE
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

}
