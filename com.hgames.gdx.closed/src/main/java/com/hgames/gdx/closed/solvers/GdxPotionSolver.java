package com.hgames.gdx.closed.solvers;

import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.IEvent;
import com.hgames.core.scheduling.PotionSpillEvent;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of color
 */
public final class GdxPotionSolver<T> extends PotionSolver<T> {

	/**
	 * @param game
	 * @param actor
	 *            The animate doing stuff with {@code potion}.
	 * @param potion
	 * @param pak
	 *            The action being done.
	 * @param shouldSuggestPanelShortcut
	 *            Whether the shortcut toggling the throw/quaff panel may be
	 *            suggested (i.e. give true if this panel is NOT used).
	 */
	public GdxPotionSolver(Game<T> game, IAnimate actor, Potion potion, PotionActionKind pak,
			boolean shouldSuggestPanelShortcut) {
		super(game, actor, potion, pak, false, shouldSuggestPanelShortcut);
	}

	@Override
	public final void doThrow(Coord[] beam, final Coord where) {
		doThrow(where);
	}

	public final void doThrow(final Coord where) {
		final boolean player = ae.isPlayer();
		if (player && shouldSuggestPanelShortcut) {
			assert pak == PotionActionKind.THROW;
			game.getExtras().maybeSuggestPossibleUseOfShortcut(pak.toShortcutSuggestionKind(), item);
		}
		removeFromInventory();
		final ThrowSolver<T> subSolver = new ThrowSolver<T>(game) {
			@Override
			protected IEvent buildEvent(Level<T> level) {
				return new PotionSpillEvent<T>(game, level, item, where);
			}
		};
		final HColorCenter<T> hcc = game.getColorCenter();
		subSolver.solve(ae, ae.toCoord(), item.toDraw(), hcc.toIColor(hcc.getFGColor(item)), where);
		// Nope: subSolver does it
		// setConsumeTurn();
		if (player)
			game.getMenusManager().closeAnyMenu();
	}

}
