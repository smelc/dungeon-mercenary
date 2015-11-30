package com.hgames.shared.item;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 */
public interface IArmor extends Item {

	/**
	 * @return The number of runics on this armor. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

	/**
	 * @return The defense that this armor provides. This includes the effect of
	 *         the vanilla runic.
	 */
	public int getDefense();

	public Kind getArmorKind();

	/**
	 * @author Clément Hurlin
	 */
	public static enum Kind {
		LEATHER, PLATE, SCALE_MAIL;

		/**
		 * @return The defense that this kind of armor provides.
		 */
		public int getDefense() {
			switch (this) {
			/* FIXME CH */
			case LEATHER:
				return 2;
			case PLATE:
				return 9;
			case SCALE_MAIL:
				return 7;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * The default implementation of {@link IArmor}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl extends Item.Skeleton implements IArmor {

		protected final IArmor.Kind ak;
		protected final @Nullable IRunics runics;

		private static final long serialVersionUID = 8889054894741181685L;

		/**
		 * @param ak
		 *            The kind of this armor.
		 * @param runics
		 */
		public Impl(IArmor.Kind ak, @Nullable IRunics runics) {
			if (ak == null)
				throw new NullPointerException("Armor kind should not be null");
			this.ak = ak;
			this.runics = runics;
		}

		@Override
		public boolean eligibleToReceiveRunics() {
			return true;
		}

		@Override
		public IArmor addRunics(IRunics others) {
			if (this.runics == null)
				return new Impl(ak, others);
			else
				return new Impl(ak, runics.addRunics(others));
		}

		@Override
		public int nbRunics() {
			return runics == null ? 0 : Utils.size(runics.getNonVanillaRunics());
		}

		@Override
		public @Nullable IRunics getRunics() {
			return runics;
		}

		@Override
		public int getDefense() {
			int base = ak.getDefense();
			if (runics != null) {
				final IRunic vanillaRunic = runics.getVanillaRunic();
				if (vanillaRunic != null)
					base += vanillaRunic.getLevel();
			}
			return base;
		}

		@Override
		public final IArmor.Kind getArmorKind() {
			return ak;
		}

		@Override
		public char toDraw() {
			return ']';
		}

		@Override
		public <T> IColoredString<IColor> presentInInventory(HColorCenter<T> cc, IMessages msg,
				boolean expandRunics) {
			final IColoredString<IColor> result = new IColoredString.Impl<IColor>();
			result.append("armor", null);
			return result;
		}

		@Override
		public final Item.ItemKind getItemKind() {
			return Item.ItemKind.ARMOR;
		}

	}

}
