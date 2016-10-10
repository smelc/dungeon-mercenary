package com.hgames.shared.gridelement;

import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.InRightPartElement;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.ChasmColorProvider;
import com.hgames.shared.color.FireColorProvider;
import com.hgames.shared.color.IBloodSpatterColorProvider;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.shared.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.shared.gridelement.floor.BarrelOnFloor;
import com.hgames.shared.gridelement.floor.FireStatus;
import com.hgames.shared.gridelement.floor.FloorTerrain;
import com.hgames.shared.gridelement.floor.IDoor;
import com.hgames.shared.gridelement.floor.IFloorFeature;
import com.hgames.shared.gridelement.floor.IFloorFeature.FloorFeatureKind;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.team.Team;

import squidpony.annotation.GwtIncompatible;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public interface IMapCell extends Serializable {

	/**
	 * @return The character to draw for this stack.
	 */
	public char toDraw(IGridConfiguration config, /* @Nullable */ Item phantom);

	/**
	 * @return The element from which the foreground color must be drawn
	 */
	public/* @Nullable */IFGColorProvider getFGColorProvider(/* @Nullable */ Item phantom);

	/**
	 * @param engraved
	 *            Whether the animate is going to be put "below"
	 * @param flying
	 *            Whether the animate is flying now
	 * @return Whether this cell is eligible to receive an {@link IAnimate}. If
	 *         {@code true}, guarantees this isn't a wall (among other things,
	 *         see implem).
	 */
	public boolean canPutAnimate(boolean waterborn, boolean flying, boolean engraved);

	public/* @Nullable */IGuardable getGuardable();

	/**
	 * This method's result is not cached. You should try to avoid calling it
	 * except for debugging purposes.
	 * 
	 * @return All elements at this cell.
	 */
	public Collection<IAnimate> getAllAnimates();

	public boolean seenByPlayer();

	/**
	 * Records that this cell has been seen by players.
	 * 
	 * @return Whether the cell was visible before hand.
	 */
	public boolean recordSeenByPlayer();

	/**
	 * A blood spatter is in-between 0 (inclusive) and 10 (inclusive).
	 */
	public void increaseBloodSpatter();

	public FloorTerrain getLiquidOrPlant();

	/**
	 * @return Why this element triggers telepathy, if it does. This method
	 *         returns BELOW in priority, if there are multiple causes.
	 */
	public /* @Nullable */ TelepathyTrigger telepathyTrigger();

	public MapCellKind getMapCellKind();

	public boolean isDeepWater();

	/**
	 * @author smelC
	 */
	public static enum MapCellKind {
		WALL, FLOOR, CHASM;
	}

	/**
	 * @author smelC
	 */
	public static enum AllTerrainKind {
		/** Guarantees that this is a {@link Floor} */
		BARREL,
		/** Guarantees that this is a {@link Chasm} */
		CHASM,
		/** Guarantees that this is a {@link Floor} */
		EMPTY,
		/** Guarantees that this is a {@link Floor} */
		DOOR,
		/** Guarantees that this is a {@link Floor} */
		GRASS,
		/** Guarantees that this is a {@link Floor} */
		WATER,
		/** Guarantees that this is a {@link Floor} */
		SHALLOW_WATER,
		/** Guarantees that this is a {@link Wall} */
		WALL,
		/** Guarantees that this is a {@link Wall} */
		ALTAR,
		/** Guarantees that this is a {@link Wall} */
		CHEST,
		/** Guarantees that this is a {@link Wall} */
		FORGE,
		/** Guarantees that this is a {@link Wall} */
		STAIR_UP,
		/** Guarantees that this is a {@link Wall} */
		STAIR_DOWN;
	}

	/**
	 * @author smelC
	 */
	public static enum TelepathyTrigger {
		BELOW, WALKER, RUNIC,
	}

	/**
	 * A skeletal implementation of {@link IMapCell}.
	 * 
	 * @author smelC
	 */
	public abstract class Skeleton implements IMapCell {

		protected boolean seenByPlayer;

		private static final long serialVersionUID = -3061236867027064290L;

		protected Skeleton() {
			this.seenByPlayer = false;
		}

		@Override
		public final boolean seenByPlayer() {
			return seenByPlayer;
		}

		@Override
		public final boolean recordSeenByPlayer() {
			final boolean result = this.seenByPlayer;
			this.seenByPlayer |= true;
			return result;
		}

		/**
		 * @param map
		 * @param x
		 *            Where {@code this} is.
		 * @param y
		 *            Where {@code this} is.
		 * @param config
		 *            How to interpret {@code map}'s symbols.
		 * @param rmss
		 * @return Whether {@code this} is adjacent to a cell whose type is in
		 *         {@code rmss}.
		 */
		public final boolean isAdjacentTo(char[][] map, int x, int y, IGridConfiguration config,
				EnumSet<RawMapSymbol> rmss) {
			final int width = map.length;
			final int height = width == 0 ? 0 : map[0].length;
			for (Direction d : Direction.values()) {
				final int adjacentx = x + d.deltaX;
				final int adjacenty = y + d.deltaY;
				if (0 <= adjacentx && adjacentx < width && 0 <= adjacenty && adjacenty < height
						&& rmss.contains(config.interpret(map[adjacentx][adjacenty])))
					return true;
			}
			return false;
		}

		@Override
		public final boolean isDeepWater() {
			switch (getMapCellKind()) {
			case CHASM:
			case WALL:
				return false;
			case FLOOR:
				final IMapCell.Floor floor = (IMapCell.Floor) this;
				final FloorTerrain lop = floor.getLiquidOrPlant();
				if (lop == null)
					return false;
				else {
					switch (lop.kind) {
					case CHASM_NEIGHBOR:
					case GRASS:
					case GRAVAS:
					case LAVA:
					case MUD:
					case SHALLOW_WATER:
					case TOMB:
						return false;
					case WATER:
						return true;
					}
					throw Utils.newUnmatchedISE(lop.kind);
				}
			}
			throw Utils.newUnmatchedISE(getMapCellKind());
		}
	}

	/**
	 * @author smelC
	 */
	abstract class ChasmOrFloor extends Skeleton {

		protected /* @Nullable */IAnimate walker;

		private static final long serialVersionUID = -4117234751314617417L;

		protected ChasmOrFloor(/* @Nullable */ IAnimate animate) {
			this.walker = animate;
		}

		public final IAnimate getWalker() {
			return walker;
		}

		public boolean containsVisibleEnemyOf(Team t) {
			if (walker == null)
				return false;
			return !walker.getTeam().equals(t);
		}

		/**
		 * @param ae
		 *            An element on {@code this}
		 * @param kill
		 *            {@code true} if {@code ae} is being killed.
		 */
		public abstract void remove(IAnimate ae, boolean kill);

		public abstract void removeWalker();

		public abstract void addWalker(IAnimate srcWalker);

		/**
		 * Callback done when an animate element stepped on this cell.
		 */
		public abstract void stepedOn();

		/**
		 * @return The element on the floor, if any. For example traps and walls
		 *         are there.
		 */
		public abstract /* @Nullable */ItemOrTrap getOnFloor();

		/** Please avoid calling this method */
		public abstract AnimateOrItemOrTrap toDraw(Item phantom);

	}

	/**
	 * @author smelC
	 */
	public final class Floor extends ChasmOrFloor implements IMapCell {

		protected /* @Nullable */ IFloorFeature feature;

		protected /* @Nullable */ FireStatus fireStatus;

		protected /* @Nullable */ItemOrTrap onFloor;
		private /* @Nullable */FloorTerrain lop;
		protected /* @Nullable */IAnimate below;

		protected int bloodSpatter = 0;

		/*
		 * If this enum is extended, all callers of 'hasAnyAttribute' should be
		 * checked.
		 */
		public static enum FloorAttribute {
			DOOR, ON_FIRE, BARREL, ITEM, TRAP
		}

		private static final long serialVersionUID = 1000071855593756546L;

		/**
		 * A feature less, terrain less floor cell.
		 */
		public Floor() {
			this(null, null, null, null, null, null);
		}

		public Floor(/* @Nullable */ IFloorFeature feature) {
			this(null, null, null, null, feature, null);
		}

		/**
		 * An instance with some liquid, that hasn't been seen by any team, and
		 * isn't a door.
		 */
		public Floor(FloorTerrain lop) {
			this(null, null, null, lop, null, null);
		}

		/**
		 * A fresh instance that hasn't been seen by any team.
		 * 
		 * @param walking
		 * @param onFloor
		 * @param below
		 * @param lop
		 *            The liquid/plant filling this cell.
		 */
		private Floor(/* @Nullable */IAnimate walking, /* @Nullable */ ItemOrTrap onFloor,
				/* @Nullable */IAnimate below, /* @Nullable */FloorTerrain lop,
				/* @Nullable */ IFloorFeature feature, /* @Nullable */ FireStatus fs) {
			super(walking);
			this.feature = feature;
			this.fireStatus = fs;

			this.onFloor = onFloor;
			this.below = below;

			this.lop = lop;
		}

		/**
		 * @return The element on the floor, if any. For example traps and walls
		 *         are there.
		 */
		@Override
		public/* @Nullable */ItemOrTrap getOnFloor() {
			return onFloor;
		}

		/**
		 * @return The element below the floor, if any. For example if a
		 *         creature is buried on this cell, this method returns
		 *         something.
		 */
		public/* @Nullable */IAnimate getBelowFloor() {
			return below;
		}

		public void addAttributes(EnumSet<FloorAttribute> s) {
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (hasAttribute(fa))
					s.add(fa);
			}
		}

		/**
		 * <b>To use within a loop on {@code FloorAttribute#getValues()}.</b>
		 */
		public boolean hasAttribute(FloorAttribute attr) {
			switch (attr) {
			case BARREL:
				return feature != null && feature.getFloorFeatureKind() == FloorFeatureKind.BARREL;
			case DOOR:
				return feature != null && feature.getFloorFeatureKind() == FloorFeatureKind.DOOR;
			case ITEM:
				return onFloor != null && onFloor.isItem();
			case ON_FIRE:
				return fireStatus != null;
			case TRAP:
				return onFloor != null && onFloor.isTrap();
			}
			throw Utils.newUnmatchedISE(attr);
		}

		public boolean hasAnyAttribute() {
			for (FloorAttribute fa : FloorAttribute.values())
				if (hasAttribute(fa))
					return true;
			return false;
		}

		public boolean hasAnyFeature() {
			return feature != null;
		}

		@Override
		public/* @Nullable */IGuardable getGuardable() {
			return below == null ? null : /* a corpse */ below.toIGuardable();
		}

		@Override
		public Collection<IAnimate> getAllAnimates() {
			final List<IAnimate> result = new ArrayList<IAnimate>();
			if (walker != null)
				result.add(walker);
			if (below != null)
				result.add(below);
			return result;
		}

		@Override
		public boolean canPutAnimate(boolean waterborn, boolean flying, boolean engraved) {
			if (engraved) {
				if (getBelowFloor() != null)
					/* A corpse alreay */
					return false;
			} else {
				if (getWalker() != null)
					return false;
			}

			for (FloorAttribute fa : FloorAttribute.values()) {
				if (hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
					case DOOR:
					case TRAP:
						/* (TRAP) */
						return false;
					case ITEM:
					case ON_FIRE:
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}

			return true;
		}

		public void add(IAnimate walker, ItemOrTrap onFloor, IAnimate below) {
			if (walker != null) {
				if (this.walker == null)
					this.walker = walker;
				else
					Global.errLog(Tags.GAME,
							"Cannot place two walkers on a single location. Ignoring new one");
			}

			if (onFloor != null) {
				if (this.onFloor == null)
					this.onFloor = onFloor;
				else
					Global.errLog(Tags.GAME,
							"Cannot place two item/traps on a single location. Ignoring new one");
			}

			if (below != null) {
				if (this.below == null)
					this.below = below;
				else
					Global.errLog(Tags.GAME,
							"Cannot place two animates on a single location's 'below' area. Ignoring new one");
			}
		}

		@Override
		public void addWalker(IAnimate walker) {
			add(walker, null, null);
		}

		/**
		 * @param walker
		 *            Whether to remove {@link #getWalker()}.
		 * @param onFloor
		 *            Whether to remove {@link #getOnFloor()}.
		 * @param belowFloor
		 *            Whether to remove {@link #getBelowFloor()}.
		 */
		public void remove(boolean walker, boolean onFloor, boolean belowFloor) {
			if (walker)
				this.walker = null;
			if (onFloor)
				this.onFloor = null;
			if (belowFloor)
				this.below = null;
		}

		@Override
		public void remove(IAnimate ae, boolean kill) {
			assert ae == walker;
			final boolean canBeEntombed = below == null;

			remove(true, false, false);

			if (canBeEntombed && kill)
				add(null, null, ae);
		}

		@Override
		public void removeWalker() {
			remove(true, false, false);
		}

		public void removeDoor() {
			this.feature = null;
		}

		public void removeBarrel() {
			this.feature = null;
		}

		@Override
		public void stepedOn() {
			if (lop != null && lop.kind == FloorTerrain.Kind.GRASS
					&& lop.i != FloorTerrain.GRASSES.length - 1)
				lop = FloorTerrain.GRASSES[lop.i + 1];
		}

		public void setDoorStatus(IDoor ids) {
			if (feature != null) {
				/* Check there's no conflict */
				switch (feature.getFloorFeatureKind()) {
				case BARREL:
					Global.errLog(Tags.GAME,
							"Door and barrels should be exclusive. Not erasing the latter with the former");
					return;
				case DOOR:
					break;
				}
				/* Continue intended */
			}
			this.feature = ids;
		}

		public /* @Nullable */ IFloorFeature getFloorFeature() {
			return feature;
		}

		public void setStackTerrain(FloorTerrain st) {
			this.lop = st;
		}

		/**
		 * @return {@code null} if not burning
		 */
		public /* @Nullable */ FireStatus getFireStatus() {
			return fireStatus;
		}

		public void turnFire(boolean onOrOff) {
			if (onOrOff) {
				if (fireStatus == null)
					fireStatus = new FireStatus();
				/* else on fire already */
			} else
				fireStatus = null;
		}

		@Override
		public /* @Nullable */FloorTerrain getLiquidOrPlant() {
			return lop;
		}

		@Override
		public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
			if (below != null && below.triggersTelepathy())
				return TelepathyTrigger.BELOW;
			if (walker != null && walker.triggersTelepathy())
				return TelepathyTrigger.WALKER;
			if (onFloor != null && onFloor.isItem()) {
				final Item i = (Item) onFloor;
				final IRunics runics = i.getRunics();
				if (runics != null && !runics.isEmpty())
					return TelepathyTrigger.RUNIC;
			}
			return null;
		}

		/**
		 * @return Whether {@link #getDoor()} returns something non null.
		 */
		public boolean hasDoor() {
			return feature != null && feature.getFloorFeatureKind() == FloorFeatureKind.DOOR;
		}

		public /* @Nullable */ IDoor getDoor() {
			if (feature == null)
				return null;
			else {
				switch (feature.getFloorFeatureKind()) {
				case BARREL:
					return null;
				case DOOR:
					return (IDoor) feature;
				}
				throw Utils.newUnmatchedISE(feature.getFloorFeatureKind());
			}
		}

		/**
		 * @return Whether {@link #getBarrelKind()} returns something non-
		 *         {@code null}.
		 */
		public boolean hasBarrel() {
			return feature != null && feature.getFloorFeatureKind() == FloorFeatureKind.BARREL;
		}

		public /* @Nullable */ BarrelKind getBarrelKind() {
			if (feature == null)
				return null;
			else {
				switch (feature.getFloorFeatureKind()) {
				case BARREL:
					return ((BarrelOnFloor) feature).getBarrelKind();
				case DOOR:
					return null;
				}
				throw Utils.newUnmatchedISE(feature.getFloorFeatureKind());
			}
		}

		public void setBarrelKind(BarrelKind bk) {
			assert bk != null;
			if (feature == null)
				this.feature = bk == null ? null : new BarrelOnFloor(bk);
			else {
				switch (feature.getFloorFeatureKind()) {
				case BARREL:
					this.feature = bk == null ? null : new BarrelOnFloor(bk);
					return;
				case DOOR:
					Global.errLog(Tags.GAME,
							"Barrels and doors should be exclusive. Not erasing the latter with the former.");
					return;
				}
				throw Utils.newUnmatchedISE(feature.getFloorFeatureKind());
			}
		}

		@Override
		public char toDraw(IGridConfiguration gc, /* @Nullable */ Item phantom) {
			final AnimateOrItemOrTrap o = toDraw(phantom);
			if (o == null) {
				if (fireStatus != null)
					/* On fire */
					return Constants.FIRE;
				if (feature != null)
					return toDrawFeature();
				if (lop == null)
					return gc.getEmpty();
				else {
					switch (lop.kind) {
					case CHASM_NEIGHBOR:
						return gc.getEmpty();
					case GRAVAS:
						return gc.getGravas();
					case GRASS:
						return gc.getGrass();
					case WATER:
						return gc.getWater();
					case TOMB:
						return Constants.TOMB;
					case SHALLOW_WATER:
						return gc.getEmpty();
					case LAVA:
					case MUD:
						throw Utils.newImplementMeISE();
					}
					throw Utils.newUnmatchedISE(lop.kind);
				}
			} else if (o.isAnimate()) {
				return ((IAnimate) o).getSymbol();
			} else if (o instanceof ItemOrTrap) {
				if (feature != null)
					return toDrawFeature();
				final ItemOrTrap iot = (ItemOrTrap) o;
				if (iot.isItem()) {
					final Item i = (Item) iot;
					return i.toDraw();
				} else
					throw Utils.newImplementMeISE();
			} else {
				Global.errLog(Tags.RENDER, "Unexpected case in " + getClass().getSimpleName() + ".toDraw");
				return gc.getEmpty();
			}
		}

		@Override
		public/* @Nullable */AnimateOrItemOrTrap toDraw(Item phantom) {
			if (walker != null && !IAnimate.Util.isHidden(walker))
				return walker;
			else if (onFloor != null && onFloor != phantom)
				return onFloor;
			else
				return null;
		}

		@Override
		public/* @Nullable */IFGColorProvider getFGColorProvider(/* @Nullable */ Item phantom) {
			if (walker != null && IAnimate.Util.isHidden(walker))
				/* A ninja! */
				return walker;

			final AnimateOrItemOrTrap o = toDraw(phantom);
			if (o == null) {
				if (fireStatus != null)
					return FireColorProvider.INSTANCE;
				/* #barrelKind has precedence over #lop */
				if (feature != null)
					return feature;
				IFGColorProvider normal = null;
				IFGColorProvider blood = null;
				if (lop != null)
					normal = lop;
				if (0 < bloodSpatter)
					blood = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
				return IFGColorProvider.Combination.of(normal, blood);
			} else if (o.isAnimate()) {
				return (IAnimate) o;
			} else if (o instanceof ItemOrTrap) {
				if (feature != null)
					return feature;
				else
					return (ItemOrTrap) o;
			} else if (o instanceof IFGColorProvider) {
				return (IFGColorProvider) o;
			} else {
				Global.errLog(Tags.RENDER,
						"Unexpected case in " + getClass().getSimpleName() + ".getFGColorProvider");
				return null;
			}
		}

		@Override
		public void increaseBloodSpatter() {
			if (bloodSpatter < 10)
				bloodSpatter++;
		}

		@Override
		public final IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.FLOOR;
		}

		protected int getNbElements() {
			int result = 0;
			if (walker != null)
				result++;
			if (onFloor != null)
				result++;
			if (below != null)
				result++;
			return result;
		}

		private char toDrawFeature() {
			switch (feature.getFloorFeatureKind()) {
			case BARREL:
				return Constants.BARREL;
			case DOOR:
				return Constants.DOOR;
			}
			throw Utils.newUnmatchedISE(feature.getFloorFeatureKind());
		}

	}

	/**
	 * @author smelC
	 */
	public static abstract class Wall extends Skeleton
			implements IMapCell, IFGColorProvider, Serializable, InRightPartElement {

		private static final long serialVersionUID = 2734028008770593149L;

		@Override
		public final Collection<IAnimate> getAllAnimates() {
			return Collections.emptyList();
		}

		@Override
		public final boolean canPutAnimate(boolean waterborn, boolean flying, boolean engraved) {
			return false;
		}

		@Override
		public final /* @Nullable */ FloorTerrain getLiquidOrPlant() {
			return null;
		}

		@Override
		public final IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.WALL;
		}

		public abstract Wall.WallKind getWallKind();

		/**
		 * @return The symbol with which this element is drawn.
		 */
		public abstract char getSymbol();

		/* Convenience implementation */
		protected boolean isVanilla() {
			return false;
		}

		@SuppressWarnings("unused")
		@GwtIncompatible
		private Object readResolve() throws ObjectStreamException {
			return isVanilla() ? null : this;
		}

		/**
		 * @author smelC
		 */
		public static enum WallKind {
			ALTAR, CHEST, FORGE, ITEM_ON_RACK, STAIR, TORCH, VANILLA;
		}

	}

	/**
	 * @author smelC
	 */
	public static final class Chasm extends ChasmOrFloor {

		private static final long serialVersionUID = -6755767215999066871L;

		public Chasm(IAnimate walker) {
			super(walker);
		}

		@Override
		public char toDraw(IGridConfiguration config, Item phantom) {
			if (walker != null && !IAnimate.Util.isHidden(walker))
				return walker.getSymbol();
			else
				return Constants.CHASM;
		}

		@Override
		public IFGColorProvider getFGColorProvider(Item phantom) {
			return walker == null ? ChasmColorProvider.INSTANCE : walker;
		}

		@Override
		public boolean canPutAnimate(boolean waterborn, boolean flying, boolean engraved) {
			if (waterborn || !flying || engraved)
				return false;
			else
				return walker == null;
		}

		@Override
		public AnimateOrItemOrTrap toDraw(Item phantom) {
			return walker;
		}

		@Override
		public IGuardable getGuardable() {
			return null;
		}

		@Override
		public void stepedOn() {
			/* Nothing done */
		}

		@Override
		public Collection<IAnimate> getAllAnimates() {
			if (walker == null)
				return Collections.emptyList();
			else
				return Utils.newSingletonArrayList(walker);
		}

		@Override
		public void increaseBloodSpatter() {
			/* Nothing to do */
		}

		@Override
		public FloorTerrain getLiquidOrPlant() {
			return null;
		}

		@Override
		public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
			return walker == null ? null : TelepathyTrigger.WALKER;
		}

		@Override
		public IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.CHASM;
		}

		@Override
		public void remove(IAnimate ae, boolean kill) {
			removeWalker();
		}

		@Override
		public void removeWalker() {
			walker = null;
		}

		@Override
		public void addWalker(IAnimate walker_) {
			if (this.walker != null && walker_ != null)
				Global.errLog(Tags.GAME,
						"Adding an animate element to a chasm cell that already has one. Ignoring the new one");
			else
				this.walker = walker_;
		}

		@Override
		public final ItemOrTrap getOnFloor() {
			return null;
		}
	}

}
