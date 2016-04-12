package com.hgames.shared;

import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Item;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * Method that apply to an {@link IGame}, but that are deported to this
 * interface for clarity.
 * 
 * <p>
 * If you add a new panel and so a new pair of {@code isFooPanelOpen()} and
 * {@code closeFooPanel()}, do not forget to update the implementation of
 * {@link #isSomeMenuOpen()} and {@link #closeAnyMenu()}.
 * </p>
 * 
 * @author smelC
 */
public interface IGameMenusManager {

	public void openAltarMenu(IAnimateElement player, Altar altar);

	public void openInventory(IAnimateElement player);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 * @param where
	 *            Where {@code toPut} is
	 */
	public void openFirstRunicsMenu(IAnimateElement player, IRunic toPut, Coord where);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param item
	 *            On what to put {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 * @param where
	 *            Where {@code toPut} is
	 */
	public void openSecondRunicsMenu(IAnimateElement player, Item item, IRunic toPut, Coord where);

	/**
	 * @param d
	 *            The sliding direction in which the panel opens. Use
	 *            {@link Direction#NONE} to disable it.
	 */
	public void openResumeSaveQuitMenu(Direction d);

	/**
	 * @param ae
	 *            The player whose inventory is being displayed.
	 * @param i
	 *            The item that the player wanna wield, which requires him to
	 *            unequipd something.
	 */
	public void openUnequipMenu(IAnimateElement ae, Item i);

	/**
	 * @return {@code true} if the rogue's inventory is currently open.
	 */
	public boolean isInventoryOpen();

	public boolean isRunicsMenuOpen();

	public boolean isResumeSaveQuitMenuOpen();

	public boolean isSomeMenuOpen();

	public void closeAltarMenu();

	public void closeInventory();

	public void closeFirstRunicsMenu();

	public void closeSecondRunicsMenu();

	public void closeResumeSaveQuitMenu();

	public void closeUnequipMenu();

	public void closeAnyMenu();
}
