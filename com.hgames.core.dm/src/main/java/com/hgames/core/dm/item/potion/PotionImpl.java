package com.hgames.core.dm.item.potion;

import com.hgames.core.dm.color.IFGColorProvider;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;

/**
 * The default implementation of potions.
 * 
 * @author smelC
 */
public final class PotionImpl extends Item.Skeleton implements Potion {

	protected final PotionKind pkind;

	private static final long serialVersionUID = -6498261302491843405L;

	/**
	 * @param kind
	 *            The potion's kind
	 */
	public PotionImpl(PotionKind kind) {
		this.pkind = kind;
	}

	@Override
	public final boolean eligibleToReceiveRunics() {
		return false;
	}

	@Override
	public final boolean eligibleToReceiveRune(RunicKind rk) {
		return false;
	}

	@Override
	public final/* @Nullable */IRunics getRunics() {
		return null;
	}

	@Override
	public final Item.ItemKind getItemKind() {
		return Item.ItemKind.POTION;
	}

	@Override
	public ToSIKind getThrowableItemKind() {
		return ToSIKind.POTION;
	}

	@Override
	public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.POTION;
	}

	@Override
	public final PotionKind getPotionKind() {
		return pkind;
	}

	@Override
	public char toDraw() {
		return pkind.toDraw();
	}

	@Override
	public final boolean isMetallic() {
		return false;
	}

	@Override
	public boolean canRust() {
		return false;
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public Item deepClone() {
		return this;
	}

	@Override
	public String toString() {
		return pkind.toString();
	}
}