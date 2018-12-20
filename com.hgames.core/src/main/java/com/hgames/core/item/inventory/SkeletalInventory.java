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
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.IMessages.Hands;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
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

	protected final int nbFingers;

	/**
	 * If non-{@code null}, and if a weapon, it belongs to {@link #weapons}. If this
	 * a weapon, it is only non-{@code null} if {@link #firstHand} is. This is the
	 * only hand that can contain a {@link Shield}. This field cannot contain a
	 * two-handed weapon.
	 * 
	 * <p>
	 * This hand is sometimes referred as the 'left' hand.
	 * </p>
	 */
	protected/* @Nullable */ItemWithRunics secondHand;

	protected/* @Nullable */Armor wornArmor;

	/** Invariant wornRings != null ==> wornRings.length == nbFingers */
	protected/* @Nullable */Ring[] wornRings;

	private static final IColor ORANGE = ImmutableIColor.newOpaque(255, 162, 0);

	private static final long serialVersionUID = 7256480398341446371L;

	protected SkeletalInventory(int nbFingers) {
		this.nbFingers = nbFingers;
	}

	@Override
	public int autoEquip() {
		int result = 0;
		result += autoEquip(getWeapons());
		result += autoEquip(getArmors());
		result += autoEquip(getShields());
		result += autoEquip(getRings());
		return result;
	}

	@Override
	public abstract int capacity();

	@Override
	public final boolean containsNonRunic(Item i) {
		if (i == null)
			return false;
		switch (i.getItemKind()) {
		case ARMOR:
			return com.hgames.lib.collection.Collections.contains(getArmors(), (Armor) i);
		case BOMB:
			return hasAtLeastOne(((Bomb) i).getBombKind());
		case MISC:
			return com.hgames.lib.collection.Collections.contains(getMiscs(), (MiscItem) i);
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

	/**
	 * @param ik
	 * @return The number of items of type {@code ik}.
	 */
	@Override
	public final int count(ItemKind ik) {
		switch (ik) {
		case ARMOR:
		case MISC:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			assert NonStackableItem.of(ik) != null;
			return com.hgames.lib.collection.Collections.size(getItemsOfKind(NonStackableItem.of(ik)));
		case BOMB:
		case POTION:
		case RUNIC:
			final EnumMultiset<?> multiset = getMultiset(StackableItem.of(ik));
			return multiset == null ? 0 : multiset.size();
		}
		throw Utils.newUnmatchedISE(ik);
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
	public final int countKinds(StackableItem si) {
		EnumMultiset<?> set = null;
		switch (si) {
		case BOMB:
			set = getBombs();
			break;
		case POTION:
			set = getPotions();
			break;
		case RUNIC:
			set = getRunics();
			break;
		}
		return set == null ? 0 : set.size();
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
	public final InventoryEquipResult equip(Item i, boolean dry) {
		switch (i.getItemKind()) {
		case ARMOR: {
			final Armor a = (Armor) i;
			if (!com.hgames.lib.collection.Collections.contains(getArmors(), a)) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip an armor you don't have!");
				return InventoryEquipResult.empty();
			}

			if (wornArmor == a) {
				if (!dry)
					Global.errLog(Tags.GAME, "Trying to equip an armor you wear already");
				return InventoryEquipResult.empty();
			}

			if (wornArmor == null) {
				if (!dry)
					wornArmor = a;
				return InventoryEquipResult.get(true, false, false);
			}

			if (!dry)
				Global.errLog(Tags.GAME, "Cannot equip an armor while wearing one");
			return InventoryEquipResult.empty();
		}
		case RING: {
			final Ring r = (Ring) i;
			if (!com.hgames.lib.collection.Collections.contains(getRings(), r)) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a ring you don't have!");
				return InventoryEquipResult.empty();
			}
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			for (int j = 0; j < wornRings.length; j++) {
				if (wornRings[j] == null) {
					if (!dry)
						wornRings[j] = r;
					final boolean right = isRightHandRingIndex(j);
					return InventoryEquipResult.get(true, right, !right);
				}
			}
			return InventoryEquipResult.empty();
		}
		case BOMB:
		case MISC:
		case POTION:
		case RUNIC:
		case SPELL:
			if (!dry)
				Global.errLog(Tags.GAME, "Cannot equip a " + i.getItemKind());
			return InventoryEquipResult.empty();
		case SHIELD: {
			final Shield s = (Shield) i;
			if (!com.hgames.lib.collection.Collections.contains(getShields(), s)) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a shield you don't have!");
				return InventoryEquipResult.empty();
			}

			if (firstHand == i || secondHand == i) {
				/* You wield it already */
				if (!dry)
					Global.errLog(Tags.GAME, "Trying to equip a shield you wield already");
				return InventoryEquipResult.empty();
			}

			if (firstHand != null && firstHand.getWeaponKind().isTwoHanded()) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a shield when wielding a two-handed weapon 1/2");
				return InventoryEquipResult.empty();
			}

			if (secondHand != null && (secondHand instanceof Weapon)
					&& ((Weapon) secondHand).getWeaponKind().isTwoHanded()) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a shield when wielding a two-handed weapon 2/2");
				return InventoryEquipResult.empty();
			}

			if (firstHand == null && secondHand instanceof Weapon) {
				/* Switch weapon from left hand to right hand if possible */
				if (!dry) {
					firstHand = (Weapon) secondHand;
					secondHand = null;
				}
				if (!dry)
					return InventoryEquipResult.get(true, false, true);
			}

			if (secondHand == null) {
				if (!dry)
					secondHand = s;
				return InventoryEquipResult.get(true, false, true);
			} else {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a shield while left hand holds something");
				return InventoryEquipResult.get(false, false, false);
			}
		}
		case WEAPON: {
			final Weapon w = (Weapon) i;
			if (!com.hgames.lib.collection.Collections.contains(getWeapons(), w)) {
				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a weapon you don't have!");
				return InventoryEquipResult.empty();
			}

			if (firstHand == w || secondHand == w) {
				/* You have it already */
				if (!dry)
					Global.errLog(Tags.GAME, "Trying to wield a weapon you wield already");
				return InventoryEquipResult.empty();
			}

			final boolean twoHanded = w.getWeaponKind().isTwoHanded();
			if (twoHanded) {
				if (firstHand == null && secondHand == null) {
					if (!dry)
						firstHand = w;
					return InventoryEquipResult.get(true, true, /* yep */ true);
				} else {
					if (!dry)
						Global.errLog(Tags.GAME, "Both hands must be free to wield a two-handed weapon");
					return InventoryEquipResult.empty();
				}
			} else {
				if ((firstHand != null && firstHand.getWeaponKind().isTwoHanded()) || (secondHand != null
						&& (secondHand instanceof Weapon) && ((Weapon) secondHand).getWeaponKind().isTwoHanded())) {
					if (!dry)
						Global.errLog(Tags.GAME, "Cannot wield an additional weapon when wielding a two-handed weapon");
					return InventoryEquipResult.empty();
				}

				if (firstHand == null) {
					if (!dry)
						firstHand = w;
					return InventoryEquipResult.get(true, true, false);
				}

				if (secondHand == null) {
					if (!dry)
						secondHand = w;
					return InventoryEquipResult.get(true, false, true);
				}

				if (!dry)
					Global.errLog(Tags.GAME, "Cannot equip a weapon with the hands full");
				return InventoryEquipResult.get(false, false, false);
			}
		}
		}
		throw Exceptions.newUnmatchedISE(i.getItemKind());
	}

	@Override
	public final InventoryEquipResult equipIfPossible(Item i) {
		if (equip(i, true).equipped)
			return equip(i, false);
		else
			return InventoryEquipResult.get(false, false, false);
	}

	@Override
	public final int getAwareness() {
		return getSumOfWornRings(RingKind.AWARENESS);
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

	/**
	 * @return The stuff in the right hand.
	 */
	@Override
	public final /* @Nullable */Weapon getFirstHand() {
		return firstHand;
	}

	@Override
	public final /* @Nullable */Weapon getFirstWieldedWeapon() {
		return firstHand;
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
	public final List<ItemWithRunics> getItemsEligibleToRunes() {
		final List<ItemWithRunics> result = Lists.newArrayListWithExpectedSize(4);

		for (Item item : getAll(true)) {
			if (item.eligibleToReceiveRunics())
				result.add((ItemWithRunics) item);
		}

		return result;
	}

	/**
	 * @return The stuff in the left hand.
	 */
	@Override
	public final /* @Nullable */ItemWithRunics getSecondHand() {
		return secondHand;
	}

	@Override
	public final /* @Nullable */Weapon getSecondWieldedWeapon() {
		return secondHand instanceof Weapon ? (Weapon) secondHand : null;
	}

	@Override
	public final int getSumOfWornRings(RingKind k) {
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

	@Override
	public final /* @Nullable */Armor getWornArmor() {
		return wornArmor;
	}

	@Override
	public final /* @Nullable */ List<Ring> getWornRings() {
		return getWornRings(null);
	}

	@Override
	public final /* @Nullable */ List<Ring> getWornRings(/*@Nullable*/ RingKind rk) {
		if (wornRings == null)
			return null;
		List<Ring> result = null;
		for (Ring r : wornRings) {
			if (r != null && (rk == null || rk.equals(r.getRingKind()))) {
				if (result == null)
					result = new ArrayList<Ring>();
				result.add(r);
			}
		}
		return result == null ? Collections.<Ring>emptyList() : result;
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
	public final boolean hasFirstWieldedWeapon() {
		return getFirstWieldedWeapon() != null;
	}

	@Override
	public final boolean hasReadySpell() {
		final List<Spell> spells = getSpells();
		if (spells == null) return false;
		final int sz = spells.size();
		for (int i = 0; i < sz; i++) {
			final Spell spell = spells.get(i);
			if (spell == null) continue;
			if (!spell.isBlank() && spell.isReady()) return true;
		}
		return false;
	}

	@Override
	public final boolean hasSecondWieldedWeapon() {
		return getSecondWieldedWeapon() != null;
	} 

	@Override
	public final boolean isEquipped(Item i) {
		switch (isEquippedStatus(i)) {
		case ARMOR:
		case HANDS_BOTH:
		case HAND_LEFT:
		case HAND_RIGHT:
			return true;
		case UNEQUIPPED:
			return false;
		}
		throw Exceptions.newUnmatchedISE(isEquippedStatus(i));
	}

	@Override
	public final Equipped isEquippedStatus(Item i) {
		if (i == null) return Equipped.UNEQUIPPED;
		if (firstHand == i) {
			if (secondHand == i) return Equipped.HANDS_BOTH;
			else                 return Equipped.HAND_RIGHT;
		}
		if (secondHand == i) return Equipped.HAND_LEFT;
		if (wornArmor == i)  return Equipped.ARMOR;
		if (wornRings != null) {
			int j = 0;
			for (Item wornRing : wornRings) {
				if (wornRing == i)
					return isRightHandRingIndex(j) ? Equipped.HAND_RIGHT : Equipped.HAND_LEFT;
				j++;
			}
		}
		return Equipped.UNEQUIPPED;
	}

	@Override
	public final boolean isFirstHandFree() {
		return getFirstHand() == null;
	}

	@Override
	public final boolean isOnFinger(Ring r) {
		return Arrays.contains(wornRings, r, true);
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
					return Boolean.valueOf(isRightHandRingIndex(i));
			}
			return null;
		}
	}

	@Override
	public final void pourInto(IInventory other) {
		{
			final /* @Nullable */ List<Weapon> weapons = getWeapons();
			final int sz = com.hgames.lib.collection.Collections.size(weapons);
			for (int j = 0; j < sz; j++) {
				final Weapon i = weapons.get(j);
				if (i != null) {
					final Weapon ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
					if (isWielded(i) && !other.isWielded(ic))
						other.equip(ic, false);
				}
			}
		}
		{
			final /* @Nullable */ List<Armor> armors = getArmors();
			final int sz = com.hgames.lib.collection.Collections.size(armors);
			for (int j = 0; j < sz; j++) {
				final Armor i = armors.get(j);
				if (i != null) {
					final Armor ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
					if (isWorn(i) && !other.isWorn(ic))
						other.equip(ic, false);
				}
			}
		}
		{
			final /* @Nullable */ List<MiscItem> miscs = getMiscs();
			final int sz = com.hgames.lib.collection.Collections.size(miscs);
			for (int j = 0; j < sz; j++) {
				final MiscItem i = miscs.get(j);
				if (i != null) {
					final MiscItem ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
				}
			}
		}
		{
			final /* @Nullable */ List<Shield> shields = getShields();
			final int sz = com.hgames.lib.collection.Collections.size(shields);
			for (int j = 0; j < sz; j++) {
				final Shield i = shields.get(j);
				if (i != null) {
					final Shield ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
					if (isEquipped(i) && !other.isEquipped(ic))
						other.equip(ic, false);
				}
			}
		}
		{
			final /* @Nullable */ List<Ring> rings = getRings();
			final int sz = com.hgames.lib.collection.Collections.size(rings);
			for (int j = 0; j < sz; j++) {
				final Ring i = rings.get(j);
				if (i != null) {
					final Ring ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
					if (isEquipped(i) && !other.isEquipped(ic)) {
						final InventoryEquipResult equipped = other.equip(ic, false);
						assert equipped.equipped;
					}
				}
			}
		}
		{
			final List<Spell> /* @Nullable */ spells = getSpells();
			final int sz = com.hgames.lib.collection.Collections.size(spells);
			for (int j = 0; j < sz; j++) {
				final Spell i = spells.get(j);
				if (i != null) {
					final Spell ic = i.deepClone();
					final InventoryAddResult added = other.add(ic);
					assert added.added();
					assert !isEquipped(i);
				}
			}
		}
		{
			for (BombKind k : BombKind.values()) {
				final int count = count(k);
				final int added = other.addBombs(k, count);
				assert added == count;
			}
		}
		{
			for (Potion k : Potion.values()) {
				final int count = count(k);
				final int added = other.addPotions(k, count);
				assert added == count;
			}
		}
		{
			for (RunicKind k : RunicKind.values()) {
				final int count = count(k);
				final int added = other.addRunics(k, count);
				assert added == count;
			}
		}
	}

	@Override
	public final <T> List<InventoryItemDisplay<IColor>> present(ItemPresenter<T> ip, boolean showItemCharacter) {
		final List<InventoryItemDisplay<IColor>> result = Lists.newArrayListWithExpectedSize(size());

		final IMessages msg = ip.getMessages();
		final HColorCenter<T> hcc = ip.getColorCenter();

		{
			final IColoredString<IColor> header = IColoredString.Impl.create();
			header.append(msg.bundle_get("Inventory"));
			header.append(" ");
			final int capacity = capacity();
			final int sz = size();
			final IColor color;
			if (sz == capacity)
				color = Colors.RED;
			else if ((capacity / 4) * 3 <= sz)
				color = ORANGE;
			else
				color = null;
			header.appendInt(sz, color);
			header.append('/');
			header.appendInt(capacity, null);
			header.append(":");
			result.add(new InventoryItemDisplay<IColor>(null, header));
		}

		/* This is the (INVENTORY-ORDER). It is important the inventory bar uses it too. */

		/* Put worn items first */
		if (firstHand != null) {
			final Hands hand = firstHand.getWeaponKind().isTwoHanded() ? Hands.BOTH : Hands.RIGHT;
			result.add(present(ip, firstHand,
							   msg.hand(hand), Equipped.of(hand).color(),
							   1, showItemCharacter));
		}
		if (secondHand != null) {
			// secondHand cannot hold a two-handed weapon
			assert !(secondHand instanceof Weapon) || !((Weapon) secondHand).getWeaponKind().isTwoHanded();
			final Hands hand = Hands.LEFT;
			result.add(present(ip, secondHand, msg.hand(hand), Equipped.of(hand).color(), 1, showItemCharacter));
		}
		if (wornArmor != null)
			result.add(present(ip, wornArmor, msg.worn(), Equipped.ARMOR.color(), 1, showItemCharacter));
		if (wornRings != null) {
			for (int i = 0; i < wornRings.length; i++) {
				final Ring r = wornRings[i];
				if (r != null) {
					final Hands hand = isRightHandRingIndex(i) ? Hands.RIGHT : Hands.LEFT;
					result.add(present(ip, r,
									   msg.hand(hand), Equipped.of(hand).color(),
									   1, showItemCharacter));
				}
			}
		}

		{
			final List<Weapon> weapons = getWeapons();
			if (weapons != null) {
				for (Weapon i : weapons) {
					if (i != null && !isWielded(i)) {
						result.add(present(ip, i, i.getWeaponKind().isTwoHanded() ? msg.twoHanded(false) : null,
								WIELDED, 1,
								showItemCharacter));
					}
				}
			}
		}

		{
			final List<Armor> armors = getArmors();
			if (armors != null) {
				for (Armor i : armors) {
					if (i != null && !isWorn(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1, showItemCharacter)));
				}
			}
		}

		{
			final List<Shield> shields = getShields();
			if (shields != null) {
				for (Item i : shields) {
					if (i != null && !isEquipped(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1, showItemCharacter)));
				}
			}
		}

		{
			List<Ring> rings = getRings();
			if (rings != null) {
				for (Ring i : rings) {
					if (i != null && !isOnFinger(i))
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, 1, showItemCharacter)));
				}
			}
		}

		{
			final List<Spell> spells = getSpells();
			if (spells != null) {
				for (Spell s : spells) {
					if (s != null)
						result.add(new InventoryItemDisplay<IColor>(s, ip.presentIColor(s, 1, showItemCharacter)));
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
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, q, showItemCharacter)));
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
						result.add(new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, c, showItemCharacter)));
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
						result.add(new InventoryItemDisplay<IColor>(k, ip.presentIColor(k, c, showItemCharacter)));
				}
			}
		}

		{
			final List<MiscItem> miscs = getMiscs();
			if (miscs != null) {
				final int nbm = miscs.size();
				for (int i = 0; i < nbm; i++) {
					final MiscItem mi = miscs.get(i);
					result.add(new InventoryItemDisplay<IColor>(mi, ip.presentIColor(mi, 1, showItemCharacter)));
				}
			}
		}

		if (result.isEmpty()) {
			/* Put a placeholder */
			result.add(new InventoryItemDisplay<IColor>(new IColoredString.Impl<IColor>(msg.emptyInventory(),
					hcc.toIColor(hcc.getInGameMenusDefaultTextColor()))));
		}

		return result;
	}

	@Override
	public final int size() {
		int result = 0;
		for (ItemKind ik : ItemKind.values())
			result += count(ik);
		return result;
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
		case MISC:
		case POTION:
		case RUNIC:
		case SPELL:
			Global.errLog(Tags.GAME, "Cannot unequip a " + equiped.getItemKind());
			return false;
		}
		throw Utils.newUnmatchedISE(equiped.getItemKind());
	}

	protected abstract /* @Nullable */ EnumMultiset<?> getMultiset(IInventory.StackableItem si);

	private int autoEquip(List<? extends Item> items) {
		int result = 0;
		if (items != null) {
			final int sz = items.size();
			for (int i = 0; i < sz; i++) {
				final Item item = items.get(i);
				if (item != null) {
					final InventoryEquipResult ier = equip(item, false);
					if (ier.equipped)
						result++;
				}
			}
		}
		return result;
	}

	private InventoryItemDisplay<IColor> present(ItemPresenter<?> ip, ItemWithRunics iwr, /* @Nullable */ String extra,
			/* @Nullable */ IColor extraColor, int count, boolean showItemCharacter) {
		InventoryItemDisplay<IColor> d = new InventoryItemDisplay<IColor>(iwr,
				ip.presentIColor(iwr, count, showItemCharacter));
		if (extra != null)
			d = d.append(new IColoredString.Impl<IColor>(" (" + extra + ")", extraColor));
		if (iwr.isCursed())
			d = d.append(IColoredString.Impl.create(" (" + ip.getMessages().cursed() + ")", Colors.RED));
		return d;
	}

	protected static boolean isRightHandRingIndex(int i) {
		return i % 2 == 0;
	}

}
