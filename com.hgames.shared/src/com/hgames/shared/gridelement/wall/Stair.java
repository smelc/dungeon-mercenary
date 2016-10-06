package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IFGColorProvider;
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
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ITEM;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public IFGColorProvider getFGColorProvider(Item phantom) {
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
