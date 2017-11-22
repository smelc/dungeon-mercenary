package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;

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
	public <T> void execute(Game<T> game, IAnimate player);

}
