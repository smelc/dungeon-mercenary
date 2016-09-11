package com.hgames.shared.gridelement;

import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import com.hgames.shared.Global;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.BarrelColorProvider;
import com.hgames.shared.color.FireColorProvider;
import com.hgames.shared.color.IBloodSpatterColorProvider;
import com.hgames.shared.color.IColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.grid.IGridConfiguration.RawMapSymbol;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.monster.IGuardable;
import com.hgames.shared.team.Team;

import squidpony.annotation.GwtIncompatible;
import squidpony.squidgrid.Direction;

/**
 * Class describing the content of a cell. There can be multiple elements in the
 * same cell! When a player is riding something (rider is
 * {@link Stack#getRider()}, rided is {@link Stack#getWalker()}), the rider's
 * symbol is chosen (this is not in this class though).
 * 
 * @author smelC
 */
public interface IStackedGridElements extends Serializable {

	/**
	 * @return The character to draw for this stack.
	 */
	public char toDraw(IGridConfiguration config, /* @Nullable */ Item phantom);

	/**
	 * @return The element from which the foreground color must be drawn
	 */
	public/* @Nullable */IColorProvider getFGColorProvider(/* @Nullable */ Item phantom);

	/**
	 * @param engraved
	 *            Whether the monster is going to be put "below"
	 * @return Whether this cell is eligible to receive a walker. If
	 *         {@code true}, guarantees this isn't a wall (among other things,
	 *         see implem).
	 */
	public boolean canPutWalker(boolean waterborn, boolean engraved);

	public/* @Nullable */IGuardable getGuardable();

	/**
	 * This method's result is not cached. You should try to avoid calling it
	 * except for debugging purposes.
	 * 
	 * @return All elements at this cell.
	 */
	public Collection<IGridElement> getAllGridElements();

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

	public boolean isWall();

	/**
	 * Prefer {@link #getTerrainKind()} if you don't need {@link StackTerrain}
	 * 's content.
	 */
	public StackTerrain getLiquidOrPlant();

	/**
	 * @return Why this element triggers telepathy, if it does. This method
	 *         returns BELOW in priority, if there are multiple causes.
	 */
	public /* @Nullable */ TelepathyTrigger telepathyTrigger();

	public Kind getKind();

	public AllTerrainKind getTerrainKind();

	/**
	 * @author smelC
	 */
	public static enum Kind {
		WALL, STACKABLE;
	}

	/**
	 * @author smelC
	 */
	public static enum AllTerrainKind {
		/** Guarantees that this is a {@link Stack} */
		BARREL,
		/** Guarantees that this is a {@link Stack} */
		EMPTY,
		/** Guarantees that this is a {@link Stack} */
		DOOR,
		/** Guarantees that this is a {@link Stack} */
		GRASS,
		/** Guarantees that this is a {@link Stack} */
		WATER,
		/** Guarantees that this is a {@link Stack} */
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
		BELOW, WALKER, RIDER, RUNIC,
	}

	/**
	 * A skeletal implementation of {@link IStackedGridElements}.
	 * 
	 * @author smelC
	 */
	public abstract class Skeleton implements IStackedGridElements {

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

		@Override
		public final boolean isWall() {
			return getKind() == Kind.WALL;
		}
	}

	/**
	 * @author smelC
	 */
	public final class Stack extends Skeleton implements IStackedGridElements {

		/** Whether this is a door. */
		protected IDoorStatus doorStatus;

		protected /* @Nullable */ FireStatus fireStatus;

		protected final/* @Nullable */IAnimateElement rider;
		protected final/* @Nullable */IAnimateElement walker;
		protected final/* @Nullable */ItemOrTrap onFloor;
		protected final/* @Nullable */IAnimateElement below;

		private /* @Nullable */StackTerrain lop;

		protected /* @Nullable */ BarrelKind barrelKind;

		protected int bloodSpatter = 0;

		private static final long serialVersionUID = 1000071855593756546L;

		/**
		 * An instance containing nothing, that hasn't been seen by any team.
		 */
		public Stack(IDoorStatus ids) {
			this(null, null, null, null, null, ids, null);
		}

		/**
		 * An instance with some liquid, that hasn't been seen by any team, and
		 * isn't a door.
		 */
		public Stack(StackTerrain lop) {
			this(null, null, null, null, lop, IDoorStatus.Impl.NO_DOOR, null);
		}

