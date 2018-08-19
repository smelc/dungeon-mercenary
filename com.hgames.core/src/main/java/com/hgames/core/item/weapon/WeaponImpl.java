package com.hgames.core.item.weapon;

import com.hgames.core.grid.Constants;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;

/**
 * The basic implementation of {@link Weapon}.
 * 
 * @author smelC
 */
public class WeaponImpl extends Item.SkeletonWithRunics implements Weapon {

	protected final WeaponKind wk;
	// FIXME CH Convert me to a short
	protected final int parry;
	protected final IDamage iwd;

	private static final long serialVersionUID = 6257000317314851659L;

	public WeaponImpl(Weapon.WeaponKind wk, IDamage iwd, int parry, /* @Nullable */ IRunics runics,
			boolean isCursed) {
		super(runics, isCursed);
		this.wk = wk;
		assert iwd != null;
		this.iwd = iwd;
		this.parry = parry;
	}

	public static Weapon create(Weapon.WeaponKind wk, IDamage iwd) {
		return new WeaponImpl(wk, iwd, 0, null, false);
	}

	@Override
	public IDamage getDamage() {
		return iwd;
	}

	@Override
	public int getMinDamage(int strength) {
		/* test on isRangedWeapon must be consistent with BAS::getWeaponDamage */
		final int min = iwd.getMin() + (wk.isRangedWeapon() ? 0 : strength);
		final int boost = getVanillaLevel();
		if (boost < 0)
			return Math.max(1, (min + boost));
		else
			return min + boost;
	}

	@Override
	public float getMinDPT(int strength) {
		return getMinDamage(0) / nbTurnsPerHit();
	}

	@Override
	public float getMaxDPT(int strength) {
		return getMaxDamage(0) / nbTurnsPerHit();
	}

	@Override
	public int getMaxDamage(int strength) {
		/* test on isRangedWeapon must be consistent with BAS::getWeaponDamage */
		final int max = iwd.getMax() + (wk.isRangedWeapon() ? 0 : strength);
		final int boost = getVanillaLevel();
		if (boost < 0)
			return Math.max(1, (max + boost));
		else
			return max + boost;
	}

	@Override
	public int nbTurnsPerHit() {
		int result = 1;
		if (wk.isRangedWeapon()) {
			final RangedWeaponKind rwk = wk.toRangedWeaponKind();
			result += rwk.getAimTime();
			result += rwk.getReloadTime();
		}
		return result;
	}

	@Override
	public/* @Nullable */IRunic getRunicOfKind(IRunic.RunicKind rk) {
		return runics == null ? null : runics.getRunics().get(rk);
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
	public final boolean equipable() {
		return true;
	}

	@Override
	public boolean isMetallic() {
		return wk.isMetallic();
	}

	@Override
	public boolean canBurn() {
		return wk.canBurn();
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
					runics == null ? IRunics.Impl.of(rk, variation) : runics.addToKind(rk, variation), isCursed);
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
		return wk + " (" + iwd + ")" + parrys + (runics == null ? "" : (" " + runics)) + (isCursed ? " (cursed)" : "");
	}
}