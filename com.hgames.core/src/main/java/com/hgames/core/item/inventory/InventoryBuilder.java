package com.hgames.core.item.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.lib.collection.Collections;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

/**
 * A builder for instances of {@link IIventory}. Doesn't support multiple calls
 * to {@link #build(int)}.
 * 
 * @author smelC
 */
public class InventoryBuilder {

	private /* @Nullable */ List<Armor> armors;
	private /* @Nullable */ List<Shield> shields;
	private /* @Nullable */ List<MiscItem> miscs;
	private /* @Nullable */ List<Spell> spells;
	private /* @Nullable */ List<Ring> rings;
	private /* @Nullable */ List<Weapon> weapons;
	private /* @Nullable */ EnumMultiset<BombKind> bombs;
	private /* @Nullable */ EnumMultiset<Potion> potions;
	private /* @Nullable */ EnumMultiset<RunicKind> runics;

	private boolean consumed = false;

	public static final int NB_FINGERS = 2;

	public InventoryBuilder() {

	}

	public static InventoryBuilder create() {
		return new InventoryBuilder();
	}

	public void addArmor(Armor i) {
		if (armors == null)
			armors = new ArrayList<Armor>();
		armors.add(i);
	}

	public void addBomb(BombKind k) {
		if (bombs == null)
			bombs = EnumMultiset.noneOf(BombKind.class);
		bombs.add(k);
	}

	public void addMisc(MiscItem mi) {
		if (miscs == null)
			miscs = Lists.newArrayList();
		miscs.add(mi);
	}

	public void addPotion(Potion k) {
		if (potions == null)
			potions = EnumMultiset.noneOf(Potion.class);
		potions.add(k);
	}

	public void addRing(Ring i) {
		if (rings == null)
			rings = new ArrayList<Ring>();
		rings.add(i);
	}

	public void addRunic(RunicKind k) {
		if (runics == null)
			runics = EnumMultiset.noneOf(RunicKind.class);
		runics.add(k);
	}

	public void addSpell(Spell i) {
		if (spells == null)
			spells = new ArrayList<Spell>();
		spells.add(i);
	}

	public void addWeapon(Weapon i) {
		if (weapons == null)
			weapons = new ArrayList<Weapon>();
		weapons.add(i);
	}

	/**
	 * This method should not be called multiple times when it returns instances of
	 * {@link SimpleInventory}.
	 * 
	 * @param size
	 *            Anything negative to use {@code InventoryWithParts} and auto
	 *            sizing. Otherwise use {@link SimpleInventory}. Use
	 *            {@link Integer.MAX_VALUE} to specify that the initial size should
	 *            be the maximum size.
	 * @return A freshly baked inventory.
	 */
	public IInventory build(int size) {
		if (size < 0)
			return buildInventoryWithParts();
		else {
			if (consumed)
				throw new IllegalStateException("This inventory builder should not be reused");
			consumed = true;
			final int sz = size == Integer.MAX_VALUE ? size() : size;
			final IInventory result = new SimpleInventory(sz, NB_FINGERS, armors, miscs, rings, shields, spells,
					weapons, bombs, potions, runics);
			final int nba = Collections.size(armors);
			final int nbm = Collections.size(miscs);
			final int nbr = Collections.size(rings);
			final int nbs = Collections.size(shields);
			final int nbw = Collections.size(weapons);
			final int nbu = result.autoEquip();
			final int sum = nba + nbm + nbr + nbs + nbw;
			if (nbu != sum) {
				Global.errLog(Tags.GAME, "Monster inventory could not be entirely auto equipped: " + sum
						+ " items to equip, " + result + " equipped");
				assert false;
			}
			return result;
		}
	}

	public IInventory buildSimpleTight() {
		return build(Integer.MAX_VALUE);
	}

	protected int size() {
		int result = 0;

		result += size(armors);
		result += size(miscs);
		result += size(potions);
		result += size(rings);
		result += size(shields);
		result += size(spells);
		result += size(weapons);

		result += size(bombs);
		result += size(potions);
		result += size(runics);

		return result;
	}

	private IInventory buildInventoryWithParts() {
		final InventoryWithParts result = new InventoryWithParts(size(weapons), size(armors), size(shields),
				size(spells), size(potions), size(bombs), size(rings), NB_FINGERS, size(runics), size(miscs));
		if (armors != null) {
			for (Armor i : armors) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (miscs != null) {
			for (MiscItem i : miscs) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (rings != null) {
			for (Ring i : rings) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (shields != null) {
			for (Shield i : shields) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (spells != null) {
			for (Spell i : spells) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (weapons != null) {
			for (Weapon i : weapons) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (bombs != null) {
			for (BombKind k : BombKind.values()) {
				int i = bombs.count(k);
				final int added = result.addBombs(k, i);
				assert added == i;
			}
		}
		if (potions != null) {
			for (Potion k : Potion.values()) {
				int i = potions.count(k);
				final int added = result.addPotions(k, i);
				assert added == i;
			}
		}
		if (runics != null) {
			for (RunicKind pk : RunicKind.values()) {
				int i = runics.count(pk);
				final int added = result.addRunics(pk, i);
				assert added == i;
			}
		}
		return result;
	}

	private static int size(Collection<?> collection) {
		return collection == null ? 0 : collection.size();
	}

	private static int size(EnumMultiset<?> es) {
		return es == null ? 0 : es.size();
	}

}
