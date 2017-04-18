package com.hgames.core.dm.command;

import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Item;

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
	public void execute0(Game<?> game, IAnimate player) {
		/* By super.execute */
		assert item != null;
		game.pickup(player, item, true);
	}

}
