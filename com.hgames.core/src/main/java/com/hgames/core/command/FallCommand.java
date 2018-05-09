package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGameMoveService;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class FallCommand extends AbstractCommand {

	public FallCommand(String text) {
		super(CommandKind.FALL, true, text);
	}

	@Override
	protected <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player) {
		final IGameMoveService<I, T> moveService = game.getMoveService();
		moveService.jumpToNextLevel(player, player.toCoord());
	}

}
