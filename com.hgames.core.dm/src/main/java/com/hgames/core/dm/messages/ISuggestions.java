package com.hgames.core.dm.messages;

import com.hgames.core.dm.Platform;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public interface ISuggestions {

	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T redish, Boolean rightOrLeftAltOrAny);

	public <T> IColoredString<T> getLifeOrHealthSuggestion(boolean lifeOrHealth, T color);

	/**
	 * @param dashDir
	 *            A cardinal direction.
	 */
	public <T> IColoredString<T> getDashSuggestion(Direction dashDir, T t, Platform platform);

}
