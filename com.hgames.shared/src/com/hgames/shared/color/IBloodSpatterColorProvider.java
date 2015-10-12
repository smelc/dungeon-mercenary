package com.hgames.shared.color;

/**
 * @author Clément Hurlin
 */
public interface IBloodSpatterColorProvider extends IColorProvider {

	/**
	 * @return The quantity of blood. In-between {@code 0} (inclusive) and
	 *         {@code 10} (inclusive).
	 */
	public int getBloodSpatterLevel();

	/**
	 * @author Clément Hurlin
	 */
	public static class Members {

		/**
		 * @author Clément Hurlin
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
			public IColorProvider.Kind getColorProviderKind() {
				return IColorProvider.Kind.BLOOD_SPATTER;
			}

			@Override
			public final Object toIColorProvider() {
				return this;
			}

		}

		public static IBloodSpatterColorProvider[] LEVELS = new IBloodSpatterColorProvider[11];

		static {
			for (int i = 0; i < 11; i++)
				LEVELS[i] = new Members.Immutable(i);
		}

	}
}
