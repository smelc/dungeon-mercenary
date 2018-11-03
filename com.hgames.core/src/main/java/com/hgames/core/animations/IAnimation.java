package com.hgames.core.animations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Directions;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.game.IGame;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.title.HTitle;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface IAnimation {

	public AnimationKind getAnimationKind();

	/**
	 * @return The duration of this animation. Use 0 or a negative value to request
	 *         the default duration.
	 */
	public float getDuration();

	/**
	 * @return The {@link Runnable} to execute after this animation.
	 */
	public /* @Nullable */ Runnable getPost();

	public void setPost(Runnable r);

	/**
	 * @return If true, filter walls; if false not; if null only consider walls.
	 */
	public Boolean filterWalls();

	public boolean supportFilterWalls();

	public boolean isLockingInput();

	public boolean isIgnoringScheduling();

	/**
	 * @return Whether it could be honored. Only false for empty nary animations.
	 */
	public boolean setLockInput();

	/**
	 * @return Whether it could be honored. Only false for empty nary animations.
	 */
	public boolean setIgnoreScheduling();

	/**
	 * @return Whether it could be honored. Only false for empty nary animations.
	 */
	public boolean setLockInputAndIgnoreScheduling();

	/**
	 * @author smelC
	 */
	public static enum AnimationKind {
		/** Kind corresponding to {@link IAnimation.Breath}. */
		BREATH,
		/** Kind corresponding to {@link IAnimation.Beam}. */
		BEAM,
		/** Kind corresponding to {@link IAnimation.Burn}. */
		BURN,
		/** Kind corresponding to {@link IAnimation.Nine}. */
		NINE,
		/** Kind corresponding to {@link IAnimation.Nop}. */
		NOP,
		/** Kind corresponding to {@link IAnimation.Parallel}. */
		PARALLEL,
		/** Kind corresponding to {@link IAnimation.Path}. */
		PATH,
		/** Kind corresponding to {@link IAnimation.Sequence}. */
		SEQUENCE,
		/** Kind corresponding to {@link IAnimation.Slide}. */
		SLIDE,
		/** Kind corresponding to {@link IAnimation.Tint}. */
		TINT,
	}

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IAnimation {

		protected final AnimationKind kind;
		/* If true, filter walls; if false not; if null only consider walls */
		protected final Boolean filterWalls;
		protected Runnable post;

		/**
		 * @param kind
		 * @param filterWalls
		 *            If true, filter walls; if false not; if null only consider walls
		 */
		public Skeleton(AnimationKind kind, Boolean filterWalls) {
			this.kind = kind;
			this.filterWalls = filterWalls;
			this.post = null;
		}

		@Override
		public final AnimationKind getAnimationKind() {
			return kind;
		}

		@Override
		public Boolean filterWalls() {
			return filterWalls;
		}

		@Override
		public final boolean supportFilterWalls() {
			switch (getAnimationKind()) {
			case BEAM:
			case BREATH:
			case BURN:
			case NINE:
			case NOP:
			case PATH:
			case SLIDE:
			case TINT:
				return true;
			case PARALLEL:
			case SEQUENCE:
				return false;
			}
			throw Utils.newUnmatchedISE(getAnimationKind());
		}

		@Override
		public Runnable getPost() {
			return post;
		}

		@Override
		public void setPost(Runnable r) {
			this.post = r;
		}

	}

	/**
	 * @author smelC
	 */
	/*
	 * If a new subtype is added, consider extending the switch at the beginning of
	 * AnimationsPerformer::perform0.
	 */
	class NAryAnimation extends Skeleton {

		protected final float duration;
		protected final List<? extends IAnimation> subs;

		protected NAryAnimation(AnimationKind kind, float duration, Boolean filterWalls,
				List<? extends IAnimation> subs) {
			super(kind, filterWalls);
			this.duration = duration;
			this.subs = subs;
		}

		public final boolean isEmpty() {
			return subs.isEmpty();
		}

		@Override
		public final float getDuration() {
			return duration;
		}

		public final List<? extends IAnimation> getSubs() {
			return subs;
		}

		@Override
		public boolean isLockingInput() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).isLockingInput())
					return true;
			}
			return false;
		}

		@Override
		public boolean isIgnoringScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).isIgnoringScheduling())
					return true;
			}
			return false;
		}

		@Override
		public boolean setLockInput() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setLockInput())
					return true;
			}
			return false;
		}

		@Override
		public boolean setIgnoreScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setIgnoreScheduling())
					return true;
			}
			return false;
		}

		@Override
		public boolean setLockInputAndIgnoreScheduling() {
			final int sz = subs.size();
			for (int i = 0; i < sz; i++) {
				if (subs.get(i).setLockInputAndIgnoreScheduling())
					return true;
			}
			return false;
		}

	}

	/**
	 * @author smelC
	 */
	class AtomicAnimation extends Skeleton {

		public static final float DEFAULT_DURATION = 0.5f;
		public static final float FRAME_DURATION = DEFAULT_DURATION / 2f;

		protected final Level<?, ?> level;
		protected final float duration;
		private boolean isLockingInput = false;
		private boolean isIgnoringScheduling = false;

		/**
		 * @param kind
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 * @param filterWalls
		 */
		public AtomicAnimation(Level<?, ?> level, AnimationKind kind, float duration, Boolean filterWalls) {
			super(kind, filterWalls);
			this.level = level;
			if (kind == AnimationKind.NOP)
				this.duration = duration;
			else
				this.duration = duration < 0f ? DEFAULT_DURATION : duration;
		}

		/**
		 * The level on which the animation takes place. Can only be null for the Nop
		 * animation.
		 */
		public /* @Nullable */ final Level<?, ?> getLevel() {
			return level;
		}

		@Override
		public final float getDuration() {
			return duration;
		}

		@Override
		public boolean isLockingInput() {
			return isLockingInput;
		}

		@Override
		public boolean isIgnoringScheduling() {
			return isIgnoringScheduling;
		}

		@Override
		public final boolean setLockInput() {
			return setLockInput(true);
		}

		public final boolean setLockInput(boolean val) {
			this.isLockingInput = val;
			return true;
		}

		@Override
		public final boolean setIgnoreScheduling() {
			return setIgnoreScheduling(true);
		}

		public final boolean setIgnoreScheduling(boolean val) {
			this.isIgnoringScheduling = val;
			return true;
		}

		@Override
		public final boolean setLockInputAndIgnoreScheduling() {
			return setLockInputAndIgnoreScheduling(true);
		}

		public final boolean setLockInputAndIgnoreScheduling(boolean val) {
			boolean res = setLockInput(val);
			res &= setIgnoreScheduling(val);
			return res;
		}
	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author smelC
	 */
	public static final class Sequence extends NAryAnimation {

		/**
		 * Use this constructor when you want to attach a postcondition to the sequence
		 * and don't want to erase the only animation's postcondition if the sequence
		 * would be of size 1.
		 * 
		 * @param subs
		 */
		private Sequence(List<? extends IAnimation> subs) {
			super(AnimationKind.SEQUENCE, computeDuration(subs), /* Irrelevant */ Boolean.FALSE, subs);
		}

		protected static float computeDuration(List<? extends IAnimation> subs) {
			final int nbs = subs.size();
			float result = 0f;
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				result += sub.getDuration();
			}
			return result;
		}

		public static final float DEFAULT_NINE_SPARKS_ATOM_DURATION = 0.15f;

		private static final float DEFAULT_NINE_CIRCLE_ATOM_DURATION = 0.09f;

		@Override
		public String toString() {
			return "(" + com.hgames.lib.Strings.join(subs, "; ") + ")";
		}

		/** Some callers uses the null filtering! Do not change it. */
		public static /* @Nullable */ IAnimation create(/* @Nullable */ IAnimation first,
				/* @Nullable */ IAnimation second) {
			if (first == null) return second;
			if (second == null) return first;
			final List<IAnimation> list = new ArrayList<IAnimation>(2);
			list.add(first);
			list.add(second);
			return create(list);
		}

		public static IAnimation create(/* @Nullable */ IAnimation first, /* @Nullable */ IAnimation second,
				/* @Nullable */ IAnimation thd) {
			final List<IAnimation> list = new ArrayList<IAnimation>(3);
			if (first != null)  list.add(first);
			if (second != null) list.add(second);
			if (thd != null)    list.add(thd);
			return create(list);
		}

		public static IAnimation create(/* @Nullable */ IAnimation first, /* @Nullable */ IAnimation second,
				/* @Nullable */ IAnimation thd, /*@Nullable*/ IAnimation fth) {
			final List<IAnimation> list = new ArrayList<IAnimation>(4);
			if (first != null)  list.add(first);
			if (second != null) list.add(second);
			if (thd != null)    list.add(thd);
			if (fth != null)    list.add(fth);
			return create(list);
		}

		/**
		 * @param animations
		 *            All these animations must be in {@code level}.
		 */
		public static IAnimation create(/* @Nullable */ List<? extends IAnimation> animations) {
			final int sz = animations == null ? 0 : animations.size();
			switch (sz) {
			case 0:
				return new Nop();
			case 1:
				return animations.get(0);
			default:
				return new IAnimation.Sequence(animations);
			}
		}

		@Deprecated
		public static IAnimation createClock(Level<?, ?> level, Coord center, IColor tinter, boolean counterClockWise,
				boolean filterWalls) {
			return createClock(level, DEFAULT_NINE_SPARKS_ATOM_DURATION, center, tinter, null, counterClockWise,
					filterWalls);
		}

		/**
		 * An animation like this:
		 * 
		 * <pre>
		 *   X     X    X               X
		 *  c      c     c     XcX     c
		 * X       X      X           X
		 * </pre>
		 * 
		 * It doesn't look good I guess because the opposite tint is erased when
		 * circling.
		 * 
		 * @param level
		 * @param atomDuration
		 * @param center
		 *            The center cell
		 * @param tinter
		 *            The color of tintering
		 * @param start
		 *            The starting direction (north east or south west in the example).
		 *            Defaulted to {@link
		 * @return The animation
		 */
		@Deprecated
		public static IAnimation createClock(Level<?, ?> level, float atomDuration, Coord center, IColor tinter,
				/* @Nullable */ Direction start, boolean counterClockWise, boolean filterWalls) {
			final Direction start_ = start == null ? Direction.UP_RIGHT : start;
			boolean init = true;
			Direction now = start_;
			final List<IAnimation> atoms = new ArrayList<IAnimation>(5);
			while (init || now != start_) {
				final Coord c1 = center.translate(now);
				final IAnimation a1 = level.grid.isInGrid(c1)
						? new IAnimation.Tint(level, atomDuration, c1, tinter, Boolean.valueOf(filterWalls))
						: null;
				final Coord c2 = center.translate(now.opposite());
				final IAnimation a2 = level.grid.isInGrid(c2)
						? new IAnimation.Tint(level, atomDuration, c2, tinter, Boolean.valueOf(filterWalls))
						: null;
				init &= false;
				final IAnimation parallel = IAnimation.Parallel.create(a1, a2);
				if (parallel != null)
					atoms.add(parallel);
				now = counterClockWise ? now.counterClockwise() : now.clockwise();
			}
			return IAnimation.Sequence.create(atoms);
		}

		/**
		 * @param filterWalls null to only consider walls
		 */
		public static IAnimation createHighlight(IGame<?, ?> game, Level<?, ?> level, Coord coord,
				IColor color, Boolean filterWalls) {
			if (game.isBackendAsciiOrPixels())
				return new IAnimation.Tint(level, coord, color, filterWalls);
			else {
				final HTitle<?> title = game.getTitle();
				final float duration = IAnimation.AtomicAnimation.FRAME_DURATION;
				final IAnimation.Tint anim1 = new IAnimation.Tint(level, duration, coord, color,
						StandaloneTileMachine.create(title, Tile.POP_UP_0), filterWalls);
				final IAnimation anim2 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_1));
				final IAnimation anim3 = anim1.copyWith(StandaloneTileMachine.create(title, Tile.POP_UP_2));
				final List<IAnimation> animations = Lists.newArrayListWithExpectedSize(3);
				animations.add(anim1);
				animations.add(anim2);
				animations.add(anim3);
				return IAnimation.Sequence.create(animations);
			}
		}

		/**
		 * @param duration
		 * @param checkVisibility
		 *            Whether to check for player visibility (will do nop instead of
		 *            tint).
		 * @return An animation that tints the center of nine cells, and randomly tint
		 *         members of the nine cells around this center.
		 */
		public static IAnimation createNineSparks(Level<?, ?> level, float duration, Coord center, IColor tinter,
				IRNG detail, boolean checkVisibility) {
			return createNSparks(level, duration, center, tinter, detail, 10, checkVisibility);
		}

		/**
		 * @param checkVisibility
		 *            Whether to check for player visibility (will do nop instead of
		 *            tint).
		 */
		public static IAnimation createNineSparks(Level<?, ?> level, Coord center, IColor tinter, IRNG detail,
				boolean checkVisibility) {
			return createNineSparks(level, DEFAULT_NINE_SPARKS_ATOM_DURATION, center, tinter, detail, checkVisibility);
		}

		/**
		 * @param atomDuration
		 *            Likely use {@link #DEFAULT_NINE_CIRCLE_ATOM_DURATION}.
		 * @return An animation that tints nine cells in circle-like sequence.
		 */
		private static IAnimation createNineCircle(Level<?, ?> level, float atomDuration, Coord center, IColor tinter) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			Direction dir = null;
			while (true) {
				if (dir == null)
					/* First roll */
					dir = Direction.RIGHT;
				else {
					dir = dir.counterClockwise();
					if (dir == Direction.RIGHT)
						/* Done */
						break;
				}
				assert dir != null;
				subs.add(new Tint(level, atomDuration, center.translate(dir), tinter, Boolean.FALSE));
			}
			assert subs.size() <= 9;
			return create(subs);
		}

		public static IAnimation createNineCircle(IAnimate target, IColor tinter) {
			return createNineCircle(target.getLevel(), DEFAULT_NINE_CIRCLE_ATOM_DURATION, target.toCoord(), tinter);
		}

		/**
		 * @return An animation that tints nine cells in a circle-like sequence, with
		 *         the color moving from {@code start} to {@code end}.
		 */
		public static IAnimation createNineCircleGradient(Level<?, ?> level, Coord center, IColor start, IColor end,
				boolean filterWalls) {
			if (level == null) {
				assert false;
				return new IAnimation.Nop();
			}
			final List<Tint> subs = new ArrayList<Tint>(10);

			final IColor[] tinters = ImmutableIColor.gradient(start, end, 9);

			Direction dir = null;
			int i = 0;
			while (true) {
				if (dir == null)
					/* First roll */
					dir = Direction.RIGHT;
				else {
					dir = dir.counterClockwise();
					if (dir == Direction.RIGHT)
						/* Done */
						break;
				}
				assert dir != null;
				subs.add(new Tint(level, 0.07f, center.translate(dir), tinters[i], Boolean.valueOf(filterWalls)));
				i++;
			}
			assert subs.size() <= 9;
			return create(subs);
		}

		/**
		 * @param duration
		 * @param checkVisibility
		 *            Whether to check for player visibility (will do nop instead of
		 *            tint).
		 * @return An animation that tints the center of nine cells, and randomly tint
		 *         members of the nine cells around this center. Its size may be less
		 *         than {@code nbSpark} if {@code checkVisibility} holds.
		 */
		public static IAnimation createNSparks(Level<?, ?> level, float duration, Coord center, IColor tinter,
				IRNG detail, int nbSparks, boolean checkVisibility) {
			assert 0 <= nbSparks;
			if (nbSparks <= 0) {
				assert false;
				return new Nop();
			}

			final List<IAnimation> subs = new ArrayList<IAnimation>(10);

			detail.shuffleInPlace(Directions.OUTWARDS);

			final ILevelFovService fov = level.getFovService();

			int done = 0;
			/* No delay for the first one: the center */
			if (!checkVisibility || fov.visibleByPlayersFOV(center))
				subs.add(new Tint(level, 0f, center, tinter, Boolean.FALSE));
			for (Direction d : Directions.OUTWARDS) {
				assert done <= nbSparks;
				if (nbSparks == done)
					break;
				final Coord where = center.translate(d);
				if (!checkVisibility || fov.visibleByPlayersFOV(where)) {
					final boolean neg = detail.nextBoolean();
					final int off = detail.nextInt(26);
					final int noise = (neg ? -1 : 1) * off;
					subs.add(new Tint(level, duration, where, ImmutableIColor.whiteify(tinter, 50 + noise),
							Boolean.FALSE));
				}
				done++;
			}
			assert subs.size() <= 10;
			return create(subs);
		}

		/**
		 * @param duration
		 * @param center
		 * @param detail
		 * @param tile
		 * 			The tile to use or null. Supersedes tinters.
		 * @param tinters
		 * @return An animation that color all ten cells at {@code center}, using the
		 *         given tinters.
		 */
		public static IAnimation createTenSparks(Level<?, ?> level, float duration, Coord center, IRNG detail,
				boolean filterWalls, /*@Nullable*/ StandaloneTileMachine tile, IColor... tinters) {
			final List<Tint> subs = new ArrayList<Tint>(10);

			/* No delay for the first one */
			subs.add(new Tint(level, 0f, center, detail.getRandomElement(tinters), tile, Boolean.valueOf(filterWalls)));
			final Direction[] dirs = Direction.values();
			final Direction[] shuffle = new Direction[dirs.length];
			for (Direction d : detail.shuffle(dirs, shuffle))
				subs.add(new Tint(level, duration, center.translate(d), detail.getRandomElement(tinters),
						tile, Boolean.valueOf(filterWalls)));
			assert subs.size() <= 10;
			return create(subs);
		}

		public static IAnimation createTenSparks(Level<?, ?> level, Coord center, IRNG detail, boolean filterWalls,
				/*@Nullable*/ StandaloneTileMachine tile, IColor... tinters) {
			return createTenSparks(level, DEFAULT_NINE_SPARKS_ATOM_DURATION, center, detail, filterWalls, tile, tinters);
		}
	}

	/**
	 * An animation that does multiple animations in sequence.
	 * 
	 * @author smelC
	 */
	public static final class Parallel extends NAryAnimation {

		protected Parallel(List<? extends IAnimation> subs) {
			super(AnimationKind.PARALLEL, computeDuration(subs), /* Irrelevant */ Boolean.FALSE, subs);
		}

		protected static float computeDuration(List<? extends IAnimation> subs) {
			final int nbs = subs.size();
			float result = 0f;
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				// Take max of current delay and this duration
				result = Math.max(result, sub.getDuration());
			}
			return result;
		}

		@Override
		public String toString() {
			return "(" + com.hgames.lib.Strings.join(subs, " || ") + ")";
		}

		public static /* @Nullable */ IAnimation create(/* @Nullable */ IAnimation first,
				/* @Nullable */ IAnimation second) {
			if (first == null)
				return second;
			if (second == null)
				return first;
			final List<IAnimation> list = new ArrayList<IAnimation>(2);
			list.add(first);
			list.add(second);
			return create(list);
		}

		/**
		 * @param animations
		 *            All these animations must be in {@code level}.
		 */
		public static IAnimation create(List<? extends IAnimation> animations) {
			switch (animations.size()) {
			case 0:
				return new Parallel(Collections.<IAnimation>emptyList());
			case 1:
				return animations.iterator().next();
			default:
				return new IAnimation.Parallel(animations);
			}
		}
	}

	/**
	 * @author smelC
	 */
	public static final class Tint extends AtomicAnimation {

		public final Coord target;
		/** Unused if {@link #machine} is used */
		public final /* @Nullable */ IColor tint;
		/** The tile to use (instead of {@link #tint}) (only in pixels backend), or null */
		public final /* @Nullable */ StandaloneTileMachine machine;
		public IMapCellAffector affector;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 * @param filterWalls
		 *            If true, filter walls; if false not; if null only consider walls
		 */
		public Tint(Level<?, ?> level, float duration, Coord target, final /* @Nullable */ IColor tint,
				final /* @Nullable */ StandaloneTileMachine machine, Boolean filterWalls) {
			super(level, AnimationKind.TINT, duration, filterWalls);
			assert !(tint == null && machine == null);
			this.target = target;
			this.tint = tint;
			this.machine = machine;
		}

		/** Constructor to transition to the addition of the {@link #tile} field */
		public Tint(Level<?, ?> level, float duration, Coord target, IColor tint, Boolean filterWalls) {
			this(level, duration, target, tint, null, filterWalls);

		}

		public Tint(Level<?, ?> level, Coord target, IColor tint, Boolean filterWalls) {
			this(level, -1, target, tint, filterWalls);
		}

		public Tint(Level<?, ?> level, Coord target, IColor tint, StandaloneTileMachine tile, Boolean filterWalls) {
			this(level, -1, target, tint, tile, filterWalls);
		}

		public Tint(IAnimate target, IColor tint, Boolean filterWalls) {
			this(target, target.toCoord(), tint, filterWalls);
		}

		public Tint(IAnimate animate, Coord target, IColor tint, Boolean filterWalls) {
			this(animate.getLevel(), -1, target, tint, filterWalls);
		}

		public Tint(IAnimate animate, Coord target, IColor tint, StandaloneTileMachine tile, Boolean filterWalls) {
			this(animate.getLevel(), -1, target, tint, tile, filterWalls);
		}

		public Tint(IAnimate target, StandaloneTileMachine tile) {
			this(target.getLevel(), -1, target.toCoord(), null, tile, Boolean.FALSE);
		}

		public Tint(IAnimate target, IColor tint, StandaloneTileMachine tile) {
			this(target.getLevel(), -1, target.toCoord(), tint, tile, Boolean.FALSE);
		}

		public Tint(IAnimate target, IColor tint, StandaloneTileMachine tile, Boolean filterWalls) {
			this(target.getLevel(), -1, target.toCoord(), tint, tile, filterWalls);
		}

		public Tint(Level<?, ?> level, Coord target, StandaloneTileMachine tile, Boolean filterWalls) {
			this(level, -1, target, null, tile, filterWalls);
		}

		public Tint copyWith(StandaloneTileMachine otherMachine) {
			return new Tint(this.level, this.duration, this.target, this.tint, otherMachine, this.filterWalls);
		}

		public Tint copyWith(Tile tile) {
			final StandaloneTileMachine otherMachine = machine.copyWith(tile);
			return new Tint(this.level, this.duration, this.target, this.tint, otherMachine, this.filterWalls);
		}

		/**
		 * @param level
		 * @param target
		 * @param tint
		 * @return A tint with a default duration.
		 */
		public static Tint create(/* @Nullable */ Level<?, ?> level, Coord target, IColor tint, boolean filterWalls) {
			return level == null ? null : new Tint(level, target, tint, Boolean.valueOf(filterWalls));
		}

		@Override
		public String toString() {
			return "Tint at " + target;
		}
	}

	/**
	 * A beam animation.
	 * 
	 * @author smelC
	 */
	public static final class Beam extends AtomicAnimation {

		public final Coord[] line;

		public final boolean filterPlayersFOV;

		public final IColor tinter;

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 */
		public Beam(Level<?, ?> level, float duration, Coord[] line, boolean filterFOV, IColor tinter,
				boolean filterWalls) {
			super(level, AnimationKind.BEAM, duration, Boolean.valueOf(filterWalls));
			if (line.length == 0)
				Global.errLog(Tags.ANIMATIONS, "Building an empty " + getClass().getSimpleName() + " instance");
			this.line = line;
			this.filterPlayersFOV = filterFOV;
			this.tinter = tinter;
		}

		public Beam(Level<?, ?> level, Coord[] line, boolean filterFOV, IColor tinter, boolean filterWalls) {
			this(level, -1, line, filterFOV, tinter, filterWalls);
		}

		public static Beam create(Level<?, ?> level, Coord[] line, boolean filterFOV, IColor tinter,
				boolean filterWalls) {
			return new Beam(level, -1, line, filterFOV, tinter, filterWalls);
		}

	}

	/**
	 * A variant of {@link Beam} that highlights an arbitrary path.
	 * 
	 * @author smelC
	 */
	public static final class Path extends AtomicAnimation {

		public final List<Coord> path;
		public final boolean filterPlayersFOV;
		public final IColor tinter;

		/**
		 * @param level
		 * @param duration
		 * @param filterWalls
		 * @param path
		 *            {@code this} takes ownership of this list.
		 * @param filterPlayersFOV
		 * @param tinter
		 */
		public Path(Level<?, ?> level, float duration, Boolean filterWalls, List<Coord> path, boolean filterPlayersFOV,
				IColor tinter) {
			super(level, AnimationKind.PATH, duration, filterWalls);
			this.path = path;
			this.filterPlayersFOV = filterPlayersFOV;
			this.tinter = tinter;
		}

		public Path(Level<?, ?> level, Boolean filterWalls, List<Coord> path, boolean filterPlayersFOV, IColor tinter) {
			super(level, AnimationKind.PATH, -1, filterWalls);
			this.path = path;
			this.filterPlayersFOV = filterPlayersFOV;
			this.tinter = tinter;
		}

		public Path(IAnimate animate, Boolean filterWalls, List<Coord> path, boolean filterPlayersFOV, IColor tinter) {
			super(animate.getLevel(), AnimationKind.PATH, -1, filterWalls);
			this.path = path;
			this.filterPlayersFOV = filterPlayersFOV;
			this.tinter = tinter;
		}

	}

	/**
	 * An animation that tints all nine cells around a center.
	 * 
	 * @author smelC
	 */
	public static final class Nine extends AtomicAnimation {

		public final Coord center;

		public final IColor tinter;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 * @param center
		 * @param tinter
		 */
		public Nine(Level<?, ?> level, float duration, Coord center, IColor tinter, boolean filterWalls) {
			super(level, AnimationKind.NINE, duration, Boolean.valueOf(filterWalls));
			this.center = center;
			this.tinter = tinter;
		}

	}

	/**
	 * An animation that does nothing, useful to carry a {@link #setPost(Runnable)
	 * runnable}.
	 * 
	 * @author smelC
	 */
	public static final class Nop extends AtomicAnimation {

		public /*@Nullable*/ IMapCellAffector affector;

		public Nop() {
			this(-1);
		}

		/**
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 */
		public Nop(float duration) {
			super(null, AnimationKind.NOP, duration, Boolean.TRUE);
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Breath extends AtomicAnimation {

		public final Map<Integer, List<Coord>> distance2Cells;
		/**
		 * Members of {@link #distance2Cells} that are NOT visible by players, or null
		 * if none. They are affected by {@link #affector} by aren't tinted.
		 */
		public /* @Nullable */ Set<Coord> notVisibleByPlayers;

		public final IColor color;
		public final Tile tile;

		public IMapCellAffector affector;

		/**
		 * @param level
		 * @param color
		 *            The color to tint cells with (ascii backend or tile == null)
		 * @param tile
		 *            The tile to show (pixels backend only)
		 * @param distance2Cells
		 *            A map from the distance of the caster, to the cells affected by
		 *            the breath, at this distance. The caller should forget its
		 *            reference.
		 */
		public Breath(Level<?, ?> level, Map<Integer, List<Coord>> distance2Cells, IColor color,
				/* @Nullable */ Tile tile, boolean filterWalls) {
			super(level, AnimationKind.BREATH, -1, Boolean.valueOf(filterWalls));
			this.distance2Cells = distance2Cells;
			this.color = color;
			this.tile = tile;
		}

	}

	/**
	 * This animation always locks input and ignores scheduling.
	 * 
	 * @author smelC
	 */
	public static final class Slide extends AtomicAnimation {

		public final Coord start;
		public final /* @Nullable */ StandaloneTileMachine tiles;
		public final char sym;
		public final IColor color;
		public final Coord end;

		/** Whether 'sym' create lights while moving */
		public final boolean createLight;

		/** What to do on cells slided on */
		public /* @Nullable */ IMapCellAffector affector;

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param createLight
		 *            Whether the symbol creates light while moving
		 * @param duration
		 *            Can be negative to indicate that a default value must be used.
		 */
		public Slide(Level<?, ?> level, Coord start, /* @Nullable */ StandaloneTileMachine tiles, char sym,
				IColor color, Coord end, boolean createLight, float duration) {
			super(level, AnimationKind.SLIDE, duration, Boolean.FALSE);
			this.start = start;
			this.tiles = tiles;
			this.sym = sym;
			this.color = color;
			this.end = end;
			this.createLight = createLight;
			setLockInputAndIgnoreScheduling(true);
		}

		/**
		 * @param level
		 *            The level where the animation takes place.
		 * @param createLight
		 *            Whether the symbol creates light while moving
		 */
		public Slide(Level<?, ?> level, Coord start, /* @Nullable */ StandaloneTileMachine tiles, char sym,
				IColor color, Coord end, boolean createLight) {
			this(level, start, tiles, sym, color, end, createLight, -1);
		}

	}

	/**
	 * @author smelC
	 *
	 */
	public static class Burn extends IAnimation.AtomicAnimation {

		public final Coord where;

		private Burn(Level<?, ?> level, float duration, Coord where) {
			super(level, AnimationKind.BURN, duration, Boolean.TRUE);
			this.where = where;
		}

		public Burn(Level<?, ?> level, Coord where) {
			this(level, /* default burning duration */ 1.5f, where);
		}

	}
}
