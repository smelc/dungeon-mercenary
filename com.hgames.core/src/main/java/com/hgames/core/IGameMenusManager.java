package com.hgames.core;

import java.util.List;

import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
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

	public void openToggableMenu(ToggableMenu tp, IAnimate player);

	public void openAltarMenu(IAnimate player, Altar altar);

	public void openForgeMenu(IAnimate player, Forge forge);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 * @param inventoryPanelRoot
	 *            Whether this panel is being opened from the inventory panel
	 */
	public void openFirstRunicsMenu(IAnimate player, IRunic toPut, boolean inventoryPanelRoot);

	/**
	 * Opens a menu with the given text and a single OK button that will close this
	 * menu upon being pressed.
	 * 
	 * @param text
	 */
	public void openOKPanel(List<IColoredString<IColor>> text);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param item
	 *            On what to put {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 */
	public void openSecondRunicsMenu(IAnimate player, ItemWithRunics item, IRunic toPut, boolean inventoryPanelRoot);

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
	public void openUnequipMenu(IAnimate ae, Item i);

	/**
	 * @param ae
	 * @param toUnequip
	 *            The items that must be unequipped
	 * @param item
	 *            The itme to equip if {@code toUnequip} is unequipped.
	 */
	public void openUnequipStatement(IAnimate ae, List<ItemWithRunics> toUnequip, ItemWithRunics item);

	public void openYouCannotDiveIntoDepthsNotification();

	public void openDiveIntoDepthsQuestion(IAnimate animate, Direction jumpingDir);

	public boolean isToggableMenuOpen(ToggableMenu tp);

	public boolean isSomeMenuOpen();

	/**
	 * @return If {@link #isSomeMenuOpen()} holds and the open menu captures input
	 */
	public boolean isSomeCapturingMenuOpen();

	public void closeToggableMenu(ToggableMenu tp);

	public void closeAltarMenu();

	public void closeForgeMenu();

	public void closeFirstRunicsMenu();

	public void closeSecondRunicsMenu();

	public void closeUnequipMenu();

	/** @return Whether a menu was closed */
	public boolean closeAnyMenu();
}
