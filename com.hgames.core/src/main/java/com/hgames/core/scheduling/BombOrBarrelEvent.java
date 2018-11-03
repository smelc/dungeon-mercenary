package com.hgames.core.scheduling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.achievements.Achievement;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.IAttackSolver;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.game.Game;
import com.hgames.core.grid.Grids;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.BarrelAboutToBlow;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.IMapCell.MapCellKind;
import com.hgames.core.gridelement.IMapCell.Wall.WallKind;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.FloorTerrain.Kind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.BombSolver;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.Level.DestroyKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The event of a bomb/barrel blowup. It can happen in a level that isn't being
 * scheduled.
 * 
 * @author smelC
 * 
 * @see BombSolver
 * @see BombOrBarrel
 * 
 * @param <T>
 *            The parameter of {@link Game}, i.e. the type of colors.
 */
public final class BombOrBarrelEvent<I extends ILevelIdentifier, T> extends IEvent.Skeleton<I, T> {

	protected final Level<I, T> level;
	protected final BombOrBarrel bombOrBarrel;
	protected final int delay;

	protected Boolean finished;

	public static final int DYNAMITE_CENTER_DAMAGE = 50;
	public static final int DYNAMITE_NEIGHBOR_DAMAGE = DYNAMITE_CENTER_DAMAGE / 2;

	protected static final IColor[] DYNAMITE_TINTERS = new IColor[5];
	protected static final IColor[] PARALYSIS_TINTERS = new IColor[4];
	protected static final IColor[] POISON_TINTERS = new IColor[4];

	static {
		DYNAMITE_TINTERS[0] = new ImmutableIColor(255, 0, 0);
		DYNAMITE_TINTERS[1] = new ImmutableIColor(245, 164, 0);
		DYNAMITE_TINTERS[2] = new ImmutableIColor(255, 130, 40);
		DYNAMITE_TINTERS[3] = new ImmutableIColor(233, 214, 0);
		DYNAMITE_TINTERS[4] = new ImmutableIColor(217, 36, 15);

		PARALYSIS_TINTERS[0] = RunicKind.PARALYSIS.getColor();
		PARALYSIS_TINTERS[1] = new ImmutableIColor(181, 0, 83);
		PARALYSIS_TINTERS[2] = new ImmutableIColor(255, 47, 143);
		PARALYSIS_TINTERS[3] = new ImmutableIColor(182, 48, 110);

		POISON_TINTERS[0] = RunicKind.POISON.getColor();
		POISON_TINTERS[1] = new ImmutableIColor(118, 251, 88);
		POISON_TINTERS[2] = new ImmutableIColor(59, 238, 18);
		POISON_TINTERS[3] = new ImmutableIColor(39, 122, 20);
	}

	private static final long serialVersionUID = -6468983844183761523L;

	/**
	 * @param level
	 *            The level where {@code bomb} is.
	 * @param bomb
	 *            Give an instance of {@link BarrelAboutToBlow} if you're blowing a
	 *            barrel out of thin air.
	 */
	public BombOrBarrelEvent(Game<I, T> game, Level<I, T> level, BombOrBarrel bomb) {
		super(game);
		this.level = level;
		this.bombOrBarrel = bomb;
		this.delay = bomb.isBombOrIsBarrel() ? IRace.BASE_DELAY : 1;
		assert bomb != Bombs.getReadOnly(bomb.getBombKind());
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.BOMB_OR_BARREL_TICK;
	}

	@Override
	public int getDelay() {
		return delay;
	}

	@Override
	public void run() {
		assert bombOrBarrel.isActivated();
		final int remaining = bombOrBarrel.getRemaining();
		assert 0 <= remaining;
		if (remaining == 0) {
			finished = Boolean.TRUE;
			if (bombOrBarrel.isBombOrIsBarrel()) {
				boom();
				return;
			} else {
				/*
				 * A barrel, it could have exploded before, because of multiple barrels'
				 * explosion
				 */
				final Coord c = bombOrBarrel.getPlantPosition();
				final IMapCell sge = level.grid.map[c.x][c.y];
				switch (sge.getMapCellKind()) {
				case FLOOR:
					final Floor stack = (Floor) sge;
					if (stack.getBarrelKind() != null)
						boom();
					return;
				case CHASM:
					Global.log(Tags.GAME, "Barrel is unexpectedly on a chasm", true);
					return;
				case WALL:
					Global.log(Tags.GAME, "Barrel is unexpectedly on a wall", true);
					return;
				}
				throw Utils.newUnmatchedISE(sge.getMapCellKind());
			}
			/* Unreachable */
		} else {
			/* Tick the bomb. Hello NSA, don't freak out, this is a game. */
			bombOrBarrel.tick();
			finished = Boolean.FALSE;
			/* So that count is updated on map */
			game.putMapsForPlayersOnScreen();
		}
	}

