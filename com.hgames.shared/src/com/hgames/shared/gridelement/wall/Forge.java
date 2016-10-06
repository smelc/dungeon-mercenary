package com.hgames.shared.gridelement.wall;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;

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
	 */
	public Forge(ForgeKind fk) {
		this.fk = fk;
		this.meltingCharges = fk.getMeltingCharges();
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
	public IFGColorProvider getFGColorProvider(Item phantom) {
		return this;
	}

	@Override
	public char toDraw(IGridConfiguration gc, Item phantom) {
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

}