		/**
		 * A fresh instance that hasn't been seen by any team.
		 * 
		 * @param onWalker
		 * @param walking
		 * @param onFloor
		 * @param below
		 * @param lop
		 *            The liquid/plant filling this cell.
		 */
		private Stack(/* @Nullable */ IAnimateElement onWalker, /* @Nullable */IAnimateElement walking,
				/* @Nullable */ ItemOrTrap onFloor, /* @Nullable */IAnimateElement below,
				/* @Nullable */StackTerrain lop, IDoorStatus ids, /* @Nullable */ FireStatus fs) {
			this.doorStatus = ids;
			this.fireStatus = fs;

			this.rider = onWalker;
			this.walker = walking;
			this.onFloor = onFloor;
			this.below = below;

			this.lop = lop;
		}

		/**
		 * @return The element on top of {@link #getWalker()}. If a player is
		 *         mounting a horse/dragon; the player is here.
		 */
		public/* @Nullable */IAnimateElement getRider() {
			return rider;
		}

		/**
		 * @return The element walking on this cell, for example a monster or a
		 *         player on foot, or a horse.
		 */
		public/* @Nullable */IAnimateElement getWalker() {
			return walker;
		}

		/**
		 * @return The element on the floor, if any. For example traps and walls
		 *         are there.
		 */
		public/* @Nullable */ItemOrTrap getOnFloor() {
			return onFloor;
		}

		/**
		 * @return The element below the floor, if any. For example if a
		 *         creature is buried on this cell, this method returns
		 *         something.
		 */
		public/* @Nullable */IAnimateElement getBelowFloor() {
			return below;
		}

		@Override
		public/* @Nullable */IGuardable getGuardable() {
			return below == null ? null : /* a corpse */ below.toIGuardable();
		}

		@Override
		public Collection<IGridElement> getAllGridElements() {
			final List<IGridElement> result = new ArrayList<IGridElement>(getNbElements());
			if (rider != null)
				result.add(rider);
			if (walker != null)
				result.add(walker);
			if (below != null)
				result.add(below);
			return result;
		}

		@Override
		public boolean canPutWalker(boolean waterborn, boolean engraved) {
			if (fireStatus != null)
				return false;

			if (engraved) {
				if (getBelowFloor() != null)
					/* A corpse alreay */
					return false;
			} else {
				if (getWalker() != null)
					return false;
				if (getRider() != null)
					/* Should be true */
					return false;
				if (getOnFloor() != null)
					return false;
			}

			switch (getTerrainKind()) {
			case DOOR:
			case EMPTY:
			case GRASS:
			case SHALLOW_WATER:
				return !waterborn;
			case WATER:
				return waterborn;
			case WALL:
			case ALTAR:
			case BARREL:
			case CHEST:
			case FORGE:
			case STAIR_DOWN:
			case STAIR_UP:
				return false;
			}
			throw Utils.newUnmatchedISE(getTerrainKind());
		}

		public boolean containsVisibleEnemyOf(Team t) {
			if (walker == null)
				return false;
			if (!walker.getTeam().equals(t))
				return true;
			if (rider == null)
				return false;
			return !rider.getTeam().equals(t);
		}

		/**
		 * @param e
		 * @return A variant of {@code this} where {@code e} has been added as a
		 *         rider if there's a walker, else as a walker.
		 */
		public IStackedGridElements addWalkerOrRider(IAnimateElement e) {
			final IStackedGridElements.Stack result;
			assert !e.isDead() : "Adding a dead element as a walker or rider";
			if (walker == null)
				/* Add 'e' as walker */
				result = new Stack(rider, e, onFloor, below, lop, doorStatus, fireStatus);
			else {
				if (rider != null)
					throw new IllegalStateException("Trying to set two riders on the same location");
				/* Add 'e' as rider */
				result = new Stack(e, walker, onFloor, below, lop, doorStatus, fireStatus);
			}
			/* Copy content */
			result.seenByPlayer |= seenByPlayer;
			result.setBloodSpatterLevel(bloodSpatter);
			result.setBarrelKind(barrelKind);
			return result;
		}

