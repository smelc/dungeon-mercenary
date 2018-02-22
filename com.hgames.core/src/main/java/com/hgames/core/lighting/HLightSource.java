package com.hgames.core.lighting;

import com.hgames.lib.color.IColor;
import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.lighting.ILightSource;

/**
 * My sources of light.
 * 
 * @author smelC
 */
public interface HLightSource extends ILightSource, Positioned {

	/**
	 * @return The color that would be returned by {@link #getLightColor()} if it
	 *         was ignoring current effects.
	 */
	public /* @Nullable */ IColor getStaticLightColor();

	/** @return The kind of {@code this} or null. */
	public LightSourceKind getLightSourceKind();

}
