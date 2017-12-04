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
	 * @param sourceKind
	 *            How to interpret {@code source} in {@link HColorCenter}, as
	 *            {@link IFGColorProvider#getFGColorProviderKind()} won't be called.
	 * @param source
	 *            The element that is bloodied. It's the element on which
	 *            {@link HColorCenter} will operate.
	 */
	public void setSource(IFGColorProvider.FGColorProviderKind sourceKind, /* @Nullable */ IFGColorProvider source);

	public /* @Nullable */ IFGColorProvider getSource();

	public /* @Nullable */ FGColorProviderKind getSourceKind();

	/**
	 * @author smelC
	 */
	public static class Members {

		/**
		 * @author smelC
		 */
		private static final class Impl implements IBloodSpatterColorProvider {

			protected final int level;

			protected /* @Nullable */ FGColorProviderKind sourceKind;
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
			public void setSource(IFGColorProvider.FGColorProviderKind sourceKind, IFGColorProvider source) {
				this.sourceKind = sourceKind;
				this.source = source;
			}

			@Override
			public FGColorProviderKind getSourceKind() {
				return sourceKind;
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
