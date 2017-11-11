package com.hgames.core.item.inventory;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

/**
 * An implementation of {@link Inventory} where the number of items is bounded
 * globally.
 * 
 * @author smelC
 */
public final class SimpleInventory extends SkeletalInventory {

	/*
	 * At first I thought of mixing all items in a single List, but this makes the
	 * public API more complex, because callers need to pass an accumulator in
	 * getSpells, getWeapons, etc. And it doesn't change anything allocation-wise to
	 * have separate lists, as very few animates have multiple non-null lists (it
	 * does increase the number of pointers, yes).
	 */
	/* If a field is added, think about extending method deepClone() */
	protected /* @Nullable */ List<Armor> armors;
	protected /* @Nullable */ List<Ring> rings;
	protected /* @Nullable */ List<Shield> shields;
	protected /* @Nullable */ List<Spell> spells;
	protected /* @Nullable */ List<Weapon> weapons;
	protected /* @Nullable */ EnumMultiset<BombKind> bombs;
	protected /* @Nullable */ EnumMultiset<Potion> potions;
	protected /* @Nullable */ EnumMultiset<RunicKind> runics;

	/** The sum of sizes of the fields above */
	protected int size;
	/** The maximum allowed value of {@code size} (inclusive) */
	protected int maxNbItems;

	private static final long serialVersionUID = 5049327872150179107L;

	/**
	 * @param nbItems
	 *            The maximum number of items that this inventory may contain.
	 * @param nbFingers
	 */
	public SimpleInventory(int nbItems, int nbFingers) {
		super(nbFingers);
		this.maxNbItems = nbItems;
		this.size = 0;
	}

	/** All arguments are nullable. */
	public SimpleInventory(int nbItems, int nbFingers, List<Armor> armors, List<Ring> rings, List<Shield> shields,
			List<Spell> spells, List<Weapon> weapons, EnumMultiset<BombKind> bombs, EnumMultiset<Potion> potions,
			EnumMultiset<RunicKind> runics) {
		this(nbItems, nbFingers);
		this.armors = armors;
		this.rings = rings;
		this.shields = shields;
		this.spells = spells;
		this.weapons = weapons;
		this.bombs = bombs;
		this.potions = potions;
		this.runics = runics;
	}

	@Override
	public /* @Nullable */ EnumMultiset<BombKind> getBombs() {
		return bombs;
	}

	@Override
	public /* @Nullable */ EnumMultiset<Potion> getPotions() {
		return potions;
	}

	@Override
	public /* @Nullable */ EnumMultiset<RunicKind> getRunics() {
		return runics;
	}

	@Override
	public /* @Nullable */ List<Armor> getArmors() {
		return armors;
	}

	@Override
	public /* @Nullable */ List<Ring> getRings() {
		return rings;
	}

	@Override
	public /* @Nullable */ List<Shield> getShields() {
		return shields;
	}

	@Override
	public /* @Nullable */ List<Spell> getSpells() {
		return spells;
	}

	@Override
	public /* @Nullable */ List<Weapon> getWeapons() {
		return weapons;
	}

	@Override
	public final int size() {
		return size;
	}

	@Override
	public List<? extends ItemWithRunics> getItemsOfKind(NonStackableItem nsi) {
		switch (nsi) {
		case ARMOR:
			return armors == null ? Collections.<ItemWithRunics>emptyList() : armors;
		case RING:
			return rings == null ? Collections.<ItemWithRunics>emptyList() : rings;
		case SHIELD:
			return shields == null ? Collections.<ItemWithRunics>emptyList() : shields;
		case SPELL:
			return spells == null ? Collections.<ItemWithRunics>emptyList() : spells;
		case WEAPON:
			return weapons == null ? Collections.<ItemWithRunics>emptyList() : weapons;
		}
		throw Exceptions.newUnmatchedISE(nsi);
	}

	@Override
	public final boolean acceptsAdditional(ItemKind itemKind) {
		return !atMax(itemKind);
	}

	@Override
	public final boolean atMax(ItemKind itemKind) {
		/* We don't distinguish items */
		return maxNbItems <= size;
	}

