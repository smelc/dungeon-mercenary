package com.hgames.core.gridelement;

import java.io.ObjectStreamException;
import java.io.Serializable;
import java.util.EnumSet;

import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.ItemOrTrap;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.ChasmColorProvider;
import com.hgames.core.color.FireColorProvider;
import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.fiddle.Fiddled;
import com.hgames.core.gridelement.fiddle.FiddledKind;
import com.hgames.core.gridelement.floor.AnimateOrItemOrTrap;
import com.hgames.core.gridelement.floor.AnimateOrItemOrTrap.AITKind;
import com.hgames.core.gridelement.floor.BarrelOnFloor;
import com.hgames.core.gridelement.floor.FireStatus;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.IFloorFeature;
import com.hgames.core.gridelement.floor.IFloorFeature.FloorFeatureKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.specialroom.poisonous.PoisonousAreaKind;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonSymbol;

import squidpony.annotation.GwtIncompatible;

/**
 * @author smelC
 */
public interface IMapCell extends com.hgames.rhogue.grid.IMapCell, Serializable {

	/**
	 * @param initial
	 *            Whether this is initial placement. In this case conditions are
	 *            tougher (cannot place a non flying monster on a chasm for
	 *            example).
	 * @param movek
	 *            The animate's move kind
	 * @param engraved
	 *            Whether the animate is going to be put "below"
	 * @return Whether this cell is eligible to receive an {@link IAnimate}. If
	 *         {@code true}, guarantees this isn't a wall (among other things, see
	 *         implem).
	 */
	// TODO CH Add a 'checkSafety' argument
	public boolean canPutAnimate(boolean initial, MoverKind movek, boolean engraved);

