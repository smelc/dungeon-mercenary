package com.hgames.core.scheduling;

import java.util.EnumMap;

import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.level.Level;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Event when a potion is thrown.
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
		final IAnimation animation = IAnimation.Sequence.createTenSparks(level, where, detail, true, tinters);
		game.getAnimationsPerformer().enqueueAnimation(animation);

		boolean someEffect = false;

		someEffect |= affect(where.x, where.y, false);
		for (Direction dir : Direction.OUTWARDS)
			someEffect |= affect(where.x + dir.deltaX, where.y + dir.deltaY, false);

		if (!someEffect)
			game.getMessageService().write(global.messages.thePotionsFlaskUselessBreaksOnTheFloor(potion));

		game.putAllOnScreen();
	}

	@Override
	public IEvent duplicate() {
		Global.errLog(Tags.SCHEDULING, getClass().getSimpleName()
				+ " isn't a permanent event. duplicate() shouldn't be called on it");
		return null;
	}

	/** @return true if {@code potion} may affect {@code mc} */
	public static <T> boolean mayAffect(Game<T> game, Potion potion, IMapCell mc) {
		return affect(game, potion, mc, true);
	}

	/** @return Whether something was affected */
	private boolean affect(int x, int y, boolean may) {
		if (level == null) {
			Global.errLog(Tags.GAME,
					"Seeing a null Level in " + getClass().getSimpleName() + "::affect(int, int)");
			return false;
		}
		final IMapCell[][] map = level.grid.map;
		if (!DungeonUtility.inLevel(map, x, y))
			return false;
		return affect(game, potion, map[x][y], may);
	}

	/** @return Whether something was done */
	private static <T> boolean affect(Game<T> game, Potion potion, IMapCell cell, boolean may) {
		switch (cell.getMapCellKind()) {
		case CHASM:
		case FLOOR:
			final IMapCell.ChasmOrFloor coff = (IMapCell.ChasmOrFloor) cell;
			final IAnimate walker = coff.getWalker();
			if (walker == null)
				return false;
			else {
				if (may) {
					return !Animates.isHidden(walker);
				} else {
					doEffect(game, potion, walker);
					return true;
				}
			}
		case WALL:
			/* Walls are unaffected by potions */
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(cell);
	}

	private static <T> void doEffect(Game<T> game, Potion potion, IAnimate walker) {
		if (walker != null) {
			new PotionSolver<T>(game, walker, potion, PotionActionKind.DRINK, true, false).solve();
		}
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
