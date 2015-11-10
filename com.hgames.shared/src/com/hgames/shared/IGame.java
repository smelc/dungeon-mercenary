package com.hgames.shared;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.level.Level;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * The combination of {@link Game} and UIGame that UI-independent code can use.
 * 
 * <p>
 * Some methods are provided by {@link Game}, other by UIGame.
 * </p>
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of color.
 */
public interface IGame<T> {

	public HColorCenter<T> getColorCenter();

	/**
	 * @return The current level, or {@code null} if none.
	 */
	public @Nullable Level<?> getCurrentLevel();

	/**
	 * @return The RNG for things whose stability matter.
	 */
	public RNG getStableRNG();

	/**
	 * @return The RNG for things whose stability doesn't matter.
	 */
	public RNG getDetailRNG();

	/**
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	public List<IAnimateElement> getPlayers(boolean liveOnly);

	/**
	 * @return The player whose turn it is.
	 */
	public IAnimateElement getPlayerWhoseTurnIsNext();

	public SizeManager getSizeManager();

	public Global getGlobal();

	/**
	 * @return {@code true} if it's the player's turn now.
	 */
	public boolean isPlayerTurn();

	/**
	 * @return {@code true} if the rogue's inventory is currently open.
	 */
	public boolean isInventoryOpen();

	public boolean isRunicsMenuOpen();

	/**
	 * Try to move {@code element} to {@code d}.
	 * 
	 * <p>
	 * This method should NOT be called from the EDT.
	 * </p>
	 * 
	 * @param element
	 *            The player/monster that wanna move.
	 * @param d
	 * @return Whether the move could be resolved. If {@code false} it means
	 *         {@code element} did not consume its turn.
	 */
	public boolean tryMove(IAnimateElement element, Direction d);

	public void highlight(Coord[] path, T color);

	/**
	 * @param s
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	public void writeInInfoPanel(final String s, final @Nullable T color);

	public void writeInInfoPanel(IColoredString<T> cs);

	/**
	 * @param fow
	 *            Whether to update the fog of war map.
	 */
	public void putMaps(boolean fow);

	public void openInventory(IAnimateElement player);

	/**
	 * @param player
	 *            The playing that took {@code toPut}.
	 * @param toPut
	 *            The runic to put.
	 */
	public void openRunicsMenu(IAnimateElement player, IRunic toPut);

	/**
	 * @param d
	 *            The sliding direction in which the panel opens. Use
	 *            {@link Direction#NONE} to disable it.
	 */
	public void openResumeSaveQuitMenu(Direction d);

	/**
	 * @param sz
	 * @return {@code true} if this game has a font for cells of size {@code sz}
	 *         .
	 */
	public boolean hasFontForCellOfSize(int sz);

}
