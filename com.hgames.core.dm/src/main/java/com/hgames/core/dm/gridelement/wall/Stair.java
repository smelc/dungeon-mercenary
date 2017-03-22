package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell.Wall;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.monster.IGuardable;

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
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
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
	public char toDraw(CellDrawingConfiguration cdc) {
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

	/**
	 * @author smelC
	 */
	public enum StairKind {
		ARCH, DOWN, UP, ESCAPE;

		public static StairKind of(boolean upOrDown, int depth) {
			if (upOrDown)
				return depth == Level.STARTING_DEPTH ? ARCH : UP;
			else
				return depth == Level.MAX_DEPTH - 1 ? ESCAPE : DOWN;
		}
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
		switch (stairKind) {
		case ARCH:
		case UP:
			return RawMapSymbol.STAIR_UP;
		case DOWN:
		case ESCAPE:
			return RawMapSymbol.STAIR_DOWN;
		}
		throw Utils.newUnmatchedISE(stairKind);
	}

}
