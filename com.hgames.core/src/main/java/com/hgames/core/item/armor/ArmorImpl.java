package com.hgames.core.item.armor;

import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.grid.Constants;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;

/**
 * The default implementation of {@link Armor}.
 * 
 * @author smelC
 */
public final class ArmorImpl extends Item.SkeletonWithRunics implements Armor {

	protected final Armor.ArmorKind ak;

	private static final long serialVersionUID = 8889054894741181685L;

	/**
	 * @param ak
	 *            The kind of this armor.
	 * @param runics
	 */
	public ArmorImpl(Armor.ArmorKind ak, /* @Nullable */IRunics runics, boolean cursed) {
		super(runics, cursed);
		if (ak == null)
			throw new NullPointerException("Armor kind should not be null");
		this.ak = ak;
	}

	public static Armor create(Armor.ArmorKind ak) {
		return new ArmorImpl(ak, null, false);
	}

	@Override
	public int getDefense() {
		return ak.getDefense();
	}

	@Override
	public int getTotalDefense() {
		return Math.max(getDefense() + getVanillaLevel(), 0);
	}

	@Override
	public int getMinDamageReduction(boolean includeVanilla) {
		assert !IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue();
		return Math.max(1, ak.getMinDamageReduction() + (includeVanilla ? getVanillaBoostDamagaReductionContrib() : 0));
	}

	@Override
	public int getMaxDamageReduction(boolean includeVanilla) {
		assert !IAttackSolver.Skeleton.ARMOR_DECREASES_HIT_PROBABILITY.booleanValue();
		return Math.max(1, ak.getMaxDamageReduction() + (includeVanilla ? getVanillaBoostDamagaReductionContrib() : 0));
	}

	@Override
	public int getVanillaBoostDamagaReductionContrib() {
		return getVanillaLevel();
	}

	@Override
	public final Armor.ArmorKind getArmorKind() {
		return ak;
	}

	@Override
	public Armor addToRunicKindLevel(RunicKind rk, int variation) {
		if (variation == 0)
			return this;
		else
			return new ArmorImpl(ak, runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation),
					isCursed);
	}

	@Override
	public final boolean equipable() {
		return true;
	}

	@Override
	public boolean isMetallic() {
		return ak.isMetallic();
	}

	@Override
	public boolean canBurn() {
		return ak.canBurn();
	}

	@Override
	public boolean canRust() {
		return isMetallic();
	}

	@Override
	public char toDraw() {
		return Constants.ARMOR;
	}

	@Override
	public final ItemWithRunicKind getIWRKind() {
		return ItemWithRunicKind.ARMOR;
	}

	@Override
	public boolean shouldAutoPick() {
		return true;
	}

	@Override
	public final Armor curse() {
		return new ArmorImpl(ak, runics, true);
	}

	@Override
	public Armor deepClone() {
		return new ArmorImpl(ak, runics == null ? null : runics.deepClone(), isCursed);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((ak == null) ? 0 : ak.hashCode());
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
		ArmorImpl other = (ArmorImpl) obj;
		if (ak != other.ak)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return ak + ((runics == null || runics.isEmpty()) ? "" : " " + runics.toString())
				+ (isCursed ? " (cursed)" : "");
	}
}