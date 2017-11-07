package com.hgames.core.item.inventory;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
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
	public List<Weapon> getWeapons() {
		return weapons;
	}

	@Override
	public List<Spell> getSpells() {
		return spells;
	}

	@Override
	public final int size() {
		return size;
	}

	@Override
	public List<? extends ItemWithRunics> getItemsOfKind(NonStackableItem nsi) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public final boolean acceptAdditional(ItemKind itemKind) {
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

		switch (item.getItemKind()) {
		case BOMB: {
			final BombKind k = ((Bomb) item).getBombKind();
			final boolean added = bombs.add(k);
			assert added;
			return new InventoryAddResult.Impl(true, false, false, false);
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
			assert added;
			return new InventoryAddResult.Impl(true, false, false, false);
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
			assert added;
			return new InventoryAddResult.Impl(true, false, false, false);
		}
		case SPELL: {
			final Spell s = (Spell) item;
			final boolean added = spells.add(s);
			assert added;
			return new InventoryAddResult.Impl(true, false, false, false);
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
			return new InventoryAddResult.Impl(true, equip, false, false);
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
			return new InventoryAddResult.Impl(true, equip, false, false);
		}
		}
		throw Exceptions.newUnmatchedISE(item.getItemKind());
	}

	@Override
	public int addBombs(BombKind k, int count) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int addPotions(Potion k, int count) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int addRunics(RunicKind k, int count) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void replace(ItemWithRunics inThere, ItemWithRunics novel) {
		// TODO Auto-generated method stub

	}

	@Override
	public InventoryEquipResult equip(Item i) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean unequip(Item equiped) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean removeOne(Potion k) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean removeOne(BombKind k) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean removeOne(RunicKind k) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void removeNonPotionNonBombNonRunic(Item item) {
		// TODO Auto-generated method stub

	}

	@Override
	public void addPositiveRunic(RunicKind rk, int level) {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean tickTurn(int manyColorsLevel, MutableInt manyColorsContribution) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public <T> List<InventoryItemDisplay<IColor>> present(ItemPresenter<T> ip) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Item> getAll(boolean onlyEligibleToRunics) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean containsNonRunic(Item i) {
		// TODO Auto-generated method stub
		return false;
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

	private static <T> /* @Nullable */ List<T> clone(/* @Nullable */ List<T> in) {
		if (in == null)
			return null;
		final int sz = in.size();
		final List<T> result = Lists.newArrayListWithExpectedSize(sz);
		for (int i = 0; i < sz; i++)
			result.add(in.get(i));
		return result;
	}
}
