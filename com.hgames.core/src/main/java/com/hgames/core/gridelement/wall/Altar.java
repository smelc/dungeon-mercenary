package com.hgames.core.gridelement.wall;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.level.Level;
import com.hgames.core.monster.IGuardable;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

/**
 * @author smelC
 */
public final class Altar extends IMapCell.Wall {

	public final AltarKind ak;

	protected boolean active = true;

	private static final long serialVersionUID = 2061821055473517309L;

	public Altar(AltarKind ak, boolean active) {
		this.active = active;
		this.ak = ak;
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
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ALTAR;
	}

	@Override
	public /* @Nullable */ IGuardable getGuardable() {
		return null;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ALTAR;
	}

	@Override
	public final char getSymbol() {
		return Constants.ALTAR;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) stack.push(Tile.VANILLA_WALL, false);
		stack.push(Tile.ALTAR, active && cdc.awareImmobileAffected());
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.ALTAR;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing to do */
	}

	public boolean isActive() {
		return active;
	}

	@Override
	public TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return this;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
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
