package com.hgames.core.dm.player;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.IRace;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.IRunic;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.armor.Armor.ArmorKind;
import com.hgames.core.dm.item.armor.ArmorImpl;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.bomb.Bombs;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.item.ring.RingImpl;
import com.hgames.core.dm.item.ring.RingKind;
import com.hgames.core.dm.item.shield.Shield.ShieldKind;
import com.hgames.core.dm.item.shield.ShieldImpl;
import com.hgames.core.dm.item.spell.Spell.SpellKind;
import com.hgames.core.dm.item.spell.SpellImpl;
import com.hgames.core.dm.item.weapon.Weapons;
import com.hgames.core.dm.monster.AI;
import com.hgames.core.dm.monster.AI.AIState;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.team.Team;

/**
 * @author smelC
 */
public class Players {

	private static final int INITIAL_PLAYER_HEALTH = 30;

	/**
	 * @param x
	 *            The player's initial location.
	 * @param y
	 *            The player's initial location.
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IAnimate createPlayer(IRace race, String name, int x, int y, Team team, int depth,
			Class clazz) {
		final IAnimate result = new IAnimate.Impl(race, name, MKind.PLAYER, INITIAL_PLAYER_HEALTH, team,
				new AI(AIState.WANDERING), null);
		result.setXY(x, y);
		/*
		 * Being created at depth > 1 and debug is ON. I'.e. I'm testing stuff.
		 */
		final boolean hack = 1 < depth && Global.DEBUG;
		final Inventory inventory = Players.createInitialPlayerInventory(hack, clazz);
		result.setInventory(inventory);
		if (hack) {
			inventory.add(Weapons.GREAT_AXE.deepClone());
			inventory.add(new ArmorImpl(ArmorKind.PLATE, null, false));
			inventory.add(new ShieldImpl(ShieldKind.HEAVY_METAL_SHIELD, null, false));
			result.setFullHealth(128);
			result.setHealth(result.getFullHealth());
			for (RunicKind rk : RunicKind.values())
				inventory.add(new IRunic.Impl(1, rk));
			for (PotionKind k : PotionKind.values()) {
				final Potion p = Potions.getReadOnly(k);
				inventory.add(p);
				inventory.add(p);
			}
			for (BombKind k : BombKind.values()) {
				final Bomb b = Bombs.getReadOnly(k);
				inventory.add(b);
				inventory.add(b);
			}
			for (SpellKind sk : SpellKind.values()) {
				if (sk.canBeGenerated())
					inventory.add(new SpellImpl(5, sk, false));
			}
		}
		return result;
	}

	protected static Inventory createInitialPlayerInventory(boolean hack, Class clazz) {
		final int nbSpells = hack ? SpellKind.values().length + 6 : 6;
		final Inventory inventory = new Inventory(/* Weapons */ 4, /* Armors */ 2, /* Shields */ 2,
				/* Spells */ nbSpells, /* Potions */ 8, /* Bombs */ 4, /* Rings */ 16, /* Fingers */ 2,
				/* Runics */ -1);
		inventory.add(new RingImpl(RingKind.STRENGTH, 1, false));
		inventory.add(new RingImpl(RingKind.DEXTERITY, 1, false));
		inventory.add(new IRunic.Impl(1, RunicKind.VANILLA));
		final List<Item> acc = new ArrayList<Item>(2);
		clazz.addItems(acc);
		final int nbi = acc.size();
		for (int i = 0; i < nbi; i++)
			inventory.add(acc.get(i));
		return inventory;
	}

}
