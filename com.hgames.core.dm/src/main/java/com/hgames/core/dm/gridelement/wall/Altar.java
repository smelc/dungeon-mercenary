package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.monster.IGuardable;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * @author smelC
 */
public final class Altar extends IMapCell.Wall {

	protected boolean active = true;

	public final AltarKind ak;

	private static final long serialVersionUID = 2061821055473517309L;

	public Altar(AltarKind ak, boolean active) {
		this.active = active;
		this.ak = ak;
	}

	public boolean isActive() {
		return active;
	}

	/**
	 * This method should only be called by {@link Level#deactivateAltar}.
	 */
	public void deactivate() {
		if (!this.active)
			Global.errLog(Tags.GAME, "Deactivating an already inactive altar: " + this);
		this.active = false;
	}

	@Override
	public final char getSymbol() {
		return Constants.ALTAR;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ALTAR;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ALTAR;
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.ALTAR;
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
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

	@Override
	public String toString() {
		return ak + " altar: " + (active ? "active" : "inactive");
	}

	/**
	 * @author smelC
	 */
	public static enum AltarKind {
		CHAOS, /* PEACE, */ WAR;

		public IColor toColor() {
			switch (this) {
			case CHAOS:
				/* Purple */
				return new ImmutableIColor(136, 44, 113);
			// case PEACE:
			// return IColor.Impl.WHITE;
			case WAR:
				return Colors.RED;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
