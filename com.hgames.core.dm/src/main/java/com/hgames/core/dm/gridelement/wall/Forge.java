package com.hgames.core.dm.gridelement.wall;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.core.dm.gridelement.CellDrawingConfiguration;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.monster.IGuardable;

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
		this.meltingCharges = nbCharges == null ? fk.getMeltingCharges() : nbCharges;
	}

	public ForgeKind getForgeKind() {
		return fk;
	}

	public int getMeltingCharges() {
		return meltingCharges;
	}

	public void consumeOneMeltingCharge() {
		if (0 < meltingCharges)
			meltingCharges--;
		else
			Global.log(Tags.GAME, "Trying to consume a melting charge of a depleted forge", true);
	}

	@Override
	public final char getSymbol() {
		return Constants.FORGE;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.FORGE;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.FORGE;
	}

	@Override
	public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
		return this;
	}

	@Override
	public char toDraw(CellDrawingConfiguration cdc) {
		return getSymbol();
	}

	@Override
	public Wall.WallKind getWallKind() {
		return Wall.WallKind.FORGE;
	}

	@Override
	public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
		return null;
	}

	@Override
	public Object toFGColorProvider() {
		return this;
	}

	@Override
	public IGuardable getGuardable() {
		return null;
	}

	@Override
	public void increaseBloodSpatter() {
		/* Nothing tod */
	}

	@Override
	public RawMapSymbol toRawMapSymbol() {
		return RawMapSymbol.WALL;
	}

}
