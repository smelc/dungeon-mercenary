package com.hgames.core.dm.level;

/**
 * @author smelC
 */
public class PlacementFallbackStrategies {

	private PlacementFallbackStrategies() {

	}

	public static final PlacementFallbackStrategy CARDINALS = new PlacementFallbackStrategy() {
		@Override
		public FallbackStrategyKind getFSKind() {
			return FallbackStrategyKind.CARDINALS;
		}
	};

	public static final PlacementFallbackStrategy OUTWARDS = new PlacementFallbackStrategy() {
		@Override
		public FallbackStrategyKind getFSKind() {
			return FallbackStrategyKind.OUTWARDS;
		}
	};

	/**
	 * @author smelC
	 */
	public static final class Radius implements PlacementFallbackStrategy {

		public final int length;

		public Radius(int length) {
			this.length = length;
		}

		@Override
		public final FallbackStrategyKind getFSKind() {
			return FallbackStrategyKind.RADIUS;
		}

	}

}
