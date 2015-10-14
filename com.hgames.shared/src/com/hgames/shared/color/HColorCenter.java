package com.hgames.shared.color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.IColoredString;

import com.hgames.shared.Utils;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.grid.ILevelColors.Layer;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IGridElement;
import com.hgames.shared.gridelement.IInanimateElement;

/**
 * The color center to depend on.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 */
public interface HColorCenter<T extends IColor> extends IColorCenter<T> {

	public T getColor(IColorProvider icp);

	public ILevelColors<T> getGridColors();

	/**
	 * Method that should be called before the first usage, and to change the
	 * theme later on.
	 * 
	 * @param igcb
	 */
	public void setGridColors(ILevelColors.Builder igcb);

	/**
	 * A skeletal implementation of {@link IColorCenter}. That's the type we
	 * depend on.
	 * 
	 * @author Clément Hurlin
	 * 
	 * @param <T>
	 */
	public static abstract class Skeleton<T extends IColor> extends IColorCenter.Skeleton<T> implements
			HColorCenter<T> {

		protected @Nullable ILevelColors<T> gridColors;

		protected final T item;
		protected final T leader;

		protected final T goblin;
		protected final T goblinLeader;
		protected final T kobold;
		protected final T rat;
		protected final T ratLeader;

		protected Skeleton() {
			item = get(255, 246, 0);
			leader = get(163, 0, 0);

			goblin = get(64, 202, 0);
			goblinLeader = leader;
			kobold = get(126, 85, 39);
			rat = getUniformNoAlpha(115);
			ratLeader = getUniformNoAlpha(76);
		}

		@Override
		public T getColor(IColorProvider icp) {
			switch (icp.getColorProviderKind()) {
			case BLOOD_SPATTER:
				final IBloodSpatterColorProvider bscp = (IBloodSpatterColorProvider) icp.toIColorProvider();
				int level = bscp.getBloodSpatterLevel();
				if (level == 0)
					return getWhite();
				else {
					assert level <= 10 : "blood spatter should be in [0,10]";
					if (10 < level)
						level = 10;
					return get(255, 0, 0, 100 + level * 15);
				}
			case GRID_ELEMENT:
				final IGridElement ge = (IGridElement) icp.toIColorProvider();
				switch (ge.getKind()) {
				case ANIMATE:
					final IAnimateElement ae = (IAnimateElement) ge;
					return getColorAE(ae);
				case INANIMATE:
					final IInanimateElement ie = (IInanimateElement) ge;
					if (gridColors == null)
						throw new IllegalStateException("The color center doesn't know the current level!");
					return gridColors.getWalls(Layer.FG).get(ie.getForegroundColor());
				}
				throw Utils.newUnmatchedISE(ge.getKind());
			case ITEM:
				return item;
			case TORCH:
				return get(255, 0, 0);
			}
			throw Utils.newUnmatchedISE(icp.getColorProviderKind());
		}

		@Override
		public ILevelColors<T> getGridColors() {
			return gridColors;
		}

		@Override
		public void setGridColors(ILevelColors.Builder igc) {
			this.gridColors = new ILevelColors.Impl<T>(copyOf(igc.wallsFG), copyOf(igc.wallsBG),
					copyOf(igc.empty), copyOf2(igc.lighting), get(igc.inventoryBG), get(igc.inventoryMargin));
		}

		@Override
		public IColoredString<T> translate(IColoredString<? extends IColor> cs) {
			final IColoredString<T> result = new IColoredString.Impl<T>();
			for (IColoredString.Bucket<? extends IColor> fragment : cs) {
				final IColor fcolor = fragment.getColor();
				result.append(fragment.getText(), fcolor == null ? null : get(fcolor));
			}
			return result;
		}

		private T getColorAE(IAnimateElement ae) {
			switch (ae.getMonsterKind()) {
			case GOBLIN:
				return goblin;
			case GOBLIN_LEADER:
				return goblinLeader;
			case KOBOLD:
				return kobold;
			case PLAYER:
				return getWhite();
			case RAT:
				return rat;
			case RAT_LEADER:
				return ratLeader;
			}
			throw Utils.newUnmatchedISE(ae.getMonsterKind());
		}

		private List<T> copyOf(Iterable<? extends IColor> it) {
			final List<T> l = new ArrayList<>(Utils.guessSize(it));
			for (IColor c : it)
				l.add(create(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()));
			return Collections.unmodifiableList(l);
		}

		private List<List<T>> copyOf2(List<List<IColor>> l) {
			final List<List<T>> result = new ArrayList<List<T>>(l.size());
			for (List<IColor> inl : l)
				result.add(copyOf(inl));
			return Collections.unmodifiableList(result);
		}

	}

}
