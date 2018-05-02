package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.level.ILevelIdentifier;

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
	public <I extends ILevelIdentifier, T> void execute(Game<I, T> game, IAnimate player);

}
