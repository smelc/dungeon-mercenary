package com.hgames.core.player;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.IRace;
import com.hgames.core.gridelement.Animate;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.foundry.Foundry;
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
	public static IAnimate createPlayer(Foundry foundry, IRace race, String name, int x, int y, Class clazz) {
		final Team team = Team.PLAYER;
		final short attack = 0;
		final short evasion = 0;
		final IAnimate result = new Animate(race, name, MKind.PLAYER, INITIAL_PLAYER_HEALTH, attack, evasion, team,
				new AI(AIState.WANDERING), null);
		result.setXY(x, y);
		final IInventory inventory = Players.createInitialPlayerInventory(foundry, clazz);
		result.setInventory(inventory);
		return result;
	}

	protected static IInventory createInitialPlayerInventory(Foundry foundry, Class clazz) {
		final IInventory inventory = new SimpleInventory(PLAYER_INVENTORY_SIZE, InventoryBuilder.NB_FINGERS);

		final List<Item> acc = new ArrayList<Item>(2);
		clazz.addItems(foundry, acc);
		final int nbi = acc.size();
		for (int i = 0; i < nbi; i++)
			inventory.add(acc.get(i));
		return inventory;
	}

}
