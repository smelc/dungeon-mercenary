package com.hgames.core.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.hgames.core.Coords;
import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.TryMoveResult;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.ISpellSolver;
import com.hgames.core.attack.RangedAttackSolver;
import com.hgames.core.attack.SpellBook;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HEffect;
import com.hgames.core.game.Game;
import com.hgames.core.game.Game.PlayerChangeLevelException;
import com.hgames.core.game.IGameMoveService;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.RangedWeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelUtils;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.pool.HPool;
import com.hgames.core.team.Team;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.Union;
import com.hgames.lib.collection.Unions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.iterator.Iterators;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.ai.SkeletalAI;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevel;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.zone.Zone;
import com.hgames.rhogue.zone.Zones;

import squidpony.squidai.DijkstraMap;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.LOS;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.AStarSearch;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The main class for the artificial """intelligence""".
 * 
 * @author smelC
 * 
 * @param <T>
 *            The type of colors
 * @see AI
 */
public abstract class AIForAll<I extends ILevelIdentifier, T> extends SkeletalAI<IAnimate> {

	protected final Game<I, T> game;

	private boolean unschedule = false;
	private boolean aimed = false;

	/** Only contain valid cells w.r.t current level */
	static final List<Coord> SPECIAL_MOVE_PATH = new ArrayList<Coord>();

	private static final PriorityCell<Potion> DRINK_CHOICE = PriorityCell.createEmpty();

	private static final Direction[] EMPTY_DIRS = new Direction[0];
	private static final Direction[] THREE_DIRS = new Direction[3];

	private static final SpellKind[] SPELL_KINDS;
	private static final Potion[] POTIONS;
	private static final BombKind[] BOMB_KINDS;

	static {
		{
			final SpellKind[] sks = SpellKind.values();
			SPELL_KINDS = new SpellKind[sks.length];
			for (int i = 0; i < sks.length; i++)
				SPELL_KINDS[i] = sks[i];
			assert !Arrays.anyNull(SPELL_KINDS);
		}

		{
			final Potion[] ps = Potion.values();
			POTIONS = new Potion[ps.length];
			for (int i = 0; i < ps.length; i++)
				POTIONS[i] = ps[i];
			assert !Arrays.anyNull(POTIONS);
		}

		{
			final BombKind[] bks = BombKind.values();
			BOMB_KINDS = new BombKind[bks.length];
			for (int i = 0; i < bks.length; i++)
				BOMB_KINDS[i] = bks[i];
			assert !Arrays.anyNull(BOMB_KINDS);
		}
	}

	protected static boolean debug = false;

	protected AIForAll(IAnimate animate, Game<I, T> game) {
		super(animate);
		this.game = game;
	}

	public final void run() {
		run0();
		if (!aimed)
			animate.getAttributes().removeEffect(EffectKind.AIMING);
	}

	public boolean getUnschedule() {
		return unschedule;
	}

	@Override
	public /* @Nullable */ IAnimate chooseHuntingTarget() {
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			/* Cannot do */
			return null;

		final HPool pool = game.getGlobal().getPool();
		final DoublePriorityCell<IAnimate> pcell = pool.obtainDPCA();
		assert pcell.get() == null;
		try {
			final Union<Coord> enemies = level.getEnemiesOf(animate.getTeam());
			int roll = -1;
			final Iterator<Coord> it = enemies.iterator();
			while (it.hasNext() && roll < 32) {
				roll++;
				final Coord c = it.next();
				final IAnimate candidate = level.extras.getWalkerAt(c);
				if (candidate == null) {
					Global.errLog(Tags.AI, "Expected to find an enemy of " + animate + " at " + c
							+ ", but there's no one there. A cache is wrong.");
					continue;
				}
				if (isInvalidHuntingTarget(candidate))
					continue;
				final double prio = huntingPriority(candidate, false);
				if (0 <= prio && prio <= 12)
					pcell.union(candidate, prio);
			}

			return pcell.get();
		} finally {
			pool.freeDPCA(pcell);
		}
	}

