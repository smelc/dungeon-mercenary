package com.hgames.core.item.inventory;

import static com.hgames.core.Colors.WIELDED;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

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
	public final boolean containsNonRunic(Item i) {
		if (i == null)
			return false;
		switch (i.getItemKind()) {
		case ARMOR:
			return com.hgames.lib.collection.Collections.contains(getArmors(), (Armor) i);
		case BOMB:
			return hasAtLeastOne(((Bomb) i).getBombKind());
		case POTION:
			return hasAtLeastOne(((Potion) i));
		case RING:
			return com.hgames.lib.collection.Collections.contains(getRings(), (Ring) i);
		case RUNIC:
			Global.log(Tags.GAME, "Inventory::containsNonRunic should not be called on a runic", true);
			return false;
		case SHIELD:
			return com.hgames.lib.collection.Collections.contains(getShields(), (Shield) i);
		case SPELL:
			return com.hgames.lib.collection.Collections.contains(getSpells(), (Spell) i);
		case WEAPON:
			return com.hgames.lib.collection.Collections.contains(getWeapons(), (Weapon) i);
		}
		throw Exceptions.newUnmatchedISE(i.getItemKind());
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
	public final InventoryEquipResult equip(Item i) {
		switch (i.getItemKind()) {
		case ARMOR: {
			final Armor a = (Armor) i;
			if (!com.hgames.lib.collection.Collections.contains(getArmors(), a)) {
				Global.errLog(Tags.GAME, "Cannot equip an armor you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == a) {
				Global.errLog(Tags.GAME, "Trying to equip an armor you wear already");
				return new InventoryEquipResult(false, false, false);
			}

			if (wornArmor == null) {
				wornArmor = a;
				return new InventoryEquipResult(true, false, false);
			}

			Global.errLog(Tags.GAME, "Cannot equip an armor while wearing one");
			return new InventoryEquipResult(false, false, false);
		}
		case RING: {
			final Ring r = (Ring) i;
			if (!com.hgames.lib.collection.Collections.contains(getRings(), r)) {
				Global.errLog(Tags.GAME, "Cannot equip a ring you don't have!");
				return new InventoryEquipResult(false, false, false);
			}
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			for (int j = 0; j < wornRings.length; j++) {
				if (wornRings[j] == null) {
					wornRings[j] = r;
					final boolean right = isRightHandRingIndex(j);
					return new InventoryEquipResult(true, right, !right);
				}
			}
			return new InventoryEquipResult(false, false, false);
		}
		case BOMB:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.GAME, "Cannot equip a " + i.getItemKind());
			return new InventoryEquipResult(false, false, false);
		case SHIELD: {
			final Shield s = (Shield) i;
			if (!com.hgames.lib.collection.Collections.contains(getShields(), s)) {
				Global.errLog(Tags.GAME, "Cannot equip a shield you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == i || secondHand == i) {
				/* You have it already */
				Global.errLog(Tags.GAME, "Trying to equip a shield you wield already");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == null && secondHand instanceof Weapon) {
				/* Switch weapon from left hand to right hand if possible */
				firstHand = (Weapon) secondHand;
				secondHand = null;
			}

			if (secondHand == null) {
				secondHand = s;
				return new InventoryEquipResult(true, false, true);
			} else {
				Global.errLog(Tags.GAME, "Cannot equip a shield while left hand holds something");
				return new InventoryEquipResult(false, false, false);
			}
		}
		case WEAPON: {
			final Weapon w = (Weapon) i;
			if (!com.hgames.lib.collection.Collections.contains(getWeapons(), w)) {
				Global.errLog(Tags.GAME, "Cannot equip a weapon you don't have!");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == w || secondHand == w) {
				/* You have it already */
				Global.errLog(Tags.GAME, "Trying to wield a weapon you wield already");
				return new InventoryEquipResult(false, false, false);
			}

			if (firstHand == null) {
				firstHand = w;
				return new InventoryEquipResult(true, true, false);
			}

			if (secondHand == null) {
				secondHand = w;
				return new InventoryEquipResult(true, false, true);
			}

			Global.errLog(Tags.GAME, "Cannot equip a weapon with the hands full");
			return new InventoryEquipResult(false, false, false);
		}
		}
		throw Utils.newUnmatchedISE(i.getItemKind());
	}

	@Override
	public final List<ItemWithRunics> getItemsEligibleToRunes() {
		final List<ItemWithRunics> result = Lists.newArrayListWithExpectedSize(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRunics())
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	@Override
	public final List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk) {
		final List<ItemWithRunics> result = Lists.newArrayListWithExpectedSize(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRune(rk))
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
	public final /* @Nullable */ List<Ring> getWornRings() {
		if (wornRings == null)
			return null;
		List<Ring> result = null;
		for (Ring r : wornRings) {
			if (r != null) {
				if (result == null)
					result = new ArrayList<Ring>();
				result.add(r);
			}
		}
		return result == null ? Collections.<Ring>emptyList() : result;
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

	@Override
	public final <T> List<InventoryItemDisplay<IColor>> present(ItemPresenter<T> ip) {
		final List<InventoryItemDisplay<IColor>> result = Lists.newArrayListWithExpectedSize(size());

		final IColor cursed = Colors.RED;
		final IMessages msg = ip.getMessages();

		/* Put worn items first */
		if (firstHand != null)
			result.add(present(ip, firstHand, msg.hand(true), WIELDED, cursed, 1));
		if (secondHand != null)
			result.add(present(ip, secondHand, msg.hand(false), WIELDED, cursed, 1));
		if (wornArmor != null)
			result.add(present(ip, wornArmor, msg.worn(), WIELDED, cursed, 1));
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null)
					result.add(present(ip, r, msg.hand(isRightHandRingIndex(i)), WIELDED, cursed, 1));
			}
		}

		{
			final List<Weapon> weapons = getWeapons();
			if (weapons != null) {
				for (Weapon i : weapons) {
					if (i != null && !isWielded(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1)));
				}
			}
		}

		{
			final List<Armor> armors = getArmors();
			if (armors != null) {
				for (Armor i : armors) {
					if (i != null && !isWorn(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1)));
				}
			}
		}

		{
			final List<Shield> shields = getShields();
			if (shields != null) {
				for (Item i : shields) {
					if (i != null && !isEquipped(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1)));
				}
			}
		}

		{
			List<Ring> rings = getRings();
			if (rings != null) {
				for (Ring i : rings) {
					if (i != null && !isOnFinger(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1)));
				}
			}
		}

		{
			final List<Spell> spells = getSpells();
			if (spells != null) {
				for (Spell s : spells) {
					if (s != null)
						result.add(new InventoryItemDisplay<IColor>(s, ip.presentIColor(s, 1)));
				}
			}
		}

		{
			final EnumMultiset<RunicKind> runics = getRunics();
			if (runics != null) {
				/* Done in this manner for stability of presentation */
				for (RunicKind k : RunicKind.values()) {
					final int q = runics == null ? 0 : runics.count(k);
					if (0 < q) {
						final Item i = q == 1 ? IRunic.Util.getReadOnlyLevel1(k) : new IRunic.Impl(q, k);
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, q)));
					}
				}
			}
		}

		/* Bombs before potions, like in the throw panel */

		{
			final EnumMultiset<BombKind> bombs = getBombs();
			if (bombs != null) {
				/* Done in this manner for stability of presentation */
				for (BombKind k : BombKind.values()) {
					final int c = count(k);
					if (0 < c) {
						Item i = Bombs.getReadOnly(k);
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, c)));
					}
				}
			}
		}

		{
			final EnumMultiset<Potion> potions = getPotions();
			if (potions != null) {
				/* Done in this manner for stability of presentation */
				for (Potion k : Potion.values()) {
					final int c = count(k);
					if (0 < c)
						result.add(new InventoryItemDisplay<IColor>(k, ip.presentIColor(k, c)));
				}
			}
		}

		if (result.isEmpty()) {
			final HColorCenter<T> cc = ip.getColorCenter();
			/* Put a placeholder */
			result.add(new InventoryItemDisplay<IColor>(null, new IColoredString.Impl<IColor>(msg.emptyInventory(),
					cc.toIColor(cc.getInGameMenusDefaultTextColor()))));
		}

		return result;
	}

	@Override
	public final void removeNonPotionNonBombNonRunic(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case RING:
			com.hgames.lib.collection.Collections.remove(getRings(), (Ring) item);
			break;
		case SHIELD:
			com.hgames.lib.collection.Collections.remove(getShields(), (Shield) item);
			break;
		case ARMOR:
			com.hgames.lib.collection.Collections.remove(getArmors(), (Armor) item);
			break;
		case SPELL:
			com.hgames.lib.collection.Collections.remove(getSpells(), (Spell) item);
			break;
		case WEAPON:
			com.hgames.lib.collection.Collections.remove(getWeapons(), (Weapon) item);
			break;
		case BOMB:
		case RUNIC:
		case POTION:
			Global.errLog(Tags.INVENTORY,
					"Inventory::removeNonPotionNonBombNonRunic(Item) should not be called on: " + item);
			return;
		}

		if (firstHand == item) {
			/* unwield */
			firstHand = null;
			if (secondHand != null && secondHand.getItemKind() == Item.ItemKind.WEAPON) {
				/* Switch left-hand weapon to right hand */
				firstHand = (Weapon) secondHand;
				secondHand = null;
			}
		} else if (secondHand == item) {
			/* Unwield */
			secondHand = null;
		}
		if (wornArmor == item)
			wornArmor = null;
		if (wornRings != null) {
			int rmed = 0;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == item) {
					wornRings[i] = null;
					rmed++;
					if (1 < rmed)
						Global.errLog(Tags.GAME, item + " was duplicated in this inventory");
				}
			}
		}
	}

	@Override
	public final boolean removeOne(Potion k) {
		final EnumMultiset<Potion> potions = getPotions();
		final boolean done = potions != null && potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(PotionKind)");
		return done;
	}

	@Override
	public final boolean removeOne(BombKind k) {
		final EnumMultiset<BombKind> bombs = getBombs();
		final boolean done = bombs != null && bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(BombKind)");
		return done;
	}

	@Override
	public final boolean removeOne(RunicKind k) {
		final EnumMultiset<RunicKind> runics = getRunics();
		final boolean done = runics != null && runics.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::removeOne(RunicKind)");
		return done;
	}

	/**
	 * @param manyColorsLevel
	 *            0 if not of many colors.
	 * @param manyColorsContribution
	 *            Where to record cooldowns done thanks to manyColorsLevel being > 0
	 * @return Whether something changed
	 */
	@Override
	public final boolean tickTurn(int manyColorsLevel, /* @Nullable */ MutableInt manyColorsContribution) {
		assert manyColorsContribution == null || manyColorsContribution.i == 0;
		boolean change = false;
		final List<Spell> spells = getSpells();
		if (spells != null) {
			final int nbs = spells.size();
			for (int i = 0; i < nbs; i++) {
				final Spell spell = spells.get(i);
				if (spell != null) {
					change |= spell.tickTurn(manyColorsLevel, manyColorsContribution);
					assert manyColorsContribution == null || manyColorsContribution.i == 0 || change;
				}
			}
		}
		return change;
	}

	@Override
	public final boolean unequip(Item equiped) {
		switch (equiped.getItemKind()) {
		case ARMOR:
			if (wornArmor == equiped) {
				wornArmor = null;
				return true;
			} else
				return false;
		case RING: {
			if (wornRings == null)
				return false;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == equiped) {
					wornRings[i] = null;
					return true;
				}
			}
			return false;
		}
		case SHIELD: {
			if (secondHand == equiped) {
				secondHand = null;
				return true;
			} else
				return false;
		}
		case WEAPON:
			if (firstHand == equiped) {
				firstHand = null;
				if (secondHand != null && secondHand.getItemKind() == Item.ItemKind.WEAPON) {
					/* Take second hand weapon in first hand */
					firstHand = (Weapon) secondHand;
					secondHand = null;
				}
				return true;
			}
			if (secondHand == equiped) {
				secondHand = null;
				return true;
			}
			return false;
		case BOMB:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.GAME, "Cannot unequip a " + equiped.getItemKind());
			return false;
		}
		throw Utils.newUnmatchedISE(equiped.getItemKind());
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

	private InventoryItemDisplay<IColor> present(ItemPresenter<?> ip, ItemWithRunics iwr, String extra, IColor wielded,
			IColor cursed, int count) {
		InventoryItemDisplay<IColor> d = new InventoryItemDisplay<IColor>(iwr, ip.presentIColor(iwr, count));
		d = d.append(new IColoredString.Impl<IColor>(" (" + extra + ")", wielded));
		if (iwr.isCursed())
			d = d.append(IColoredString.Impl.create(" (" + ip.getMessages().cursed() + ")", cursed));
		return d;
	}

	protected static boolean isRightHandRingIndex(int i) {
		return i % 2 == 0;
	}

}
