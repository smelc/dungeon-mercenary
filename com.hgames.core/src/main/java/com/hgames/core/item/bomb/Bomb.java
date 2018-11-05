package com.hgames.core.item.bomb;

import com.hgames.core.Utils;
import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.floor.BombOrBarrel;
import com.hgames.core.gridelement.floor.TrapKind;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.team.Team;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.lib.Exceptions;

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
		// Don't rename members, they are used in i18n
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
			case DYNAMITE:  throw new IllegalStateException("The " + this + " bomb has no effect duration");
			case PARALYSIS: return TrapKind.PARALYSIS.getLevel();
			case POISON:    return TrapKind.POISON.getLevel() + 1;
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
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public boolean forbiddenWhenParalysed() {
			switch (this) {
			case ACTIVATE:
			case DROP:
			case THROW:
				return true;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		@Override
		public CommonMenuAction getCommonMenuAction() {
			switch (this) {
			case DROP:
				return CommonMenuAction.DROP;
			case ACTIVATE:
			case THROW:
				return null;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

	}

	/**
	 * @author smelC
	 */
	public final static class Impl extends Item.SkeletonRunicsLess implements Bomb {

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
		public final Coord toCoord() {
			return getPlantPosition();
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
		public final ItemKind getItemKind() {
			return ItemKind.BOMB;
		}

		@Override
		public final ToDistanceItemKind getDistanceItemKind() {
			return ToDistanceItemKind.BOMB;
		}

		@Override
		public final boolean equipable() {
			return false;
		}

		@Override
		public final boolean isMetallic() {
			return false;
		}

		@Override
		public boolean canBurn() {
			return false;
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
