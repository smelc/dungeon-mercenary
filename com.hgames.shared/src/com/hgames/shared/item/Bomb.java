package com.hgames.shared.item;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.team.ITeam;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface Bomb extends Item, IAttacker {

	public void activate(Coord where);

	public boolean isActivated();

	public Coord getPlantPosition();

	public int getRemaining();

	public void tick();

	public BombKind getBombKind();

	/**
	 * @author smelC
	 */
	public static enum BombKind {
		DYNAMITE, ICE;

		public boolean isMetallic() {
			return false;
		}

		public int getDelay() {
			return 5;
		}
	}

	/**
	 * @author smelC
	 */
	public static enum BombActionKind {
		/* This order is the one of the corresponding buttons */
		ACTIVATE, DROP;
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
				return (char) remaining;
			else
				return Constants.BOMB;
		}

		@Override
		public final void activate(Coord plantPosition) {
			this.plantPosition = plantPosition;
			this.remaining = bk.getDelay();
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
		public ITeam getTeam() {
			return null;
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
		public final Item addRunics(IRunics runics) {
			return this;
		}

		@Override
		public final <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg) {
			final IColoredString<IColor> result = new IColoredString.Impl<IColor>();
			result.append(toDraw(), cc.toIColor(cc.getColor(this)));
			result.append(" ", null);
			result.append(Utils.capitalizeFirst(msg.someBombKind(bk)), null);
			return result;
		}

		@Override
		public final ItemKind getItemKind() {
			return ItemKind.BOMB;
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
		public boolean shouldAutoPick() {
			return !isActivated();
		}

		@Override
		public String toString() {
			return bk.toString();
		}
	}

}
