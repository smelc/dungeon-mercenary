package com.hgames.shared.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.LiquidOrPlant;
import com.hgames.shared.player.PlayerAIState;

/**
 * The colors within a level.
 * 
 * @author Clément Hurlin
 * 
 * @param <C>
 *            The type of colors. Should very likely be a subtype {@link IColor}
 *            , but this class does not need to know it.
 */
public interface ILevelColors<C> {

	/**
	 * The layer of the color, either the background or the foreground.
	 * 
	 * @author Clément Hurlin
	 */
	public enum Layer {
		/** The background color */
		BG,
		/** The foreground color */
		FG,
	}

	/**
	 * @param l
	 *            Whether foreground or background colors are requested.
	 * @return The possible colors of the walls.
	 */
	public List<C> getWalls(Layer l);

	/**
	 * @return The possible background colors of empty (walkable) cells.
	 */
	public List<C> getEmptyBG();

	public List<C> getLighting(int i);

	public C getGrass(int i);

	public List<C> getHealths();

	/**
	 * @return The colors to display a charge, by increasing strength.
	 */
	public List<C> getCharge();

	public List<C> getWaters(Layer layer);

	/**
	 * A basic implementation of {@link ILevelColors}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl<C> implements ILevelColors<C> {

		protected final List<C> wallsFG;
		protected final List<C> wallsBG;
		protected final List<C> empty;

		protected final List<List<C>> lighting;

		protected final List<C> grasses;

		protected final List<C> healths;

		protected final List<C> charge;

		protected final List<C> waters;

		/**
		 * @param wallsFG
		 *            The foreground colors of walls.
		 * @param wallsBG
		 *            The background colors of walls.
		 * @param empty
		 *            The foreground colors of empty, walkable cells.
		 * @param grasses
		 *            The colors of grasses (see {@link LiquidOrPlant}).
		 * @param healths
		 *            The colors for health bars.
		 * @param charge
		 *            The colors to display a charge.
		 * @param waters
		 */
		public Impl(List<C> wallsFG, List<C> wallsBG, List<C> empty, List<List<C>> lighting, List<C> grasses,
				List<C> healths, List<C> charge, List<C> waters) {
			this.wallsFG = wallsFG;
			this.wallsBG = wallsBG;
			this.empty = empty;
			this.lighting = lighting;
			this.grasses = grasses;
			this.healths = healths;
			assert charge.size() == PlayerAIState.CHARGE_LENGTH;
			this.charge = charge;
			this.waters = waters;
		}

		@Override
		public List<C> getWalls(Layer l) {
			switch (l) {
			case BG:
				return wallsBG;
			case FG:
				return wallsFG;
			}
			throw new IllegalStateException("Unexhaustive match on " + l);
		}

		@Override
		public List<C> getEmptyBG() {
			return empty;
		}

		@Override
		public List<C> getLighting(int i) {
			final int sz = lighting.size();
			return lighting.get(i % sz);
		}

		@Override
		public C getGrass(int i) {
			final int sz = grasses.size();
			if (i < sz)
				return grasses.get(i);
			else
				return grasses.get(sz - 1);
		}

		@Override
		public List<C> getHealths() {
			return healths;
		}

		@Override
		public List<C> getCharge() {
			return charge;
		}

		@Override
		public List<C> getWaters(Layer __) {
			return waters;
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Builder {

		public Collection<IColor> wallsFG;
		public Collection<IColor> wallsBG;
		public Collection<IColor> empty;
		public List<List<IColor>> lighting;

		/** The default: some pretty opaque grey */
		public IColor inventoryBG = new IColor.Impl(50, 50, 50, 217);

		/** The default: fully opaque strong grey */
		public IColor inventoryMargin = new IColor.Impl(30, 30, 30);

		public final Collection<IColor> grasses;

		public final List<IColor> healths;

		public final List<IColor> charge;

		public final List<IColor> waters;

		/**
		 * A fresh empty builder.
		 */
		public Builder() {
			grasses = new ArrayList<IColor>(8);
			grasses.add(new IColor.Impl(90, 227, 0));
			grasses.add(new IColor.Impl(80, 201, 0));
			grasses.add(new IColor.Impl(74, 185, 0));
			grasses.add(new IColor.Impl(62, 156, 0));
			grasses.add(new IColor.Impl(50, 125, 0));
			grasses.add(new IColor.Impl(40, 99, 0));
			grasses.add(new IColor.Impl(32, 79, 0));

			healths = new ArrayList<IColor>(8);

			healths.add(new IColor.Impl(200, 40, 40));
			final int rdec = 22;
			final int odec = 5;
			for (int i = 1; i <= 7; i++) {
				final IColor prev = healths.get(i - 1);
				healths.add(
						new IColor.Impl(prev.getRed() - rdec, prev.getGreen() - odec, prev.getBlue() - odec));
			}

			this.charge = new ArrayList<IColor>(PlayerAIState.CHARGE_LENGTH);
			{
				final IColor first = new IColor.Impl(200, 40, 40, 50);
				charge.add(first);
				final int opacityIncrease = 30;
				for (int i = 1; i < PlayerAIState.CHARGE_LENGTH; i++) {
					final IColor prev = charge.get(i - 1);
					int increase = opacityIncrease;
					if (i == PlayerAIState.CHARGE_LENGTH - 1)
						increase *= 2;
					final IColor next = new IColor.Impl(prev.getRed(), prev.getGreen(), prev.getBlue(),
							prev.getAlpha() + increase);
					this.charge.add(next);
				}
			}

			this.waters = new ArrayList<IColor>(4);
			waters.add(new IColor.Impl(28, 43, 137));
			waters.add(new IColor.Impl(45, 66, 153));
			waters.add(new IColor.Impl(48, 58, 147));
			waters.add(new IColor.Impl(17, 38, 112));
			waters.add(new IColor.Impl(30, 35, 135));
		}

		public void addWallFG(IColor c) {
			if (wallsFG == null)
				wallsFG = new ArrayList<>();
			wallsFG.add(c);
		}

		public void addWallBG(IColor c) {
			if (wallsBG == null)
				wallsBG = new ArrayList<>();
			wallsBG.add(c);
		}

		public void addEmpty(IColor c) {
			if (empty == null)
				empty = new ArrayList<>();
			empty.add(c);
		}

		public void addLighting(List<IColor> cs) {
			if (lighting == null)
				lighting = new ArrayList<>();
			lighting.add(cs);
		}

		public void addLighting(IColor... cs) {
			if (cs.length == 0)
				return;
			if (lighting == null)
				lighting = new ArrayList<>();
			final List<IColor> l = new ArrayList<>(cs.length);
			for (IColor c : cs)
				l.add(c);
			lighting.add(l);
		}

		protected IColor buildOpaque(int r, int g, int b) {
			return new IColor.Impl(r, g, b, 255);
		}

		private static final int start = 2;
		private static final int increase = 5;

		public static List<IColor> computeLights(IColor stem) {
			final List<IColor> result = new ArrayList<>(10);
			IColor prev = IColor.Impl.setAlpha(stem, start);
			result.add(prev);
			for (int i = 1; i < 10; i++) {
				final IColor next = IColor.Impl.addAlpha(prev, increase);
				result.add(next);
				prev = next;
			}
			return result;
		}
	}

}
