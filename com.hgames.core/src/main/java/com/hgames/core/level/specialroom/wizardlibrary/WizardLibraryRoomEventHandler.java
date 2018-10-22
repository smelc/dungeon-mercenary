package com.hgames.core.level.specialroom.wizardlibrary;

import java.util.List;

import com.hgames.core.animations.ApparitionAnimation;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.core.level.ILevelAddService;
import com.hgames.core.level.Level;
import com.hgames.core.pool.HPool;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.NineOrTenCellsZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
abstract class WizardLibraryRoomEventHandler<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	private final Zone room;
	private final IColor tint;
	private boolean shouldBeRemoved;
	private List<IAnimate> monsters;
	private int probability = 10;

	private static final long serialVersionUID = -6407397690214314540L;

	WizardLibraryRoomEventHandler(Zone room, IColor tint) {
		this.room = room;
		this.tint = tint;
		this.shouldBeRemoved = false;
	}

	@Override
	public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		if (!ae.isPlayer() || placementOrMove || !ae.hasLevel()) return;
		if (!room.contains(cdest)) return;
		System.out.println("probability: " + probability);
		final IRNG stable = game.getStableRNG();
		assert 0 <= probability;
		final boolean doIt = probability <= 1 || stable.nextInt(probability) == 0;
		if (!doIt) { probability--; assert 0 <= probability; return; }

		/* roll succeeded: try do it */
		final Level<?, ?> rawLevel = ae.getLevel();
		@SuppressWarnings("unchecked")
		final Level<I, T> level = (Level<I, T>) rawLevel;

		if (monsters == null)
			monsters = getMonsters(game);
		assert monsters.size() <= 10;
		if (!findSpot(game, level))
			return;

		/* Do it */
		shouldBeRemoved = true;

		final String text = game.getMessages().bundle_get("who_dare_enter_my_office_unannouced");
		/* 'animation' will use the positions set in #monsters */
		final IAnimation animation = ApparitionAnimation.createAll(game, level, monsters, tint, text);

		game.getAnimationsPerformer().enqueueAnimation(animation);
	}

	@Override
	public boolean shouldBeRemoved() {
		return shouldBeRemoved;
	}

	protected abstract List<IAnimate> getMonsters(Game<I, T> game);

	private boolean findSpot(Game<I, T> game, Level<I, T> level) {
		assert monsters != null;
	
		final IRNG stable = game.getStableRNG();
		final ILevelAddService<I, T> addService = level.getAddService();
		final HPool pool = game.getPool();
	
		for (Coord coord : stable.getRandomStartIterable(room.getAll(false))) {
			final Zone zone = new NineOrTenCellsZone(coord, true);
			if (addService.addAnimates(game, false, pool, stable, zone, monsters, true)) {
				assert Animates.allIn(monsters, zone);
				return true;
			}
		}
	
		return false;
	}

}
