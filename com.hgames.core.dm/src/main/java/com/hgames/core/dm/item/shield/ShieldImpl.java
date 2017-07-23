package com.hgames.core.dm.item.shield;

import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;

/**
 * @author smelC
 */
public class ShieldImpl extends Item.SkeletonWithRunics implements Shield {

	protected final ShieldKind shieldKind;

	private static final long serialVersionUID = -5604242722171043515L;

	public ShieldImpl(ShieldKind shieldKind, /* @Nullable */IRunics runics, boolean cursed) {
		super(runics, cursed);
		this.shieldKind = shieldKind;
	}

	@Override
	public char toDraw() {
		return Constants.SHIELD;
	}

	@Override
	public ItemWithRunics addToRunicKindLevel(RunicKind rk, int variation) {
		if (variation == 0)
			return this;
		else
			return new ShieldImpl(shieldKind,
					runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation),
					isCursed);
	}

	@Override
	public final ItemWithRunicKind getIWRKind() {
		return ItemWithRunicKind.SHIELD;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ITEM;
	}

	@Override
	public ShieldKind getShieldKind() {
		return shieldKind;
	}

	@Override
	public int getDefense() {
		return shieldKind.getDefense();
	}

	@Override
	public int getTotalDefense() {
		return Math.max(0, getVanillaLevel() + shieldKind.getDefense());
	}

	@Override
	public boolean isMetallic() {
		return shieldKind.isMetallic();
	}

	@Override
	public boolean canRust() {
		return isMetallic();
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public Shield curse() {
		return isCursed ? this : new ShieldImpl(shieldKind, runics, true);
	}

	@Override
	public Shield deepClone() {
		return new ShieldImpl(shieldKind, runics, isCursed);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((shieldKind == null) ? 0 : shieldKind.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		ShieldImpl other = (ShieldImpl) obj;
		if (shieldKind != other.shieldKind)
			return false;
		return true;
	}

	@Override
	public String toString() {
		final StringBuilder result = new StringBuilder();
		result.append(shieldKind);
		if (runics != null && !runics.isEmpty()) {
			result.append(" ");
			result.append(runics.toString());
		}
		if (isCursed)
			result.append(" (cursed)");
		return result.toString();
	}

}