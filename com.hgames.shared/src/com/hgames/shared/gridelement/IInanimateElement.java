package com.hgames.shared.gridelement;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.InRightPartElement;
import com.hgames.shared.TAndCoord;
import com.hgames.shared.Utils;
import com.hgames.shared.color.ChestColorProvider;
import com.hgames.shared.color.IBloodSpatterColorProvider;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.team.ITeam;

import squidpony.squidmath.Coord;

/**
 * An inanimate element i.e. an element that cannot move (for example a wall).
 * It may have health, even if it is a wall (walls can be destroyed!).
 * 
 * @author smelC
 */
public interface IInanimateElement extends IGridElement {

	/**
	 * @return The index of the color of this element, in the list returned by
	 *         {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
	 *         foreground layer.
	 */
	public int getForegroundColor();

	/**
	 * @return The chest state if this is a chest.
	 */
	public/* @Nullable */ChestState getChestState();

	/**
	 * @return The altar kind if this is an altar.
	 */
	public AltarKind getAltarKind();

	public InanimateKind getInanimateKind();

	/**
	 * Sets {@code this} as an arch (if {@code escape} is {@code false}) or a
	 * capital pi.
	 */
	public void setSpecialStair(boolean escape);

	/**
	 * Sets {@code this} as a stair.
	 * 
	 * @param upwards
	 */
	public void setStair(boolean upwards);

	/**
	 * Changes {@code this}'s foreground color. The given index refers is valid
	 * in the list returned by {@link ILevelColors#getWalls(ILevelColors.Layer)}
	 * for the foreground layer.
	 */
	public void setForegroundColor(int colorIdx);

	public void removeItemFromChest();

	public void increaseBloodSpatter();

	/**
	 * @author smelC
	 */
	public static enum InanimateKind {
		/*
		 * If this enum is augmented, so should getInanimateKind's
		 * implementation below
		 */
		ALTAR, ARCH, CHEST, ESCAPE, STAIR_UP, STAIR_DOWN, VANILLA;
	}

	/**
	 * @author smelC
	 */
	public static enum AltarKind implements InRightPartElement {
		CHAOS, PEACE, WAR;

		public IColor toColor() {
			switch (this) {
			case CHAOS:
				return new IColor.Impl(136, 44, 113);
			case PEACE:
				return IColor.Impl.WHITE;
			case WAR:
				return IColor.Impl.RED;
			}
			throw Utils.newUnmatchedISE(this);
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.ALTAR;
		}
	}

	/**
	 * @author smelC
	 */
	public static final class Impl extends IGridElement.Skeleton implements IInanimateElement {

		protected final String name;
		protected char sym;
		protected final int x;
		protected final int y;
		protected int fgColor;

		protected int bloodSpatter = 0;

		/** The state if this is a chest */
		protected final/* @Nullable */ChestState chestState;

		/** The altar's kind if this is an altar */
		protected final/* @Nullable */AltarKind altarKind;

		private static final long serialVersionUID = 6287521126343646541L;

		/**
		 * @param fgColor
		 *            The color of this element, in the list returned by
		 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
		 *            foreground layer, if this is a wall.
		 * @param chestState
		 *            The chest's state if this is a chest.
		 * @param altarKind
		 *            The altar's kind, if an altar.
		 */
		Impl(String name, char sym, int x, int y, boolean wallOrChest, int fgColor,
				/* @Nullable */ ChestState chestState, /* @Nullable */ AltarKind altarKind) {
			this.name = name;
			this.sym = sym;
			this.x = x;
			this.y = y;
			if (fgColor < 0 && (chestState == null && altarKind == null))
				throw new IllegalStateException(
						"Index of color of InanimateElement cannot be negative if neither a chest nor an altar");
			assert chestState == null || altarKind == null : "A cell cannot be both a chest and an altar";
			assert altarKind == null || sym == Constants.ALTAR : "Symbol of altars should be " + sym;
			this.fgColor = fgColor;
			this.chestState = chestState;
			this.altarKind = altarKind;
		}

		@Override
		public int getX() {
			return x;
		}

		@Override
		public int getY() {
			return y;
		}

		@Override
		public/* @Nullable */ChestState getChestState() {
			return chestState;
		}

		@Override
		public /* @Nullable */ AltarKind getAltarKind() {
			return altarKind;
		}

		@Override
		public final void setXY(int x, int y) {
			throw new IllegalStateException("Cannot change the location of an inanimate element");
		}

		@Override
		public void setSpecialStair(boolean escape) {
			this.sym = escape ? Constants.ESCAPE : Constants.ARCH;
		}

		@Override
		public void setStair(boolean upwards) {
			this.sym = upwards ? Constants.STAIR_UP : Constants.STAIR_DOWN;
		}

		@Override
		public InanimateKind getInanimateKind() {
			switch (sym) {
			case Constants.ALTAR:
				return InanimateKind.ALTAR;
			case Constants.ARCH:
				return InanimateKind.ARCH;
			case Constants.ESCAPE:
				return InanimateKind.ESCAPE;
			case Constants.STAIR_DOWN:
				return InanimateKind.STAIR_DOWN;
			case Constants.STAIR_UP:
				return InanimateKind.STAIR_UP;
			default:
				/* Not looking at the symbol allows to change it */
				if (chestState == null)
					return InanimateKind.VANILLA;
				else
					return InanimateKind.CHEST;
			}
		}

