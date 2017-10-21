package com.hgames.core.lighting;

import com.hgames.rhogue.grid.Positioned;
import com.hgames.rhogue.lighting.ILightSource;

/**
 * My sources of light.
 * 
 * @author smelC
 */
public interface HLightSource extends ILightSource, Positioned {

	/** @return The kind of {@code this}. */
	public LightSourceKind getLightSourceKind();

}
