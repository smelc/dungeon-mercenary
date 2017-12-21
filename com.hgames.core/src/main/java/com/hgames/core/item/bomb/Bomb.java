package com.hgames.core.item.bomb;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttacker;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.team.Team;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Bomb extends Item, DistanceItem, BombOrBarrel, IAttacker {

	/**
	 * <b>Should only be called on freshly {@link #deepClone() deepcloned}
	 * objects</b>.
	 * 
	 * @param where
	 * @param throw_
	 *            Whether the bomb is being thrown.
	 */
	public void activate(Coord where, boolean throw_);

	@Override
	public Bomb deepClone();

	/**
	 * @author smelC
	 */
	public static enum BombKind {
		DYNAMITE, PARALYSIS, POISON;

		public int getDelay() {
			return 5;
		}

		/**
		 * @return The runic kind corresponding to {@code this}.
		 * @throws IllegalStateException
		 *             If {@code this} has no corresponding runic kind.
		 */
		public RunicKind getRunicKind() {
			switch (this) {
			case DYNAMITE:
				throw new IllegalStateException(
						"The " + this + " bomb has no corresponding " + RunicKind.class.getSimpleName());
			case PARALYSIS:
				return RunicKind.PARALYSIS;
			case POISON:
				return RunicKind.POISON;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The temporary effect kind corresponding to {@code this}.
		 * @throws IllegalStateException
		 *             If {@code this} has no corresponding temporary effect kind.
		 */
		public EffectKind getTemporaryEffectKind() {
			switch (this) {
			case DYNAMITE:
				throw new IllegalStateException(
						"The " + this + " bomb has no corresponding " + EffectKind.class.getSimpleName());
			case PARALYSIS:
				return EffectKind.PARALYSIS;
			case POISON:
				return EffectKind.POISONED;
			}
			throw Utils.newUnmatchedISE(this);
		}

		public int getEffectDuration() {
			switch (this) {
			case DYNAMITE:
				throw new IllegalStateException("The " + this + " bomb has no effect duration");
			case PARALYSIS:
				return 5;
			case POISON:
				return 10;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The corresponding bomb kind, or {@code null} if none.
		 */
		public /* @Nullable */ BarrelKind toBarrelKind() {
			switch (this) {
			case DYNAMITE:
				return BarrelKind.DYNAMITE;
			case PARALYSIS:
				return BarrelKind.PARALYSIS;
			case POISON:
				return BarrelKind.POISON;
			}
			throw Utils.newUnmatchedISE(this);
		}

	}

	/**
	 * @author smelC
	 */
	public static enum BombActionKind implements ItemAction {
		/* This order is the one of the corresponding buttons */
		ACTIVATE, THROW, DROP;

		@Override
		public boolean forbiddenWhenDead() {
			switch (this) {
			case ACTIVATE:
			case DROP:
			case THROW:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public final static class Impl extends Item.Skeleton implements Bomb {

		protected final BombKind bk;
		protected /* @Nullable */ Coord plantPosition;
		protected int remaining;

		private static final long serialVersionUID = 9068999499200759558L;

		public Impl(BombKind bk, /* @Nullable */ Coord plantPosition) {
			this.bk = bk;
			this.plantPosition = plantPosition;
		}

		public static Bomb unplantedBomb(BombKind bk) {
			return new Bomb.Impl(bk, null);
		}

		@Override
		public final char toDraw() {
			if (isActivated())
				return String.valueOf(remaining).charAt(0);
			else
				return Constants.BOMB;
		}

		@Override
		public final void activate(Coord plantPositionToSet, boolean throw_) {
			this.plantPosition = plantPositionToSet;
			this.remaining = throw_ ? 0 : bk.getDelay();
		}

		@Override
		public Bomb deepClone() {
			return new Impl(bk, plantPosition);
		}

		@Override
		public final boolean isActivated() {
			return plantPosition != null;
		}

		@Override
		public final void tick() {
			assert isActivated() && 0 < remaining;
			remaining -= 1;
		}

		@Override
		public final Coord getPlantPosition() {
			return plantPosition;
		}

		@Override
		public final int getX() {
			if (plantPosition == null) {
				Global.errLog(Tags.GAME, "Requesting the x-position of an unplanted bomb");
				return 0;
			} else
				return getPlantPosition().x;
		}

		@Override
		public final int getY() {
			if (plantPosition == null) {
				Global.errLog(Tags.GAME, "Requesting the y-position of an unplanted bomb");
				return 0;
			} else
				return getPlantPosition().y;
		}

		@Override
		public final Coord toCoord() {
			return getPlantPosition();
		}

		@Override
		public boolean setX(int x) {
			if (plantPosition == null) {
				return false;
			} else {
				Global.infoLog(Tags.GAME, "Changing the position of a planted bomb");
				plantPosition = Coord.get(x, plantPosition.y);
				return true;
			}
		}

		@Override
		public boolean setY(int y) {
			if (plantPosition == null) {
				return false;
			} else {
				Global.infoLog(Tags.GAME, "Changing the position of a planted bomb");
				plantPosition = Coord.get(plantPosition.x, y);
				return true;
			}
		}

		@Override
		public boolean setCoord(Coord c) {
			if (plantPosition == null) {
				return false;
			} else {
				Global.infoLog(Tags.GAME, "Changing the position of a planted bomb");
				plantPosition = c;
				return true;
			}
		}

		@Override
		public boolean ensureCoord(int ensuredX, int ensuredY) {
			if (plantPosition == null)
				return false;
			else {
				final boolean result = getX() == ensuredX && getY() == ensuredY;
				setX(ensuredX);
				setY(ensuredY);
				return result;
			}
		}

		@Override
		public Team getTeam() {
			return null;
		}

		@Override
		// (FGCK)
		public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
			return IFGColorProvider.FGColorProviderKind.BOMB;
		}

		@Override
		public final int getRemaining() {
			return remaining;
		}

		@Override
		public final boolean eligibleToReceiveRunics() {
			return false;
		}

		@Override
		public final boolean eligibleToReceiveRune(RunicKind rk) {
			return false;
		}

		@Override
		public final ItemKind getItemKind() {
			return ItemKind.BOMB;
		}

		@Override
		public final ToDistanceItemKind getDistanceItemKind() {
			return ToDistanceItemKind.BOMB;
		}

		@Override
		public final boolean isMetallic() {
			return false;
		}

		@Override
		public boolean canRust() {
			return false;
		}

		@Override
		public final IRunics getRunics() {
			return null;
		}

		@Override
		public final BombKind getBombKind() {
			return bk;
		}

		@Override
		public final AttackerKind getAttackerKind() {
			return AttackerKind.BOMB;
		}

		@Override
		public final boolean isBombOrIsBarrel() {
			return true;
		}

		@Override
		public boolean shouldAutoPick() {
			return !isActivated();
		}

		@Override
		public String toString() {
			return bk.toString();
		}
	}

}
