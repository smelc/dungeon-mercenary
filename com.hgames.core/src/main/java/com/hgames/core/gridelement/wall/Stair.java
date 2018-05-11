package com.hgames.core.gridelement.wall;

import com.hgames.core.Utils;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell.Wall;
import com.hgames.core.level.Level;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.generation.map.DungeonSymbol;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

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

		public static <I extends ILevelIdentifier> StairKind of(HTitle<I> title, boolean upOrDown, I depth_) {
			switch (title.getKind()) {
			case DM:
				final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
				if (upOrDown)
					return depth == Level.STARTING_DEPTH ? ARCH : UP;
				else
					return depth == Level.MAX_DEPTH - 1 ? ESCAPE : DOWN;
			}
			throw Utils.newUnmatchedTitle(title);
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
	public DungeonSymbol toRawMapSymbol() {
		switch (stairKind) {
		case ARCH:
		case UP:
			return DungeonSymbol.STAIR_UP;
		case DOWN:
		case ESCAPE:
			return DungeonSymbol.STAIR_DOWN;
		}
		throw Utils.newUnmatchedISE(stairKind);
	}

}
