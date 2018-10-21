package com.hgames.core.gridelement;

import java.util.Iterator;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.game.Game;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.FloorTerrain.Kind;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.level.IEventHandler.NopEventHandler;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.MKind;
import com.hgames.core.scheduling.RaiseEngravedMonsterEvent;
import com.hgames.core.team.Team;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * What happens when someone steps on a cell.
 * 
 * @author smelC
 */
public final class StepEffect<I extends ILevelIdentifier, T> extends NopEventHandler<I, T> {

	protected final Level<I, T> level;

	protected boolean onWaterBefore;
	protected boolean onShallowWaterBefore;
	protected boolean onRedCarpetBefore;

	private static final long serialVersionUID = 2004741343557672601L;

	public StepEffect(Level<I, T> level) {
		this.level = level;
	}

	@Override
	public void preMove(Game<I, T> game, IAnimate ae, Coord cdest, boolean placementOrMove) {
		final boolean player = ae.isPlayer();
		// TODO CH Is this required (lights update) ? Since it's done in postPlacement too
		if (ae.getLightColor() != null)
			level.getFovService().requestColorLightsUpdate(game, ae);
		if (!player)
			return;

		final IMapCell[][] map = level.grid.map;

		{
			final Coord cnow = ae.toCoord();
			assert player;
			final IMapCell.ChasmOrFloor now = (IMapCell.ChasmOrFloor) map[cnow.x][cnow.y];
			final FloorTerrain nlop = now.getLiquidOrPlant();
			onShallowWaterBefore = nlop != null && nlop.kind == Kind.SHALLOW_WATER;
			onWaterBefore = nlop != null && nlop.kind == Kind.DEEP_WATER;
			onRedCarpetBefore = level.isRedCarpet(cnow.x, cnow.y);
		}

		final IMapCell sge = map[cdest.x][cdest.y];

		switch (sge.getMapCellKind()) {
		case WALL:
			/* Holds, because an element cannot be on a wall */
			assert false;
			return;
		case CHASM:
		case FLOOR:
			break;
		}
		final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
		final FloorTerrain lop = stack.getLiquidOrPlant();

		if (lop == null)
			return;

		switch (lop.kind) {
		case BENCH: {
			final IMessages msgs = game.getMessages();
			game.getMessageService().write(msgs.movingPastThisBenchIsSlow());
			return;
		}
		case GRASS:
		case HIGH_GRASS: {
			final HTitle<I> title = game.getTitle();
			switch (title.getKind()) {
			case DM:
				@SuppressWarnings("unchecked")
				final LinearTitle<I> ltitle = (LinearTitle<I>) title;
				@SuppressWarnings("unchecked")
				final I levelID = (I) ae.getLevel().getIdentifier();
				if (!ltitle.isFirst(levelID))
					/* Not a noob: don't spam */
					return;
				break;
			case RVE:
				/* Never write it */
				break;
			}

			final IMessages msgs = game.getMessages();
			final int i = lop.i;

			final int grassLevel;
			final boolean high = lop.kind == Kind.GRASS;
			if (high) {
				/* 'i' goes from 0 to 4 */
				if (0 <= i && i < 4)
					grassLevel = i;
				else if (i == 4)
					grassLevel = i - 1;
				else
					grassLevel = -1;
			} else {
				if (i == 0)
					grassLevel = 0;
				else if (1 <= i && i <= 3)
					grassLevel = 1;
				else if (4 <= i && i <= 6)
					grassLevel = 2;
				else if (7 <= i && i <= 9)
					grassLevel = 3;
				else
					grassLevel = -1;
			}
			if (0 == grassLevel)
				game.getMessageService().write(msgs.youStepOnGrass(high));
			else if (0 < grassLevel)
				game.getMessageService().write(msgs.someoneSteppedOnGrass(high, grassLevel - 1));
			return;
		}
		case GRAVAS: {
			final IMessages msgs = game.getMessages();
			game.getMessageService().write(msgs.youStepOnRubble());
			return;
		}
		case CHASM_NEIGHBOR:
		case LAVA:
		case MUD:
		case TOMB:
		case SHALLOW_WATER:
		case DEEP_WATER:
			return;
		}
		throw Utils.newUnmatchedISE(lop.kind);
	}

	@Override
	public void postPlacement(Game<I, T> game, IAnimate ae, Coord cdest,
			boolean placementOrMove) {
		/* Recall that this isn't called when initially placing a monster in a level */

		{
			final ILevelFovService fovService = level.getFovService();
			if (ae.getLightColor() == null)
				fovService.refreshLightConsequences(ae, cdest);
			else
				fovService.requestColorLightsUpdate(game, ae);
		}

		crushGrass(game, ae, cdest);

		final IMapCell sge = level.getMapCellAt(cdest);
		switch (sge.getMapCellKind()) {
		case WALL: assert false; return; /* Because cannot step on a wall */
		case CHASM: case FLOOR: break;
		}

		final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) sge;
		final boolean player = ae.isPlayer();

