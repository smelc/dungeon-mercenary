package com.hgames.shared.level;

import com.hgames.shared.level.PlacementFallbackStrategies.Radius;

import squidpony.squidgrid.Direction;

/**
 * How to try alternatives when an element cannot be placed at a precise
 * location.
 * 
 * @author smelC
 */
public interface PlacementFallbackStrategy {

	public FallbackStrategyKind getFSKind();

	/**
	 * @author smelC
	 */
	public enum FallbackStrategyKind {
		/**
		 * The strategy to try around the location using
		 * {@link Direction#CARDINALS}
		 */
		CARDINALS,
		/**
		 * The strategy to try around the location using
		 * {@link Direction#OUTWARDS}
		 */
		OUTWARDS,
		/**
		 * The strategy to around the location, using a radius of some size.
		 * Identifies class {@link RadiusFallbackStrategy}.
		 */
		RADIUS;
	}

}
