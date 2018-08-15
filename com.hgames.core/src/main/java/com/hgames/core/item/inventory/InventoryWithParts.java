package com.hgames.core.item.inventory;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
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
import com.hgames.core.item.misc.MiscItemKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.lib.Arrays;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.inventory.BoundedList;
import com.hgames.rhogue.inventory.InventoryPart;
import com.hgames.rhogue.inventory.StackableInventoryPart;

/**
 * An inventory where the size of each item is bounded.
 * 
 * @author smelC
 * 
 * @see BrogueLikeInventories
 */
public final class InventoryWithParts extends SkeletalInventory {

	/** Armors. The worn one (if any) is in there. */
	protected final BoundedList<Armor> armors;
	protected final StackableInventoryPart<BombKind> bombs;
	protected final BoundedList<MiscItem> miscs;
	protected final StackableInventoryPart<Potion> potions;
	/** Rings. The equipped ones (if any) is in there. */
	protected final BoundedList<Ring> rings;
	protected final StackableInventoryPart<RunicKind> runics;
	/** Shields. The equipped one (if any) is in there. */
	protected final BoundedList<Shield> shields;
	protected final BoundedList<Spell> spells;
	/** Weapons. The wielded ones (if any) are in there. */
	protected final BoundedList<Weapon> weapons;

	/* /!\ If a field is added, complete method 'present' /!\ */

