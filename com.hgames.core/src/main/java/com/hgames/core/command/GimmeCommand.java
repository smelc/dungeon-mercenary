package com.hgames.core.command;

import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;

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
	public <T> void execute0(Game<T> game, IAnimate player) {
		/* By super.execute */
		assert item != null;
		game.pickup(player, item, true);
	}

}
