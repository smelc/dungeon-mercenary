package com.hgames.core.player;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.armor.Armor.ArmorKind;
import com.hgames.core.item.armor.ArmorImpl;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryBuilder;
import com.hgames.core.item.inventory.SimpleInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.RingImpl;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield.ShieldKind;
import com.hgames.core.item.shield.ShieldImpl;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.item.weapon.Weapons;
import com.hgames.core.level.Level;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class Players {

	public static final int INITIAL_PLAYER_HEALTH = 30;
	private static final int PLAYER_INVENTORY_SIZE = 16;

	/**
	 * @param x
	 *            The player's initial location.
	 * @param y
	 *            The player's initial location.
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IAnimate createPlayer(IRNG stable, IRace race, String name, int x, int y, int depth, Class clazz) {
		final Team team = Team.PLAYER;
		final IAnimate result = new Animate(race, name, MKind.PLAYER, INITIAL_PLAYER_HEALTH, team,
				new AI(AIState.WANDERING), null);
		result.setXY(x, y);
		/*
		 * Being created at depth > 1 and debug is ON. I'.e. I'm testing stuff.
		 */
		final boolean hack = 1 < depth && Global.DEBUG;
		final IInventory inventory = Players.createInitialPlayerInventory(stable, hack, clazz, depth);
		result.setInventory(inventory);
		if (Boolean.FALSE.booleanValue()) {
			inventory.add(Weapons.GREAT_AXE.deepClone());
			inventory.add(new ArmorImpl(ArmorKind.PLATE, null, false));
			inventory.add(new ShieldImpl(ShieldKind.HEAVY_METAL_SHIELD, null, false));
			result.setFullHealth(128);
			result.setHealth(result.getFullHealth());
			for (RunicKind rk : RunicKind.values())
				inventory.add(new IRunic.Impl(1, rk));
			for (Potion k : Potion.values())
				inventory.addPotions(k, 2);
			for (BombKind k : BombKind.values()) {
				final Bomb b = Bombs.getReadOnly(k);
				inventory.add(b);
				inventory.add(b);
			}
			for (SpellKind sk : SpellKind.values()) {
				if (sk.canBeGenerated())
					inventory.add(new SpellImpl(5, sk, false));
			}
			for (RingKind rk : RingKind.values())
				inventory.add(new RingImpl(rk, 1, false));
		}
		return result;
	}

	protected static IInventory createInitialPlayerInventory(IRNG stable, boolean hack, Class clazz, int depth) {
		final IInventory inventory = new SimpleInventory(PLAYER_INVENTORY_SIZE, InventoryBuilder.NB_FINGERS);

		// before using SimpleInventory
		// final int nbSpells = 6;
		// final int nbBombs = 6;
		// new InventoryWithParts(/* Weapons */ 4, /* Armors */ 2, /* Shields */ 2,
		// nbSpells,
		// /* Potions */ 8, nbBombs, /* Rings */ 16, /* Fingers */ 2, /* Runics */ -1);
		final List<Item> acc = new ArrayList<Item>(2);
		clazz.addItems(acc);
		final int nbi = acc.size();
		for (int i = 0; i < nbi; i++)
			inventory.add(acc.get(i));
		if (hack) {
			/* Simulate progression */
			for (int i = 0; i < depth; i++) {
				inventory.add(new IRunic.Impl(1, RunicKind.VANILLA));
				if (stable.nextInt(3) == 0)
					inventory.add(Potion.LIFE);
			}
			final int tier = Level.MAX_DEPTH / 3;
			ShieldKind sk = null;
			ArmorKind ak = null;
			ItemCategory ic = null;
			inventory.add(Potion.HEALTH);
			if (tier <= depth && depth <= tier * 2) {
				sk = ShieldKind.MIDDLE_WOOD_SHIELD;
				ak = ArmorKind.BANDED_MAIL;
				ic = ItemCategory.MIDDLE;
				inventory.add(new RingImpl(stable.getRandomElement(RingKind.values()), 3, false));
				inventory.add(Potion.HEALTH);
			} else if (tier * 2 <= depth) {
				sk = ShieldKind.HEAVY_METAL_SHIELD;
				ak = ArmorKind.PLATE;
				ic = ItemCategory.HEAVY;
				inventory.add(new RingImpl(stable.getRandomElement(RingKind.values()), 5, false));
				inventory.add(Potion.HEALTH);
				inventory.add(Potion.HEALTH);
			}
			if (sk != null)
				inventory.add(new ShieldImpl(sk, null, false));
			if (ak != null)
				inventory.add(new ArmorImpl(ak, null, false));
			if (ic != null)
				inventory.add(Weapons.getRandomForPlayer(stable, ic).deepClone());
		}
		return inventory;
	}

}
