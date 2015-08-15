package com.hgames.shared.opensource.gridelement;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.opensource.grid.Constants;
import com.hgames.shared.opensource.grid.GridConfiguration;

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
	 * @return The character to draw for this stack.
	 */
	public char toDraw(GridConfiguration gc);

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
		protected final @Nullable IGridElement rider;
		protected final @Nullable IGridElement walker;
		protected final @Nullable IGridElement onFloor;
		protected final @Nullable IGridElement below;

		/**
		 * An empty instance.
		 */
		public static final Stackable EMPTY = new Stackable(null, null, null, null, null);

		public Stackable(@Nullable IGridElement above, @Nullable IGridElement onWalker,
				@Nullable IGridElement walking, @Nullable IGridElement onFloor, @Nullable IGridElement below) {
			this.above = above;
			this.rider = onWalker;
			this.walker = walking;
			this.onFloor = onFloor;
			this.below = below;
		}

		/**
		 * @return The element above {@link #getWalker()}, for example a hidden
		 *         spider lurking on the roof.
		 */
		public @Nullable IGridElement getAbove() {
			return above;
		}

		/**
		 * @return The element on top of {@link #getWalker()}. If a player is
		 *         mounting a horse/dragon; the player is here.
		 */
		public @Nullable IGridElement getRider() {
			return rider;
		}

		/**
		 * @return The element walking on this cell, for example a monster or a
		 *         player on foot, or a horse.
		 */
		public @Nullable IGridElement getWalker() {
			return walker;
		}

		/**
		 * @return The element on the floor, if any. For example traps and walls
		 *         are there.
		 */
		public @Nullable IGridElement getOnFloor() {
			return onFloor;
		}

		/**
		 * @return The element below the floor, if any. For example if a
		 *         creature is buried on this cell, this method returns
		 *         something.
		 */
		public @Nullable IGridElement getBelowFloor() {
			return below;
		}

		/**
		 * @param e
		 * @return A variant of {@code this} where {@code e} has been added as a
		 *         rider if there's a walker, else as a walker.
		 */
		public IStackedGridElements addWalkerOrRider(IGridElement e) {
			if (walker == null)
				/* Add 'e' as walker */
				return new Stackable(above, rider, e, onFloor, below);
			else {
				if (rider != null)
					throw new IllegalStateException("Trying to set two riders on the same location");
				/* Add 'e' as rider */
				return new Stackable(above, e, walker, onFloor, below);
			}
		}

		/**
		 * @param above
		 * @param rider
		 * @param walker
		 * @param onFloor
		 * @param below
		 * @return A variant of {@code this} where stuff has been added.
		 */
		public IStackedGridElements.Stackable add(IGridElement above, IGridElement rider,
				IGridElement walker, IGridElement onFloor, IGridElement below) {
			final IGridElement a;
			final IGridElement r;
			final IGridElement w;
			final IGridElement o;
			final IGridElement b;

			if (above == null)
				/* No change */
				a = this.above;
			else {
				if (this.above != null)
					throw new IllegalStateException(
							"Cannot place two elements at 'above' on a single location");
				/* Change */
				a = above;
			}

			if (rider == null)
				/* No change */
				r = this.rider;
			else {
				if (this.rider != null)
					throw new IllegalStateException("Cannot place two riders on a single location");
				/* Change */
				r = rider;
			}

			if (walker == null)
				/* No change */
				w = this.walker;
			else {
				if (this.walker != null)
					throw new IllegalStateException("Cannot place two walkers on a single location");
				/* Change */
				w = walker;
			}

			if (onFloor == null)
				/* No change */
				o = this.onFloor;
			else {
				if (this.onFloor != null)
					throw new IllegalStateException(
							"Cannot place two elements on the floor on a single location");
				/* Change */
				o = onFloor;
			}

			if (below == null)
				/* No change */
				b = this.below;
			else {
				if (this.below != null)
					throw new IllegalStateException(
							"Cannot place two elements at 'below' on a single location");
				/* Change */
				b = below;
			}

			return new Stackable(a, r, w, o, b);
		}

		/**
		 * @param above
		 *            Whether to remove {@link #getAbove()}.
		 * @param rider
		 *            Whether to remove {@link #getRider()}.
		 * @param walker
		 *            Whether to remove {@link #getWalker()}.
		 * @param onFloor
		 *            Whether to remove {@link #getOnFloor()}.
		 * @param belowFloor
		 *            Whether to remove {@link #getBelowFloor()}.
		 * @return A variant of {@code this} where elements have been removed.
		 */
		public IStackedGridElements remove(boolean above, boolean rider, boolean walker, boolean onFloor,
				boolean belowFloor) {
			return new Stackable(above ? null : this.above, rider ? null : this.rider, walker ? null
					: this.walker, onFloor ? null : this.onFloor, belowFloor ? null : this.below);
		}

		@Override
		public char toDraw(GridConfiguration gc) {
			if (above != null)
				throw new IllegalStateException("Implement me");
			if (rider != null)
				return rider.getSymbol();
			else if (walker != null)
				return walker.getSymbol();
			else if (onFloor != null)
				return onFloor.getSymbol();
			else
				/* FIXME CH Use 'gc' */
				return Constants.DOT;
		}

		@Override
		public Kind getKind() {
			return Kind.STACKABLE;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	/* TODO CH a wall can contain a torch! */
	public static class Wall implements IStackedGridElements {

		protected final IGridElement ge;

		public Wall(IGridElement ge) {
			this.ge = ge;
		}

		@Override
		public char toDraw(GridConfiguration gc) {
			return ge.getSymbol();
		}

		@Override
		public final Kind getKind() {
			return Kind.WALL;
		}

	}

}
