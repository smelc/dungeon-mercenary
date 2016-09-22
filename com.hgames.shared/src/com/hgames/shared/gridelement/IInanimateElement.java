package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.InRightPartElement;
import com.hgames.shared.TAndCoord;
import com.hgames.shared.Utils;
import com.hgames.shared.color.ChestColorProvider;
import com.hgames.shared.color.IBloodSpatterColorProvider;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.AltarOrChestOrForge.ACFKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.team.Team;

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

	public/* @Nullable */AltarOrChestOrForge getACF();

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
		ALTAR, ARCH, CHEST, ESCAPE, FORGE, STAIR_UP, STAIR_DOWN, VANILLA;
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

		/** The state if this is an altar, a chest, or a forge */
		protected final/* @Nullable */AltarOrChestOrForge altarChestOrForge;

		private static final long serialVersionUID = 6287521126343646541L;

		/**
		 * @param fgColor
		 *            The color of this element, in the list returned by
		 *            {@link ILevelColors#getWalls(ILevelColors.Layer)} for the
		 *            foreground layer, if this is a wall.
		 * @param acf
		 *            The special, if any
		 */
		Impl(String name, char sym, int x, int y, boolean wallOrChest, int fgColor,
				/* @Nullable */ AltarOrChestOrForge acf) {
			this.name = name;
			this.sym = sym;
			this.x = x;
			this.y = y;
			if (fgColor < 0 && acf == null)
				throw new IllegalStateException(
						"Index of color of InanimateElement cannot be negative if neither a chest nor an altar");
			this.fgColor = fgColor;
			this.altarChestOrForge = acf;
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
		public/* @Nullable */AltarOrChestOrForge getACF() {
			return altarChestOrForge;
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
				if (altarChestOrForge == null)
					return InanimateKind.VANILLA;
				else {
					switch (altarChestOrForge.getACFKind()) {
					case ALTAR:
						return InanimateKind.ALTAR;
					case CHEST:
						return InanimateKind.CHEST;
					case FORGE:
						return InanimateKind.FORGE;
					}
					throw Utils.newUnmatchedISE(altarChestOrForge.getACFKind());
				}
			}
		}

		@Override
		public void setForegroundColor(int colorIdx) {
			fgColor = colorIdx;
		}

		@Override
		public void removeItemFromChest() {
			if (altarChestOrForge == null || altarChestOrForge.getACFKind() != ACFKind.CHEST) {
				System.err.println(
						"Unexpected but harmless state in IInanimateElement.Impl#removeItemFromChest()");
			} else {
				((ChestState) altarChestOrForge).item = null;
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
		public char getSymbol() {
			if (altarChestOrForge == null)
				return sym;
			else {
				switch (altarChestOrForge.getACFKind()) {
				case ALTAR:
					return Constants.ALTAR;
				case CHEST:
					return ((ChestState) altarChestOrForge).getSymbol();
				case FORGE:
					return Constants.FORGE;
				}
				throw Utils.newUnmatchedISE(altarChestOrForge.getACFKind());
			}
		}

		@Override
		public int getForegroundColor() {
			return fgColor;
		}

		@Override
		public IColorProvider.Kind getColorProviderKind() {
			if (altarChestOrForge != null) {
				switch (altarChestOrForge.getACFKind()) {
				case ALTAR:
					return IColorProvider.Kind.ALTAR;
				case CHEST:
					return IColorProvider.Kind.CHEST;
				case FORGE:
					return IColorProvider.Kind.FORGE;
				}
			}

			if (bloodSpatter == 0) {
				return IColorProvider.Kind.GRID_ELEMENT;
			} else
				return IColorProvider.Kind.BLOOD_SPATTER;
		}

		@Override
		public Object toIColorProvider() {
			final IColorProvider.Kind cpk = getColorProviderKind();
			if (cpk == IColorProvider.Kind.GRID_ELEMENT)
				return this;

			if (altarChestOrForge != null) {
				switch (altarChestOrForge.getACFKind()) {
				case ALTAR:
					return altarChestOrForge;
				case CHEST:
					return ((ChestState) altarChestOrForge).toIColorProvider();
				case FORGE:
					return altarChestOrForge;
				}
			}

			assert 0 <= bloodSpatter && bloodSpatter <= 10;
			return IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
		}

		@Override
		public IGuardable toIGuardable() {
			if (altarChestOrForge == null)
				return null;
			else {
				switch (altarChestOrForge.getACFKind()) {
				case ALTAR:
				case FORGE:
					return null;
				case CHEST:
					final ChestState chestState = (ChestState) altarChestOrForge;
					return chestState == null || chestState.item == null ? null : chestState;
				}
				throw Utils.newUnmatchedISE(altarChestOrForge.getACFKind());
			}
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
	public static final class ChestState
			implements IGuardable, Serializable, IColorProvider, AltarOrChestOrForge {

		protected final char empty;
		protected final char filled;

		/** Initially the chest is closed */
		protected boolean openedByPlayer = false;

		/** The item in the chest, if any */
		protected/* @Nullable */Item item;

		private static final long serialVersionUID = -9038915855256838938L;

		public ChestState(char empty, char filled, /* @Nullable */Item item) {
			this.item = item;
			this.empty = empty;
			this.filled = filled;
		}

		public boolean openedByPlayer() {
			return openedByPlayer;
		}

		public void addOpenedBy(Team team) {
			switch (team) {
			case NEUTRAL:
			case MONSTERS:
				return;
			case PLAYER:
				openedByPlayer |= true;
				return;
			}
			throw Utils.newUnmatchedISE(team);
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
		public ACFKind getACFKind() {
			return ACFKind.CHEST;
		}

		@Override
		public RightPartKind getRightPartKind() {
			return RightPartKind.CHEST;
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