	@Override
	public InventoryAddResult add(Item item) {
		final ItemKind ik = item.getItemKind();
		if (atMax(ik))
			return new InventoryAddResult.Impl(false, false, false, false);

		ensureCollection(ik);

		InventoryAddResult result = null;

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			final boolean added = bombs.add(k);
			assert added;
			result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case RING: {
			final Ring ring = (Ring) item;
			final boolean added = rings.add(ring);
			assert added;
			if (wornRings == null)
				wornRings = new Ring[nbFingers];
			int equipped = -1;
			for (int i = 0; i < wornRings.length; i++) {
				if (wornRings[i] == null) {
					wornRings[i] = (Ring) item;
					equipped = i;
					break;
				}
			}
			if (0 < equipped) {
				final boolean right = isRightHandRingIndex(equipped);
				result = new InventoryAddResult.Impl(true, true, right, !right);
			} else
				result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			final boolean added = runics.add(k);
			assert added;
			result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case WEAPON: {
			final Weapon w = (Weapon) item;
			final boolean added = weapons.add(w);
			assert added;
			if (firstHand == null) {
				/* Automatically equip it */
				if (firstHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					result = new InventoryAddResult.Impl(true, false, false, false);
				} else {
					firstHand = w;
					/* Added and equipped on right hand */
					result = new InventoryAddResult.Impl(true, true, true, false);
				}
			} else if (secondHand == null) {
				if (secondHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					result = new InventoryAddResult.Impl(true, false, false, false);
				} else {
					secondHand = w;
					/* Added and equipped on left hand */
					result = new InventoryAddResult.Impl(true, true, false, true);
				}
			} else
				/* Added, but not equipped */
				result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case POTION: {
			final Potion k = (Potion) item;
			final boolean added = potions.add(k);
			assert added;
			result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = spells.add(s);
			assert added;
			result = new InventoryAddResult.Impl(true, false, false, false);
			break;
		}
		case ARMOR: {
			final Armor a = (Armor) item;
			final boolean added = armors.add(a);
			assert added;
			final boolean equip = wornArmor == null;
			if (equip) {
				/* Automatically equip it */
				wornArmor = a;
			}
			result = new InventoryAddResult.Impl(true, equip, false, false);
			break;
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final boolean added = shields.add(s);
			assert added;
			final boolean equip = secondHand == null;
			if (equip) {
				/* Equip automatically */
				secondHand = (ItemWithRunics) item;
			}
			result = new InventoryAddResult.Impl(true, equip, false, false);
			break;
		}
		}
		if (result == null)
			throw Exceptions.newUnmatchedISE(item.getItemKind());

		if (result.added())
			size += 1;

		return result;
	}

	@Override
	public int addBombs(BombKind k, int count) {
		assert invariant();
		final int possible = Math.max((maxNbItems - size), count);
		ensureCollection(ItemKind.BOMB);
		bombs.multiAdd(k, possible);
		size += possible;
		assert invariant();
		return possible;
	}

	@Override
	public int addPotions(Potion k, int count) {
		assert invariant();
		final int possible = Math.max((maxNbItems - size), count);
		ensureCollection(ItemKind.POTION);
		potions.multiAdd(k, possible);
		size += possible;
		assert invariant();
		return possible;
	}

	@Override
	public int addRunics(RunicKind k, int count) {
		final int possible = Math.max((maxNbItems - size), count);
		assert invariant();
		ensureCollection(ItemKind.RUNIC);
		runics.multiAdd(k, possible);
		size += possible;
		assert invariant();
		return possible;
	}

	@Override
	public void replace(ItemWithRunics inThere, ItemWithRunics novel) {
		final ItemKind ik = inThere.getItemKind();
		if (ik != novel.getItemKind()) {
			Global.errLog(Tags.INVENTORY, "Cannot replace a " + ik + " by " + novel.getItemKind());
			return;
		}

		switch (inThere.getIWRKind()) {
		case ARMOR:
			replace(armors, (Armor) inThere, (Armor) novel);
			if (wornArmor == inThere)
				wornArmor = (Armor) novel;
			return;
		case RING:
			replace(rings, (Ring) inThere, (Ring) novel);
			Arrays.replaceAll(wornRings, inThere, novel, false);
			return;
		case SHIELD:
			replace(shields, (Shield) inThere, (Shield) novel);
			if (secondHand == inThere)
				secondHand = novel;
			return;
		case SPELL:
			replace(spells, (Spell) inThere, (Spell) novel);
			return;
		case WEAPON:
			replace(weapons, (Weapon) inThere, (Weapon) novel);
			if (firstHand == inThere)
				firstHand = (Weapon) novel;
			if (secondHand == inThere)
				secondHand = novel;
			return;
		}
		throw Exceptions.newUnmatchedISE(inThere.getIWRKind());
	}

	@Override
	public void addPositiveRunic(RunicKind rk, int level) {
		if (level < 0) {
			Global.errLog(Tags.INVENTORY, "Unexpected state in " + getClass().getSimpleName() + "::addPositiveRunic");
			return;
		} else if (level == 0) {
			/* Nothing to do */
			return;
		} else {
			ensureCollection(ItemKind.RUNIC);
			runics.multiAdd(rk, level);
		}
	}

	@Override
	public List<Item> getAll(boolean onlyEligibleToRunics) {
		final List<Item> result = Lists.newArrayListWithExpectedSize(size());
		/* This implementation, because we want 'worn' items first */
		if (firstHand != null)
			result.add(firstHand);
		if (secondHand != null)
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

		/* Go on with unequipped stuff */
		pourUnequipped(weapons, result);
		pourUnequipped(armors, result);
		pourUnequipped(shields, result);
		pourUnequipped(spells, result);
		pourUnequipped(rings, result);

		if (runics != null) {
			for (RunicKind k : runics.keySet()) {
				final int count = runics.count(k);
				Lists.multiAdd(result, IRunic.Util.getReadOnlyLevel1(k), count);
			}
		}
		if (!onlyEligibleToRunics && bombs != null) {
			for (BombKind k : bombs.keySet()) {
				final int count = bombs.count(k);
				Lists.multiAdd(result, Bombs.getReadOnly(k), count);
			}
		}
		if (!onlyEligibleToRunics && potions != null) {
			for (Potion k : potions.keySet()) {
				final int count = potions.count(k);
				Lists.multiAdd(result, k, count);
			}
		}
		assert Lists.noNull(result);
		return result;
	}

	@Override
	public int getNbNonBlankSpells() {
		if (spells == null)
			return 0;
		int result = 0;
		final int nbs = spells.size();
		for (int i = 0; i < nbs; i++) {
			final Spell spell = spells.get(i);
			if (!spell.isBlank())
				result++;
		}
		return result;
	}

	@Override
	public SimpleInventory deepClone() {
		final SimpleInventory result = new SimpleInventory(maxNbItems, nbFingers);
		result.armors = clone(armors);
		result.rings = clone(rings);
		result.shields = clone(shields);
		result.spells = clone(spells);
		result.bombs = bombs == null ? null : EnumMultiset.copyOf(bombs, BombKind.class);
		result.potions = potions == null ? null : EnumMultiset.copyOf(potions, Potion.class);
		result.runics = runics == null ? null : EnumMultiset.copyOf(runics, RunicKind.class);
		return result;
	}

	@Override
	public void removeNonPotionNonBombNonRunic(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case RING:
			com.hgames.lib.collection.Collections.remove(rings, (Ring) item);
			break;
		case SHIELD:
			com.hgames.lib.collection.Collections.remove(shields, (Shield) item);
			break;
		case ARMOR:
			com.hgames.lib.collection.Collections.remove(armors, (Armor) item);
			break;
		case SPELL:
			com.hgames.lib.collection.Collections.remove(spells, (Spell) item);
			break;
		case WEAPON:
			com.hgames.lib.collection.Collections.remove(weapons, (Weapon) item);
			break;
		case BOMB:
		case RUNIC:
		case POTION:
			Global.errLog(Tags.INVENTORY,
					"Inventory::removeNonPotionNonBombNonRunic(Item) should not be called on: " + item);
			return;
		}

		unequip(item);
	}

