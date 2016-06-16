package com.hgames.shared.messages;

import com.hgames.shared.Platform;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public interface ISuggestions {

	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T base, T redish,
			Boolean rightOrLeftAltOrAny);

	public <T> IColoredString<T> getLifeOrHealthSuggestion(T base, boolean lifeOrHealth, T color);

	/**
	 * @param dashDir
	 *            A cardinal direction.
	 */
	public <T> IColoredString<T> getDashSuggestion(T base, Direction dashDir, T t, Platform platform);

}
