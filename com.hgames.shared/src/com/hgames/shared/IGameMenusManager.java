package com.hgames.shared;

import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithRunics;

import squidpony.squidgrid.Direction;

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

	public void openDropMenu(IAnimateElement player);

	public void openForgeMenu(IAnimateElement player, Forge forge);

	public void openInventory(IAnimateElement player);

	/**
	 * @param player
	 * @param item
	 * @param leftOrRight
	 *            Whether to layout the panel at the left or the right of the
	 *            map.
	 */
	public void openItemActionPanel(IAnimateElement player, Item item, boolean leftOrRight);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 */
	public void openFirstRunicsMenu(IAnimateElement player, IRunic toPut);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param item
	 *            On what to put {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 */
	public void openSecondRunicsMenu(IAnimateElement player, ItemWithRunics item, IRunic toPut);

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

	public void openDiveIntoDepthsQuestion(IAnimateElement animate, Direction jumpingDir);

	public boolean isDropMenuOpen();

	/**
	 * @return {@code true} if the rogue's inventory is currently open.
	 */
	public boolean isInventoryOpen();

	public boolean isSomeMenuOpen();

	public void closeAltarMenu();

	public void closeDropMenu();

	public void closeForgeMenu();

	public void closeInventory();

	public void closeFirstRunicsMenu();

	public void closeSecondRunicsMenu();

	public void closeUnequipMenu();

	public void closeAnyMenu();
}
