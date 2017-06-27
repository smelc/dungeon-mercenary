package com.hgames.core.dm.command;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;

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
	public final void execute(Game<?> game, IAnimate player) {
		if (!isReady()) {
			Global.errLog(Tags.INPUT, "Trying to execute non-ready command: " + this);
			return;
		}
		execute0(game, player);
		game.putAllOnScreen();
    }

	protected abstract void execute0(Game<?> game, IAnimate player);

	@Override
	public final String toString() {
		return text;
	}
}
