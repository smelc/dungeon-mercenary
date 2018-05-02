package com.hgames.core.command;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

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
	public <I extends ILevelIdentifier, T> void execute(Game<I, T> game, IAnimate player) {
		Global.errLog(Tags.INPUT, "Unready command should not be executed");
	}

}
