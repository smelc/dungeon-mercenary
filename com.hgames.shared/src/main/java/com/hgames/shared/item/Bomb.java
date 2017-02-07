package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IFGColorProvider;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.floor.BombOrBarrel;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.BarrelKind;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.team.Team;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Bomb extends Item, ThrowableOrSpellItem, BombOrBarrel, IAttacker {

	/**
	 * <b>Should only be called on freshly {@link #deepClone() deepcloned}
	 * objects</b>.
	 * 
	 * @param where
	 * @param throw_
	 *            Whether the bomb is being thrown.
	 */
	public void activate(Coord where, boolean throw_);

	public Bomb deepClone();

	/**
	 * @author smelC
	 */
	public static enum BombKind {
		DYNAMITE, PARALYSIS, POISON;

		public boolean isMetallic() {
			return false;
		}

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
		 *             If {@code this} has no corresponding temporary effect
		 *             kind.
		 */
		public TemporaryEffectKind getTemporaryEffectKind() {
			switch (this) {
			case DYNAMITE:
				throw new IllegalStateException("The " + this + " bomb has no corresponding "
						+ TemporaryEffectKind.class.getSimpleName());
			case PARALYSIS:
				return TemporaryEffectKind.PARALYSIS;
			case POISON:
				return TemporaryEffectKind.POISON;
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
	public static enum BombActionKind {
		/* This order is the one of the corresponding buttons */
		ACTIVATE, THROW, DROP;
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
		public final void activate(Coord plantPosition, boolean throw_) {
			this.plantPosition = plantPosition;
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
			return getPlantPosition().x;
		}

		@Override
		public final int getY() {
			return getPlantPosition().y;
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
		public final <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
				int count) {
			final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
			buf.append(toDraw(), cc.toIColor(cc.getFGColor(this)));
			buf.append(" ", null);
			buf.append(msg.xBombsOf(count, getBombKind()), null);
			return buf;
		}

		@Override
		public final ItemKind getItemKind() {
			return ItemKind.BOMB;
		}

		@Override
		public final ToSIKind getThrowableItemKind() {
			return ToSIKind.BOMB;
		}

		@Override
		public final boolean isMetallic() {
			return bk.isMetallic();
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
