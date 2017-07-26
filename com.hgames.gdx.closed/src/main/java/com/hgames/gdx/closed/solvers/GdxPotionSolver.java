package com.hgames.gdx.closed.solvers;

import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.level.Level;
import com.hgames.core.scheduling.IEvent;
import com.hgames.core.scheduling.PotionSpillEvent;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 * 
 * @param <U>
 *            The type of color
 */
public final class GdxPotionSolver<U> extends PotionSolver<U> {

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
	public GdxPotionSolver(Game<U> game, IAnimate actor, Potion potion, PotionActionKind pak,
			boolean shouldSuggestPanelShortcut) {
		super(game, actor, potion, pak, false, shouldSuggestPanelShortcut);
	}

	@Override
	public void doThrow(Coord[] beam, final Coord where) {
		if (shouldSuggestPanelShortcut) {
			assert pak == PotionActionKind.THROW;
			game.getExtras().maybeSuggestPossibleUseOfShortcut(pak.toShortcutSuggestionKind(), item);
		}
		removeFromInventory();
		final ThrowSolver<U> subSolver = new ThrowSolver<U>(game) {
			@SuppressWarnings("unchecked")
			@Override
			protected IEvent buildEvent(Level<?> level) {
				return new PotionSpillEvent<U>(game, (Level<U>) level, item, where);
			}
		};
		final HColorCenter<U> hcc = game.getColorCenter();
		subSolver.solve(ae, ae.toCoord(), item.toDraw(), hcc.toIColor(hcc.getFGColor(item)), where);
		// Nope: subSolver does it
		// setConsumeTurn();
		game.getMenusManager().closeAnyMenu();
	}

}