	public static final InventoryWithParts EMPTY = new InventoryWithParts(0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

	private static final BoundedList<Armor> IMMUT_EMPTY_ARMORS = new BoundedList<Armor>(0);

	private static final StackableInventoryPart<BombKind> IMMUT_EMPTY_BOMBS = new StackableInventoryPart<BombKind>(
			BombKind.class, 0);

	private static final BoundedList<MiscItem> IMMUT_EMPTY_MISCS = new BoundedList<MiscItem>(0);

	private static final StackableInventoryPart<Potion> IMMUT_EMPTY_POTIONS = new StackableInventoryPart<Potion>(
			Potion.class, 0);

	private static final BoundedList<Ring> IMMUT_EMPTY_RINGS = new BoundedList<Ring>(0);

	private static final StackableInventoryPart<RunicKind> IMMUT_EMPTY_RUNICS = new StackableInventoryPart<RunicKind>(
			RunicKind.class, 0);

	private static final BoundedList<Shield> IMMUT_EMPTY_SHIELDS = new BoundedList<Shield>(0);

	private static final BoundedList<Spell> IMMUT_EMPTY_SPELLS = new BoundedList<Spell>(0);

	private static final BoundedList<Weapon> IMMUT_EMPTY_WEAPONS = new BoundedList<Weapon>(0);

	private static final long serialVersionUID = 8481599471328715125L;

	/**
	 * @param nbWeapons
	 *            The maximum number of weapons that this inventory accepts. This
	 *            number includes the weapons being wielded.
	 * @param nbArmors
	 *            The maximum number of armors that this inventory accepts. This
	 *            number includes the armor being worn.
	 * @param nbShields
	 *            The maximum number of shield that this inventory accepts. This
	 *            number includes the shield being worn.
	 * @param nbPotions
	 *            The maximum number of potions that this inventory accepts.
	 * @param nbBombs
	 *            The maximum number of bombs that this inventory accepts.
	 * @param nbRings
	 *            The maximum number of rings that this inventory accepts.
	 * @param nbFingers
	 *            The maximum number of rings that this character can put.
	 * @param nbRunics
	 *            The maximum number of runics that this inventory accepts or
	 *            anything negative for being unbounded.
	 * @param nbMiscs
	 *            The maximum number of miscellaneous items that this inventory
	 *            accepts.
	 */
	public InventoryWithParts(int nbWeapons, int nbArmors, int nbShields, int nbSpells, int nbPotions, int nbBombs,
			int nbRings, int nbFingers, int nbRunics, int nbMiscs) {
		super(nbFingers);
		this.weapons = nbWeapons == 0 ? IMMUT_EMPTY_WEAPONS : new BoundedList<Weapon>(nbWeapons);
		this.armors = nbArmors == 0 ? IMMUT_EMPTY_ARMORS : new BoundedList<Armor>(nbArmors);
		this.shields = nbShields == 0 ? IMMUT_EMPTY_SHIELDS : new BoundedList<Shield>(nbShields);
		this.rings = nbRings == 0 ? IMMUT_EMPTY_RINGS : new BoundedList<Ring>(nbRings);
		this.spells = nbSpells == 0 ? IMMUT_EMPTY_SPELLS : new BoundedList<Spell>(nbSpells);
		this.miscs = nbMiscs == 0 ? IMMUT_EMPTY_MISCS : new BoundedList<MiscItem>(nbMiscs);
		this.bombs = nbBombs == 0 ? IMMUT_EMPTY_BOMBS : new StackableInventoryPart<BombKind>(BombKind.class, nbBombs);
		this.potions = nbPotions == 0 ? IMMUT_EMPTY_POTIONS
				: new StackableInventoryPart<Potion>(Potion.class, nbPotions);
		this.runics = nbRunics == 0 ? IMMUT_EMPTY_RUNICS
				: new StackableInventoryPart<RunicKind>(RunicKind.class, nbRunics);
	}

	@Override
	public boolean acceptsAdditionals(Item.ItemKind itemKind, int count) {
		final InventoryPart<?> part = getPart(itemKind);
		return part.size() + count <= part.getBound();
	}

	/**
	 * Adds this item to the inventory, possibly equipping it.
	 * 
	 * @param item
	 * @result What was done.
	 */
	@Override
	public InventoryAddResult add(Item item) {
		final ItemKind ik = item.getItemKind();
		if (getPart(ik).atMax())
			return InventoryAddResult.get(false, false, false, false);

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			final boolean added = bombs.add(k);
			return InventoryAddResult.get(added, false, false, false);
		}
		case MISC: {
			final MiscItem mi = (MiscItem) item;
			final boolean added = miscs.add(mi);
			assert added;
			return InventoryAddResult.get(added, false, false, false);
		}
		case RING: {
			final Ring ring = (Ring) item;
			final boolean added = rings.add(ring);
			assert added;
			final InventoryEquipResult ier = equipIfPossible(ring);
			return InventoryAddResult.get(added, ier);
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			final boolean added = runics.add(k);
			return InventoryAddResult.get(added, false, false, false);
		}
		case WEAPON: {
			final Weapon w = (Weapon) item;
			final boolean added = weapons.add(w);
			assert added;
			final InventoryEquipResult ier = equipIfPossible(w);
			return InventoryAddResult.get(added, ier);
		}
		case POTION: {
			final Potion k = (Potion) item;
			final boolean added = potions.add(k);
			return InventoryAddResult.get(added, false, false, false);
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = spells.add(s);
			return InventoryAddResult.get(added, false, false, false);
		}
		case ARMOR: {
			final Armor a = (Armor) item;
			final boolean added = armors.add(a);
			final InventoryEquipResult ier = equipIfPossible(a);
			return InventoryAddResult.get(added, ier);
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final boolean added = shields.add(s);
			final InventoryEquipResult ier = equipIfPossible(s);
			return InventoryAddResult.get(added, ier);
		}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	/** @return The number of bombs added */
	@Override
	public int addBombs(BombKind k, final int count) {
		int result = 0;
		int c = count;
		while (0 < c) {
			final boolean added = bombs.add(k);
			if (added)
				result++;
			else
				break;
			c--;
		}
		return result;
	}

	@Override
	public void addPositiveRunic(RunicKind rk, int level) {
		if (level < 0) {
			Global.errLog(Tags.INVENTORY, "Unexpected state in Inventory::addPositiveRunic");
			return;
		} else if (level == 0) {
			/* Nothing to do */
			return;
		} else {
			runics.multiAdd(rk, level);
		}
	}

	/** @return The number of potions added */
	@Override
	public int addPotions(Potion k, final int count) {
		int result = 0;
		int c = count;
		while (0 < c) {
			final boolean added = potions.add(k);
			if (added)
				result++;
			else
				break;
			c--;
		}
		return result;
	}

	/** @return The number of potions added */
	@Override
	public int addRunics(RunicKind k, final int count) {
		int result = 0;
		int c = count;
		while (0 < c) {
			final boolean added = runics.add(k);
			if (added)
				result++;
			else
				break;
			c--;
		}
		return result;
	}

	@Override
	public boolean atMax(Item.ItemKind itemKind) {
		return getPart(itemKind).atMax();
	}

	@Override
	public int capacity() {
		return weapons.getBound() + armors.getBound() + shields.getBound() + rings.getBound() + spells.getBound()
				+ bombs.getBound() + potions.getBound() + runics.getBound();
	}

	@Override
	public IInventory ensureSpace(ItemKind ik, int count) {
		if (acceptsAdditionals(ik, count))
			return this;
		final int free = capacity() - size();
		assert 0 <= free;
		assert free < count;
		final int nbWeapons = weapons.getBound() + (ik == ItemKind.WEAPON ? count : 0);
		final int nbArmors = armors.getBound() + (ik == ItemKind.ARMOR ? count : 0);
		final int nbShields = shields.getBound() + (ik == ItemKind.SHIELD ? count : 0);
		final int nbSpells = spells.getBound() + (ik == ItemKind.SPELL ? count : 0);
		final int nbPotions = potions.getBound() + (ik == ItemKind.POTION ? count : 0);
		final int nbBombs = bombs.getBound() + (ik == ItemKind.BOMB ? count : 0);
		final int nbRings = rings.getBound() + (ik == ItemKind.RING ? count : 0);
		final int nbRunics = runics.getBound() + (ik == ItemKind.RUNIC ? count : 0);
		final int nbMiscs = miscs.getBound() + (ik == ItemKind.MISC ? count : 0);
		final IInventory result = new InventoryWithParts(nbWeapons, nbArmors, nbShields, nbSpells, nbPotions, nbBombs,
				nbRings, nbFingers, nbRunics, nbMiscs);
		pourInto(result);
		assert result.acceptsAdditionals(ik, count);
		return result;
	}

	@Override
	public List<Item> getAll(boolean onlyEligibleToRunics) {
		final List<Item> result = Lists.newArrayList();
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
		final List<Item> tmp = new ArrayList<>();
		weapons.pourInto(tmp);
		armors.pourInto(tmp);
		shields.pourInto(tmp);
		spells.pourInto(tmp);
		rings.pourInto(tmp);
		final int bound = tmp.size();
		for (int i = 0; i < bound; i++) {
			final Item item = tmp.get(i);
			if (!isEquipped(item))
				result.add(item);
		}
		if (runics != null) {
			for (RunicKind k : runics.keySet()) {
				final int count = runics.count(k);
				Lists.multiAdd(result, IRunic.Util.getReadOnlyLevel1(k), count);
			}
		}
		if (!onlyEligibleToRunics) {
			for (BombKind k : bombs.keySet()) {
				final int count = bombs.count(k);
				Lists.multiAdd(result, Bombs.getReadOnly(k), count);
			}
		}
		if (!onlyEligibleToRunics) {
			for (Potion k : potions.keySet()) {
				final int count = potions.count(k);
				Lists.multiAdd(result, k, count);
			}
		}
		assert Lists.noNull(result);
		return result;
	}

	@Override
	public List<Armor> getArmors() {
		return armors;
	}

	@Override
	public /* @Nullable */ EnumMultiset<BombKind> getBombs() {
		return bombs;
	}

	@Override
	public List<? extends Item> getItemsOfKind(NonStackableItem nsi) {
		switch (nsi) {
		case ARMOR:
			return armors;
		case MISC:
			return miscs;
		case RING:
			return rings;
		case SHIELD:
			return shields;
		case SPELL:
			return spells;
		case WEAPON:
			return weapons;
		}
		throw Utils.newUnmatchedISE(nsi);
	}

	@Override
	public List<MiscItem> getMiscs() {
		return miscs;
	}

	@Override
	public int getNbMiscItems(MiscItemKind mik) {
		if (miscs == null)
			return 0;
		int result = 0;
		final int sz = miscs.size();
		for (int i = 0; i < sz; i++) {
			final MiscItem mi = miscs.get(sz);
			if (mi != null && mi.getMiscItemKind() == mik)
				result++;
		}
		return result;
	}

	@Override
	public int getNbNonBlankSpells() {
		if (spells == null)
			return 0;
		int result = 0;
		final int sz = spells.size();
		for (int i = 0; i < sz; i++) {
			final Spell spell = spells.get(i);
			if (spell != null && !spell.isBlank())
				result++;
		}
		return result;
	}

	@Override
	public /* @Nullable */ EnumMultiset<Potion> getPotions() {
		return potions;
	}

	@Override
	public List<Ring> getRings() {
		return rings;
	}

	@Override
	public /* @Nullable */ EnumMultiset<RunicKind> getRunics() {
		return runics;
	}

	@Override
	public List<Shield> getShields() {
		return shields;
	}

	@Override
	public List<Spell> getSpells() {
		return spells;
	}

	@Override
	public List<Weapon> getWeapons() {
		return weapons;
	}

	@Override
	public boolean hasGlobalSizeBound() {
		/* Bound is per item */
		return false;
	}

	@Override
	public void removeNonStackable(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case ARMOR:
			armors.remove(item);
			break;
		case MISC:
			miscs.remove(item);
			break;
		case RING:
			rings.remove(item);
			break;
		case SHIELD:
			shields.remove(item);
			break;
		case SPELL:
			spells.remove(item);
			break;
		case WEAPON:
			weapons.remove(item);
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
	public final boolean removeOne(BombKind k) {
		final boolean done = bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(BombKind)");
		return done;
	}

	@Override
	public final boolean removeOne(Potion k) {
		final boolean done = potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(PotionKind)");
		return done;
	}

	@Override
	public final boolean removeOne(RunicKind k) {
		final boolean done = runics.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(RunicKind)");
		return done;
	}

	/**
	 * Substitutes an item by another. They must be of the same kind.
	 * 
	 * @param inThere
	 * @param novel
	 */
	@Override
	public void replace(ItemWithRunics inThere, ItemWithRunics novel) {
		final ItemKind ik = inThere.getItemKind();
		if (ik != novel.getItemKind()) {
			Global.errLog(Tags.INVENTORY, "Cannot replace a " + ik + " by " + novel.getItemKind());
			return;
		}

		switch (inThere.getIWRKind()) {
		case ARMOR:
			armors.replace((Armor) inThere, (Armor) novel);
			if (wornArmor == inThere)
				wornArmor = (Armor) novel;
			return;
		case RING:
			rings.replace((Ring) inThere, (Ring) novel);
			Arrays.replaceAll(wornRings, inThere, novel, false);
			return;
		case SHIELD:
			shields.replace((Shield) inThere, (Shield) novel);
			if (secondHand == inThere)
				secondHand = novel;
			return;
		case SPELL:
			spells.replace((Spell) inThere, (Spell) novel);
			return;
		case WEAPON:
			weapons.replace((Weapon) inThere, (Weapon) novel);
			if (firstHand == inThere)
				firstHand = (Weapon) novel;
			if (secondHand == inThere)
				secondHand = novel;
			return;
		}
		throw Utils.newUnmatchedISE(inThere.getIWRKind());
	}

	@Override
	public InventoryWithParts shallowClone() {
		final InventoryWithParts result = new InventoryWithParts(weapons.getBound(), armors.getBound(),
				shields.getBound(), spells.getBound(), potions.getBound(), bombs.getBound(), rings.getBound(),
				nbFingers, runics.getBound(), miscs.getBound());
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
	@GwtIncompatible
	public String toString() {
		final StringBuilder buf = new StringBuilder();
		final List<Item> all = getAll(false);
		final int bound = all.size();
		for (int i = 0; i < bound; i++) {
			buf.append(all.get(i).toString());
			if (i < bound - 1)
				buf.append(System.getProperty("line.separator"));
		}
		return buf.toString();
	}

	@Override
	protected /* @Nullable */ EnumMultiset<?> getMultiset(IInventory.StackableItem si) {
		switch (si) {
		case BOMB:
			return bombs;
		case POTION:
			return potions;
		case RUNIC:
			return runics;
		}
		throw Utils.newUnmatchedISE(si);
	}

	protected InventoryItemDisplay<IColor> toDisplay(ItemPresenter<?> ip, Item i, int count) {
		return new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, count, true));
	}

	private /* @Nullable */ InventoryPart<?> getPart(ItemKind k) {
		switch (k) {
		case ARMOR:
			return armors;
		case BOMB:
			return bombs;
		case MISC:
			return miscs;
		case POTION:
			return potions;
		case RING:
			return rings;
		case RUNIC:
			return runics;
		case SHIELD:
			return shields;
		case SPELL:
			return spells;
		case WEAPON:
			return weapons;
		}
		throw Utils.newUnmatchedISE(k);
	}

	protected static <E> boolean contains(E[] objs, E e) {
		if (objs == null)
			return false;
		for (int i = 0; i < objs.length; i++) {
			if (objs[i] == e)
				return true;
		}
		return false;
	}
}