		if (player) {
			final Coord aec = ae.toCoord();

			detectTraps(game, ae);

			/* See if you can't wake up nearby monsters */
			maybeWakeUpAdjacentMonsters(game, ae);

			/* See if you can't wake up monsters engraved in cemetery */
			/*
			 * Monsters that can wake up are monsters close to you, if you're close to a
			 * tomb.
			 */
			if (adjacentToTomb(aec)) {
				for (Direction d : Direction.values()) {
					final Coord c = aec.translate(d);
					wakeUpMonsterEngravedInCemetery(game, level, c, false);
				}
			}
		}

		final FloorTerrain lop = stack.getLiquidOrPlant();

		if (lop == null) {
			if (player && !onRedCarpetBefore && level.isRedCarpet(cdest.x, cdest.y))
				game.getMessageService().write(game.getMessages().theFloorIsCoveredWithLuxuousCarpets());
		} else {
			switch (lop.kind) {
			case BENCH:
			case CHASM_NEIGHBOR:
			case GRASS:
			case HIGH_GRASS:
			case GRAVAS:
			case LAVA:
			case MUD:
			case TOMB:
				/*
				 * Waking up engraved monsters when walking close to a tomb is done above
				 */
				break;
			case SHALLOW_WATER:
				if (player && !onShallowWaterBefore)
					/*
					 * Not on shallow water before and on shallow water now
					 */
					game.getMessageService().write(game.getMessages().youreInWaterUntilTheKnees());
				break;
			case DEEP_WATER:
				if (player && !onWaterBefore) {
					/* Not on water before and on water now */
					final IMessages msgs = game.getMessages();
					game.getMessageService().write(msgs.youStartSwimming(cdest));
				}
				break;
			}
		}
	}

	@Override
	public void removeAnimate(Game<I, T> game, IAnimate ae, boolean kill) {
		/* If you're tempted to do something here, look at Game::solveKill too. */
		if (ae.getLightColor() != null)
			level.getFovService().requestColorLightsUpdate(game, ae);
	}

	@Override
	public boolean shouldBeRemoved() {
		return false;
	}

	private boolean adjacentToTomb(Coord c) {
		for (Direction d : Direction.values()) {
			final Coord c_ = c.translate(d);
			if (!DungeonUtility.inLevel(level.grid.map, c_))
				continue;
			final IMapCell sge = level.grid.map[c_.x][c_.y];
			switch (sge.getMapCellKind()) {
			case FLOOR:
				final IMapCell.Floor stack = (IMapCell.Floor) sge;
				final FloorTerrain st = stack.getLiquidOrPlant();
				if (st != null && st.kind == Kind.TOMB)
					return true;
				continue;
			case CHASM:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedISE(sge.getMapCellKind());
		}
		return false;
	}

	private void detectTraps(Game<I, T> game, IAnimate animate) {
		if (!animate.isPlayer()) return;
		assert animate.getLevel() == level;
		final Coord base = animate.toCoord();
		if (base == null) return;
		if (level.traps == null) return;
		final IRNG stable = game.getStableRNG();
		final int sz = level.traps.size();
		for (int i = 0; i < sz; i++) {
			final Coord trapc = level.traps.get(i);
			final double distance = base.distance(trapc);
			final int proba;
			if (distance <= 1)
				proba = 75;
			else if (distance <= 2)
				proba = 50;
			else if (distance <= 3)
				proba = 25;
			else if (distance <= 5)
				proba = 15;
			else if (distance <= 6)
				proba = 5;
			else
				proba = 0;
			assert 0 <= proba && proba <= 100;
			if (proba == 0)
				continue;
			final IMapCell mc = level.getMapCellAt(trapc);
			if (mc == null) { assert false; continue; }
			final Trap trap = UnsafeMapCell.getTrap(mc);
			if (trap == null) { assert false; continue; }
			if (trap.isKnown()) continue;
			final boolean discover = proba == 100 || stable.nextInt(101) <= proba;
			if (discover) {
				trap.setKnown(true);
				final Boolean filterWalls = Boolean.FALSE;
				final float duration = IAnimation.AtomicAnimation.FRAME_DURATION;
				final HTitle<I> title = game.getTitle();
				final IAnimation.Tint anim1 = new IAnimation.Tint(level, duration, trapc, Colors.WHITE, StandaloneTileMachine.create(title, Tile.POP_UP_0), filterWalls); 
				final IAnimation anim2 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_1));
				final IAnimation anim3 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_2));
				final List<IAnimation> animations = Lists.newArrayListWithExpectedSize(3);
				animations.add(anim1);
				animations.add(anim2);
				animations.add(anim3);
				final IAnimation animation = IAnimation.Sequence.create(animations);
				game.getAnimationsPerformer().enqueueAnimation(animation);
				if (!game.useBriefs())
					game.getMessageService().write(game.getMessages().bundle_get("you_notice_a_trap"));
			}
		}
	}

	private void handlePossibleWaking(IGame<?, ?> game, IAnimate player, /* @Nullable */ IAnimate monster) {
		assert player.isPlayer();
	
		if (monster == null)
			/* Nothing to do */
			return;
	
		if (monster.isPlayer())
			/* Weird */
			return;
	
		Boolean wakesUp = null;
	
		final Coord pc = player.toCoord();
	
		final AI ais = monster.getAI();
		switch (ais.getState()) {
		case GUARDING:
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL:
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL:
			wakesUp = Boolean.FALSE;
			break;
		case SLEEPING:
			final Coord mc = monster.toCoord();
			final IRNG stable = game.getStableRNG();
			if (pc.isAdjacent(mc))
				/* 50% chance */
				wakesUp = Boolean.valueOf(stable.nextBoolean());
			else
				/* 33 chance */
				wakesUp = Boolean.valueOf(stable.nextInt(3) == 0);
			break;
		}
	
		if (wakesUp == null)
			throw Utils.newUnmatchedISE(ais.getState());
	
		if (!wakesUp.booleanValue())
			/* Nothing to do */
			return;
	
		if (monster.getTeam() == Team.NEUTRAL)
			ais.setWandering(null);
		else
			ais.startHunting(player, true);
		game.getMessageService().write(game.getMessages().wakesUp(monster));
	}

	private void maybeWakeUpAdjacentMonsters(Game<I, T> game, IAnimate ae) {
		if (!ae.isPlayer()) return;
		if (!ae.hasCoord()) return;
		final int width = level.getWidth();
		final int height = level.getHeight();
		final Iterator<Coord> nearby = new SquidIterators.CenteredSquare(width, height, ae.toCoord(), 2);
		while (nearby.hasNext()) {
			final Coord coord = nearby.next();
			final IMapCell mc = level.getMapCellAt(coord);
			if (mc == null) { assert false; continue; }
			switch (mc.getMapCellKind()) {
			case WALL:
				continue;
			case CHASM:
			case FLOOR:
				final IMapCell.ChasmOrFloor nearbyCell = (IMapCell.ChasmOrFloor) mc;
				handlePossibleWaking(game, ae, nearbyCell.getWalker());
				continue;
			}
		}
	}

	private void crushGrass(Game<I, T> game, IAnimate ae, Coord dest) {
		if (!game.isBackendAsciiOrPixels())
			/* All grasses are displayed the same in pixels backend, hence not doing it */
			return;

		final IMapCell[][] map = level.grid.map;
		final IMapCell sge = map[dest.x][dest.y];
		final boolean player = ae.isPlayer();
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor f = (IMapCell.Floor) sge;
			final FloorTerrain lop = f.getLiquidOrPlant();
			if (lop != null) {
				if (lop.kind == FloorTerrain.Kind.GRASS || lop.kind == FloorTerrain.Kind.HIGH_GRASS) {
					/* Handle walking on grass */
					if (player)
						game.getAchievementsCenter().recordAchievement(Achievement.PEASANT);
					final FloorTerrain[] all = lop.kind == FloorTerrain.Kind.GRASS ? FloorTerrain.GRASSES
							: FloorTerrain.HIGH_GRASSES;
					if (lop.i < all.length - 1)
						/* Increase */
						f.setStackTerrain(all[lop.i + 1]);
					else if (lop.i == all.length - 1 && lop.kind == FloorTerrain.Kind.HIGH_GRASS) {
						/* Turn high grass into grass */
						f.setStackTerrain(FloorTerrain.GRASSES[FloorTerrain.GRASSES.length - 1]);
						if (player) {
							game.getMessageService().write(game.getMessages().crunchFoliage());
							level.updateRawMap(dest.x, dest.y, DungeonSymbol.HIGH_GRASS);
						}
					}
				}
			}
			break;
		case CHASM:
			break;
		case WALL:
			/* Because cannot step on a wall */
			assert false;
			return;
		}
	}

	/**
	 * @param game
	 * @param level
	 * @param c
	 * @param dryRun
	 * @return Whether it was done, or if it can be done if {@code dryRun} is
	 *         {@code true}
	 */
	public static <I extends ILevelIdentifier, T> boolean wakeUpMonsterEngravedInCemetery(Game<I, T> game,
			Level<I, T> level, Coord c, boolean dryRun) {
		final IMapCell sge = level.grid.map[c.x][c.y];
		switch (sge.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor stack = (IMapCell.Floor) level.grid.map[c.x][c.y];
			final IAnimate below = stack.getBuried();
			if (below == null || below.isDead())
				return false;
			if (below.getMonsterKind() != MKind.SKELETON)
				return false;
			if (!dryRun) {
				if (Global.EXTRA_DEBUG)
					Global.infoLog(Tags.GAME, "Enqueueing raise engraved monster event at " + c.x + "," + c.y);
				game.getScheduler().schedule(new RaiseEngravedMonsterEvent<I, T>(game, level, c));
			}
			return true;
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getMapCellKind());
	}
}
