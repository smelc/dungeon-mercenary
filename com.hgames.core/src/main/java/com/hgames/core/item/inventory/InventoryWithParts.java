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
 * @see Inventories
 */
public final class InventoryWithParts extends SkeletalInventory {

	/** Weapons. The wielded ones (if any) are in there. */
	protected final BoundedList<Weapon> weapons;
	/** Armors. The worn one (if any) is in there. */
	protected final BoundedList<Armor> armors;
	/** Shields. The equipped one (if any) is in there. */
	protected final BoundedList<Shield> shields;
	/** Rings. The equipped ones (if any) is in there. */
	protected final BoundedList<Ring> rings;
	protected final BoundedList<Spell> spells;
	protected final StackableInventoryPart<BombKind> bombs;
	protected final StackableInventoryPart<Potion> potions;
	protected final StackableInventoryPart<RunicKind> runics;

	/* /!\ If a field is added, complete method 'present' /!\ */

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
	 */
	public InventoryWithParts(int nbWeapons, int nbArmors, int nbShields, int nbSpells, int nbPotions, int nbBombs,
			int nbRings, int nbFingers, int nbRunics) {
		super(nbFingers);
		/*
		 * If a kind of item is added, SizeManager::getInventoryPanelWidth should likely
		 * be updated.
		 */
		this.weapons = nbWeapons == 0 ? IMMUT_EMPTY_WEAPONS : new BoundedList<Weapon>(nbWeapons);
		this.armors = nbArmors == 0 ? IMMUT_EMPTY_ARMORS : new BoundedList<Armor>(nbArmors);
		this.shields = nbShields == 0 ? IMMUT_EMPTY_SHIELDS : new BoundedList<Shield>(nbShields);
		this.rings = nbRings == 0 ? IMMUT_EMPTY_RINGS : new BoundedList<Ring>(nbRings);
		this.spells = nbSpells == 0 ? IMMUT_EMPTY_SPELLS : new BoundedList<Spell>(nbSpells);
		this.bombs = nbBombs == 0 ? IMMUT_EMPTY_BOMBS : new StackableInventoryPart<BombKind>(BombKind.class, nbBombs);
		this.potions = nbPotions == 0 ? IMMUT_EMPTY_POTIONS
				: new StackableInventoryPart<Potion>(Potion.class, nbPotions);
		this.runics = nbRunics == 0 ? IMMUT_EMPTY_RUNICS
				: new StackableInventoryPart<RunicKind>(RunicKind.class, nbRunics);
	}

	public static final InventoryWithParts EMPTY = new InventoryWithParts(0, 0, 0, 0, 0, 0, 0, 0, 0);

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
	public List<Armor> getArmors() {
		return armors;
	}

