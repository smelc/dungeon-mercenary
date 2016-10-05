package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.IGuardable;

/**
 * @author smelC
 */
public final class Altar extends IMapCell.Wall {

	protected boolean active = true;

	public final AltarKind ak;

	private static final long serialVersionUID = 2061821055473517309L;

	/**
	 * An active altar.
	 * 
	 * @param ak
	 */
	public Altar(AltarKind ak) {
		this.active = true;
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
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.ALTAR;
	}

	@Override
	public IColorProvider toIColorProvider() {
		return this;
	}

	@Override
	public IColorProvider getFGColorProvider(Item phantom) {
		return toIColorProvider();
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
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
	public AllTerrainKind getTerrainKind() {
		return AllTerrainKind.ALTAR;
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
				return new IColor.Impl(136, 44, 113);
			// case PEACE:
			// return IColor.Impl.WHITE;
			case WAR:
				return IColor.Impl.RED;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
