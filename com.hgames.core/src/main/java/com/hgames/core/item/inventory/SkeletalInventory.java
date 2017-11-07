package com.hgames.core.item.inventory;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.lib.Arrays;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public abstract class SkeletalInventory implements IInventory {

	/* /!\ If a field is added, complete method 'present' /!\ */

	/**
	 * If non-{@code null}, it belongs to {@link #weapons}. This hand is sometimes
	 * referred as the 'right' hand.
	 */
	protected/* @Nullable */Weapon firstHand;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If this
	 * a weapon, it is only non-{@code null} if {@link #firstHand} is. This is the
	 * only hand that can contain a {@link Shield}.
	 * 
	 * <p>
	 * This hand is sometimes referred as the 'left' hand.
	 * </p>
	 */
	protected/* @Nullable */ItemWithRunics secondHand;

	protected/* @Nullable */Armor wornArmor;

	/** Invariant wornRings != null ==> wornRings.length == nbFingers */
	protected/* @Nullable */Ring[] wornRings;

	protected final int nbFingers;

	private static final long serialVersionUID = 7256480398341446371L;

	protected SkeletalInventory(int nbFingers) {
		this.nbFingers = nbFingers;
	}

	@Override
	public final boolean canEquipRing() {
		if (wornRings == null)
			return 0 < nbFingers;
		else
			return Arrays.contains(wornRings, null, true);
	}

	@Override
	public final boolean containsRunic(RunicKind k, int level) {
		final EnumMultiset<RunicKind> runics = getRunics();
		return runics != null && level <= runics.count(k);
	}

	@Override
	public final int count(BombKind k) {
		final EnumMultiset<BombKind> bombs = getBombs();
		return bombs == null ? 0 : bombs.count(k);
	}

	@Override
	public final int count(Potion k) {
		final EnumMultiset<Potion> potions = getPotions();
		return potions == null ? 0 : potions.count(k);
	}

	@Override
	public final int count(RunicKind k) {
		final EnumMultiset<RunicKind> runics = getRunics();
		return runics == null ? 0 : runics.count(k);
	}

	@Override
	public final int count(IInventory.StackableItem si) {
		final EnumMultiset<?> multiset = getMultiset(si);
		return multiset == null ? 0 : multiset.size();
	}

	@Override
	public final int countWorn(RingKind rk) {
		if (wornRings == null)
			return 0;
		else {
			int result = 0;
			for (Ring r : wornRings) {
				if (r != null && r.getRingKind() == rk)
					result++;
			}
			return result;
		}
	}

	@Override
	public final List<ItemWithRunics> getEligibleToRunicsItems() {
		final List<ItemWithRunics> result = new ArrayList<ItemWithRunics>(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRunics())
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	@Override
	public final /* @Nullable */Armor getWornArmor() {
		return wornArmor;
	}

	/**
	 * @return The stuff in the right hand.
	 */
	@Override
	public final /* @Nullable */Weapon getFirstHand() {
		return firstHand;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	@Override
	public final /* @Nullable */ItemWithRunics getSecondHand() {
		return secondHand;
	}

	@Override
	public final /* @Nullable */Weapon getFirstWieldedWeapon() {
		return firstHand;
	}

	@Override
	public final /* @Nullable */Weapon getSecondWieldedWeapon() {
		return secondHand instanceof Weapon ? (Weapon) secondHand : null;
	}

	@Override
	public final int getAwareness() {
		return getSumOfWornRings(RingKind.AWARENESS);
	}

	@Override
	public final int getStrength() {
		return getSumOfWornRings(RingKind.STRENGTH);
	}

	@Override
	public final int getSight() {
		return getSumOfWornRings(RingKind.SIGHT);
	}

	@Override
	public final int getToughness() {
		return getSumOfWornRings(RingKind.TOUGHNESS);
	}

	@Override
	public final boolean isFirstHandFree() {
		return getFirstHand() == null;
	}

	@Override
	public final boolean isSecondHandFree() {
		return getSecondHand() == null;
	}

	@Override
	public final boolean isWielded(Weapon i) {
		return firstHand == i || secondHand == i;
	}

	@Override
	public final boolean isWorn(Armor a) {
		return wornArmor == a;
	}

	@Override
	public final List<ItemWithRunics> getEquippedItems() {
		final List<ItemWithRunics> result = new ArrayList<>(3);
		if (firstHand != null)
			result.add(firstHand);
		if (secondHand != null)
			/* Correct, because IWeapon and Shield are ItemWithRunics */
			result.add(secondHand);
		if (wornArmor != null)
			result.add(wornArmor);
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null)
					result.add(r);
			}
		}
		return result;
	}

	@Override
	public final boolean hasAtLeastOne(BombKind k) {
		return 1 <= count(k);
	}

	@Override
	public final boolean hasAtLeastOne(Potion k) {
		return 1 <= count(k);
	}

	@Override
	public final boolean hasAtLeastOne(RunicKind k) {
		return 1 <= count(k);
	}

	@Override
	public final boolean isEquipped(Item i) {
		return firstHand == i || secondHand == i || wornArmor == i || Arrays.contains(wornRings, i, true);
	}

	@Override
	public final boolean isOnFinger(Ring r) {
		return Arrays.contains(wornRings, r, true);
	}

	/**
	 * @param r
	 * @return null if not on hand, true for first hand, false for second hand.
	 */
	@Override
	public final Boolean onWhichHand(Ring r) {
		if (wornRings == null)
			return null;
		else {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring worn = wornRings[i];
				if (r == worn)
					return isRightHandRingIndex(i);
			}
			return null;
		}
	}

	protected final int getSumOfWornRings(RingKind k) {
		if (wornRings == null)
			return 0;
		else {
			int result = 0;
			for (Ring ring : wornRings) {
				if (ring != null && ring.getRingKind() == k)
					result += ring.getVanillaLevel();
			}
			return result;
		}
	}

	protected abstract /* @Nullable */ EnumMultiset<?> getMultiset(IInventory.StackableItem si);

	protected static boolean isRightHandRingIndex(int i) {
		return i % 2 == 0;
	}

}
