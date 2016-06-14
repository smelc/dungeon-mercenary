package com.hgames.shared.messages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public interface ISuggestions {

	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T base, T redish,
			Boolean rightOrLeftAltOrAny);

	public <T> IColoredString<T> getLifeOrHealthSuggestion(T defaultFontColor, boolean lifeOrHealth, T color);

}
