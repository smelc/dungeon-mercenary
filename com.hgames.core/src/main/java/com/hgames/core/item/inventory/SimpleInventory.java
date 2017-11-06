package com.hgames.core.item.inventory;

import java.util.List;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.mutprimitive.MutableInt;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;

/**
 * An implementation of {@link Inventory} where the number of items is bounded
 * globally.
 * 
 * @author smelC
 */
public final class SimpleInventory extends SkeletalInventory {

	protected /* @Nullable */ List<Item> nonStackableItems;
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
	public void getSpells(List<Spell> acc) {
		if (nonStackableItems == null)
			return;
		final int sz = nonStackableItems.size();
		for (int i = 0; i < sz; i++) {
			final Item item = nonStackableItems.get(i);
			if (item instanceof Spell)
				acc.add((Spell) item);
		}
	}

	@Override
	public void getWeapons(List<Weapon> acc) {
		if (nonStackableItems == null)
			return;
		final int sz = nonStackableItems.size();
		for (int i = 0; i < sz; i++) {
			final Item item = nonStackableItems.get(i);
			if (item instanceof Weapon)
				acc.add((Weapon) item);
		}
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
	public final int size() {
		return size;
	}

	@Override
	public List<? extends ItemWithRunics> getItemsOfKind(ItemWithRunicKind iwr) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<ItemWithRunics> getItemsEligibleToRune(RunicKind rk) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean acceptAdditional(ItemKind itemKind) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean atMax(ItemKind itemKind) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public InventoryAddResult add(Item item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int addAll(List<Item> list) {
		// TODO Auto-generated method stub
		return 0;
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
	public boolean containsRunic(RunicKind k, int level) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public int count(StackableItem si) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int countWorn(RingKind rk) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNbNonBlankSpells() {
		if (nonStackableItems == null)
			return 0;
		final int sz = nonStackableItems.size();
		int result = 0;
		for (int i = 0; i < sz; i++) {
			final Item item = nonStackableItems.get(i);
			if (item instanceof Spell) {
				final Spell spell = (Spell) item;
				if (!spell.isBlank())
					result++;
			}
		}
		return result;
	}

	@Override
	public int getStrength() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getAwareness() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getSight() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getToughness() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public IInventory deepClone() {
		// TODO Auto-generated method stub
		return null;
	}

}
