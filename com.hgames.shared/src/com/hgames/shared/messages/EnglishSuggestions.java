package com.hgames.shared.messages;

import com.hgames.shared.item.Potion.PotionKind;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class EnglishSuggestions implements ISuggestions {

	private final EnglishMessages msgs;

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

	@Override
	public <T> IColoredString<T> getLifeOrHealthSuggestion(T base, boolean lifeOrHealth, T color) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("You seem to be in great danger… You should drink your ", base);
		result.append(
				"potion of " + msgs.en_presentPotionKind(lifeOrHealth ? PotionKind.LIFE : PotionKind.HEALTH),
				color);
		result.append(
				" as soon as possible! To do that, open the inventory (press 'i' or click/tap on your character) and select the potion.",
				base);
		return result;
	}

}