	/**
	 * @return The element from which the foreground color must be drawn. Changes
	 *         for cells that can host something (floor and chasms).
	 */
	public/* @Nullable */IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc);

	public/* @Nullable */IGuardable getGuardable();

	// FIXME CH. Rename me to getTerrain and move me to Floor
	public FloorTerrain getLiquidOrPlant();

	public MapCellKind getMapCellKind();

	/** A blood spatter is in-between 0 (inclusive) and 10 (inclusive). */
	public void increaseBloodSpatter();

	/**
	 * Remember that implementations do not need to push the fog of war, the caller
	 * will do it. In addition, remember that the last tile pushed is used for the
	 * status panel.
	 * 
	 * @param stack
	 *            Where to put the tiles
	 * @param cdc
	 */
	public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc);

	/**
	 * Records that this cell has been seen by players.
	 * 
	 * @return Whether the cell was visible before hand.
	 */
	public boolean recordSeenByPlayer();

	/**
	 * @return Why this element triggers telepathy, if it does. This method returns
	 *         BELOW in priority, if there are multiple causes.
	 */
	public /* @Nullable */ TelepathyTrigger telepathyTrigger();

	/**
	 * @return The character to draw for this stack.
	 */
	public char toDraw(CellDrawingConfiguration cdc);

	public DungeonSymbol toRawMapSymbol();

	/**
	 * @author smelC
	 */
	public static enum AllTerrainKind {
		/** Guarantees that this is a {@link Wall} */
		ALTAR,
		/** Guarantees that this is a {@link Floor} */
		BARREL,
		/** Guarantees that this is a {@link Chasm} */
		CHASM,
		/** Guarantees that this is a {@link Wall} */
		CHEST,
		/** Guarantees that this is a {@link Floor} */
		DOOR,
		/** Guarantees that this is a {@link Floor} */
		EMPTY,
		/** Guarantees that this is a {@link Wall} */
		FORGE,
		/** Guarantees that this is a {@link Floor} */
		GRASS,
		/** Guarantees that this is a {@link Floor} */
		SHALLOW_WATER,
		/** Guarantees that this is a {@link Wall} */
		STAIR_DOWN,
		/** Guarantees that this is a {@link Wall} */
		STAIR_UP,
		/** Guarantees that this is a {@link Wall} */
		WALL,
		/** Guarantees that this is a {@link Floor} */
		WATER;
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
		public void addWalker(IAnimate walker_) {
			if (this.walker != null && walker_ != null) {
				Global.errLog(Tags.GAME,
						"Adding an animate element to a chasm cell that already has one. Ignoring the new one.");
				assert false;
			} else
				this.walker = walker_;
		}

		@Override
		public boolean canPutAnimate(boolean initial, MoverKind movek, boolean engraved) {
			if (engraved)
				return false;
			if (initial) {
				switch (movek) {
				case WALKER:
				case WATERBORN:
					return false;
				case FLYER:
					break;
				}
			}
			return walker == null;
		}

		@Override
		public IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
			return walker == null || cdc.ignoreWalker ? ChasmColorProvider.INSTANCE : walker;
		}

		@Override
		public IGuardable getGuardable() {
			return null;
		}

		@Override
		public FloorTerrain getLiquidOrPlant() {
			return null;
		}

		@Override
		public IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.CHASM;
		}

		@Override
		public final ItemOrTrap getOnFloor() {
			return null;
		}

		@Override
		public void increaseBloodSpatter() {
			/* Nothing to do */
		}

		@Override
		public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
			stack.push(Tile.CHASM);
			if (walker != null && !cdc.getFogOfWar() && !cdc.ignoresWalker())
				stack.pushAnimate(walker);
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
		public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
			return walker == null ? null : TelepathyTrigger.WALKER;
		}

		@Override
		public char toDraw(CellDrawingConfiguration cdc) {
			if (!cdc.ignoreWalker && walker != null && !Animates.isHidden(walker))
				return walker.getSymbol();
			else
				return Constants.CHASM;
		}

		@Override
		public DungeonSymbol toRawMapSymbol() {
			return DungeonSymbol.CHASM;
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

		public abstract void addWalker(IAnimate srcWalker);

		public boolean containsVisibleEnemyOf(Team t) {
			if (walker == null)
				return false;
			return !walker.getTeam().equals(t);
		}

		/**
		 * @return The element on the floor, if any. For example traps and walls are
		 *         there.
		 */
		public abstract /* @Nullable */ItemOrTrap getOnFloor();

		public final IAnimate getWalker() {
			return walker;
		}

		public final boolean hasWalker() {
			return walker != null;
		}

		/**
		 * @param ae
		 *            An element on {@code this}
		 * @param kill
		 *            {@code true} if {@code ae} is being killed.
		 */
		public abstract void remove(IAnimate ae, boolean kill);

		public abstract void removeWalker();

	}

	/**
	 * @author smelC
	 */
	public final class Floor extends ChasmOrFloor implements IMapCell {

		protected short bloodSpatter = 0;
		/** The tainting's index or 0 for none */
		protected short tainting = 0;

		/** A decal put after the floor but below all the rest (below items, monsters) */
		public /*@Nullable*/ Tile decal;

		protected /* @Nullable */IAnimate buried;

		protected /* @Nullable */ IFloorFeature feature;
		protected /* @Nullable */ FireStatus fireStatus;
		protected /* @Nullable */ItemOrTrap onFloor;

		protected /* @Nullable */ PoisonousAreaKind passiveTrap;

		private transient short grassNeighborsBits = -1;

		private /* @Nullable */FloorTerrain lop;

		private static final long serialVersionUID = 1000071855593756546L;

		/**
		 * A feature less, terrain less floor cell.
		 */
		public Floor(short tainting) {
			this(tainting, null, null, null, null, null, null);
		}

		/**
		 * An instance with some liquid, that hasn't been seen by any team, and isn't a
		 * door.
		 */
		public Floor(short tainting, FloorTerrain lop) {
			this(tainting, null, null, null, lop, null, null);
		}

		public Floor(short tainting, /* @Nullable */ IFloorFeature feature) {
			this(tainting, null, null, null, null, feature, null);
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
		private Floor(short tainting, /* @Nullable */IAnimate walking, /* @Nullable */ ItemOrTrap onFloor,
				/* @Nullable */IAnimate below, /* @Nullable */FloorTerrain lop, /* @Nullable */ IFloorFeature feature,
				/* @Nullable */ FireStatus fs) {
			super(walking);
			this.tainting = tainting;
			this.feature = feature;
			this.fireStatus = fs;

			this.onFloor = onFloor;
			this.buried = below;

			this.lop = lop;
		}

		public void add(IAnimate walkerToAdd, ItemOrTrap onFloorToAdd, IAnimate below) {
			if (walkerToAdd != null) {
				if (this.walker == null)
					this.walker = walkerToAdd;
				else
					Global.errLog(Tags.GAME, "Cannot place two walkers on a single location. Ignoring new one");
			}

			if (onFloorToAdd != null) {
				if (this.onFloor == null)
					this.onFloor = onFloorToAdd;
				else
					Global.errLog(Tags.GAME, "Cannot place two item/traps on a single location. Ignoring new one");
			}

			if (below != null) {
				if (this.buried == null)
					this.buried = below;
				else
					Global.errLog(Tags.GAME,
							"Cannot place two animates on a single location's 'below' area. Ignoring new one");
			}
		}

		public void addAttributes(EnumSet<FloorAttribute> s) {
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (hasAttribute(fa))
					s.add(fa);
			}
		}

		@Override
		public void addWalker(IAnimate walkerToAdd) {
			add(walkerToAdd, null, null);
		}

		@Override
		public boolean canPutAnimate(boolean initial, MoverKind movek, boolean engraved) {
			if (engraved) {
				if (getBuried() != null)
					/* A corpse already */
					return false;
			} else {
				if (getWalker() != null)
					return false;
			}

			for (FloorAttribute fa : FloorAttribute.values()) {
				if (hasAttribute(fa)) {
					switch (fa) {
					case DOOR:
					case PASSIVE_TRAP:
					case TRAP:
						if (initial)
							return false;
						continue;
					case BARREL:
						return false;
					case ITEM:
					case ON_FIRE:
						continue;
					}
					throw Utils.newUnmatchedISE(fa);
				}
			}

			return lop == null || movek.canBeOn(lop.kind, initial, false);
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

		/**
		 * @return The element below the floor, if any. For example if a creature is
		 *         buried on this cell, this method returns something.
		 */
		public/* @Nullable */IAnimate getBuried() {
			return buried;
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

		@Override
		public/* @Nullable */IFGColorProvider getFGColorProvider(CellDrawingConfiguration cdc) {
			final AnimateOrItemOrTrap o = getAnimateOrItemOrTrapToDraw(cdc, true);

			if (o == null) {
				if (fireStatus != null)
					return FireColorProvider.INSTANCE;
				/* #barrelKind has precedence over #lop */
				if (feature != null)
					return feature;
				IFGColorProvider normal = null;
				IBloodSpatterColorProvider blood = null;
				if (passiveTrap != null)
					/* #passiveTrap has precedence over #lop */
					normal = passiveTrap;
				else if (lop != null)
					normal = lop;
				if (0 < bloodSpatter)
					blood = IBloodSpatterColorProvider.Members.LEVELS[bloodSpatter];
				if (blood == null)
					return normal;
				else {
					blood.setSource(normal == null ? null : normal.getFGColorProviderKind(), normal);
					return blood;
				}
			} else {
				switch (o.getAITKind()) {
				case ANIMATE:
					return (IAnimate) o;
				case ITEM:
				case TRAP:
					return feature == null ? (ItemOrTrap) o : feature;
				}
				throw Utils.newUnmatchedISE(o.getAITKind());
			}
		}

		public int getGrassNeighborsBits() {
			return grassNeighborsBits;
		}

		@Override
		public/* @Nullable */IGuardable getGuardable() {
			return buried == null ? null : /* a corpse */ buried.toIGuardable();
		}

		@Override
		public /* @Nullable */FloorTerrain getLiquidOrPlant() {
			return lop;
		}

		@Override
		public final IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.FLOOR;
		}

		/**
		 * If you want to check everything that's on the floor, better call
		 * {@link #hasAttribute(FloorAttribute)}.
		 * 
		 * @return The element on the floor, if any. For example traps and walls are
		 *         there.
		 */
		@Override
		public/* @Nullable */ItemOrTrap getOnFloor() {
			return onFloor;
		}

		public boolean hasAnyAttribute() {
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (hasAttribute(fa))
					return true;
			}
			return false;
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
				return onFloor != null && onFloor.getAITKind() == AITKind.ITEM;
			case ON_FIRE:
				return fireStatus != null;
			case PASSIVE_TRAP:
				return passiveTrap != null;
			case TRAP:
				return onFloor != null && onFloor.getAITKind() == AITKind.TRAP;
			}
			throw Utils.newUnmatchedISE(attr);
		}

		public boolean hasKeyForLockedDoor(/* @Nullable */ IInventory inventory) {
			final IDoor door = getDoor();
			return door != null && door.openedBy(inventory);
		}

		public boolean hasLiquidOrPlant() {
			return lop != null;
		}

		@Override
		public final void increaseBloodSpatter() {
			bloodSpatter = increaseBloodSpatter0(bloodSpatter);
		}

		public final boolean isSafe() {
			if (lop != null && !lop.kind.isSafe())
				return false;
			if (onFloor != null && onFloor.isTrap())
				return false;
			if (fireStatus != null)
				return false;
			return true;
		}

		@Override
		public void pushTiles(ITileMachine stack, IPixelsDrawingConfiguration cdc) {
			final Tile base = Tile.FLOOR;
			stack.push(0 == tainting ? base : base.taint((short) (tainting - 1)));
			if (decal != null)
				stack.push(decal);
			if (lop != null) {
				switch (lop.kind) {
				case GRASS:
					stack.pushGrassNeighbors(grassNeighborsBits);
					break;
				case BENCH:
				case CHASM_NEIGHBOR:
				case DEEP_WATER:
				case GRAVAS:
				case HIGH_GRASS:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					lop.pushTiles(stack);
					break;
				}
			}
			stack.pushBloodSpatter(bloodSpatter, cdc.getBloodSpatterLevel());
			if (onFloor != null) {
				if (onFloor.isItem())
					stack.pushItem((Item) onFloor);
				else
					throw Utils.newImplementMeISE();
			}
			if (feature != null) {
				switch (feature.getFloorFeatureKind()) {
				case BARREL:
					stack.pushBarrel(((BarrelOnFloor) feature).getBarrelKind());
					break;
				case DOOR:
					stack.pushDoor((IDoor) feature);
					break;
				}
			}
			if (walker != null && !cdc.getFogOfWar() && !cdc.ignoresWalker() && !cdc.getFogOfWar())
				stack.pushAnimate(walker);
		}

		/**
		 * @param delWalker
		 *            Whether to remove {@link #getWalker()}.
		 * @param delOnFloor
		 *            Whether to remove {@link #getOnFloor()}.
		 * @param belowFloor
		 *            Whether to remove {@link #getBuried()}.
		 */
		public void remove(boolean delWalker, boolean delOnFloor, boolean belowFloor) {
			if (delWalker)
				this.walker = null;
			if (delOnFloor)
				this.onFloor = null;
			if (belowFloor)
				this.buried = null;
		}

		@Override
		public void remove(IAnimate ae, boolean kill) {
			final boolean present = ae == walker;
			assert present || (kill && ae.isDead());
			final boolean canBeEntombed = buried == null;

			remove(true, false, false);

			// lhs: monsters animated purely by magic do not leave a corpse
			// Note that this means that raised skeletons cannot be raised after being
			// killed
			if (canBeEntombed && present && kill && !ae.getMonsterKind().isAnimatedPurelyByMagic())
				add(null, null, ae);
		}

		public void removeBarrel() {
			this.feature = null;
		}

		public void removeDoor() {
			this.feature = null;
		}

		public void removeItem() {
			this.onFloor = null;
		}

		public boolean removeStackTerrain(EnumSet<FloorTerrain.Kind> toRemove) {
			if (this.lop == null)
				return false;
			if (this.lop.kind == null)
				return false;
			if (!toRemove.contains(this.lop.kind))
				return false;
			setStackTerrain(null);
			return true;
		}

		@Override
		public void removeWalker() {
			remove(true, false, false);
		}

		public void setBarrelKind(/* @Nullable */ BarrelKind bk) {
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

		public void setGrassNeighborsBits(short value) {
			assert 0 <= value;
			this.grassNeighborsBits = value;
		}

		public void setPassivePoison(/* @Nullable */ PoisonousAreaKind pak) {
			passiveTrap = pak;
		}

		public void setStackTerrain(/* @Nullable */ FloorTerrain st) {
			this.lop = st;
		}

		@Override
		public /* @Nullable */ TelepathyTrigger telepathyTrigger() {
			if (buried != null && buried.triggersTelepathy())
				return TelepathyTrigger.BELOW;
			if (walker != null && walker.triggersTelepathy())
				return TelepathyTrigger.WALKER;
			if (onFloor != null && onFloor.getAITKind() == AITKind.ITEM) {
				final Item i = (Item) onFloor;
				final IRunics runics = i.getRunics();
				if (runics != null && !runics.isEmpty())
					return TelepathyTrigger.RUNIC;
			}
			return null;
		}

		@Override
		public char toDraw(CellDrawingConfiguration cdc) {
			final AnimateOrItemOrTrap o = getAnimateOrItemOrTrapToDraw(cdc, false);

			if (o == null) {
				if (fireStatus != null)
					/* On fire */
					return Constants.FIRE;
				if (feature != null)
					return toDrawFeature();
				if (lop == null)
					return cdc.config.getEmpty();
				else {
					switch (lop.kind) {
					case BENCH:
						return Constants.BENCH;
					case CHASM_NEIGHBOR:
						return cdc.config.getEmpty();
					case GRAVAS:
						return cdc.config.getGravas();
					case GRASS:
						return cdc.config.getGrass();
					case HIGH_GRASS:
						return cdc.config.getHighGrass();
					case DEEP_WATER:
						return cdc.config.getWater();
					case TOMB:
						return Constants.TOMB;
					case SHALLOW_WATER:
						return cdc.config.getShallowWater();
					case LAVA:
					case MUD:
						throw Utils.newImplementMeISE();
					}
					throw Utils.newUnmatchedISE(lop.kind);
				}
			} else {
				switch (o.getAITKind()) {
				case ANIMATE:
					final IAnimate animate = (IAnimate) o;
					if (animate == walker)
						return animate.getSymbol();
					else {
						assert animate == buried;
						return Constants.CORPSE;
					}
				case ITEM:
				case TRAP:
					if (feature != null)
						return toDrawFeature();
					final ItemOrTrap iot = (ItemOrTrap) o;
					if (iot.getAITKind() == AITKind.ITEM) {
						final Item i = (Item) iot;
						return i.toDraw();
					} else
						throw Utils.newImplementMeISE();
				}
				throw Utils.newUnmatchedISE(o.getAITKind());
			}
		}

		@Override
		public DungeonSymbol toRawMapSymbol() {
			if (hasAttribute(FloorAttribute.DOOR))
				return DungeonSymbol.DOOR;
			if (lop != null) {
				switch (lop.kind) {
				case DEEP_WATER:
					return DungeonSymbol.DEEP_WATER;
				case SHALLOW_WATER:
					return DungeonSymbol.SHALLOW_WATER;
				case GRASS:
					return DungeonSymbol.GRASS;
				case HIGH_GRASS:
					return DungeonSymbol.HIGH_GRASS;
				case LAVA:
				case MUD:
				case TOMB:
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRAVAS:
					break;
				}
			}
			return DungeonSymbol.FLOOR;
		}

		public void turnFire(boolean onOrOff) {
			if (onOrOff) {
				if (fireStatus == null)
					fireStatus = new FireStatus();
				/* else on fire already */
			} else
				fireStatus = null;
		}

		protected int getNbElements() {
			int result = 0;
			if (walker != null)
				result++;
			if (onFloor != null)
				result++;
			if (buried != null)
				result++;
			return result;
		}

		/**
		 * @param color
		 *            Whether the result is used for the color.
		 */
		private AnimateOrItemOrTrap getAnimateOrItemOrTrapToDraw(CellDrawingConfiguration cdc, boolean color) {
			if (walker != null && !cdc.ignoreWalker && (!Animates.isHidden(walker) || color))
				return walker;
			else if (onFloor != null && onFloor != cdc.phantom)
				return onFloor;
			else if (cdc.showBurieds && buried != null)
				return buried;
			else
				return null;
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

		/*
		 * If this enum is extended, all callers of 'hasAnyAttribute' should be checked.
		 */
		public static enum FloorAttribute {
			BARREL, /*
					 * Don't change the order, we rely on Barrel being before Item (see FA-ORDER).
					 */
			DOOR, ITEM, ON_FIRE, PASSIVE_TRAP, TRAP
		}

	}

	/**
	 * @author smelC
	 */
	public static enum MapCellKind {
		CHASM, FLOOR, WALL;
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
		public final boolean recordSeenByPlayer() {
			final boolean result = this.seenByPlayer;
			this.seenByPlayer |= true;
			return result;
		}

		@Override
		public final boolean seenByPlayer() {
			return seenByPlayer;
		}

		protected final short increaseBloodSpatter0(short spatter) {
			return spatter < 10 ? ((short) (spatter + 1)) : spatter;
		}
	}

	/**
	 * @author smelC
	 */
	public static enum TelepathyTrigger {
		BELOW, RUNIC, WALKER,
	}

	/**
	 * @author smelC
	 */
	public static abstract class Wall extends Skeleton
			implements IMapCell, Fiddled, IFGColorProvider, Serializable, InRightPartElement {

		protected short wallNeighborsBits = -1;

		private static final long serialVersionUID = 2734028008770593149L;

		public static final short WALL_SOUTH = 12;
		public static final short TINY_DUNGEON_FULL = 512;

		@Override
		public final boolean canPutAnimate(boolean initial, MoverKind movek, boolean engraved) {
			return false;
		}

		@Override
		public final FiddledKind getFiddledKind() {
			return FiddledKind.WALL;
		}

		@Override
		public final /* @Nullable */ FloorTerrain getLiquidOrPlant() {
			return null;
		}

		@Override
		public final IMapCell.MapCellKind getMapCellKind() {
			return IMapCell.MapCellKind.WALL;
		}

		/**
		 * @return The symbol with which this element is drawn.
		 */
		public abstract char getSymbol();

		public abstract Wall.WallKind getWallKind();

		public final int getWallNeighborsBits() {
			return wallNeighborsBits;
		}

		public final boolean isAutoTiled() {
			switch (getWallKind()) {
			case ALTAR:
			case BOOKSHELF:
			case CHEST:
			case FORGE:
			case STAIR:
			case STATUE:
				return false;
			case ITEM_ON_RACK:
			case TEXT_NOTE:
			case TORCH:
			case VANILLA:
				return true;
			}
			throw Exceptions.newUnmatchedISE(getWallKind());
		}

		/**
		 * Please do not call this method too much. Prefer dispatching on
		 * {@link #getWallKind()} if you think this decision is deciding something that
		 * may change in the future.
		 */
		public final boolean isVanilla() {
			return getWallKind() == WallKind.VANILLA;
		}

		public final void setWallNeighborsBits(short bits) {
			assert isAutoTiled() || getWallKind() == WallKind.STAIR;
			this.wallNeighborsBits = bits;
		}

		/* Convenience implementation */
		protected boolean canBeOmittedFromSave() {
			return false;
		}

		protected Tile getWallTile() {
			assert isAutoTiled();
			switch (wallNeighborsBits) {
			case 0:
				return Tile.BOULDER;
			case 1:
				return Tile.WALL_BORDER_SOUTH_EAST_WEST;
			case 2:
			case 10:
				return Tile.WALL_BORDER_NORTH_EAST_WEST;
			case 3:
				return Tile.WALL_BORDER_EAST_WEST;
			case 4:
				return Tile.WALL_BORDER_SOUTH_EAST;
			case 6:
				return Tile.WALL_BORDER_NORTH_SOUTHWEST_EAST;
			case 8:
				return Tile.WALL_BORDER_SOUTH_WEST;
			case 13:
			case 29:
			case 207:
				return Tile.WALL_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
			case 9:
			case 41:
				return Tile.WALL_BORDER_SOUTH_NORTHEAST_WEST;
			case WALL_SOUTH:
				return Tile.WALL_BORDER_SOUTH;
			case 5:
			case 21:
				return Tile.WALL_BORDER_SOUTH_NORTHWEST_EAST;
			case 23:
			case 71:
			case 175:
				return Tile.WALL_BORDER_NORTHWEST_SOUTHWEST_EAST;
			case 45:
				return Tile.WALL_BORDER_SOUTH_NORTHEEAST_NORTHWEST;
			case 61:
			case 206:
				return Tile.WALL_BORDER_SOUTH;
			case 70:
				return Tile.WALL_BORDER_NORTH_SOUTHWEST_EAST;
			case 14:
			case 63:
			case 78:
			case 142:
				return Tile.WALL_BORDER_NORTH_SOUTHEAST_SOUTHWEST;
			case 111:
			case 159:
				return Tile.WALL_BORDER_ALL_CARDINALS;
			case 87:
			case 171:
				return Tile.WALL_BORDER_EAST_WEST;
			case 11:
			case 95:
				return Tile.WALL_BORDER_NORTHEAST_SOUTHWEST_WEST;
			case 127:
				return Tile.WALL_BORDER_NORTH_SOUTHEAST_WEST;
			case 138:
				return Tile.WALL_BORDER_NORTH_SOUTHEAST_WEST;
			case 43:
			case 139:
				return Tile.WALL_BORDER_NORTHEAST_SOUTHWEST_WEST;
			case 191:
				return Tile.WALL_BORDER_NORTH_SOUTHWEST_EAST;
			case 223:
				return Tile.WALL_BORDER_SOUTH_NORTHEAST_WEST;
			case 239:
				return Tile.WALL_BORDER_SOUTH_NORTHWEST_EAST;
			/* Tiles that are not visible except when omniscient */
			case 255:
				return Tile.BOULDER;
			case TINY_DUNGEON_FULL:
				return Tile.WALL_0;
			default:
				Global.errLog(Tags.RENDER, "Unexpected value of wall neighbors bits: " + wallNeighborsBits);
				return Tile.BOULDER;
			}
		}

		// FIXME CH Shouldn't this be writeObject ?
		@SuppressWarnings("unused")
		@GwtIncompatible
		private Object readResolve() throws ObjectStreamException {
			return canBeOmittedFromSave() ? null : this;
		}

		/**
		 * @author smelC
		 */
		public static enum WallKind {
			ALTAR, BOOKSHELF, CHEST, FORGE, ITEM_ON_RACK, STAIR, STATUE,
			/** A wall where something is written */
			TEXT_NOTE, TORCH,
			/** A classical wall */
			VANILLA;

			public boolean isAutotiled() {
				switch (this) {
				case ALTAR:
				case BOOKSHELF:
				case CHEST:
				case FORGE:
				case STATUE:
					return false;
				case ITEM_ON_RACK:
				case STAIR:
				case TEXT_NOTE:
				case TORCH:
				case VANILLA:
					return true;
				}
				throw Exceptions.newUnmatchedISE(this);
			}
		}

	}

}
