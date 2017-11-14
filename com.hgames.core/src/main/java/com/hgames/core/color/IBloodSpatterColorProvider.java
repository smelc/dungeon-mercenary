package com.hgames.core.color;

/**
 * @author smelC
 */
public interface IBloodSpatterColorProvider extends IFGColorProvider {

	/**
	 * @return The quantity of blood. In-between {@code 0} (inclusive) and
	 *         {@code 10} (inclusive).
	 */
	public int getBloodSpatterLevel();

	/**
	 * @author smelC
	 */
	public static class Members {

		/**
		 * @author smelC
		 */
		private static final class Immutable implements IBloodSpatterColorProvider {

			protected final int level;

			public Immutable(int level) {
				this.level = level;
			}

			@Override
			public int getBloodSpatterLevel() {
				return level;
			}

			@Override
			public IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
				return IFGColorProvider.FGColorProviderKind.BLOOD_SPATTER;
			}

			@Override
			public final Object toFGColorProvider() {
				return this;
			}

		}

		public static final IBloodSpatterColorProvider[] LEVELS = new IBloodSpatterColorProvider[11];

		static {
			for (int i = 0; i < 11; i++)
				LEVELS[i] = new Members.Immutable(i);
		}

	}
}
