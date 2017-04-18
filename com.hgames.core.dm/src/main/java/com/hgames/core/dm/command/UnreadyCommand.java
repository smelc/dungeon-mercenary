package com.hgames.core.dm.command;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

/**
 * @author smelC
 */
public final class UnreadyCommand implements Command {

	private final /* @Nullable */ CommandKind commandKind;
	private final String text;

	public UnreadyCommand(/* @Nullable */ CommandKind commandKind, String text) {
		this.commandKind = commandKind;
		this.text = text;
	}

	@Override
	public CommandKind getCommandKind() {
		return commandKind;
	}

	@Override
	public final boolean isReady() {
		return false;
	}

	@Override
	public String getText() {
		return text;
	}

	@Override
	public void execute(Game<?> game, IAnimate player) {
		Global.errLog(Tags.INPUT, "Unready command should not be executed");
	}

}
