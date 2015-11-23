package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.color.IColorProvider;

/**
 * @author Clément Hurlin
 */
public interface ITorch extends IColorProvider, Serializable {

	/**
	 * @return Whether {@code this} is lit.
	 */
	public boolean isLit();

	/**
	 * @param b
	 * @return A clone of {@code this}, or {@code this} itself whose lit-status
	 *         is {@code b}.
	 */
	public ITorch setLit(boolean b);

	/**
	 * A default, immutable, implementation of {@link ITorch}.
	 * 
	 * @author Clément Hurlin
	 */
	public class Impl implements ITorch {

		protected final boolean lit;

		private static final long serialVersionUID = -3706103885404103886L;

		/**
		 * @param lit
		 *            Whether {@code this} is lit.
		 */
		public Impl(boolean lit) {
			this.lit = lit;
		}

		@Override
		public boolean isLit() {
			return lit;
		}

		@Override
		public ITorch setLit(boolean b) {
			if (lit == b)
				return this;
			else
				return new Impl(b);
		}

		@Override
		public final IColorProvider.Kind getColorProviderKind() {
			return IColorProvider.Kind.TORCH;
		}

		@Override
		public final Object toIColorProvider() {
			return this;
		}

	}

}