	@Override
	public boolean removeOne(Potion k) {
		final boolean done = potions != null && potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in SimpleInventory::removeOne(PotionKind)");
		return done;
	}

	@Override
	public boolean removeOne(BombKind k) {
		final boolean done = bombs != null && bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in SimpleInventory::removeOne(BombKind)");
		return done;
	}

	@Override
	public boolean removeOne(RunicKind k) {
		final boolean done = runics != null && runics.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in SimpleInventory::removeOne(RunicKind)");
		return done;
	}

	@Override
	protected EnumMultiset<?> getMultiset(StackableItem si) {
		switch (si) {
		case BOMB:
			return bombs;
		case POTION:
			return potions;
		case RUNIC:
			return runics;
		}
		throw Exceptions.newUnmatchedISE(si);
	}

	@Override
	protected int capacity() {
		return maxNbItems;
	}

	protected boolean invariant() {
		return size <= maxNbItems;
	}

	/**
	 * Allocates the collection containing instances of {@code ik}, if necessary.
	 * 
	 * @param ik
	 */
	private void ensureCollection(ItemKind ik) {
		switch (ik) {
		case ARMOR:
			if (armors == null)
				armors = Lists.newArrayList();
			return;
		case BOMB:
			if (bombs == null)
				bombs = EnumMultiset.noneOf(BombKind.class);
			return;
		case POTION:
			if (potions == null)
				potions = EnumMultiset.noneOf(Potion.class);
			return;
		case RING:
			if (rings == null)
				rings = Lists.newArrayList();
			return;
		case RUNIC:
			if (runics == null)
				runics = EnumMultiset.noneOf(RunicKind.class);
			return;
		case SHIELD:
			if (shields == null)
				shields = Lists.newArrayList();
			return;
		case SPELL:
			if (spells == null)
				spells = Lists.newArrayList();
			return;
		case WEAPON:
			if (weapons == null)
				weapons = Lists.newArrayList();
			return;
		}
		throw Exceptions.newUnmatchedISE(ik);
	}

	private void pourUnequipped(/* @Nullable */ List<? extends Item> items, Collection<Item> pouredInto) {
		if (items == null)
			return;
		final int sz = items.size();
		for (int i = 0; i < sz; i++) {
			final Item item = items.get(i);
			if (item != null && !isEquipped(item))
				pouredInto.add(item);
		}
	}

	private static <T> /* @Nullable */ List<T> clone(/* @Nullable */ List<T> in) {
		if (in == null)
			return null;
		final int sz = in.size();
		final List<T> result = Lists.newArrayListWithExpectedSize(sz);
		for (int i = 0; i < sz; i++)
			result.add(in.get(i));
		return result;
	}

	private static <T> boolean replace(List<T> list, T inThere, T novel) {
		if (list == null)
			return false;
		final int idx = list.indexOf(inThere);
		if (idx < 0)
			return false;
		else {
			list.set(idx, novel);
			return true;
		}
	}

}