		@Override
		public void setForegroundColor(int colorIdx) {
			fgColor = colorIdx;
		}

		@Override
		public void removeItemFromChest() {
			if (chestState == null) {
				System.err.println(
						"Unexpected but harmless state in IInanimateElement.Impl#removeItemFromChest()");
			} else {
				chestState.item = null;
			}
		}

		@Override
		public void increaseBloodSpatter() {
			if (bloodSpatter < 10)
				bloodSpatter++;
		}

		@Override
		public final boolean isPlayer() {
			return false;
		}

		@Override
		public boolean canMove() {
			return true;
		}

		@Override
		public boolean hasHealth() {
			return true;
		}

		@Override
		public int getHealth() {
			return Constants.INANIMATE_HEALTH;
		}

		@Override
		public int getFullHealth() {
			return Constants.INANIMATE_HEALTH;
		}

		@Override
		public char getSymbol() {
			if (chestState != null)
				return chestState.getSymbol();
			else if (altarKind != null)
				return Constants.ALTAR;
			else
				return sym;
		}

		@Override
		public int getForegroundColor() {
			return fgColor;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			if (chestState != null)
				return IColorProvider.Kind.CHEST;
			else if (altarKind != null)
				return IColorProvider.Kind.ALTAR;
			else {
				if (bloodSpatter == 0) {
					return IColorProvider.Kind.GRID_ELEMENT;
				} else
					return IColorProvider.Kind.BLOOD_SPATTER;
			}
		}

		@Override
		public Object toIColorProvider() {
			final IColorProvider.Kind cpk = getColorProviderKind();
			if (cpk == IColorProvider.Kind.GRID_ELEMENT)
				return this;
			else if (cpk == IColorProvider.Kind.CHEST)
				return chestState.toIColorProvider();
			else if (cpk == IColorProvider.Kind.ALTAR)
				return altarKind;
			else {
				assert 0 <= bloodSpatter && bloodSpatter <= 10;
				return IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
			}
		}

		@Override
		public IGuardable toIGuardable() {
			return chestState == null || chestState.item == null ? null : chestState;
		}

		@Override
		public final IGridElement.Kind getKind() {
			return IGridElement.Kind.INANIMATE;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public String toString() {
			return name + "(" + sym + ") at (" + x + "," + y + ")";
		}

	}

	/**
	 * @author smelC
	 */
	public static class ChestState implements IGuardable, Serializable, IColorProvider {

		protected final char empty;
		protected final char filled;

		/** Initially the chest is closed */
		protected final Set<ITeam> openedBy = new HashSet<ITeam>();

		/** The item in the chest, if any */
		protected/* @Nullable */Item item;

		private static final long serialVersionUID = -9038915855256838938L;

		public ChestState(char empty, char filled, /* @Nullable */Item item) {
			this.item = item;
			this.empty = empty;
			this.filled = filled;
		}

		public boolean openedByPlayer() {
			for (ITeam t : openedBy) {
				if (!t.isMonsterTeam())
					return true;
			}
			return false;
		}

		public void addOpenedBy(ITeam team) {
			this.openedBy.add(team);
		}

		public/* @Nullable */Item getItem() {
			return item;
		}

		public char getSymbol() {
			return openedByPlayer() ? (item == null ? empty : filled) : filled;
		}

		@Override
		public GuardableKind getGuardableKind() {
			return GuardableKind.CHEST;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.CHEST;
		}

		@Override
		public Object toIColorProvider() {
			return openedByPlayer() ? ChestColorProvider.OPENED : ChestColorProvider.CLOSED;
		}

	}

	/**
	 * @author smelC
	 */
	public static class ChestStateWithCoord extends TAndCoord<ChestState> implements InRightPartElement {

		public ChestStateWithCoord(ChestState chest, Coord c) {
			super(chest, c);
		}

		@Override
		public final RightPartKind getRightPartKind() {
			return RightPartKind.CHEST_WITH_COORD;
		}

	}

	/**
	 * @author smelC
	 */
	public static class StairOrSpecialWithCoord extends TAndCoord<StairOrSpecialWithCoord.Kind>
			implements InRightPartElement {

		/**
		 * @author smelC
		 */
		public static enum Kind {
			ARCH, ESCAPE, STAIR_UP, STAIR_DOWN;

			public char toChar() {
				switch (this) {
				case ARCH:
					return Constants.ARCH;
				case ESCAPE:
					return Constants.ESCAPE;
				case STAIR_DOWN:
					return Constants.STAIR_DOWN;
				case STAIR_UP:
					return Constants.STAIR_UP;
				}
				throw Utils.newUnmatchedISE(this);
			}
		}

		public StairOrSpecialWithCoord(Kind kind, Coord c) {
			super(kind, c);
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.STAIR_OR_SPECIAL_WITH_COORD;
		}

	}
}
