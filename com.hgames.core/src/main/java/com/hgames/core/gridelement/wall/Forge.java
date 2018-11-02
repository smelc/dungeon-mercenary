package com.hgames.core.gridelement.wall;

import com.hgames.core.Global;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.CellDrawingConfiguration;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.monster.IGuardable;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

/**
 * @author smelC
 */
public final class Forge extends IMapCell.Wall {

	protected final ForgeKind fk;

	protected int meltingCharges;

	private static final long serialVersionUID = 3053582455031394178L;

	/**
	 * A fresh, charged, forge.
	 * 
	 * @param fk
	 * @param nbCharges
	 *            The number of charges, or null to use {@code fk}.
	 */
	public Forge(ForgeKind fk, /* @Nullable */ Integer nbCharges) {
		this.fk = fk;
		this.meltingCharges = nbCharges == null ? fk.getMeltingCharges() : nbCharges.intValue();
	}

	public void consumeOneMeltingCharge() {
		if (0 < meltingCharges)
			meltingCharges--;
		else
			Global.log(Tags.GAME, "Trying to consume a melting charge of a depleted forge", true);
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return toFGColorProvider();
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.FORGE;
	}

	public ForgeKind getForgeKind() {
		return fk;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	public int getMeltingCharges() {
		return meltingCharges;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.FORGE;
	}

	@Override
	public final char getSymbol() {
		return Constants.FORGE;
	}

	@Override
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
		if (cdc.classic()) stack.push(Tile.VANILLA_WALL, false);
		// (MISSING-TILE) coz the forge isn't shown
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.FORGE;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing tod */
	}

	@Override
	public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public IFGColorProvider toFGColorProvider() {
		return fk;
	}

	@Override
	public DungeonSymbol toRawMapSymbol() {
		return DungeonSymbol.WALL;
	}

}
