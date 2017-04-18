package com.hgames.core.dm.command;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public interface Command {

	public CommandKind getCommandKind();

	/** @return true if the command can be executed */
	public boolean isReady();

	/**
	 * @return The text that whose entered for creating this command.
	 */
	public String getText();

	/**
	 * @param game
	 * @param player
	 *            The player executing the command
	 */
	public void execute(Game<?> game, IAnimate player);

}
