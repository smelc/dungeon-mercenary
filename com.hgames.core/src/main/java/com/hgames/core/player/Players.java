package com.hgames.core.player;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.IRace;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.InventoryBuilder;
import com.hgames.core.item.inventory.SimpleInventory;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;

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
	public static IAnimate createPlayer(IRace race, String name, int x, int y, Class clazz) {
		final Team team = Team.PLAYER;
		final IAnimate result = new Animate(race, name, MKind.PLAYER, INITIAL_PLAYER_HEALTH, team,
				new AI(AIState.WANDERING), null);
		result.setXY(x, y);
		final IInventory inventory = Players.createInitialPlayerInventory(clazz);
		result.setInventory(inventory);
		return result;
	}

	protected static IInventory createInitialPlayerInventory(Class clazz) {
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
		return inventory;
	}

}
