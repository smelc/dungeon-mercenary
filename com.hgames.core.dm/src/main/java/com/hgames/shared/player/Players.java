package com.hgames.shared.player;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.IRace;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.SpellKind;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.Bombs;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorKind;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.item.Weapons;
import com.hgames.shared.monster.AI;
import com.hgames.shared.monster.AI.AIState;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.team.Team;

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
			inventory.add(new IArmor.Impl(ArmorKind.PLATE, null, false));
			inventory.add(new Shield.Impl(ShieldKind.HEAVY_METAL_SHIELD, null, false));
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
					inventory.add(new ISpell.Impl(5, sk, false));
			}
		}
		return result;
	}

	protected static Inventory createInitialPlayerInventory(boolean hack, Class clazz) {
		final int nbSpells = hack ? SpellKind.values().length + 6 : 6;
		final Inventory inventory = new Inventory(/* Weapons */ 4, /* Armors */ 2, /* Shields */ 2,
				/* Spells */ nbSpells, /* Potions */ 8, /* Bombs */ 4);
		final List<Item> acc = new ArrayList<Item>(2);
		clazz.addItems(acc);
		final int nbi = acc.size();
		for (int i = 0; i < nbi; i++)
			inventory.add(acc.get(i));
		return inventory;
	}

}