		/**
		 * @param above
		 * @param rider
		 * @param walker
		 * @param onFloor
		 * @param below
		 * @return A variant of {@code this} where stuff has been added.
		 */
		public IStackedGridElements.Stack add(IGridElement above, IAnimateElement rider,
				IAnimateElement walker, ItemOrTrap onFloor, IAnimateElement below) {
			final IAnimateElement r;
			final IAnimateElement w;
			final ItemOrTrap o;
			final IAnimateElement b;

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

			final IStackedGridElements.Stack result = new Stack(r, w, o, b, lop, doorStatus, fireStatus);
			/* Copy content */
			result.seenByPlayer |= seenByPlayer;
			result.setBloodSpatterLevel(bloodSpatter);
			result.setBarrelKind(barrelKind);
			return result;
		}

		/**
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
		public IStackedGridElements.Stack remove(boolean above, boolean rider, boolean walker,
				boolean onFloor, boolean belowFloor) {
			final IStackedGridElements.Stack result = new Stack(rider ? null : this.rider,
					walker ? null : this.walker, onFloor ? null : this.onFloor,
					belowFloor ? null : this.below, lop, doorStatus, fireStatus);
			/* Copy content */
			result.setBloodSpatterLevel(bloodSpatter);
			result.seenByPlayer |= seenByPlayer;
			result.setBarrelKind(barrelKind);
			return result;
		}

		/**
		 * @param ae
		 *            An element on {@code this}
		 * @param kill
		 *            {@code true} if {@code ae} is being killed.
		 * @return The variant of {@code this}.
		 */
		public IStackedGridElements.Stack remove(IAnimateElement ae, boolean kill) {
			final boolean w = ae == walker;
			final boolean r = ae == rider;
			final boolean canBeEntombed = below == null;

			assert w || r;
			assert !(w && r);

			final IStackedGridElements.Stack result;

			if (w)
				result = remove(false, false, true, false, false);
			else
				result = remove(false, true, false, false, false);

			return (canBeEntombed && kill) ? result.add(null, null, null, null, ae) : result;
		}

		/**
		 * Callback done when an animate element stepped on this cell.
		 */
		public void stepedOn() {
			if (lop != null && lop.kind == StackTerrain.Kind.GRASS
					&& lop.i != StackTerrain.GRASSES.length - 1)
				lop = StackTerrain.GRASSES[lop.i + 1];
		}

		public void setDoorStatus(IDoorStatus ids) {
			assert !ids.isDoor() || barrelKind == null : "Doors and barrels should be exclusive";
			this.doorStatus = ids;
		}

		/**
		 * @return The status door-wise, of this cell.
		 */
		public IDoorStatus getDoorStatus() {
			return doorStatus;
		}

