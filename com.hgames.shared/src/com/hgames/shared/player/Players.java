package com.hgames.shared.player;

import squidpony.squidgrid.gui.SColor;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Inventory;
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
	 * @param fgColor
	 *            The player's color.
	 * @return A player at (x,y) whose starting health is {@code health}.
	 */
	public static IAnimateElement createPlayer(IPlayerInput playerInput, char sym, int x, int y, int health,
			SColor fgColor, ITeam team) {
		final IAnimateElement result = new IAnimateElement.Impl(playerInput.getRace(), playerInput.getName(),
				sym, x, y, health, fgColor, true, team, null, null);
		result.setInventory(Players.createInitialPlayerInventory());
		return result;
	}

	protected static Inventory createInitialPlayerInventory() {
		return new Inventory.Impl(2);
	}

}
