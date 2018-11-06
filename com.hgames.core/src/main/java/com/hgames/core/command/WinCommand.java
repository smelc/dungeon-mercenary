package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.player.IWinOrLose;
import com.hgames.rhogue.level.ILevelIdentifier;

public class WinCommand extends AbstractCommand {

	public WinCommand(String text) {
		super(true, text);
	}

	@Override
	protected <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player) {
		game.handleWinOrLose(new IWinOrLose.Win(game.getExtras().getScore()));
	}

}