		public void setStackTerrain(StackTerrain st) {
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
		public /* @Nullable */StackTerrain getLiquidOrPlant() {
			return lop;
		}

		@Override
		public TelepathyTrigger telepathyTrigger() {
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
			if (rider != null && rider.triggersTelepathy())
				return TelepathyTrigger.RIDER;
			return null;
		}

		public StackTerrain.Kind getStackTerrainKind() {
			return lop == null ? null : lop.kind;
		}

		/**
		 * @return Whether {@link #getBarrelKind()} returns something non-
		 *         {@code null}.
		 */
		public boolean hasBarrel() {
			return barrelKind != null;
		}

		public /* @Nullable */ BarrelKind getBarrelKind() {
			return barrelKind;
		}

		public void setBarrelKind(BarrelKind bk) {
			assert !doorStatus.isDoor() || bk == null : "Doors and barrels should be exclusive";
			assert bk == null
					|| (walker == null && rider == null) : "Walkers/riders and barrels should be exclusive";
			this.barrelKind = bk;
		}

		@Override
		public char toDraw(IGridConfiguration gc, /* @Nullable */ Item phantom) {
			final Object o = toDraw(phantom);
			if (o == null) {
				if (fireStatus != null)
					/* On fire */
					return Constants.FIRE;
				if (doorStatus.isDoor())
					return Constants.DOOR;
				if (barrelKind != null)
					return Constants.BARREL;
				if (lop == null)
					return gc.getEmpty();
				switch (lop.kind) {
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
			} else if (o instanceof IGridElement) {
				return ((IGridElement) o).getSymbol();
			} else if (o instanceof ItemOrTrap) {
				if (doorStatus.isDoor() && doorStatus.requiresKey())
					return Constants.DOOR;
				if (barrelKind != null)
					return Constants.BARREL;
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

		/** @return Either an IGridElement or an ItemOrTrap */
		public/* @Nullable */Object toDraw(Item phantom) {
			if (rider != null && !IAnimateElement.Util.isHidden(rider))
				return rider;
			else if (walker != null && !IAnimateElement.Util.isHidden(walker))
				return walker;
			else if (onFloor != null && onFloor != phantom)
				return onFloor;
			else
				return null;
		}

		@Override
		public/* @Nullable */IColorProvider getFGColorProvider(/* @Nullable */ Item phantom) {
			if (rider != null && IAnimateElement.Util.isHidden(rider))
				/* A ninja! */
				return rider;
			else if (walker != null && IAnimateElement.Util.isHidden(walker))
				/* A ninja! */
				return walker;

			final Object o = toDraw(phantom);
			if (o == null) {
				if (fireStatus != null)
					return FireColorProvider.INSTANCE;
				IColorProvider normal = null;
				IColorProvider blood = null;
				/* #barrelKind has precedence over #lop */
				if (barrelKind != null)
					normal = BarrelColorProvider.of(barrelKind);
				else if (lop != null)
					normal = lop;
				if (0 < bloodSpatter)
					blood = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
				return IColorProvider.Combination.of(normal, blood);
			} else if (o instanceof IGridElement) {
				final IGridElement ge = (IGridElement) o;
				return ge;
			} else if (o instanceof ItemOrTrap) {
				return barrelKind == null ? (ItemOrTrap) o : BarrelColorProvider.of(barrelKind);
			} else if (o instanceof IColorProvider) {
				return (IColorProvider) o;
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
		public final Kind getKind() {
			return Kind.STACKABLE;
		}

		/* Must be coherent with LevelUtils::acceptsBarrel */
		@Override
		public AllTerrainKind getTerrainKind() {
			if (lop == null) {
				if (doorStatus.isDoor())
					return AllTerrainKind.DOOR;
				else if (barrelKind != null)
					return AllTerrainKind.BARREL;
				else
					return AllTerrainKind.EMPTY;
			} else {
				switch (lop.kind) {
				/*
				 * If there's grass, we can forget it if there's a barrel on
				 * top. In particular, fire doesn't affect grass on a grass cell
				 * with a barrel.
				 */
				case GRASS:
					/*
					 * Those two behave exactly as empty, except for the symbol
					 */
				case GRAVAS:
				case TOMB:
					return barrelKind == null ? AllTerrainKind.EMPTY : AllTerrainKind.BARREL;
				case LAVA:
				case MUD:
					throw Utils.newImplementMeISE();
				case SHALLOW_WATER:
					return AllTerrainKind.SHALLOW_WATER;
				case WATER:
					return AllTerrainKind.WATER;
				}
				throw Utils.newUnmatchedISE(lop.kind);
			}
		}

		protected int getNbElements() {
			int result = 0;
			if (rider != null)
				result++;
			if (walker != null)
				result++;
			if (onFloor != null)
				result++;
			if (below != null)
				result++;
			return result;
		}

		private void setBloodSpatterLevel(int i) {
			bloodSpatter = i;
		}
	}

	/**
	 * @author smelC
	 */
	public final static class Wall extends Skeleton implements IStackedGridElements {

		public final IInanimateElement ge;
		protected/* @Nullable */ITorch torch;

		protected/* @Nullable */Item onRack;

		private static final long serialVersionUID = 2734028008770593149L;

		public Wall(IInanimateElement ge, /* @Nullable */ITorch torch) {
			this.ge = ge;
			this.torch = torch;
			this.onRack = null;
		}

		/**
		 * Changes {@code this}'s symbol to be an arch (if {@code escape} is
		 * {@code false}) or a capital pi.
		 */
		public void setSpecialStair(boolean escape) {
			if (hasItemOnRack())
				throw new IllegalStateException("Rack and arches/escape are incompatible");
			ge.setSpecialStair(escape);
		}

		/**
		 * Changes {@code this}'s symbol to be a stair.
		 */
		public void setStair(boolean upward) {
			if (hasItemOnRack())
				throw new IllegalStateException("Rack and stairs are incompatible");
			ge.setStair(upward);
		}

		public void setTorch(/* @Nullable */ITorch t) {
			torch = t;
		}

		public int getX() {
			return ge.getX();
		}

		public int getY() {
			return ge.getY();
		}

		public boolean hasLitTorch() {
			return torch != null && torch.isLit();
		}

		public boolean hasItemOnRack() {
			return onRack != null;
		}

		public/* @Nullable */Item getItemOnRack() {
			return onRack;
		}

		public void replaceItemOnRack(Item i) {
			onRack = i;
		}

		@Override
		public char toDraw(IGridConfiguration gc, /* @Nullable */ Item phantom) {
			return onRack == null ? ge.getSymbol() : onRack.toDraw();
		}

		@Override
		public/* @Nullable */IColorProvider getFGColorProvider(/* @Nullable */ Item phantom) {
			if (onRack == null || ((onRack != null) && onRack == phantom)) {
				if (hasLitTorch())
					return torch;
				else
					return ge;
			} else
				return onRack;
		}

		@Override
		public/* @Nullable */IGuardable getGuardable() {
			return ge.toIGuardable();
		}

		@Override
		public Collection<IGridElement> getAllGridElements() {
			if (ge == null)
				return Collections.emptyList();
			else {
				final List<IGridElement> result = new ArrayList<IGridElement>(1);
				result.add(ge);
				return result;
			}
		}

		@Override
		public final boolean canPutWalker(boolean waterborn, boolean engraved) {
			return false;
		}

		@Override
		public void increaseBloodSpatter() {
			ge.increaseBloodSpatter();
		}

		/**
		 * @param map
		 * @param config
		 *            How to interpret {@code map}'s symbols.
		 * @param rmss
		 * @return Whether {@code this} is adjacent to a cell whose type is in
		 *         {@code rmss}.
		 */
		public final boolean isAdjacentTo(char[][] map, IGridConfiguration config,
				EnumSet<RawMapSymbol> rmss) {
			final int x = getX();
			final int y = getY();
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
		public AllTerrainKind getTerrainKind() {
			switch (ge.getInanimateKind()) {
			case ALTAR:
				return AllTerrainKind.ALTAR;
			case CHEST:
				return AllTerrainKind.CHEST;
			case ESCAPE:
			case STAIR_DOWN:
				return AllTerrainKind.STAIR_DOWN;
			case FORGE:
				return AllTerrainKind.FORGE;
			case ARCH:
			case STAIR_UP:
				return AllTerrainKind.STAIR_UP;
			case VANILLA:
				return AllTerrainKind.WALL;
			}
			throw Utils.newUnmatchedISE(ge.getInanimateKind());
		}

		@Override
		public /* @Nullable */ StackTerrain getLiquidOrPlant() {
			return null;
		}

		@Override
		public TelepathyTrigger telepathyTrigger() {
			if (onRack != null) {
				final IRunics runics = onRack.getRunics();
				if (runics != null && !runics.isEmpty())
					return TelepathyTrigger.RUNIC;
			}

			final AltarOrChestOrForge acf = ge.getACF();
			if (acf == null)
				return null;

			switch (acf.getACFKind()) {
			case ALTAR:
			case FORGE:
				return null;
			case CHEST:
				final ChestState cs = (ChestState) acf;
				if (cs != null && cs.item != null) {
					final IRunics runics = cs.item.getRunics();
					if (runics != null && !runics.isEmpty())
						return TelepathyTrigger.RUNIC;
				}
				return null;
			}
			throw Utils.newUnmatchedISE(acf.getACFKind());
		}

		@Override
		public final Kind getKind() {
			return Kind.WALL;
		}

		protected boolean isVanilla() {
			if (torch != null)
				return false;
			if (onRack != null)
				return false;
			if (seenByPlayer)
				return false;
			switch (ge.getInanimateKind()) {
			case ALTAR:
			case ARCH:
			case CHEST:
			case ESCAPE:
			case FORGE:
			case STAIR_DOWN:
			case STAIR_UP:
				return false;
			case VANILLA:
				return true;
			}
			throw Utils.newUnmatchedISE(ge.getInanimateKind());
		}

		@SuppressWarnings("unused")
		@GwtIncompatible
		private Object readResolve() throws ObjectStreamException {
			return isVanilla() ? null : this;
		}

	}

}
