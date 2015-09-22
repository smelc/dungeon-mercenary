package com.hgames.shared.gridelement;

import java.awt.Color;

import squidpony.squidgrid.gui.SColor;

import com.hgames.shared.Inventory;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.team.ITeam;

/**
 * Constructors for instances of {@link IGridElement}.
 * 
 * @author Clément Hurlin
 */
public class GridElements {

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
		result.setInventory(createInitialPlayerInventory());
		return result;
	}

	/**
	 * @param name
	 *            This element's name.
	 * @param c
	 *            This element symbol.
	 * @param x
	 *            This element's location, will never change.
	 * @param y
	 *            This element's location, will never change.
	 * @param fgColor
	 * @return A wall at (x, y).
	 */
	public static IInanimateElement createWall(String name, char c, int x, int y, Color fgColor) {
		return new IInanimateElement.Impl(name, c, x, y, fgColor, true);
	}

	private static Inventory createInitialPlayerInventory() {
		return new Inventory.Impl(2);
	}
}
