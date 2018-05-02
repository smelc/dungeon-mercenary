package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class GimmeCommand extends AbstractCommand {

	protected final Item item;

	public GimmeCommand(String text, /* @Nullable */ Item item) {
		super(CommandKind.GIMME, item != null, text);
		this.item = item;
	}

	@Override
	public <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player) {
		/* By super.execute */
		assert item != null;
		game.pickup(player, item, true);
	}

}