	@Override
	public IEvent next() {
		if (finished == null) {
			assert false;
			return null;
		} else
			return finished.booleanValue() ? null : new BombOrBarrelEvent<I, T>(game, level, bombOrBarrel);
	}

	public static boolean mayAffect(BombOrBarrel bob, IMapCell mc) {
		final BombKind bk = bob.getBombKind();
		switch (mc.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor cof = (IMapCell.ChasmOrFloor) mc;
			final IAnimate walker = cof.getWalker();
			if (walker != null && !Animates.isHidden(walker))
				return true;
			if (mc.getMapCellKind() == MapCellKind.CHASM)
				return false;
			else {
				final IMapCell.Floor floor = (IMapCell.Floor) cof;
				for (FloorAttribute fa : FloorAttribute.values()) {
					if (floor.hasAttribute(fa)) {
						switch (fa) {
						case BARREL:
							return true;
						case DOOR:
							switch (bk) {
							case DYNAMITE:
								return true;
							case PARALYSIS:
							case POISON:
								continue;
							}
							throw Exceptions.newUnmatchedISE(bk);
						case DECAL: case ITEM: case ON_FIRE: case PASSIVE_TRAP: case TRAP:
							/* Unaffected by bomb or barrel blow up */
							continue;
						}
						throw Utils.newUnmatchedISE(fa);
					}
				}
				return false;
			}
		case WALL:
			switch (bk) {
			case DYNAMITE:
				return true;
			case PARALYSIS:
			case POISON:
				return false;
			}
			throw Exceptions.newUnmatchedISE(bk);
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/* If this method is modified, maybe 'mayAffect' should be too */
	private void boom() {
		/* Other barrels that explode because of 'this' */
		final List<BarrelAboutToBlow> nexts = new ArrayList<BarrelAboutToBlow>();

		@SuppressWarnings("serial")
		final IAttackSolver<I, T> ias = new IAttackSolver.Skeleton<I, T, BombOrBarrel>(game, bombOrBarrel) {
			@Override
			public void solve() {
				final Coord source = attacker.toCoord();

				/* Describe */
				game.getMessageService().write(game.getMessages().theBombOrBarrelGoesBOOM(bombOrBarrel));

				final IMapCell[][] map = level.grid.map;
				{
					final IMapCell mc = map[source.x][source.y];
					switch (mc.getMapCellKind()) {
					case FLOOR:
						final IMapCell.Floor floor = (IMapCell.Floor) map[source.x][source.y];
						if (bombOrBarrel.isBombOrIsBarrel())
							/* Remove the bomb */
							/* It's okay for the bomb not be there when it's a throw */
							floor.removeItem();
						else {
							/* Remove the barrel */
							assert floor.getBarrelKind() != null;
							floor.setBarrelKind(null);
						}
						break;
					case CHASM:
					case WALL:
						/* Happens when throwing a bomb */
						if (!bombOrBarrel.isBombOrIsBarrel())
							Global.errLog(Tags.GAME,
									"I've been requested to remove an exploding barrel from a " + mc.getMapCellKind());
						break;
					}
				}

				/* To make the bomb/barrel disappear before triggering it */
				game.putMapsForPlayersOnScreen();

				final BombKind bk = bombOrBarrel.getBombKind();

				Tile tile = null;

				if (!game.isBackendAsciiOrPixels()) {
					switch (bk) {
					case DYNAMITE:  tile = Tile.FIRE_1; break;
					case PARALYSIS: tile = Tile.FIRE_PINK_1; break;
					case POISON:    tile = Tile.FIRE_GREEN_1; break;
					}
				}

				final HTitle<I> title = game.getTitle();
				final ILevelFovService fov = level.getFovService();
				if (fov.visibleByPlayersFOV(source)) {
					final IAnimation animation = IAnimation.Sequence.createTenSparks(level, source, game.getDetailRNG(),
							false, tile == null ? null : StandaloneTileMachine.create(title, tile), kindToTinters(bk));
					/* Record animation */
					game.getAnimationsPerformer().enqueueAnimation(animation);
				}

				switch (bk) {
				case DYNAMITE: {
					/* Do the damages */
					final int width = map.length;
					final int height = width == 0 ? 0 : map[0].length;
					for (Direction d : Direction.values()) {
						final Coord close = source.translate(d);
						if (!DungeonUtility.inLevel(map, close))
							continue;
						final int damages = d == Direction.NONE ? DYNAMITE_CENTER_DAMAGE
															    : DYNAMITE_NEIGHBOR_DAMAGE;
						switch (map[close.x][close.y].getMapCellKind()) {
						case CHASM:
							final IMapCell.Chasm chasm = (IMapCell.Chasm) map[close.x][close.y];
							doDynamiteDamages(chasm.getWalker(), damages);
							continue;
						case FLOOR: {
							final IMapCell.Floor stack = (IMapCell.Floor) map[close.x][close.y];
							doDynamiteDamages(stack.getWalker(), damages);
							final IRNG detail = game.getDetailRNG();
							final IMessages msgs = game.getMessages();
							final boolean bob = bombOrBarrel.isBombOrIsBarrel();
							if (stack.hasAttribute(FloorAttribute.DOOR)) {
								level.destroy(detail, DestroyKind.DOOR, close.x, close.y, FloorTerrain.GRAVAS);
								game.getMessageService().write(msgs.theDynamiteBlowsUp(close, bob, DestroyKind.DOOR));
								game.getAchievementsCenter().recordAchievement(Achievement.DWARF_DOOR_KNOCK);
							}
							final FloorTerrain terrain = stack.getLiquidOrPlant();
							if (terrain != null) {
								switch (terrain.kind) {
								case TOMB:
								case BENCH:
									final DestroyKind dk = terrain.kind == Kind.TOMB ? DestroyKind.TOMB
											: DestroyKind.BENCH;
									level.destroy(detail, dk, close.x, close.y, FloorTerrain.GRAVAS);
									game.getMessageService().write(msgs.theDynamiteBlowsUp(close, bob, dk));
									break;
								case CHASM_NEIGHBOR:
								case DEEP_WATER:
								case GRASS:
								case GRAVAS:
								case HIGH_GRASS:
								case LAVA:
								case MUD:
								case SHALLOW_WATER:
									/* Nothing done */
									break;
								}
							}
							handleBarrelInBlow(close, stack, nexts);
							continue;
						}
						case WALL:
							final IMapCell.Wall wall = (IMapCell.Wall) map[close.x][close.y];
							if (Grids.isOnEdge(close.x, close.y, width, height))
								/* On the edge of the map, do not touch */
								continue;
							switch (wall.getWallKind()) {
							case ALTAR:
							case FORGE:
							case STAIR:
								/* Do not blow up those */
								continue;
							case BOOKSHELF:
							case CHEST:
							case ITEM_ON_RACK:
							case STATUE:
							case TEXT_NOTE:
							case TORCH:
							case VANILLA:
								assert !Grids.isOnEdge(close.x, close.y, width, height);
								/*
								 * Blow up the wall. If it's a statue, do the damages to the animate; and make
								 * it spawn if it survives.
								 */
								final boolean statue = wall.getWallKind() == WallKind.STATUE;
								final /* @Nullable */ IAnimate animate = statue ? ((Statue) wall).getAnimate() : null;
								if (animate != null) {
									/* Should be useless, but good practice before 'doDynamiteDamages' */
									final boolean good = animate.ensureCoord(close.x, close.y);
									assert good : "Position of animate in statue was incorrect (expected: " + close
											+ ")";
									doDynamiteDamages(animate, damages);
								}
								level.destroy(game.getDetailRNG(), DestroyKind.WALL, close.x, close.y,
										FloorTerrain.GRAVAS);
								final IMessages msgs = game.getMessages();
								final IMessageService mservice = game.getMessageService();
								mservice.write(
										msgs.theDynamiteBlowsUp(close, bombOrBarrel.isBombOrIsBarrel(),
												DestroyKind.WALL));
								if (animate != null && !animate.isDead()) {
									/* Spawn the monster that was in the statue */
									Statue.crackStatue(game, level, (Statue) wall, close,
											msgs.aFooEmergesFromTheBombsSmoke(animate));
								}
								continue;
							}
							throw Utils.newUnmatchedISE(wall.getWallKind());
						}
						throw Utils.newUnmatchedISE(map[close.x][close.y].getMapCellKind());
					}
					break;
				}
				case POISON:
				case PARALYSIS:
					final int duration = bk.getEffectDuration();
					final EffectKind tek = bk.getTemporaryEffectKind();
					final /* @Nullable */ RunicKind rk = tek.toRunicKind();

					List<IAnimate> affecteds = null;

					for (Direction d : Direction.values()) {
						final Coord close = source.translate(d);
						if (!DungeonUtility.inLevel(map, close))
							continue;
						final MapCellKind k = map[close.x][close.y].getMapCellKind();
						switch (k) {
						case CHASM:
						case FLOOR:
							final IMapCell.ChasmOrFloor stack = (IMapCell.ChasmOrFloor) map[close.x][close.y];
							final IAnimate walker = stack.getWalker();
							if (walker != null && (rk == null || !walker.isImmuneTo(rk, true))) {
								if (affecteds == null)
									affecteds = new ArrayList<IAnimate>();
								affecteds.add(walker);
							}
							if (k == IMapCell.MapCellKind.FLOOR)
								handleBarrelInBlow(close, (IMapCell.Floor) stack, nexts);
							continue;
						case WALL:
							continue;
						}
						throw Utils.newUnmatchedISE(k);
					}

					if (affecteds == null)
						affecteds = Collections.emptyList();

					for (IAnimate affected : affecteds) {
						assert rk == null || !affected.isImmuneTo(rk, true);
						affected.getAttributes().addTemporaryEffect(tek, duration);
						if (!fov.visibleByPlayersFOV(affected.toCoord()))
							/* Don't rat */
							continue;
						if (affected.getAI().getState() == AIState.SLEEPING) {
							/* Wake it up */
							affected.getAI().setWandering(null);
						}

						final IMessages msgs = game.getMessages();
						/* Effect is visible */
						switch (bk) {
						case POISON:
							game.getMessageService().write(msgs.theFooLooksSick(affected));
							continue;
						case PARALYSIS:
							game.getMessageService().write(msgs.theFooIsParalysed(affected));
							continue;
						case DYNAMITE:
							assert false;
							continue;
						}
					}

					break;
				}
			}

			private void doDynamiteDamages(/* @Nullable */ IAnimate element, int damages) {
				if (element != null && !element.isDead())
					doDamages(bombOrBarrel, element, damages, false);
			}
		};

		ias.solve();
		game.resolve(ias, true);

		switch (bombOrBarrel.getBombKind()) {
		case DYNAMITE:
			final IMessages msgs = game.getMessages();
			final IMessageService ms = game.getMessageService();
			for (IAnimate killed : ias.getKills())
				ms.write(msgs.theDynamitesBlowKills(killed));
			break;
		case PARALYSIS:
		case POISON:
			/* Done in the solver */
			break;
		}

		game.putStatusPanelOfAllPlayers(true, true);

		/* Go on with barrels exploded by 'this' */
		for (BarrelAboutToBlow next : nexts)
			game.getScheduler().execute(new BombOrBarrelEvent<I, T>(game, level, next));
	}

	/**
	 * @param c
	 *            Where {@code stack} is.
	 * @param stack
	 * @param acc
	 *            Where to record barrels that should explode.
	 */
	private void handleBarrelInBlow(Coord c, Floor stack, List<BarrelAboutToBlow> acc) {
		final BarrelKind bk = stack.getBarrelKind();
		if (bk == null)
			return;
		switch (bk) {
		case DYNAMITE:
		case PARALYSIS:
		case POISON:
			/* The barrel is blown up and triggers an explosion of its own */
			acc.add(new BarrelAboutToBlow(c, bk));
			return;
		case VANILLA:
			/*
			 * The barrel is blown up, but doesn't trigger an explosion of its own
			 */
			stack.removeBarrel();
			return;
		}
		throw Utils.newUnmatchedISE(bk);
	}

	private static IColor[] kindToTinters(BombKind bk) {
		switch (bk) {
		case DYNAMITE:
			return DYNAMITE_TINTERS;
		case PARALYSIS:
			return PARALYSIS_TINTERS;
		case POISON:
			return POISON_TINTERS;
		}
		throw Utils.newUnmatchedISE(bk);
	}
}
