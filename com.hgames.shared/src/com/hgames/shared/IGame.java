package com.hgames.shared;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.RNG;

import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;

/**
 * The part of {@code Game} that is available in non-UI.
 * 
 * @author Clément Hurlin
 */
public interface IGame {

	/**
	 * @return The current level, or {@code null} if none.
	 */
	public @Nullable Level getCurrentLevel();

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

	public Global getGlobal();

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

	/**
	 * @param fow
	 *            Whether to update the fog of war map.
	 */
	public void updateMaps(boolean fow);

	/**
	 * @param player
	 *            A player with a non-{@code null} inventory.
	 */
	public void openInventory(IAnimateElement player);
}
