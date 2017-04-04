package com.hgames.core.dm.item.weapon;

import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemWithRunics;

/**
 * The basic implementation of {@link Weapon}.
 * 
 * @author smelC
 */
public class WeaponImpl extends Item.SkeletonWithRunics implements Weapon {

	protected final WeaponKind wk;
	protected final int parry;
	protected final IWeaponDamage iwd;

	private static final long serialVersionUID = 6257000317314851659L;

	public WeaponImpl(Weapon.WeaponKind wk, IWeaponDamage iwd, int parry, /* @Nullable */ IRunics runics,
			boolean isCursed) {
		super(runics, isCursed);
		this.wk = wk;
		assert iwd != null;
		this.iwd = iwd;
		this.parry = parry;
	}

	@SuppressWarnings("deprecation")
	@Override
	public IWeaponDamage getDamage() {
		return iwd;
	}

	@Override
	public int getMinDamage(int strength) {
		final int min = iwd.getMin() + strength;
		final int boost = getVanillaLevel();
		if (boost < 0)
			return Math.max(1, (min + boost));
		else
			return min + boost;
	}

	@Override
	public int getMaxDamage(int strength) {
		final int max = iwd.getMax() + strength;
		final int boost = getVanillaLevel();
		if (boost < 0)
			return Math.max(1, (max + boost));
		else
			return max + boost;
	}

	@Override
	public/* @Nullable */IRunic getRunicOfKind(IRunic.RunicKind rk) {
		return runics == null ? null : runics.getRunics().get(rk);
	}

	@Override
	public int getVanillaLevel() {
		final IRunic r = getRunicOfKind(RunicKind.VANILLA);
		return r == null ? 0 : r.getLevel();
	}

	@Override
	public int getParry() {
		return parry;
	}

	@Override
	public int getTotalDefense() {
		if (parry <= 0)
			return 0;
		else {
			return Math.max(0, parry + getVanillaLevel());
		}
	}

	@Override
	public boolean isMetallic() {
		return wk.isMetallic();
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
	public Weapon addToRunicKindLevel(RunicKind rk, int variation) {
		if (variation == 0)
			return this;
		else {
			return new WeaponImpl(wk, iwd, parry,
					runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation),
					isCursed);
		}
	}

	@Override
	public ItemWithRunics curse() {
		return isCursed ? this : new WeaponImpl(wk, iwd, parry, runics, true);
	}

	@Override
	public char toDraw() {
		return Constants.WEAPON;
	}

	@Override
	public final ItemWithRunicKind getIWRKind() {
		return ItemWithRunicKind.WEAPON;
	}

	@Override
	public final Weapon.WeaponKind getWeaponKind() {
		return wk;
	}

	@Override
	public Weapon deepClone() {
		return new WeaponImpl(wk, iwd, parry, runics, isCursed);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((iwd == null) ? 0 : iwd.hashCode());
		result = prime * result + parry;
		result = prime * result + ((wk == null) ? 0 : wk.hashCode());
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
		WeaponImpl other = (WeaponImpl) obj;
		if (iwd == null) {
			if (other.iwd != null)
				return false;
		} else if (!iwd.equals(other.iwd))
			return false;
		if (parry != other.parry)
			return false;
		if (wk != other.wk)
			return false;
		return true;
	}

	@Override
	public String toString() {
		final String parrys = parry == 0 ? "" : ("[" + parry + "]");
		return "(" + iwd + ")" + parrys + (runics == null ? "" : (" " + runics))
				+ (isCursed ? " (cursed)" : "");
	}
}