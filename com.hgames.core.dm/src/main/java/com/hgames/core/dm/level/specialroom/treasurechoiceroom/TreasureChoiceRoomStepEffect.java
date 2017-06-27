package com.hgames.core.dm.level.specialroom.treasurechoiceroom;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.hgames.core.dm.IKeysInterpretation;
import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.animations.IAnimation;
import com.hgames.core.dm.animations.IAnimationsPerformer;
import com.hgames.core.dm.game.Game;
import com.hgames.core.dm.game.GameExtras;
import com.hgames.core.dm.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.dm.game.IGame;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.level.IEventHandler;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.game.IMessageService;

import squidpony.squidgrid.zone.Zone;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class TreasureChoiceRoomStepEffect implements IEventHandler {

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
	public void preMove(IGame<?> game, IAnimate ae, Coord cdest) {
		/* Nothing to do */
	}

	@Override
	public void postMove(Game<?> game, IAnimate ae, Coord cdest) {
		if (!ae.isPlayer())
			return;
		if (!entered && redCarpet.contains(cdest)) {
			final IMessageService ms = game.getMessageService();
			final IMessages msgs = game.getMessages();
			final GameExtras<?> extras = game.getExtras();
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
	public void pickup(final Game<?> game, final Level<?> pickupLevel, IAnimate animate, Item pickedUp,
			Coord where) {
		if (toRemove) {
			assert false;
			return;
		}
		if (!whereItemsAre.contains(where))
			return;

		final IAnimationsPerformer ap = game.getAnimationsPerformer();
		int howMany = 0;
		int howManyVisible = 0;
		final List<IAnimation> subs = new ArrayList<IAnimation>(whereItemsAre.size());
		for (final Coord whereAnItemIs : whereItemsAre) {
			if (whereAnItemIs.equals(where))
				continue;
			howMany++;
			if (Boolean.TRUE.equals(pickupLevel.visibleByPlayersFOV(whereAnItemIs)))
				howManyVisible++;
			final IAnimation.Tint tint = new IAnimation.Tint(pickupLevel, -1, whereAnItemIs, Colors.WHITE,
					true);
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
							 * We could do it once and for all, but this covers
							 * both the 1 tint and n tints cases and is KISS.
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
			final IAnimation parallel = IAnimation.Parallel.create(pickupLevel, subs);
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

	@Override
	public void kill(Game<?> game, IAnimate killed) {
		/* Nothing to do */
	}

	@Override
	public boolean shouldBeRemoved() {
		return toRemove;
	}

}
