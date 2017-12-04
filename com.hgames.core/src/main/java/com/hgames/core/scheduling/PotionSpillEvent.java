package com.hgames.core.scheduling;

import java.util.EnumMap;
import java.util.EnumSet;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.gridelement.wall.TextNote.UnreadableExplanation;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.specialroom.statues.CrackStatueTrigger;
import com.hgames.core.status.WetKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Event when a potion is thrown. It should only happen on a level that is being
 * scheduled.
 * 
 * @author smelC
 * @param <T>
 * 
 * @see PotionSolver
 */
public final class PotionSpillEvent<T> extends IEvent.Skeleton<T> {

	private final Level<T> level;
	private final Potion potion;
	private final Coord where;

	private static final long serialVersionUID = -2697245095254859545L;

	/**
	 * @param game
	 * @param level
	 *            In which level the potion is thrown
	 * @param potion
	 *            The thrown potion.
	 * @param where
	 *            Where the potion is thrown.
	 */
	public PotionSpillEvent(Game<T> game, Level<T> level, Potion potion, Coord where) {
		super(game);
		this.level = level;
		this.potion = potion;
		this.where = where;
	}

	@Override
	public EventKind getEventKind() {
		return EventKind.POTION_SPILL;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public IEvent next() {
		return null;
	}

	@Override
	public int getDelay() {
		return 0;
	}

	@Override
	public void run() {
		final Global global = game.getGlobal();
		final RNG detail = global.detailRNG;
		final IColor[] tinters = getTinters(potion);
		/* 'false': potions may affects walls (parchment) */
		final IAnimation animation = IAnimation.Sequence.createTenSparks(level, where, detail, false, tinters);
		game.getAnimationsPerformer().enqueueAnimation(animation);

		boolean someEffect = false;

		final EnumSet<IMapCell.MapCellKind> spiltOn = EnumSet.noneOf(IMapCell.MapCellKind.class);
		final ILevelFovService fov = level.getFovService();
		boolean playerVisible = Boolean.TRUE.equals(fov.visibleByPlayersFOV(where));

		someEffect |= affect(where.x, where.y, false);
		for (Direction dir : Direction.OUTWARDS) {
			final Coord close = where.translate(dir);
			someEffect |= affect(close.x, close.y, false);
			playerVisible |= Boolean.TRUE.equals(fov.visibleByPlayersFOV(close));

			// Fill 'spiltOn'
			final IMapCell mc = level.getMapCellAt(close);
			if (mc != null)
				spiltOn.add(mc.getMapCellKind());
		}

		if (!someEffect && playerVisible) {
			assert !spiltOn.isEmpty();
			game.getMessageService().write(global.messages.thePotionsFlaskUselessBreaksOn(potion, spiltOn));
		}

		game.putAllOnScreen();
	}

	@Override
	public IEvent duplicate() {
		Global.errLog(Tags.SCHEDULING,
				getClass().getSimpleName() + " isn't a permanent event. duplicate() shouldn't be called on it");
		return null;
	}

	/**
	 * @param coord
	 *            Where {@code mc} is.
	 * @return true if {@code potion} may affect {@code mc}
	 */
	public static <T> boolean mayAffect(Game<T> game, Level<T> level, Potion potion, IMapCell mc, Coord coord) {
		return affect(game, level, potion, mc, coord, true);
	}

	/** @return Whether something was affected */
	private boolean affect(int x, int y, boolean dry) {
		if (level == null) {
			Global.errLog(Tags.GAME, "Seeing a null Level in " + getClass().getSimpleName() + "::affect(int, int)");
			return false;
		}
		final IMapCell mc = level.getMapCellAt(x, y);
		return mc == null ? false : affect(game, level, potion, mc, Coord.get(x, y), dry);
	}

	/**
	 * @param coord
	 *            Where {@code cell} is.
	 * @return Whether something was done
	 */
	private static <T> boolean affect(Game<T> game, Level<T> level, Potion potion, IMapCell cell, Coord coord,
			boolean dry) {
		switch (cell.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor coff = (IMapCell.ChasmOrFloor) cell;
			final IAnimate walker = coff.getWalker();
			if (walker == null)
				return false;
			else {
				if (dry) {
					/* Approximation */
					return !Animates.isHidden(walker);
				}

				/* Do it */
				new PotionSolver<T>(game, walker, potion, PotionActionKind.DRINK, true, false).solve();
				return true;
			}
		case WALL:
			final IMapCell.Wall wall = (IMapCell.Wall) cell;
			switch (wall.getWallKind()) {
			case STATUE:
				switch (potion) {
				case NEGATION:
					if (!dry) {
						final Statue statue = (Statue) wall;
						final Scheduler scheduler = game.getScheduler();
						scheduler.schedule(
								new CrackStatueEvent<T>(game, level, statue, coord, CrackStatueTrigger.NEGATION));
					}
					return true;
				case FURY:
				case HEALTH:
				case LIFE:
				case MANY_COLORS:
				case STONE_HEART:
				case TELEPATHY:
					return false;
				}
				throw Exceptions.newUnmatchedISE(potion);
			case TEXT_NOTE:
				final TextNote tn = (TextNote) wall;
				/* Makes it wet, i.e. unreadable */
				final boolean effect = tn.setUnreadable(UnreadableExplanation.WET, dry);
				if (effect && !dry && Boolean.TRUE.equals(level.getFovService().visibleByPlayersFOV(coord))) {
					game.getMessageService().write(
							game.getMessages().thePotionLiquidSplahesTheWhat(potion, WetKind.TEXT_NOTE, tn, true));
				}
				return effect;
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case ITEM_ON_RACK:
			case STAIR:
			case TORCH:
			case VANILLA:
				/* Unaffected */
				return false;
			}
			throw Utils.newUnmatchedISE(wall.getWallKind());
		}
		throw Utils.newUnmatchedMapCellKind(cell);
	}

	private static transient EnumMap<Potion, IColor[]> pk2Tinters;

	private IColor[] getTinters(Potion pk) {
		if (pk2Tinters == null)
			pk2Tinters = new EnumMap<Potion, IColor[]>(Potion.class);
		IColor[] result = pk2Tinters.get(pk);
		if (result == null) {
			result = new IColor[5];
			pk2Tinters.put(pk, result);
		}
		final Global global = game.getGlobal();
		final RNG detail = global.detailRNG;
		final IColor base = pk.getIColor();
		for (int i = 0; i < result.length; i++) {
			final ImmutableIColor c = new ImmutableIColor(base);
			result[i] = Colors.vary(detail, c, 50, true);
		}
		return result;
	}

}
