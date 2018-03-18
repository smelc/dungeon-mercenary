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
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.misc.MiscItemKind;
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
	protected /* @Nullable */ List<MiscItem> miscs;
	protected /* @Nullable */ List<Ring> rings;
	protected /* @Nullable */ List<Shield> shields;
	protected /* @Nullable */ List<Spell> spells;
	protected /* @Nullable */ List<Weapon> weapons;
	protected /* @Nullable */ EnumMultiset<BombKind> bombs;
	protected /* @Nullable */ EnumMultiset<Potion> potions;
	protected /* @Nullable */ EnumMultiset<RunicKind> runics;

	/** The maximum allowed value of {@code size} (inclusive) */
	protected final int maxNbItems;

	private static final long serialVersionUID = 5049327872150179107L;

	/**
	 * @param nbItems
	 *            The maximum number of items that this inventory may contain.
	 * @param nbFingers
	 */
	public SimpleInventory(int nbItems, int nbFingers) {
		super(nbFingers);
		this.maxNbItems = nbItems;
	}

	/** All arguments are nullable. */
	public SimpleInventory(int nbItems, int nbFingers, List<Armor> armors, List<MiscItem> miscs, List<Ring> rings,
			List<Shield> shields, List<Spell> spells, List<Weapon> weapons, EnumMultiset<BombKind> bombs,
			EnumMultiset<Potion> potions, EnumMultiset<RunicKind> runics) {
		this(nbItems, nbFingers);
		this.armors = armors;
		this.miscs = miscs;
		this.rings = rings;
		this.shields = shields;
		this.spells = spells;
		this.weapons = weapons;
		this.bombs = bombs;
		this.potions = potions;
		this.runics = runics;
	}

	@Override
	public IInventory ensureSpace(ItemKind ik, int count) {
		if (acceptsAdditionals(ik, count))
			return this;
		final int free = capacity() - size();
		assert 0 <= free;
		assert free < count;
		final IInventory result = new SimpleInventory(capacity() + (count - free), nbFingers);
		pourInto(result);
		assert result.acceptsAdditionals(ik, count);
		return result;
	}

	@Override
	public /* @Nullable */ EnumMultiset<BombKind> getBombs() {
		return bombs;
	}

	@Override
	public /* @Nullable */ List<MiscItem> getMiscs() {
		return miscs;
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
	public List<? extends Item> getItemsOfKind(NonStackableItem nsi) {
		switch (nsi) {
		case ARMOR:
			return armors == null ? Collections.<Armor>emptyList() : armors;
		case MISC:
			return miscs == null ? Collections.<MiscItem>emptyList() : miscs;
		case RING:
			return rings == null ? Collections.<Ring>emptyList() : rings;
		case SHIELD:
			return shields == null ? Collections.<Shield>emptyList() : shields;
		case SPELL:
			return spells == null ? Collections.<Spell>emptyList() : spells;
		case WEAPON:
			return weapons == null ? Collections.<Weapon>emptyList() : weapons;
		}
		throw Exceptions.newUnmatchedISE(nsi);
	}

	@Override
	public boolean hasGlobalSizeBound() {
		return true;
	}

	@Override
	public final boolean acceptsAdditionals(ItemKind itemKind, int count) {
		return size() + count <= maxNbItems;
	}

	@Override
	public final boolean atMax(ItemKind itemKind) {
		/* We don't distinguish items */
		assert invariant();
		return size() == maxNbItems;
	}

	@Override
	public InventoryAddResult add(Item item) {
		final ItemKind ik = item.getItemKind();
		if (atMax(ik))
			return InventoryAddResult.get(false, false, false, false);

		ensureCollection(ik);

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			/* non-null by ensureCollection */
			final boolean added = bombs.add(k);
			assert added;
			return InventoryAddResult.get(true, false, false, false);
		}
		case MISC: {
			final MiscItem mi = (MiscItem) item;
			/* non-null by ensureCollection */
			final boolean added = miscs.add(mi);
			assert added;
			return InventoryAddResult.get(added, false, false, false);
		}
		case RING: {
			final Ring ring = (Ring) item;
			/* non-null by ensureCollection */
			final boolean added = rings.add(ring);
			assert added;
			return InventoryAddResult.get(added, equipIfPossible(ring));
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			/* non-null by ensureCollection */
			final boolean added = runics.add(k);
			assert added;
			return InventoryAddResult.get(true, false, false, false);
		}
		case WEAPON: {
			final Weapon w = (Weapon) item;
			/* non-null by ensureCollection */
			final boolean added = weapons.add(w);
			assert added;
			return InventoryAddResult.get(added, equipIfPossible(w));
		}
		case POTION: {
			final Potion k = (Potion) item;
			/* non-null by ensureCollection */
			final boolean added = potions.add(k);
			assert added;
			return InventoryAddResult.get(true, false, false, false);
		}
		case SPELL: {
			final Spell s = (Spell) item;
			/* non-null by ensureCollection */
			final boolean added = spells.add(s);
			assert added;
			return InventoryAddResult.get(true, false, false, false);
		}
		case ARMOR: {
			final Armor a = (Armor) item;
			/* non-null by ensureCollection */
			final boolean added = armors.add(a);
			assert added;
			return InventoryAddResult.get(added, equipIfPossible(a));
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			/* non-null by ensureCollection */
			final boolean added = shields.add(s);
			return InventoryAddResult.get(added, equipIfPossible(s));
		}
		}
		throw Exceptions.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public int addBombs(BombKind k, int count) {
		assert invariant();
		final int possible = Math.min(maxNbItems - size(), count);
		ensureCollection(ItemKind.BOMB);
		final int szBefore = bombs.size();
		bombs.multiAdd(k, possible);
		assert invariant();
		return bombs.size() - szBefore;
	}

	@Override
	public int addPotions(Potion k, int count) {
		assert invariant();
		final int possible = Math.min(maxNbItems - size(), count);
		ensureCollection(ItemKind.POTION);
		final int szBefore = potions.size();
		potions.multiAdd(k, possible);
		assert invariant();
		return potions.size() - szBefore;
	}

	@Override
	public int addRunics(RunicKind k, int count) {
		final int possible = Math.min(maxNbItems - size(), count);
		assert invariant();
		ensureCollection(ItemKind.RUNIC);
		final int szBefore = runics.size();
		runics.multiAdd(k, possible);
		assert invariant();
		return runics.size() - szBefore;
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
	public int getNbMiscItems(MiscItemKind mik) {
		if (miscs == null)
			return 0;
		int result = 0;
		final int sz = miscs.size();
		for (int i = 0; i < sz; i++) {
			final MiscItem mi = miscs.get(i);
			if (mi != null && mi.getMiscItemKind() == mik)
				result++;
		}
		return result;
	}

	@Override
	public void removeNonStackable(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case ARMOR:
			com.hgames.lib.collection.Collections.remove(armors, (Armor) item);
			break;
		case MISC:
			com.hgames.lib.collection.Collections.remove(miscs, (MiscItem) item);
			break;
		case RING:
			com.hgames.lib.collection.Collections.remove(rings, (Ring) item);
			break;
		case SHIELD:
			com.hgames.lib.collection.Collections.remove(shields, (Shield) item);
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

		if (item.equipable())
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
	public SimpleInventory shallowClone() {
		final SimpleInventory result = new SimpleInventory(maxNbItems, nbFingers);
		pourInto(result);

		assert result.size() == size();
		assert com.hgames.lib.collection.Collections.equivalent(result.weapons, weapons);
		assert com.hgames.lib.collection.Collections.equivalent(result.armors, armors);
		assert com.hgames.lib.collection.Collections.equivalent(result.shields, shields);
		assert com.hgames.lib.collection.Collections.equivalent(result.rings, rings);
		assert com.hgames.lib.collection.Collections.equivalent(result.spells, spells);
		assert com.hgames.lib.collection.Collections.equivalent(result.bombs, bombs);
		assert com.hgames.lib.collection.Collections.equivalent(result.potions, potions);
		assert com.hgames.lib.collection.Collections.equivalent(result.runics, runics);

		return result;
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
		return size() <= maxNbItems;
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
		case MISC:
			if (miscs == null)
				miscs = Lists.newArrayList();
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
