package com.hgames.shared.messages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishSuggestions implements ISuggestions {

	@SuppressWarnings("unused")
	private final IMessages msgs;

	EnglishSuggestions(EnglishMessages msgs) {
		this.msgs = msgs;
	}

	@Override
	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T base, T redish,
			Boolean rightOrLeftAltOrAny) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("You seem to be in great danger… You should try your ", base);
		result.append("dagger's special attack", redish);
		result.append(": press ", base);
		if (rightOrLeftAltOrAny == null)
			result.append(" Alt ", base);
		else if (rightOrLeftAltOrAny)
			result.append("right Alt", base);
		else
			result.append("left Alt", base);
		result.append(" while moving to perform it.", base);
		return result;
	}

}
