package com.hgames.gdx.closed.messages.brief;

import com.badlogic.gdx.utils.I18NBundle;
import com.hgames.core.Global;
import com.hgames.core.Platform;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.messages.ISuggestions;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 * @see BriefMessages
 */
class BriefSuggestions implements ISuggestions {

	private final I18NBundle bundle;

	/**
	 * @param bundle
	 *            The {@code message.properties} bundle
	 */
	BriefSuggestions(I18NBundle bundle) {
		this.bundle = bundle;
	}

	@Override
	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T redish, Boolean rightOrLeftAltOrAny) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append(bundle.get("you_seem_to_be_in_great_danger"));
		result.append(" ");
		result.append(bundle.get("you_should_try_dagger_special_attack"));
		result.append(".");
		final String alt;
		if (rightOrLeftAltOrAny == null)
			alt = bundle.get("alt_key");
		else if (rightOrLeftAltOrAny.booleanValue())
			alt = bundle.get("alt_right_key");
		else
			alt = bundle.get("alt_left_key");
		result.append(bundle.format("press_while_moving_to_perform_it", alt));
		return result;
	}

	@Override
	public <T> IColoredString<T> getLifeOrHealthSuggestion(boolean lifeOrHealth, T color) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append(bundle.get("you_seem_to_be_in_great_danger"));
		result.append(" ");
		final String potion = bundle.format("potion_of",
				bundle.get("potion_kind_" + (lifeOrHealth ? Potion.LIFE : Potion.HEALTH).name()));
		result.append(bundle.format("you_should_drink_this_potion_asap", potion));
		return result;
	}

	@Override
	public <T> IColoredString<T> getDashSuggestion(Direction dashDir, T t, Platform platform) {
		final IColoredString<T> result = IColoredString.Impl.create();
		if (dashDir.isDiagonal() || dashDir == Direction.NONE) {
			Global.log(Tags.INFOS, "Unexpected state in " + getClass() + "::getDashSuggestion", true);
			return result;
		}
		result.append(bundle.get("you_seem_to_in_great_danger"));
		result.append(" ");
		result.append(bundle.format("you_should_quickly_escape_by_dashing", bundle.get("direction_" + dashDir.name())));
		return result;
	}

}
