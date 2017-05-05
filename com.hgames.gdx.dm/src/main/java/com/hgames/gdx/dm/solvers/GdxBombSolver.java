package com.hgames.gdx.dm.solvers;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.BombSolver;
import com.hgames.core.dm.item.bomb.Bomb.BombActionKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.scheduling.BombOrBarrelEvent;
import com.hgames.core.dm.scheduling.IEvent;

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
			game.extras.maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.THROW, item);
		final Bomb clone = item.deepClone();
		clone.activate(where, true);
		removeFromInventory();
		final ThrowSolver<U> subSolver = new ThrowSolver<U>(game) {
			@Override
			protected IEvent buildEvent(Level<?> level) {
				return new BombOrBarrelEvent<U>(game, level, clone);
			}
		};
		final HColorCenter<U> hcc = game.getColorCenter();
		subSolver.solve(planter, planter.toCoord(), Constants.BOMB, hcc.toIColor(hcc.getFGColor(clone)),
				where);
		// Nope: subSolver does it.
		// setConsumeTurn();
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
	public boolean requiresConfirmationWhenAppliedAtItself() {
		switch (item.getBombKind()) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			return true;
		}
		throw Utils.newUnmatchedISE(item.getBombKind());
	}
}
