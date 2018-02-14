package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.game.IGameMoveService;
import com.hgames.core.gridelement.IAnimate;

/**
 * @author smelC
 */
public class FallCommand extends AbstractCommand {

	public FallCommand(String text) {
		super(CommandKind.FALL, true, text);
	}

	@Override
	protected <T> void execute0(Game<T> game, IAnimate player) {
		final IGameMoveService<T> moveService = game.getMoveService();
		moveService.jumpToNextLevel(player, player.toCoord());
	}

}
