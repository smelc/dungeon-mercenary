package com.hgames.core.command;

import com.hgames.core.Global;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public abstract class AbstractCommand implements Command {

	protected final CommandKind kind;
	protected final boolean ready;
	protected final String text;

	public AbstractCommand(CommandKind kind, boolean ready, String text) {
		this.kind = kind;
		this.ready = ready;
		this.text = text;
	}

	@Override
	public final CommandKind getCommandKind() {
		return kind;
	}

	@Override
	public final boolean isReady() {
		return ready;
	}

	@Override
	public final String getText() {
		return text;
	}

	@Override
	public final <I extends ILevelIdentifier, T> void execute(Game<I, T> game, IAnimate player) {
		if (!isReady()) {
			Global.errLog(Tags.INPUT, "Trying to execute non-ready command: " + this);
			return;
		}
		execute0(game, player);
		game.putAllOnScreen();
	}

	protected abstract <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player);

	@Override
	public final String toString() {
		return text;
	}
}