	@Override
	public List<Ring> getRings() {
		return rings;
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
	public int size() {
		int result = 0;
		for (ItemKind ik : ItemKind.values()) {
			switch (ik) {
			case ARMOR:
				result += armors.size();
				continue;
			case BOMB:
				result += bombs.size();
				continue;
			case POTION:
				result += potions.size();
				continue;
			case RING:
				result += rings.size();
				continue;
			case RUNIC:
				result += runics.size();
				continue;
			case SHIELD:
				result += shields.size();
				continue;
			case SPELL:
				result += spells.size();
				continue;
			case WEAPON:
				result += weapons.size();
				continue;
			}
			throw Utils.newUnmatchedISE(ik);
		}
		return result;
	}

	@Override
	public List<? extends ItemWithRunics> getItemsOfKind(NonStackableItem nsi) {
		switch (nsi) {
		case ARMOR:
			return armors;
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
	public boolean acceptsAdditional(Item.ItemKind itemKind) {
		return !getPart(itemKind).atMax();
	}

	@Override
	public boolean atMax(Item.ItemKind itemKind) {
		return getPart(itemKind).atMax();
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
			return new InventoryAddResult.Impl(false, false, false, false);

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			final boolean added = bombs.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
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
				return new InventoryAddResult.Impl(true, true, right, !right);
			} else
				return new InventoryAddResult.Impl(true, false, false, false);
		}
		case RUNIC: {
			final RunicKind k = ((IRunic) item).getRunicKind();
			final boolean added = runics.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case WEAPON: {
			final Weapon w = (Weapon) item;
			final boolean added = weapons.add(w);
			assert added;
			if (firstHand == null) {
				/* Automatically equip it */
				if (firstHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					return new InventoryAddResult.Impl(true, false, false, false);
				} else {
					firstHand = w;
					/* Added and equipped on right hand */
					return new InventoryAddResult.Impl(true, true, true, false);
				}
			} else if (secondHand == null) {
				if (secondHand == item) {
					Global.errLog(Tags.GAME, "Item got duplicated: " + item + ".");
					return new InventoryAddResult.Impl(true, false, false, false);
				} else {
					secondHand = w;
					/* Added and equipped on left hand */
					return new InventoryAddResult.Impl(true, true, false, true);
				}
			} else
				/* Added, but not equipped */
				return new InventoryAddResult.Impl(true, false, false, false);
		}
		case POTION: {
			final Potion k = (Potion) item;
			final boolean added = potions.add(k);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = spells.add(s);
			return new InventoryAddResult.Impl(added, false, false, false);
		}
		case ARMOR: {
			final Armor a = (Armor) item;
			final boolean added = armors.add(a);
			final boolean equip = wornArmor == null;
			if (equip) {
				/* Automatically equip it */
				wornArmor = a;
			}
			return new InventoryAddResult.Impl(added, equip, false, false);
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final boolean added = shields.add(s);
			final boolean equip = secondHand == null;
			if (equip) {
				/* Equip automatically */
				secondHand = (ItemWithRunics) item;
			}
			return new InventoryAddResult.Impl(added, equip, false, false);
		}
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	/** @return The number of bombs added */
	@Override
	public int addBombs(BombKind k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = bombs.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
	}

	/** @return The number of potions added */
	@Override
	public int addPotions(Potion k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = potions.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
	}

	/** @return The number of potions added */
	@Override
	public int addRunics(RunicKind k, int count) {
		int result = 0;
		while (0 < count) {
			final boolean added = runics.add(k);
			if (added)
				result++;
			else
				break;
			count--;
		}
		return result;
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
	public void removeNonPotionNonBombNonRunic(Item item) {
		final ItemKind ik = item.getItemKind();
		switch (ik) {
		case RING:
			rings.remove(item);
			break;
		case SHIELD:
			shields.remove(item);
			break;
		case ARMOR:
			armors.remove(item);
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
	public final boolean removeOne(Potion k) {
		final boolean done = potions.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(PotionKind)");
		return done;
	}

	@Override
	public final boolean removeOne(BombKind k) {
		final boolean done = bombs.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(BombKind)");
		return done;
	}

	@Override
	public final boolean removeOne(RunicKind k) {
		final boolean done = runics.remove(k);
		if (!done)
			Global.errLog(Tags.INVENTORY, "Unexpected state in InventoryWithParts::removeOne(RunicKind)");
		return done;
	}

	@Override
	public InventoryWithParts deepClone() {
		final InventoryWithParts result = new InventoryWithParts(weapons.getBound(), armors.getBound(),
				shields.getBound(), spells.getBound(), potions.getBound(), bombs.getBound(), rings.getBound(),
				nbFingers, runics.getBound());
		{
			final int sz = weapons.size();
			for (int j = 0; j < sz; j++) {
				final Weapon i = weapons.get(j);
				if (i != null) {
					final Weapon ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isWielded(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = armors.size();
			for (int j = 0; j < sz; j++) {
				final Armor i = armors.get(j);
				if (i != null) {
					final Armor ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isWorn(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = shields.size();
			for (int j = 0; j < sz; j++) {
				final Shield i = shields.get(j);
				if (i != null) {
					final Shield ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isEquipped(i))
						result.equip(ic);
				}
			}
		}
		{
			final int sz = rings.size();
			for (int j = 0; j < sz; j++) {
				final Ring i = rings.get(j);
				if (i != null) {
					final Ring ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					if (isEquipped(i)) {
						final InventoryEquipResult equipped = result.equip(ic);
						assert equipped.equipped;
					}
				}
			}
		}
		{
			final int sz = spells.size();
			for (int j = 0; j < sz; j++) {
				final Spell i = spells.get(j);
				if (i != null) {
					final Spell ic = i.deepClone();
					final InventoryAddResult added = result.add(ic);
					assert added.added();
					assert !isEquipped(i);
				}
			}
		}
		{
			for (BombKind k : BombKind.values()) {
				final int count = count(k);
				final int added = result.addBombs(k, count);
				assert added == count;
			}
		}
		{
			for (Potion k : Potion.values()) {
				final int count = count(k);
				final int added = result.addPotions(k, count);
				assert added == count;
			}
		}
		{
			for (RunicKind k : RunicKind.values()) {
				final int count = count(k);
				final int added = result.addRunics(k, count);
				assert added == count;
			}
		}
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

	protected InventoryItemDisplay<IColor> toDisplay(ItemPresenter<?> ip, Item i, int count) {
		return new InventoryItemDisplay<IColor>(i, ip.presentIColor(i, count));
	}

	@Override
	protected int capacity() {
		return weapons.getBound() + armors.getBound() + shields.getBound() + rings.getBound() + spells.getBound()
				+ bombs.getBound() + potions.getBound() + runics.getBound();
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

	private /* @Nullable */ InventoryPart<?> getPart(ItemKind k) {
		switch (k) {
		case ARMOR:
			return armors;
		case BOMB:
			return bombs;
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

	private static final BoundedList<Weapon> IMMUT_EMPTY_WEAPONS = new BoundedList<Weapon>(0);
	private static final BoundedList<Armor> IMMUT_EMPTY_ARMORS = new BoundedList<Armor>(0);
	private static final BoundedList<Shield> IMMUT_EMPTY_SHIELDS = new BoundedList<Shield>(0);
	private static final BoundedList<Spell> IMMUT_EMPTY_SPELLS = new BoundedList<Spell>(0);
	private static final BoundedList<Ring> IMMUT_EMPTY_RINGS = new BoundedList<Ring>(0);
	private static final StackableInventoryPart<BombKind> IMMUT_EMPTY_BOMBS = new StackableInventoryPart<BombKind>(
			BombKind.class, 0);
	private static final StackableInventoryPart<Potion> IMMUT_EMPTY_POTIONS = new StackableInventoryPart<Potion>(
			Potion.class, 0);
	private static final StackableInventoryPart<RunicKind> IMMUT_EMPTY_RUNICS = new StackableInventoryPart<RunicKind>(
			RunicKind.class, 0);
}
