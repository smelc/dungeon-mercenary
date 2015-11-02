package com.hgames.shared.player;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.team.ITeam;

/**
 * @author Clément Hurlin
 */
public class Players {

	/**
	 * @param x
	 *            The player's initial location.
	 * @param y
	 *            The player's initial location.
	 * @param health
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IAnimateElement createPlayer(IPlayerInput playerInput, char sym, int x, int y, int health,
			ITeam team) {
		final IAnimateElement result = new IAnimateElement.Impl(playerInput.getRace(), playerInput.getName(),
				MKind.PLAYER, health, team, new PlayerAIState(), null);
		result.setXY(x, y);
		result.setInventory(Players.createInitialPlayerInventory());
		return result;
	}

	protected static Inventory createInitialPlayerInventory() {
		return new Inventory(4, 3, 8);
	}

}
