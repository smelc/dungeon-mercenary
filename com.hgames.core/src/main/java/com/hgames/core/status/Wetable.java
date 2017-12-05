package com.hgames.core.status;

/**
 * Interface identifying things that can get wet.
 * 
 * @author smelC
 * @see WetKind
 */
public interface Wetable {

	/** @return The kind to which {@code this} can be cast. */
	public WetKind getWetKind();

}
