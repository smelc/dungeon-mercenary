package com.hgames.shared.messages;

import com.hgames.shared.Global;
import com.hgames.shared.Platform;
import com.hgames.shared.Tags;
import com.hgames.shared.item.Potion.PotionKind;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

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

	@Override
	public <T> IColoredString<T> getDashSuggestion(T base, Direction dashDir, T t, Platform platform) {
		final IColoredString<T> result = IColoredString.Impl.create();
		if (dashDir.isDiagonal() || dashDir == Direction.NONE) {
			Global.log(Tags.INFOS, "Unexpected state in " + getClass() + "::getDashSuggestion", true);
			return result;
		}
		result.append(
				"You seem to be in great danger… You should quickly escape by doing a dash move to the ",
				base);
		String enDir = null;
		switch (dashDir) {
		case DOWN:
			enDir = "bottom";
			break;
		case LEFT:
			enDir = "left";
			break;
		case RIGHT:
			enDir = "right";
			break;
		case UP:
			enDir = "top";
			break;
		case NONE:
		case DOWN_LEFT:
		case DOWN_RIGHT:
		case UP_LEFT:
		case UP_RIGHT:
			/* Should not happen, by test above */
			assert false;
			break;
		}
		if (enDir == null) {
			Global.log(Tags.INFOS, "Unexpected state when building dash-suggestion text", true);
			return result;
		}
		result.append(enDir + ". For that, you should ", base);
		switch (platform) {
		case ANDROID:
			result.append("press the '", base);
			result.append("Dash", t);
			result.append(" button on the screen's left, and then do a move to the " + enDir + ".", base);
			break;
		case DESKTOP:
		case HTML:
			result.append("press ", base);
			result.append("shift", t);
			result.append(" and ", base);
			switch (dashDir) {
			case DOWN:
				result.append("arrow down", t);
				break;
			case LEFT:
				result.append("arrow left", t);
				break;
			case RIGHT:
				result.append("arrow right", t);
				break;
			case UP:
				result.append("arrow up", t);
				break;
			case NONE:
			case DOWN_LEFT:
			case DOWN_RIGHT:
			case UP_LEFT:
			case UP_RIGHT:
				/* Should not happen, by test above */
				assert false;
				break;
			}
			result.append(".", base);
			break;
		}
		return result;
	}

}
