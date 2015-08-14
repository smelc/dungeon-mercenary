package com.hgames.shared.opensource.gridelement;

import org.eclipse.jdt.annotation.Nullable;

/**
 * Class describing the content of a cell. There can be multiple elements in the
 * same cell! When a player is riding something (rider is {@link #getRider()},
 * rided is {@link #getWalker()}), the rider's symbol is chosen (this is not in
 * this class though).
 * 
 * @author Clément Hurlin
 */
public interface IStackedGridElements {

	/**
	 * @return The element above {@link #getWalker()}, for example a hidden
	 *         spider lurking on the roof.
	 */
	public @Nullable IGridElement getAbove();

	/**
	 * @return The element on top of {@link #getWalker()}. If a player is
	 *         mounting a horse/dragon; the player is here.
	 */
	public @Nullable IGridElement getRider();

	/**
	 * @return The element walking on this cell, for example a monster or a
	 *         player on foot, or a horse.
	 */
	public @Nullable IGridElement getWalker();

	/**
	 * @return The element on the floor, if any. For example traps and walls are
	 *         there.
	 */
	public @Nullable IGridElement getOnFloor();

	/**
	 * @return The element below the floor, if any. For example if a creature is
	 *         buried on this cell, this method returns something.
	 */
	public @Nullable IGridElement getBelowFloor();

	/**
	 * @param e
	 * @return A clone of {@code this} where {@code e} was added walking (if
	 *         there's no walker) or riding (if there's a walker).
	 * @throws IllegalStateException
	 */
	public IStackedGridElements addWalkerOrRider(IGridElement e);

	public Kind getKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		WALL, STACKABLE;
	}

	/**
	 * @author Clément Hurlin
	 */
	public class Stackable implements IStackedGridElements {

		protected final @Nullable IGridElement above;
		protected final @Nullable IGridElement onWalker;
		protected final @Nullable IGridElement walking;
		protected final @Nullable IGridElement onFloor;
		protected final @Nullable IGridElement below;

		public Stackable(@Nullable IGridElement above, @Nullable IGridElement onWalker,
				@Nullable IGridElement walking, @Nullable IGridElement onFloor,
				@Nullable IGridElement below) {
			this.above = above;
			this.onWalker = onWalker;
			this.walking = walking;
			this.onFloor = onFloor;
			this.below = below;
		}

		@Override
		public @Nullable IGridElement getAbove() {
			return above;
		}

		@Override
		public @Nullable IGridElement getRider() {
			return onWalker;
		}

		@Override
		public @Nullable IGridElement getWalker() {
			return walking;
		}

		@Override
		public @Nullable IGridElement getOnFloor() {
			return onFloor;
		}

		@Override
		public @Nullable IGridElement getBelowFloor() {
			return below;
		}

		@Override
		public IStackedGridElements addWalkerOrRider(IGridElement e) {
			if (walking == null)
				/* Add 'e' as walker */
				return new Stackable(above, onWalker, e, onFloor, below);
			else
				/* Add 'e' as rider */
				return new Stackable(above, e, walking, onFloor, below);
		}

		@Override
		public Kind getKind() {
			return Kind.STACKABLE;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Wall implements IStackedGridElements {

		protected final IGridElement ge;

		public Wall(IGridElement ge) {
			this.ge = ge;
		}

		@Override
		public IGridElement getAbove() {
			throw new IllegalStateException("There's nothing on top of a wall");
		}

		@Override
		public IGridElement getRider() {
			throw new IllegalStateException("There's nothing walking on a wall");
		}

		@Override
		public IGridElement getWalker() {
			throw new IllegalStateException("There's nothing walking on a wall");
		}

		@Override
		public IGridElement getOnFloor() {
			return ge;
		}

		@Override
		public IGridElement getBelowFloor() {
			throw new IllegalStateException("There's nothing below the floor of a wall");
		}

		@Override
		public IStackedGridElements addWalkerOrRider(IGridElement e) {
			throw new IllegalStateException("Cannot stack something on a wall");
		}

		@Override
		public final Kind getKind() {
			return Kind.WALL;
		}

	}
}