	/**
	 * @param length
	 *            The bound on the returned path's size, or anything negative to use
	 *            a default value.
	 * @param measurement
	 *            The measurement to use, or null to default to chebyshev.
	 * @return The path found or null if it could not be computed.
	 */
	public /* @Nullable */ List<Coord> findPathLarge(Level<?, ?> level, Coord target, /* @Nullable */int length,
			/* @Nullable */ DijkstraMap.Measurement measurement) {
		assert level != null;
		final DijkstraMap dijkstraMap = level.getMapService().getDijkstraMap(animate);
		final Team team = animate.getTeam();
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
			final DijkstraMap.Measurement save = dijkstraMap.measurement;
			if (measurement != null)
				dijkstraMap.measurement = measurement;
			if (!DungeonUtility.inLevel(dijkstraMap.physicalMap, target.x, target.y)) {
				// FIXME CH Should be an assert. Breaks when monsters take
				// stairs.
				Global.errLog(Tags.AI, "Invalid target: " + target.x + "," + target.y + " in physicalMap of size "
						+ dijkstraMap.physicalMap.length + "," + dijkstraMap.physicalMap[0].length);
				return null;
			}
			long begin = 0;
			if (debug)
				begin = System.currentTimeMillis();
			final List<Coord> path = dijkstraMap.findPathLarge(1, length < 0 ? 16 : length, impassable, onlyPassable,
					animate.toCoord(), target);
			if (debug) {
				long duration = System.currentTimeMillis() - begin;
				if (10 < duration)
					Global.infoLog(Tags.AI, "Found large path in " + duration + "ms (from " + animate.toCoord() + " to "
							+ target + ")");
			}
			/* Restore */
			dijkstraMap.measurement = save;
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	/**
	 * @param next
	 * @return Whether frustration must be increased.
	 */
	public boolean goToOrHit(Coord next, boolean pollPath) {
		final int nbSpecialPaths = getNumberOfSpecialMovePaths(animate);

		final AI mas = animate.getAI();
		final boolean canLeaveSpotToAlly = canLeaveSpotToAlly();
		final LinkedList<Coord> path = mas.getPath();
		final Attributes attrs = animate.getAttributes();

		if (0 < nbSpecialPaths && (canLeaveSpotToAlly
				|| (path != null && 1 < path.size()) && !attrs.hasEffect(EffectKind.DASH_COOLDOWN))) {
			final SpecialPathKind spk = SpecialPathKind.of(animate.getMonsterKind());
			final int lengthOfSpecialPaths = getLengthOfSpecialMovePaths(animate);
			final HPool pool = game.getGlobal().getPool();
			final HashSet<Coord> inPath = pool.obtainSC();
			final int pourSz = path == null || path.isEmpty() ? 0 : Math.min(path.size(), lengthOfSpecialPaths * 2);
			// Like this, because 'path' is a LinkedList:
			if (path != null)
				Iterators.pourInto(path.iterator(), inPath, pourSz);
			assert inPath.size() <= pourSz;
			Coord dest = null;
			final /* @Nullable */ IAnimate hunted = mas.getHunted();
			nextPath: for (int i = 0; i < nbSpecialPaths; i++) {
				assert dest == null;
				fillSpecialMovePath(animate, i);
				if (SPECIAL_MOVE_PATH.isEmpty())
					/* Special path #i is oob */
					continue;
				assert SPECIAL_MOVE_PATH.size() == lengthOfSpecialPaths;
				final Coord smDest = SPECIAL_MOVE_PATH.get(lengthOfSpecialPaths - 1);
				final boolean smDestAdjacentToHunted = hunted != null && hunted.toCoord().isAdjacent(smDest);
				/* Interested to leave space to ally? */
				boolean interested = canLeaveSpotToAlly && smDestAdjacentToHunted;
				/* Interested to go there? */
				interested |= inPath.contains(smDest);
				/* Interested to close the distance to enemy? */
				interested |= spk.ignorePathIfCanGetAdjacentToEnemy() && animate.isMostlyContactFighter()
						&& smDestAdjacentToHunted;
				if (!interested)
					continue;
				if (!canBeOn(animate, smDest.x, smDest.y, true, false))
					/* Cannot go to special path destination */
					continue;
				@SuppressWarnings("unchecked")
				final Level<I, T> level = (Level<I, T>) animate.getLevel();
				assert level != null;
				/* -1: no need to check final dest, it is smDest */
				/* One IAnimate suffices since length of jump is 2 */
				IAnimate jumpedAbove = null;
				for (int j = 0; j < lengthOfSpecialPaths - 1; j++) {
					final Coord intermediate = SPECIAL_MOVE_PATH.get(j);
					switch (spk) {
					case CHESS_KNIGHT:
						if (!canBeOn(animate, intermediate.x, intermediate.y, true, false))
							continue nextPath;
						continue;
					case JUMP:
						if (!canBeOn(animate, intermediate.x, intermediate.y, false, false))
							continue nextPath;
						assert j == 0;
						jumpedAbove = UnsafeMapCell.getWalker(level.getMapCellAt(intermediate));
						continue;
					}
					throw Utils.newUnmatchedISE(spk);
				}
				/* This path can be used */
				final boolean done = level.move(game, animate, smDest);
				assert done;
				if (done) {
					final boolean visible = level.getFovService().visibleByPlayersFOV(animate.getX(), animate.getY());
					if (visible) {
						final IMessageService ms = game.getMessageService();
						final IMessages msgs = game.getMessages();
						switch (spk) {
						case CHESS_KNIGHT:
							ms.write(msgs.theFooUsesChessKnightMove(animate));
							break;
						case JUMP:
							ms.write(msgs.theFooUsesJump(animate, jumpedAbove));
							break;
						}

						final List<Coord> copy = new ArrayList<Coord>(SPECIAL_MOVE_PATH);
						game.getAnimationsPerformer().enqueueAnimation(new IAnimation.Path(level, Boolean.FALSE, copy,
								true, EffectKind.DASH_COOLDOWN.toColor(1, EffectColorClient.TINT)));
					}
					attrs.addTemporaryEffect(EffectKind.DASH_COOLDOWN, -1);
					dest = smDest;
					assert dest.equals(animate.toCoord());
					break;
				}
			}
			pool.freeSC(inPath);
			SPECIAL_MOVE_PATH.clear();
			if (dest != null) {
				mas.pollPathUntil(dest);
				return false;
			}
		}

		/*
		 * We do not need to check whether diagonal movements are possible, because if a
		 * diagonal move isn't possible, 'getDirection' returns the alternatives.
		 */
		for (Direction d : getDirection(animate, next)) {
			if (tryMove(d)) {
				if (pollPath)
					mas.pollPath();
				return false;
			}
		}

		return true;
	}

	public boolean tooMuchFrustrated() {
		final AI ai = animate.getAI();
		return ai.tooMuchFrustrated(animate);
	}

	Game<I, T> getGame() {
		return game;
	}

	/**
	 * @return Whether an attack could be prepared or done.
	 */
	boolean attackAtDistance(IAnimate target) {
		/* Callers do this check, but we're defensive for future callers */
		if (animate.getLevel() != target.getLevel())
			return false;

		/* Try to attack with a ranged weapon */
		{
			final IInventory inventory = animate.getInventory();
			final Weapon w1 = inventory.getFirstWieldedWeapon();
			final Weapon w2 = inventory.getSecondWieldedWeapon();
			if (rangedAttack(w1, target))
				return true;
			if (rangedAttack(w2, target))
				return true;
		}

		/*
		 * The order is fixed, but it shouldn't be clearly visible because these
		 * functions roll a dice (33%) before trying to succeed.
		 */
		if (tryCastSpell(target))
			return true;
		if (tryThrowPotion(target))
			return true;
		if (tryThrowBomb(target))
			return true;

		return false;
	}

	/**
	 * @param recursive
	 *            Whether this is a recursive call.
	 * @return Whether frustration must be increased.
	 */
	boolean followPath(Level<?, ?> level, AI mas, boolean recursive) {
		final Coord start = animate.toCoord();
		Coord next = mas.peekPath();
		if (next == null)
			return true;

		if (next.equals(start)) {
			mas.pollPath();
			return false;
		}

		if (!Coords.isAdjacent(start, next)) {
			/* The path has a hole */
			final List<Coord> path = findPathLarge(level, next, -1, null);
			if (path == null)
				return true;
			final boolean useful = mas.addPathPrefix(path);
			if (!useful)
				return true;
			next = path.get(0);
		}

		assert Coords.isAdjacent(start, next);

		final Direction[] ds = getDirection(animate, next);
		/*
		 * We do not need to check whether diagonal movements are possible, because if a
		 * diagonal move isn't possible, 'ds' contains the alternatives.
		 */
		for (Direction d : ds) {
			final boolean success = tryMove(d);
			if (success) {
				/*
				 * Maybe we did not reach 'next' (0 < roll), but we progressed anyway; so let's
				 * record it to avoid a loop. Anyway, if there's a hole in the path, we'll fill
				 * it in the next turn.
				 */
				mas.pollPath();
				return false;
			}
		}

		for (Direction d : ds) {
			final IAnimate swapped = trySwap(d, false);
			if (swapped != null) {
				mas.pollPath();
				swapped.getAI().pollPath();
				return false;
			}
		}

		if (recursive)
			/* Do not loop forever */
			return true;

		final int d = Math.min(getRecoveryDistance(), mas.getPath().size() - 1);
		final List<Coord> path = findPathLarge(level, mas.getPath().get(d), d + 1, null);
		if (path == null || path.isEmpty())
			/* This sucks */
			return true;
		mas.replacePathStart(path);
		return followPath(level, mas, true);
	}

	/**
	 * @param d
	 * @return Whether the move was a success.
	 */
	boolean tryMove(Direction d) {
		if (!canBeOn(animate, animate.getX() + d.deltaX, animate.getY() + d.deltaY, false,
				isHuntingTargetOnAnotherLevel() || isFollowingPlayerToAnotherLevel()))
			/* Do not fall into a chasm if not flying */
			return false;
		TryMoveResult res;
		try {
			res = game.tryMove(animate, d, null, false);
			switch (res) {
			case UNSCHEDULE_ME:
				unschedule = true;
				//$FALL-THROUGH$
			case NOT_CONSUMED:
				return false;
			case CONSUMED:
				return true;
			}
			throw Utils.newUnmatchedISE(res);
		} catch (PlayerChangeLevelException e) {
			game.enqueueChangeLevelRunnable(e.addPlayer);
			return true;
		}
	}

	/**
	 * @param level
	 *            The level to which {@code c} belongs.
	 * @param c
	 *            Some coordinate, that may be unwalkable (stair).
	 * @return A coordinate adjacent to {@code c}, that can be walked on, and from
	 *         which it is possible to move to {@code c}. The closest to the monster
	 *         is being returned.
	 */
	/* @Nullable */ Coord findClosestWalkableToMoveTo(Level<?, ?> level, Coord c, boolean checkWalker) {
		final Coord ac = animate.toCoord();
		final HPool pool = game.getPool();
		final DoublePriorityCell<Coord> dpcell = pool.obtainDPCC();
		assert dpcell.get() == null;
		try {
			dpcell.clear();
			for (Direction d : Direction.OUTWARDS) {
				final Coord neighbor = c.translate(d);
				final IMapCell mc = level.getMapCellAt(neighbor);
				if (mc == null || !canBeOn(animate, neighbor.x, neighbor.y, checkWalker, true))
					continue;
				dpcell.union(neighbor, neighbor.distance(ac));
			}
			return dpcell.get();
		} finally {
			pool.freeDPCC(dpcell);
		}
	}

	List<Coord> findAttackPath(Level<?, ?> level, Coord target, int preferredRange,
			/* @Nullable */ @SuppressWarnings("unused") Integer length) {
		final DijkstraMap dMap = level.getMapService().getDijkstraMap(animate);
		final Team team = animate.getTeam();
		assert target != null;
		final HPool pool = game.getGlobal().pool;
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
			long begin = 0;
			if (debug)
				begin = System.currentTimeMillis();
			final List<Coord> path = dMap.findAttackPath((int) Math.round(animate.getSightDistance()), preferredRange,
					(LOS) null, impassable, onlyPassable, animate.toCoord(), target);
			// assert pathAvoidWalls(level, path.toArray());
			if (debug) {
				long duration = System.currentTimeMillis() - begin;
				Global.infoLog(Tags.AI, "Found attack path in " + duration + "ms");
			}
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	Direction findFleeDirection(IAnimate fledFrom) {
		if (fledFrom == null)
			/* Should not happen */
			return Direction.NONE;
		else {
			final Coord pos = animate.toCoord();
			if (pos == null)
				return Direction.NONE;
			final Direction base = Direction.toGoTo(fledFrom.toCoord(), pos);
			final boolean checkWalker = true;
			final boolean allowLevelChange = true;
			if (canBeOn(animate, pos.translate(base), checkWalker, allowLevelChange))
				return base;
			final Direction alt = base.clockwise();
			if (canBeOn(animate, pos.translate(alt), checkWalker, allowLevelChange))
				return alt;
			final Direction altalt = base.counterClockwise();
			if (canBeOn(animate, pos.translate(altalt), checkWalker, allowLevelChange))
				return altalt;
			return Direction.NONE;
		}
	}

	/* @Nullable */ List<Coord> findPathToStair(Level<?, ?> level, Coord stairToTake) {
		/* Not using A*, because stairs aren't walkable. */
		final Coord dest = findClosestWalkableToMoveTo(level, stairToTake, false);
		if (dest == null)
			return null;
		final List<Coord> path = findPathLarge(level, dest, (level.getWidth() + level.getHeight()) / 2, null);
		if (path == null)
			return null;
		if (path.isEmpty() && !animate.toCoord().isAdjacent(stairToTake))
			return null;
		/* Because the stair cannot be walked on */
		assert path.isEmpty() || !path.get(path.size() - 1).equals(stairToTake);
		path.add(stairToTake);
		return path;
	}

	void doRandomMove() {
		final ILevel<?, IMapCell> level = animate.getLevel();
		if (level == null)
			return;

		final Coord base = animate.toCoord();

		final IRNG stable = game.getStableRNG();
		final Direction[] dirs = Direction.values();

		int frustration = 0;
		while (frustration < 3) {
			frustration++;

			final Direction d = stable.getRandomElement(dirs);
			final Coord dest = base.translate(d);
			if (canBeOn(animate, dest.x, dest.y, true, false)) {
				/* Do the move */
				tryMove(d);
				return;
			}
		}
	}

	void castTeleportation() {
		unschedule = true;
	}

	void checkPathIsOnFloorsOnly(boolean wanderingOrHunting, List<Coord> path) {
		if (path == null)
			return;
		final ILevel<?, IMapCell> level = animate.getLevel();
		if (level == null)
			return;
		for (Coord c : path) {
			if (c == null)
				continue;
			final IMapCell mc = level.getMapCellAt(c.x, c.y);
			if (mc == null)
				continue;
			switch (mc.getMapCellKind()) {
			case CHASM:
				Global.errLog(Tags.AI, (wanderingOrHunting ? "Wandering" : "Hunting")
						+ " coord is on a chasm for a walking monster: " + c + ": " + animate);
				continue;
			case FLOOR:
			case WALL:
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	/** Whether a potion was drunk */
	boolean tryDrinkPotion() {
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return false;
		DRINK_CHOICE.clear();
		for (Potion k : Potion.values()) {
			if (0 < inventory.count(k) && applicableToDrink(k))
				DRINK_CHOICE.union(k, drinkPriority(k));
		}
		final Potion chosen = DRINK_CHOICE.get();
		if (chosen == null)
			return false;
		final PotionSolver<I, T> solver = new PotionSolver<I, T>(game, animate, chosen, PotionActionKind.DRINK, false,
				false);
		solver.solve();
		return true;
	}

	/**
	 * @param level
	 *            The level to swoop to, or null.
	 * @return Whether swooping was done
	 */
	boolean trySwoop(/* @Nullable */ Level<I, ?> destination) {
		if (destination == null)
			return false;
		/* Let's try to swoop to the next level */
		final Coord now = animate.toCoord();
		@SuppressWarnings("unchecked")
		final Level<I, ?> level = (Level<I, ?>) animate.getLevel();
		final IMapCell mc = level == null ? null : level.getMapCellAt(now);
		if (mc == null)
			return false;
		final HTitle<I> title = game.getTitle();
		switch (title.getKind()) {
		case DM:
			final IntegerLevelIdentifier levelID = (IntegerLevelIdentifier) level.getIdentifier();
			final IntegerLevelIdentifier destID = (IntegerLevelIdentifier) destination.getIdentifier();
			if (levelID.getDepth().intValue() >= destID.getDepth().intValue())
				/* Not willing to go down */
				return false;
			break;
		case RVE:
			/* You cannot go down in this game */
			return false;
		}
		switch (mc.getMapCellKind()) {
		case CHASM:
			/* Yay let's swoop */
			final IGameMoveService<I, T> moves = game.getMoveService();
			moves.makeMonsterFallToNextLevel(animate, true);
			if (Global.DEBUG)
				Global.infoLog(Tags.GAME, animate + " swooped to level " + destination.getIdentifier());
			return true;
		case FLOOR:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * @boolean alwaysChangeState To change the AI's state to hunting no matter
	 *          what. Give false if you wanna keep the AI's existing path in case
	 *          this method fails.
	 * @return What was done
	 */
	protected HuntResult hunt(boolean alwaysChangeState) {
		final Level<?, ?> level = animate.getLevel();
		assert level != null;
		final AI ai = animate.getAI();
		/* @Nullable */ IAnimate hunted = ai.getHunted();
		if (isInvalidHuntingTarget(hunted)) {
			/* No target, or target needs updating */
			hunted = chooseHuntingTarget();
			if (hunted == null) {
				/*
				 * I was supposed to hunt, but could not do it; and no new target is available.
				 */
				defaultAction();
				/*
				 * We don't check if wandering was possible, since we have no fallback anyway.
				 * The caller should think something was done in all cases.
				 */
				return HuntResult.WANDERED;
			}
			assert !isInvalidHuntingTarget(hunted);
			if (alwaysChangeState)
				ai.startHunting(hunted, true);
		}
		assert hunted != null && !isInvalidHuntingTarget(hunted);
		final boolean frustrated = Hunting.huntTarget(this, hunted);
		if (frustrated)
			ai.incFrustation(true);
		else {
			/* This resets the frustration. */
			ai.setHunting(hunted, true, true);
		}
		return frustrated ? HuntResult.FRUSTRATED : HuntResult.HUNTED;
	}

	protected abstract void run0();

	/**
	 * Does a default action. This method can be called whatever the current AI
	 * state.
	 */
	protected void defaultAction() {
		Wandering.startWander(this);
	}

	/**
	 * @param enemy
	 *            The candidate enemy
	 * @param isTargetOfPlayer
	 *            Whether {@code enemy} is targeted by a player.
	 * @return The priority of hunting enemy. The smaller the better, but >= 0. Or
	 *         -1 if should be ruled out.
	 */
	protected double huntingPriority(IAnimate enemy, boolean isTargetOfPlayer) {
		final double result = animate.toCoord().distance(enemy.toCoord());
		if (animate.getSightDistance() < result)
			/* Too far */
			return -1;
		if (!hasLOS(animate, enemy))
			return -1;
		assert 0 <= result;
		return result;
	}

	protected boolean isHuntingTargetOnAnotherLevel() {
		final AI ai = animate.getAI();
		final AIState ais = ai == null ? null : ai.getState();
		if (ais == null) {
			assert false;
			return false;
		}
		switch (ais) {
		case GUARDING:
		case SLEEPING:
		case WANDERING:
		case WANDERING_TO_ANOTHER_LEVEL:
			return false;
		case HUNTING:
		case HUNTING_TO_ANOTHER_LEVEL: // Normally we don't have anything to check, but the check is costless
			final IAnimate hunted = ai.getHunted();
			return hunted != null && animate.getLevel() != hunted.getLevel();
		}
		throw Utils.newUnmatchedISE(ais);
	}

	/**
	 * @param target
	 *            Where {@link #getAnimate()} should go.
	 * @return null if no path could be found, otherwise a path. It's a path to the
	 *         stair if {@link #animate} is a walker, else it can be a path to a
	 *         chasm if it's a flyer.
	 */
	protected /* @Nullable */ List<Coord> pathToGoToLevel(Level<I, ?> target) {
		@SuppressWarnings("unchecked")
		final Level<I, ?> level = (Level<I, ?>) animate.getLevel();
		if (level == null)
			return null;
		if (target == level) {
			Global.errLog(Tags.GAME,
					"pathToGoToLevel should be called only on a level differing from the animate's level");
			assert false;
			return null;
		}
		final MoverKind mk = animate.getMonsterKind().toMoverKind();
		final HTitle<I> title = game.getTitle();
		Boolean down_ = null;
		switch (title.getKind()) {
		case DM:
			final Integer levelID = ((IntegerLevelIdentifier) level.getIdentifier()).getDepth();
			final Integer targetID = ((IntegerLevelIdentifier) target.getIdentifier()).getDepth();
			final boolean b = levelID.intValue() < targetID.intValue();
			down_ = Boolean.valueOf(b);
			break;
		case RVE:
			/*
			 * Because levels are not connected, at a a given time all the actions are
			 * taking place in the same level.
			 */
			assert false;
			return null;
		}
		if (down_ == null)
			throw Utils.newUnmatchedTitle(title);
		final boolean down = down_.booleanValue();

		switch (mk) {
		case WATERBORN:
			/* Waterborn monsters do not change level */
			return null;
		case FLYER: {
			if (down) {
				/* Could I swoop through a chasm ? */
				/*
				 * Find closest coord amongst the stair down and the centers of chasms.
				 */
				final HPool pool = game.getGlobal().getPool();
				final Coord start = animate.toCoord();
				if (start == null) {
					assert false;
					return null;
				}
				final DoublePriorityCell<Coord> pcell = pool.obtainDPCC();
				try {
					final Coord levelExit = level.exit;
					if (levelExit != null)
						pcell.union(levelExit, start.distance(levelExit));
					final List<Zone> chasms = level.getMapService().getDungeon().getChasms();
					final int nbc = chasms == null ? 0 : chasms.size();
					// XXX better AI - We could compute the path to each chasm and
					// take the shortest ones. More time consuming but will avoid corner
					// cases
					if (chasms != null) {
						for (int i = 0; i < nbc; i++) {
							final Zone chasm = chasms.get(i);
							if (chasm != null) {
								final Coord center = chasm.getCenter();
								/*
								 * We don't need to check for the center cell to be a chasm (recall that the
								 * center of a zone may not belong to it), coz it's not the final destination,
								 * it's to find an approximation of the destination.
								 */
								pcell.union(center, start.distance(center));
							} else
								assert false;
						}
					}
					final Coord best = pcell.get();
					if (best != null && !best.equals(levelExit)) {
						/* Let's try to swoop through a chasm */

						/* Let's find the chasm back */
						final Zone chasm = Zones.findZoneWithCenter(chasms, best);
						if (chasm != null) {
							final List<Coord> path = goSwoopToChasm(chasm);
							if (path != null)
								return path;
						} else
							assert false;
					}
					/* else if 'best.equals(levelExit)' we use the WALKER algorithm below */
				} finally {
					pool.freeDPCC(pcell);
				}
			}
			/* else fallthrough */
		}
		//$FALL-THROUGH$
		case WALKER: {
			final Coord whereToGo = down ? level.exit : level.start;
			if (whereToGo == null)
				/* Should not happen */
				return null;
			return findPathToStair(level, whereToGo);
		}
		}
		throw Exceptions.newUnmatchedISE(mk);
	}

	private boolean applicableToDrink(Potion pk) {
		switch (pk) {
		case HEALTH:
		case LIFE:
		case STONE_HEART:
			return animate.getHealth() < (animate.getFullHealth() / 2);
		case FURY:
			return animate.isMostlyContactFighter() && isAdjacentToEnemy(animate);
		case MANY_COLORS:
			if (animate.isMostlyContactFighter())
				return false;
			final SpellBook spellBook = animate.getAttributes().getSpellBook();
			for (SpellKind sk : SpellKind.values()) {
				final Spell spell = spellBook.getSpell(sk);
				if (spell != null && !spell.isBlank() && (spell.getFormalCooldown() / 2) < spell.getActualCooldown()) {
					/* A spell far from being ready */
					assert !spell.isReady();
					return true;
				}
			}
			return false;
		case POISON_IMMUNITY: {
			final Attributes attrs = animate.getAttributes();
			return attrs != null && 0 < attrs.getPoisoningDuration();
		}
		case NEGATION:
		case TELEPATHY:
			return false;
		}
		throw Utils.newUnmatchedISE(pk);
	}

	/**
	 * @return true if {@link #animate} is adjacent to an enemy, has an ally that
	 *         wanna take its spot, and is willing to let it do it.
	 */
	private boolean canLeaveSpotToAlly() {
		final MKind mk = animate.getMonsterKind();
		final SpecialPathKind spk = SpecialPathKind.of(mk);
		if (spk == null || !animate.isMostlyContactFighter())
			return false;
		switch (spk) {
		case CHESS_KNIGHT:
			/* Don't want to leave my spot */
			return false;
		case JUMP:
			break;
		}
		final Level<?, ?> level = animate.getLevel();
		final IAnimate hunted = animate.getAI().getHunted();
		if (level == null || hunted == null)
			return false;
		/* #animate is a contact fighter */
		final Coord coord = animate.toCoord();
		final Coord hcoord = hunted.toCoord();
		if (hcoord == null || coord == null || !(coord.isAdjacent(hcoord)))
			return false;
		/* #animate is adjacent to its target */
		final Team team = animate.getTeam();
		/* Try to find an adjacent ally that wanna take #animate's position */
		for (Direction dir : Direction.OUTWARDS) {
			final Coord cneighbor = coord.translate(dir);
			final IMapCell mc = level.getMapCellAt(cneighbor);
			final IAnimate neighbor = UnsafeMapCell.getWalker(mc);
			if (neighbor == null || !neighbor.getTeam().allies(team, true))
				continue;
			final AI nai = neighbor.getAI();
			final List<Coord> npath = nai.getPath();
			if (npath != null && npath.contains(coord))
				/* Found a neighbor ally that wanna take #animate's spot */
				return true;
		}
		return false;
	}

	private /* @Nullable */ List<Coord> goSwoopToChasm(Zone chasm) {
		assert animate.getMonsterKind().toMoverKind() == MoverKind.FLYER;
		final Coord start = animate.toCoord();
		final Level<?, ?> level = animate.getLevel();
		final List<Coord> coords = chasm.getAll(false);
		if (start == null || level == null || coords == null) {
			assert false;
			return null;
		}
		final HPool pool = game.getGlobal().getPool();
		final DoublePriorityCell<Coord> pcell = pool.obtainDPCC();
		Coord destination = null;
		try {
			final int nbc = coords.size();
			for (int i = 0; i < nbc; i++) {
				final Coord coord = coords.get(i);
				final IMapCell mc = level.getMapCellAt(coord);
				switch (mc.getMapCellKind()) {
				case FLOOR:
				case WALL:
					continue;
				case CHASM:
					pcell.union(coord, start.distance(coord));
					continue;
				}
				throw Utils.newUnmatchedMapCellKind(mc);
			}
			destination = pcell.get();
		} finally {
			pool.freeDPCC(pcell);
		}
		if (destination == null)
			return null;
		final AStarSearch asearch = level.getMapService().getAStarSearch(animate);
		final Queue<Coord> path = asearch.path(start, destination);
		return path == null ? null : Lists.toLinkedList(path);
	}

	private boolean isFollowingPlayerToAnotherLevel() {
		switch (animate.getTeam()) {
		case MONSTERS:
		case NEUTRAL:
		case PLAYER:
			return false;
		case PLAYER_ALLIES:
			final AI ai = animate.getAI();
			final AIState state = ai.getState();
			switch (state) {
			case GUARDING:
			case HUNTING:
			case HUNTING_TO_ANOTHER_LEVEL:
			case SLEEPING:
				return false;
			case WANDERING:
				final Coord end = ai.getPathEnd();
				if (end == null)
					return false;
				final ILevel<?, ?> level = animate.getLevel();
				return level.getExits().contains(end);
			case WANDERING_TO_ANOTHER_LEVEL:
				assert animate.getTeam().equals(Team.PLAYER_ALLIES);
				return true;
			}
			return false;
		}
		throw Utils.newUnmatchedISE(animate.getTeam());
	}

	/**
	 * @param d
	 * @return The animate swapped with.
	 */
	private IAnimate trySwap(Direction d, boolean dry) {
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			return null;
		final Coord coord = animate.toCoord();
		final Coord desired = coord.translate(d);
		final IMapCell mc = level.getMapCellAt(desired);
		if (mc == null)
			return null;
		if (!canBeOn(animate, desired.x, desired.y, false, false))
			return null;
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			final IAnimate swapper = cof.getWalker();
			if (swapper == null)
				return null;
			final Team team = swapper.getTeam();
			if (team == Team.PLAYER || !animate.getTeam().allies(team, true))
				/* Do not swap with a player */
				return null;
			if (!canBeOn(swapper, coord.x, coord.y, false, false))
				return null;
			if (!swapper.getAI().isPathStart(coord))
				return null;
			final boolean done = game.getMoveService().swap(animate, swapper, dry);
			return done ? swapper : null;
		case WALL:
			return null;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** @return Whether the attack could be done */
	private boolean rangedAttack(Weapon weapon, IAnimate target) {
		final boolean done = rangedAttack0(weapon, target);
		if (!done)
			animate.getAttributes().removeEffect(EffectKind.AIMING);
		return done;
	}

	private boolean rangedAttack0(Weapon weapon, IAnimate target) {
		if (weapon == null)
			return false;
		final RangedWeaponKind rwk = weapon.getWeaponKind().toRangedWeaponKind();
		if (rwk == null)
			return false;
		final Coord acoord = animate.toCoord();
		final Coord tcoord = target.toCoord();
		final int dist = (int) Math.floor(acoord.distance(tcoord));
		if (rwk.getMaxDistance() < dist)
			/* Too far away */
			return false;
		final Level<?, ?> level = animate.getLevel();
		if (level == null || level != target.getLevel())
			return false;
		if (!LevelUtils.hasLOS(level, animate, tcoord))
			return false;
		if (Boolean.TRUE.equals(PathChoosingMode.isBeamThrowBlocked(animate, tcoord, null, false)))
			return false;
		final int aimTime = rwk.getAimTime();
		final boolean needsAiming = 0 < aimTime;
		if (needsAiming) {
			final Attributes attrs = animate.getAttributes();
			HEffect heffect = attrs.getEffect(EffectKind.AIMING);
			if (heffect == null) {
				/* Start aiming */
				/*
				 * +1 is added, because shooting is done when the remaining duration is 1. We
				 * cannot do it at 0, because tickTurn would remove the Attribute right before
				 * calling the AI system.
				 */
				aimed = true;
				attrs.addTemporaryEffect(EffectKind.AIMING, aimTime + 1);
				return true;
			}
			if (!(heffect instanceof Effect)) {
				Utils.logUnexpectedType(Tags.COMBAT, heffect, Effect.class);
				return false;
			}
			final Effect effect = (Effect) heffect;
			final int nba = effect.nbActive();
			if (1 < nba)
				Global.errLog(Tags.COMBAT, "Found " + nba + " " + EffectKind.AIMING + " effects");
			assert 1 == nba;
			final int remaining = effect.getSumRemainings();
			if (1 < remaining) {
				/* I'll shoot later on, but this choice was a success. Hence: */
				aimed = true;
				return true;
			}
			if (1 != remaining) {
				assert false;
				return false;
			}
			assert 1 == remaining;
			/* Time to shoot! */
			attrs.removeEffect(EffectKind.AIMING);
		}
		/* We're good to go, we shouldn't fail anymore */
		final int reloadTime = rwk.getReloadTime();
		if (0 < reloadTime) {
			final Attributes attrs = animate.getAttributes();
			final boolean some = attrs.removeEffect(EffectKind.RELOADING);
			assert !some;
			attrs.addTemporaryEffect(EffectKind.RELOADING, reloadTime);
		}
		final HColorCenter<T> hcc = game.getColorCenter();
		final T color = hcc.getWhite();
		final Runnable post = new RangedAttackSolver<I, T>(game, animate, target, weapon);
		float duration = 0.15f;
		for (int i = 0; i < dist && duration < 0.3f; i++)
			duration += 0.025f;
		duration *= rwk.getDurationMultiplier();
		game.getMapBackend().addProjectileAnimation(0, acoord, toTiles(rwk), rwk.getProjectileSymbol(), tcoord, color,
				duration, true, post, null, false);
		final int nbSparks = rwk.getShootTints();
		if (0 < nbSparks) {
			assert 1 < nbSparks;
			final IAnimation sparks = IAnimation.Sequence.createNSparks(level, -1, acoord, Colors.BLACK,
					game.getDetailRNG(), nbSparks, true);
			game.getAnimationsPerformer().enqueueAnimation(sparks);
		}
		return true;
	}

	private StandaloneTileMachine toTiles(RangedWeaponKind rwk) {
		if (game.isBackendAsciiOrPixels())
			return null;
		final StandaloneTileMachine result = new StandaloneTileMachine(game.getTitle());
		/* XXX Could use other symbols */
		switch (rwk) {
		case BOW:
		case CANON:
		case CROSSBOW:
		case LONG_BOW:
		case MUSKET:
			result.push(Tile.BULLET1);
			break;
		}
		return result;
	}

	private boolean tryCastSpell(IAnimate target) {
		final IRNG stable = game.getStableRNG();
		/*
		 * Try to cast a spell. A spell is cast if the animate is a spell caster, or has
		 * an asap spell, or some roll succeeds.
		 */
		final Attributes attrs = animate.getAttributes();
		final /* @Nullable */ SpellBook spellBook = attrs == null ? null : attrs.spellBook;
		final boolean shouldCast = !animate.isMostlyContactFighter()
				|| (spellBook != null && (spellBook.hasAsapReadySpell() || stable.nextInt(3) == 0));

		if (spellBook != null && shouldCast) {
			stable.shuffleInPlace(SPELL_KINDS);
			for (SpellKind sk : SPELL_KINDS) {
				final Spell spell = spellBook.getSpell(sk);
				if (spell == null)
					continue;
				final ISpellSolver<I, T> isa = new SpellSolver<I, T>(game, animate, target, spell, null);
				isa.solve();
				if (isa.wasCast()) {
					if (sk == SpellKind.TELEPORTATION)
						castTeleportation();
					game.resolve(isa, true);
					return true;
				}
			}
		}

		return false;
	}

	private boolean tryThrowBomb(IAnimate target) {
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return false;
		final EnumMultiset<BombKind> bombs = inventory.getBombs();
		if (bombs == null || bombs.isEmpty())
			return false;
		final IRNG stable = game.getStableRNG();
		if (stable.nextInt(3) != 0)
			return false;
		stable.shuffleInPlace(BOMB_KINDS);
		for (BombKind bomb : BOMB_KINDS) {
			if (bombs.count(bomb) <= 0)
				continue;
			if (!applicableToThrowOnEnemy(animate, bomb, target))
				continue;
			if (game.throwBomb(animate, bomb, target))
				return true;
		}
		return false;
	}

	private boolean tryThrowPotion(IAnimate target) {
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return false;
		final EnumMultiset<Potion> potions = inventory.getPotions();
		if (potions == null || potions.isEmpty())
			return false;
		final IRNG stable = game.getStableRNG();
		if (stable.nextInt(3) != 0)
			return false;
		stable.shuffleInPlace(POTIONS);
		for (Potion potion : POTIONS) {
			if (potions.count(potion) <= 0)
				continue;
			if (!applicableToThrowOnEnemy(animate, potion, target))
				continue;
			if (game.throwPotion(animate, potion, target))
				return true;
		}
		return false;
	}

	@Override
	public boolean hasLOS(IAnimate a1, IAnimate a2) {
		final Level<?, ?> level = a1.getLevel();
		if (level == null || level != a2.getLevel())
			return false;
		return LevelUtils.hasLOS(level, a1, a2.toCoord());
	}

	public static /* @Nullable */ List<Coord> findFleePath(HPool pool, IAnimate animate, Coord fearSource) {
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			return null;
		final DijkstraMap dijkstraMap = level.getMapService().getDijkstraMap(animate);
		final Team team = animate.getTeam();
		final HashSet<Coord> impassable = pool.obtainSC();
		final HashSet<Coord> onlyPassable = pool.obtainSC();
		try {
			Unions.pourInto(level.getEnemiesOf(team), impassable);
			Unions.pourInto(level.getAlliesOf(team, true), onlyPassable);
			final List<Coord> path = dijkstraMap.findFleePathLarge(1, 8, 1.2, impassable, onlyPassable,
					animate.toCoord(), fearSource);
			return path;
		} finally {
			pool.freeSC(impassable);
			pool.freeSC(onlyPassable);
		}
	}

	public static boolean canBeOn(IAnimate animate, Coord c, boolean checkWalker, boolean allowLevelChange) {
		return canBeOn(animate, c.x, c.y, checkWalker, allowLevelChange);
	}

	/**
	 * @param checkWalker
	 *            Whether to return false if there's a walker on (x, y).
	 * @param allowLevelChange
	 *            Useful when hunting a target that moved to the next level, to
	 *            allow an animate to go on the stair.
	 */
	// TODO CH Add a checkSafety argument
	public static boolean canBeOn(IAnimate animate, int x, int y, boolean checkWalker, boolean allowLevelChange) {
		final ILevel<? extends ILevelIdentifier, ? extends IMapCell> level = animate.getLevel();
		if (level == null)
			return false;
		final IMapCell mc = level.getMapCellAt(x, y);
		if (mc == null)
			return false;
		final MoverKind movek = animate.getMonsterKind().toMoverKind();
		switch (mc.getMapCellKind()) {
		case CHASM:
			switch (movek) {
			case WALKER:
			case WATERBORN:
				return false;
			case FLYER:
				break;
			}
			//$FALL-THROUGH$
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			if (checkWalker && cof.getWalker() != null)
				return false;
			if (cof.getMapCellKind() == MapCellKind.FLOOR) {
				final IMapCell.Floor floor = (IMapCell.Floor) mc;
				final FloorTerrain terrain = floor.getLiquidOrPlant();
				if (terrain != null && !movek.canBeOn(terrain.kind, false, false))
					return false;
			}
			return true;
		case WALL:
			if (allowLevelChange) {
				final IMapCell.Wall wall = (IMapCell.Wall) mc;
				switch (wall.getWallKind()) {
				case ALTAR:
				case BOOKSHELF:
				case CHEST:
				case FORGE:
				case ITEM_ON_RACK:
				case STATUE:
				case TEXT_NOTE:
				case TORCH:
				case VANILLA:
					return false;
				case STAIR:
					return true;
				}
				throw Utils.newUnmatchedISE(wall.getWallKind());
			} else
				return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/** Checks that all potions have a distinct priority */
	@GwtIncompatible
	public static boolean staticCheck() {
		final Set<Integer> seen = new HashSet<Integer>();
		for (Potion pk : Potion.values()) {
			final int priority = drinkPriority(pk);
			if (!seen.add(Integer.valueOf(priority)))
				return false;
		}
		return true;
	}

	static int getNumberOfSpecialMovePaths(IAnimate animate) {
		final SpecialPathKind spk = SpecialPathKind.of(animate.getMonsterKind());
		if (spk == null)
			return 0;
		switch (spk) {
		case JUMP:
			return Direction.OUTWARDS.length;
		case CHESS_KNIGHT:
			/*
			 * For every direction, there are four paths: 2 paths that start with a long
			 * line and end with a short turn, and 2 paths that start with a short turn and
			 * end with a long line.
			 */
			return Direction.OUTWARDS.length * 4;
		}
		throw Utils.newUnmatchedISE(spk);
	}

	static int getLengthOfSpecialMovePaths(IAnimate animate) {
		final SpecialPathKind spk = SpecialPathKind.of(animate.getMonsterKind());
		if (spk == null)
			return 0;
		switch (spk) {
		case JUMP:
			return 2;
		case CHESS_KNIGHT:
			return 4;
		}
		throw Utils.newUnmatchedISE(spk);
	}

	static void fillSpecialMovePath(IAnimate animate, int pathNumber) {
		SPECIAL_MOVE_PATH.clear();

		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			/* Cannot do */
			return;

		assert pathNumber < getNumberOfSpecialMovePaths(animate);

		final SpecialPathKind spk = SpecialPathKind.of(animate.getMonsterKind());
		if (spk == null)
			return;

		switch (spk) {
		case JUMP: {
			final Coord src = animate.toCoord();
			assert level.grid.isInGrid(src);
			final Direction dir = Direction.OUTWARDS[pathNumber];
			final Coord c1 = src.translate(dir);
			final Coord c2 = c1.translate(dir);
			if (!level.grid.isInGrid(c1) || !level.grid.isInGrid(c2))
				return;
			SPECIAL_MOVE_PATH.add(c1);
			SPECIAL_MOVE_PATH.add(c2);
			return;
		}
		case CHESS_KNIGHT: {
			final Coord src = animate.toCoord();
			assert level.grid.isInGrid(src);
			final Direction dir = Direction.OUTWARDS[pathNumber / 4];
			// First two are 'long' then 'short', last two are 'short' then
			// 'long'.
			final int rest = pathNumber - ((pathNumber / 4) * 4);
			assert 0 <= rest && rest <= 3;
			final Coord c1, c2, c3, c4;
			if (rest <= 1) {
				c1 = src.translate(dir);
				c2 = c1.translate(dir);
				c3 = c2.translate(dir);
				c4 = c3.translate(
						rest % 2 == 0 ? dir.clockwise().clockwise() : dir.counterClockwise().counterClockwise());
			} else {
				c1 = src.translate(
						rest % 2 == 0 ? dir.clockwise().clockwise() : dir.counterClockwise().counterClockwise());
				c2 = c1.translate(dir);
				c3 = c2.translate(dir);
				c4 = c3.translate(dir);
			}
			if (!level.grid.isInGrid(c1) || !level.grid.isInGrid(c2))
				return;
			if (!level.grid.isInGrid(c3) || !level.grid.isInGrid(c4))
				return;
			SPECIAL_MOVE_PATH.add(c1);
			SPECIAL_MOVE_PATH.add(c2);
			SPECIAL_MOVE_PATH.add(c3);
			SPECIAL_MOVE_PATH.add(c4);
			return;
		}
		}
		throw Exceptions.newUnmatchedISE(spk);
	}

	/**
	 * @param animate
	 *            The potential thrower
	 * @param pk
	 * @param target
	 *            Its target if any
	 * @return Whether it makes sense for {@code animate} to throw {@code pk} on
	 *         {@code target}.
	 */
	private static boolean applicableToThrowOnEnemy(IAnimate animate, Potion pk, IAnimate target) {
		if (target == null || !animate.getTeam().adversaries(target.getTeam()))
			return false;
		switch (pk) {
		case HEALTH:
		case LIFE:
		case STONE_HEART:
		case FURY:
		case MANY_COLORS:
		case POISON_IMMUNITY:
		case TELEPATHY:
			return false;
		case NEGATION:
			return 0 < Animates.getNbBrandedSpells(target, /* do not leak too much */ false);
		}
		throw Utils.newUnmatchedISE(pk);
	}

	/**
	 * @param animate
	 *            The potential thrower
	 * @param bk
	 * @param target
	 *            Its target if any
	 * @return Whether it makes sense for {@code animate} to throw {@code bk} on
	 *         {@code target}.
	 */
	private static boolean applicableToThrowOnEnemy(IAnimate animate, BombKind bk, IAnimate target) {
		switch (bk) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			return target != null && animate.getTeam().adversaries(target.getTeam());
		}
		throw Utils.newUnmatchedISE(bk);
	}

	private static boolean isAdjacentToEnemy(IAnimate animate) {
		final Level<?, ?> level = animate.getLevel();
		if (level == null)
			return false;
		final Coord coord = animate.toCoord();
		if (coord == null)
			return false;
		final Team t = animate.getTeam();
		for (Direction dir : Direction.OUTWARDS) {
			final Coord adjacent = coord.translate(dir);
			final IMapCell mc = level.getMapCellAt(adjacent);
			if (mc == null)
				continue;
			final IAnimate walker = UnsafeMapCell.getWalker(mc);
			if (walker != null && t.adversaries(walker.getTeam()))
				return true;
		}
		return false;
	}

	private static int getRecoveryDistance() {
		return 8;
	}

	/**
	 * @return The directions (by order of bestness) for {@code e} to go to
	 *         {@code next}.
	 */
	private static Direction[] getDirection(IAnimate e, Coord next) {
		final int startx = e.getX();
		final int starty = e.getY();
		clearThreeDirs();
		Direction[] result = Directions.toGoTo(startx, starty, next.getX(), next.getY(), THREE_DIRS);
		if (result == null)
			result = EMPTY_DIRS;
		return result;
	}

	private static void clearThreeDirs() {
		for (int i = 0; i < THREE_DIRS.length; i++)
			THREE_DIRS[i] = null;
	}

	private static int drinkPriority(Potion pk) {
		switch (pk) {
		case LIFE:
			return 0;
		case HEALTH:
			return 1;
		case STONE_HEART:
			return 2;
		case POISON_IMMUNITY:
			return 3;
		case FURY:
			return 4;
		case MANY_COLORS:
			return 5;
		case NEGATION:
			return 6;
		case TELEPATHY:
			return 7;
		}
		throw Utils.newUnmatchedISE(pk);
	}

	/**
	 * @author smelC
	 */
	private static enum SpecialPathKind {
		JUMP, CHESS_KNIGHT;

		/**
		 * @return Whether this special move should be done if it allows becoming
		 *         adjacent to an enemy, even if the special move's destination isn't in
		 *         the hunting path.
		 */
		private boolean ignorePathIfCanGetAdjacentToEnemy() {
			switch (this) {
			case CHESS_KNIGHT:
				return true;
			case JUMP:
				return false;
			}
			throw Utils.newUnmatchedISE(this);
		}

		private static /* @Nullable */ SpecialPathKind of(MKind mk) {
			switch (mk) {
			case CHAOS_DANCER:
				return SpecialPathKind.JUMP;
			case KNIGHT:
			case KNIGHT_BLUE:
				return SpecialPathKind.CHESS_KNIGHT;
			case PINK_ARCHER:
			case CERBERUS:
			case DRAGON_BLACK:
			case DRAGON_BLUE_BABY:
			case DRAGON_BLUE:
			case CHAOS_DOG:
			case CHAOS_DWARF_HANDGUNNER:
			case CHAOS_FAIRY:
			case DEATH_MAGE:
			case FAIRY:
			case GARGOYLE:
			case GHOUL:
			case GOBLIN:
			case GOBLIN_ARCHER:
			case GOBLIN_ASSASSIN:
			case GOBLIN_KING:
			case GOBLIN_MECHANIC:
			case GOBLIN_NECROMANCER:
			case GOBLIN_NINJA:
			case GOBLIN_QUEEN:
			case DRAGON_GOLD:
			case DRAGON_GREEN_BABY:
			case DRAGON_GREEN:
			case KOBOLD:
			case KOBOLD_WIZARD:
			case MOUNTAIN_TROLL:
			case BOUNTY_HUNTRESS:
			case LICH:
			case MUD_GOLEM:
			case OGRE:
			case OGRE_ARTILLERYMAN:
			case OGRE_SHAMAN:
			case ORC:
			case ORC_CROSSBOWMAN:
			case ORC_SHAMAN:
			case ORC_WITCH:
			case PLAYER:
			case RAT:
			case MASTER_OF_RATS:
			case DRAGON_RED:
			case SKELETON:
			case SPIDER_MOTHER:
			case SPIDER_BLACK:
			case SPIDER_GREEN:
			case SPIDER_EGG:
			case SPIDER_PINK:
			case SPIDER_WHITE:
			case TOTEM_FURY:
			case TOTEM_REGENERATION:
			case TOTEM_SLOWNESS:
			case TOTEM_HASTE:
			case TOTEM_TOUGHNESS:
			case TROLL:
			case UNICORN:
			case ORC_WARRIOR:
			case WHITE_GHOST:
			case YOUNG_VAMPIRE:
			case POISON_WORM:
				return null;
			}
			throw Utils.newUnmatchedISE(mk);
		}
	}

	/**
	 * @author smelC
	 */
	protected static enum HuntResult {
		HUNTED, FRUSTRATED, WANDERED,
	}
}
