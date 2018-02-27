package com.hgames.core.item.ring;

import com.hgames.core.Global;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item.SkeletonWithBoostRunics;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.weapon.Weapon.SpecialAttackKind;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public final class RingImpl extends SkeletonWithBoostRunics implements Ring {

	protected final RingKind kind;

	private static final long serialVersionUID = 8860610442951274563L;

	// See also RingKind for constants like this
	public static final int DEXTERITY_SPECIAL_BONUS_PER_LEVEL = SpecialAttackKind.DAGGER
			.getSpecialIncreasePerVanillaLevel();

	/**
	 * @param kind
	 * @param boost
	 *            Give 1 for the ring to do something.
	 * @param cursed
	 */
	public RingImpl(RingKind kind, int boost, boolean cursed) {
		super(boost, cursed);
		this.kind = kind;
	}

	@Override
	public Ring enchant(int amount) {
		return amount == 0 ? this : new RingImpl(kind, boost + amount, isCursed);
	}

	@Override
	public int getAwarenessDistanceBonus() {
		if (kind != RingKind.AWARENESS)
			Global.errLog(Tags.GAME, "Calling getAwarenessDistanceBonus on a " + kind + " ring (expected "
					+ RingKind.AWARENESS + ")");
		return getLevel(RunicKind.VANILLA) * RingKind.AWARENESS_MULTIPLIER;
	}

	@Override
	public int getToughnessDamageReduction() {
		if (kind != RingKind.TOUGHNESS)
			Global.errLog(Tags.GAME, "Calling getToughnessDamageReduction on a " + kind + " ring (expected "
					+ RingKind.TOUGHNESS + ")");
		return getLevel(RunicKind.VANILLA);
	}

	@Override
	public int getStrengthDamageBonus() {
		if (kind != RingKind.STRENGTH)
			Global.errLog(Tags.GAME, "Calling getStrengthDamageBonus on a " + kind + " ring (expected "
					+ RingKind.STRENGTH + ")");
		return getLevel(RunicKind.VANILLA);
	}

	@Override
	public int getSpecialAttackSuccessBonus() {
		if (kind != RingKind.DEXTERITY)
			Global.errLog(Tags.GAME, "Calling getSpecialAttackSuccessBonus on a " + kind + " ring (expected "
					+ RingKind.DEXTERITY + ")");
		return getLevel(RunicKind.VANILLA) * DEXTERITY_SPECIAL_BONUS_PER_LEVEL;
	}

	@Override
	public int getVisionDistanceBonus() {
		if (kind != RingKind.SIGHT)
			Global.errLog(Tags.GAME, "Calling getVisionDistancenBonus on a " + kind + " ring (expected "
					+ RingKind.SIGHT + ")");
		return getLevel(RunicKind.VANILLA);
	}

	@Override
	public Ring addToRunicKindLevel(/* @Nullable */ RunicKind rk, int variation) {
		return rk == null ? this : new RingImpl(kind, boost + variation, isCursed);
	}

	@Override
	public ItemWithRunics curse() {
		return isCursed ? this : new RingImpl(kind, boost, true);
	}

	@Override
	public final boolean equipable() {
		return true;
	}

	@Override
	public ItemWithRunicKind getIWRKind() {
		return ItemWithRunicKind.RING;
	}

	@Override
	public char toDraw() {
		return 'õ';
	}

	@Override
	public boolean eligibleToReceiveRunics() {
		return true;
	}

	@Override
	public boolean eligibleToReceiveRune(RunicKind rk) {
		return true;
	}

	@Override
	public ItemKind getItemKind() {
		return ItemKind.RING;
	}

	@Override
	public boolean isMetallic() {
		return true;
	}

	@Override
	public boolean canBurn() {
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
	public FGColorProviderKind getFGColorProviderKind() {
		return FGColorProviderKind.RING;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ITEM;
	}

	@Override
	public RingKind getRingKind() {
		return kind;
	}

	@Override
	public Ring deepClone() {
		return new RingImpl(kind, boost, isCursed);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((kind == null) ? 0 : kind.hashCode());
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
		RingImpl other = (RingImpl) obj;
		if (kind != other.kind)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return (boost == 0 ? "" : "+" + boost + " ") + kind;
	}
}
