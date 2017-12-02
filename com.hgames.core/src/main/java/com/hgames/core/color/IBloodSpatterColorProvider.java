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
	 * @param source
	 *            The element that is bloodied.
	 */
	public void setSource(/* @Nullable */ IFGColorProvider source);

	public /* @Nullable */ IFGColorProvider getSource();

	/**
	 * @author smelC
	 */
	public static class Members {

		/**
		 * @author smelC
		 */
		private static final class Impl implements IBloodSpatterColorProvider {

			protected final int level;
			protected /* @Nullable */ IFGColorProvider source;

			public Impl(int level) {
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

			@Override
			public void setSource(IFGColorProvider source) {
				this.source = source;
			}

			@Override
			public IFGColorProvider getSource() {
				return source;
			}

		}

		public static final IBloodSpatterColorProvider[] LEVELS = new IBloodSpatterColorProvider[11];

		static {
			for (int i = 0; i < 11; i++)
				LEVELS[i] = new Members.Impl(i);
		}

	}
}
