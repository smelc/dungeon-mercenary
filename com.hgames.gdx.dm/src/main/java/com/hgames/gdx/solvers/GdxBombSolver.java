package com.hgames.gdx.solvers;

import com.hgames.shared.Game;
import com.hgames.shared.GameExtras.ShortcutSuggestionKind;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.BombSolver;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.scheduling.BombOrBarrelEvent;
import com.hgames.shared.scheduling.IEvent;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
public final class GdxBombSolver<U> extends BombSolver<U> {

	public GdxBombSolver(Game<U> game, IAnimate planter, Bomb item, BombActionKind bak,
			boolean shouldSuggestPanelShortcut) {
		super(game, planter, item, bak, shouldSuggestPanelShortcut);
	}

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		if (shouldSuggestPanelShortcut)
			game.extras.maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.THROW);
		final Bomb clone = item.deepClone();
		clone.activate(where, true);
		removeFromInventory();
		final ThrowSolver<U> subSolver = new ThrowSolver<U>(game) {
			@SuppressWarnings("unchecked")
			@Override
			protected IEvent buildEvent(Level<?> level) {
				return new BombOrBarrelEvent<U>(game, (Level<U>) level, clone);
			}
		};
		final HColorCenter<U> hcc = game.getColorCenter();
		subSolver.solve(planter, planter.toCoord(), Constants.BOMB, hcc.toIColor(hcc.getFGColor(clone)),
				where);
	}

	@Override
	public final Direction[] getAffectedDirections() {
		return Direction.OUTWARDS;
	}

	@Override
	public boolean mayAffect(IMapCell mc) {
		return BombOrBarrelEvent.mayAffect(item, mc);
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelThrow();
	}

	@Override
	public boolean requiresConfirmationWhenCastOrThrownAtItself() {
		switch (item.getBombKind()) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			return true;
		}
		throw Utils.newUnmatchedISE(item.getBombKind());
	}
}
