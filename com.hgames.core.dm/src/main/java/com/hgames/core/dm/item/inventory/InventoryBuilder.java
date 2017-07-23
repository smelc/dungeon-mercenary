package com.hgames.core.dm.item.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.InventoryAddResult;
import com.hgames.core.dm.item.armor.Armor;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.ring.Ring;
import com.hgames.core.dm.item.shield.Shield;
import com.hgames.core.dm.item.spell.Spell;
import com.hgames.core.dm.item.weapon.Weapon;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public class InventoryBuilder {

	private /* @Nullable */ List<Weapon> weapons;
	private /* @Nullable */ List<Armor> armors;
	private /* @Nullable */ List<Shield> shields;
	private /* @Nullable */ List<Spell> spells;
	private /* @Nullable */ EnumMultiset<PotionKind> potions;
	private /* @Nullable */ List<Ring> rings;
	private /* @Nullable */ EnumMultiset<BombKind> bombs;
	private /* @Nullable */ EnumMultiset<RunicKind> runics;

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

	public void addPotion(PotionKind k) {
		if (potions == null)
			potions = EnumMultiset.noneOf(PotionKind.class);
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

	public Inventory build() {
		final Inventory result = new Inventory(size(weapons), size(armors), size(shields), size(spells),
				size(potions), size(bombs), size(rings), 2, size(runics));
		if (weapons != null) {
			for (Weapon i : weapons) {
				final InventoryAddResult add = result.add(i);
				assert add.added();
			}
		}
		if (armors != null) {
			for (Armor i : armors) {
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
		if (potions != null) {
			for (PotionKind k : PotionKind.values()) {
				int i = potions.count(k);
				final int added = result.addPotions(k, i);
				assert added == i;
			}
		}
		if (rings != null) {
			for (Ring i : rings) {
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
