package com.hgames.gdx.closed.solvers;

import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.BombSolver;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.core.scheduling.IEvent;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public final class GdxBombSolver<I extends ILevelIdentifier, T> extends BombSolver<I, T> {

	public GdxBombSolver(Game<I, T> game, IAnimate planter, Bomb item, BombActionKind bak,
			boolean shouldSuggestPanelShortcut) {
		super(game, planter, item, bak, shouldSuggestPanelShortcut);
	}

	@Override
	public void doThrow(Coord[] beam, Coord where) {
		doThrow(where);
	}

	public void doThrow(Coord where) {
		if (shouldSuggestPanelShortcut)
			game.getExtras().maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.THROW, item);
		final Bomb clone = item.deepClone();
		clone.activate(where, true);
		removeFromInventory();
		final ThrowSolver<I, T> subSolver = new ThrowSolver<I, T>(game) {
			@Override
			protected IEvent buildEvent(Level<I, T> level) {
				return new BombOrBarrelEvent<I, T>(game, level, clone);
			}
		};
		final HColorCenter<T> hcc = game.getColorCenter();
		final StandaloneTileMachine tiles;
		if (game.isBackendAsciiOrPixels())
			tiles = null;
		else {
			tiles = new StandaloneTileMachine(game.getTitle());
			tiles.pushItem(item, false);
		}
		subSolver.solve(planter, planter.toCoord(), tiles, Constants.BOMB, hcc.toIColor(hcc.getFGColor(clone)), where);
		// Nope: subSolver does it.
		// setConsumeTurn();
	}
}
