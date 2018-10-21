package com.hgames.core.command;

import com.hgames.core.Utils;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public class HideShowAllTrapsCommand extends AbstractCommand {

	private final boolean hideOrShow;

	public HideShowAllTrapsCommand(String text, boolean hideOrShow) {
		super(CommandKind.HIDESHOWALLTRAPS, true, text);
		this.hideOrShow = hideOrShow;
	}

	@Override
	protected <I extends ILevelIdentifier, T> void execute0(Game<I, T> game, IAnimate player) {
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) player.getLevel();
		int hidden = 0;
		if (level != null && level.traps != null) {
			final int sz = level.traps.size();
			for (int i = 0; i < sz; i++) {
				final IMapCell mc = level.getMapCellAt(level.traps.get(i));
				switch (mc.getMapCellKind()) {
				case CHASM: case WALL: assert false; continue;
				case FLOOR:
					final IMapCell.Floor floor = (IMapCell.Floor) mc;
					final Trap trap = floor.getTrap();
					if (trap != null) { trap.setKnown(!hideOrShow); hidden++; }
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}


		}
		game.getMessageService().write((hideOrShow ? "hide" : "show") + " X" + String.valueOf(hidden));
	}

}
