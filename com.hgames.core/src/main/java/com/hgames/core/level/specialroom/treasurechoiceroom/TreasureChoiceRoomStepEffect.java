package com.hgames.core.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.hgames.core.IKeysInterpretation;
import com.hgames.core.MustRunnable;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.item.Item;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class TreasureChoiceRoomStepEffect<T> implements IEventHandler<T> {

	private final Zone redCarpet;
	private final Set<Coord> whereItemsAre;
	private boolean entered = false;
	private boolean toRemove;

	private static final long serialVersionUID = 8737343558602569460L;

	TreasureChoiceRoomStepEffect(Zone redCarpet, Set<Coord> centers) {
		this.redCarpet = redCarpet;
		this.whereItemsAre = centers;
		this.toRemove = false;
	}

	@Override
	public void fiddle(Game<T> game, Level<T> level, Coord src, Fiddled fiddled, Coord dest) {
		if (toRemove) {
			assert false;
			return;
		}

		if (whereItemsAre.contains(src)) {
			solve(game, level, null, src);
			assert toRemove;
		}
	}

	@Override
	public void preMove(IGame<T> game, IAnimate ae, Coord cdest) {
		/* Nothing to do */
	}

	@Override
	public void postPlacement(Game<T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!ae.isPlayer() || placementOrMove)
			return;
		if (!entered && redCarpet.contains(cdest)) {
			final IMessageService ms = game.getMessageService();
			final IMessages msgs = game.getMessages();
			final GameExtras<T> extras = game.getExtras();
			final ShortcutSuggestionKind ssk = ShortcutSuggestionKind.DESCRIBE;
			final boolean shouldSuggestShortcut = extras.wasNeverSuggestedSoFar(ssk);
			final char[] shortcuts;
			if (shouldSuggestShortcut) {
				final IKeysInterpretation ki = game.getKeysInterpretation();
				shortcuts = ki.getShortcuts(ssk.toAction());
			} else {
				shortcuts = null;
			}
			ms.write(msgs.youEnterWhatSeemsToBeAnOldTreasureVault(shortcuts));
			if (shortcuts != null)
				extras.recordSuggestion(ssk);
			entered = true;
		}
	}

	@Override
	public void pickup(final Game<T> game, final Level<T> pickupLevel, IAnimate animate, Item pickedUp, Coord where) {
		if (toRemove) {
			assert false;
			return;
		}
		if (!whereItemsAre.contains(where))
			return;

		solve(game, pickupLevel, pickedUp, where);
		assert toRemove;
	}

	@Override
	public void removeAnimate(Game<T> game, IAnimate ae, boolean kill) {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		return toRemove;
	}

	/**
	 * @param game
	 * @param pickupLevel
	 * @param pickedUp
	 *            null if an item is being fiddled with.
	 * @param where
	 *            Where the item being picked up/fiddled with is.
	 */
	private void solve(final Game<T> game, final Level<T> pickupLevel, /* @Nullable */ Item pickedUp, Coord where) {
		final IAnimationsPerformer ap = game.getAnimationsPerformer();
		int howMany = 0;
		int howManyVisible = 0;
		final List<IAnimation> subs = new ArrayList<IAnimation>(whereItemsAre.size());
		final ILevelFovService fov = pickupLevel.getFovService();
		for (final Coord whereAnItemIs : whereItemsAre) {
			if (whereAnItemIs.equals(where))
				continue;
			howMany++;
			if (Boolean.TRUE.equals(fov.visibleByPlayersFOV(whereAnItemIs)))
				howManyVisible++;
			final IAnimation.Tint tint = new IAnimation.Tint(pickupLevel, whereAnItemIs, Colors.WHITE, true);
			tint.setPost(new MustRunnable() {
				@Override
				protected void run0() {
					final IMapCell mc = pickupLevel.getMapCellAt(whereAnItemIs.x, whereAnItemIs.y);
					switch (mc.getMapCellKind()) {
					case CHASM:
					case WALL:
						return;
					case FLOOR:
						final IMapCell.Floor floor = (IMapCell.Floor) mc;
						if (floor.hasAttribute(FloorAttribute.ITEM)) {
							floor.remove(false, true, false);
							/*
							 * We could do it once and for all, but this covers both the 1 tint and n tints
							 * cases and is KISS.
							 */
							game.putMapsForPlayersOnScreen();
							game.putStatusPanelOfAllPlayers(false, true);
							game.requestRendering();
						}
						return;
					}
					throw Utils.newUnmatchedMapCellKind(mc);
				}
			});
			subs.add(tint);
			tint.setLockInputAndIgnoreScheduling();
		}
		if (0 < howMany) {
			assert !subs.isEmpty();
			final IAnimation parallel = IAnimation.Parallel.create(subs);
			parallel.setLockInputAndIgnoreScheduling();
			ap.enqueueAnimation(parallel);
		}
		if (0 < howManyVisible) {
			final IMessageService ms = game.getMessageService();
			final IMessages msgs = game.getMessages();
			ms.write(msgs.asYouPickupTheTheOtherItemsVanish(pickedUp, howManyVisible));
		}
		toRemove = true;
	}

}
