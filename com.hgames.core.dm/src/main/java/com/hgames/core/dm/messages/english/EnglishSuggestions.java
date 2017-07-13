package com.hgames.core.dm.messages.english;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Platform;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.messages.ISuggestions;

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
	public <T> IColoredString<T> getDaggerSpecialAttackSuggestion(T redish, Boolean rightOrLeftAltOrAny) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("You seem to be in great danger… You should try your ", null);
		result.append("dagger's special attack", redish);
		result.append(": press ", null);
		if (rightOrLeftAltOrAny == null)
			result.append(" Alt ", null);
		else if (rightOrLeftAltOrAny)
			result.append("right Alt", null);
		else
			result.append("left Alt", null);
		result.append(" while moving to perform it.", null);
		return result;
	}

	@Override
	public <T> IColoredString<T> getLifeOrHealthSuggestion(boolean lifeOrHealth, T color) {
		final IColoredString<T> result = IColoredString.Impl.create();
		result.append("You seem to be in great danger… You should drink your ", null);
		result.append(
				"potion of " + msgs.en_presentPotionKind(lifeOrHealth ? PotionKind.LIFE : PotionKind.HEALTH),
				color);
		result.append(
				" as soon as possible! To do that, open the inventory (press 'i' or click on 'Inventory' on the right) and select the potion.",
				null);
		return result;
	}

	@Override
	public <T> IColoredString<T> getDashSuggestion(Direction dashDir, T t, Platform platform) {
		final IColoredString<T> result = IColoredString.Impl.create();
		if (dashDir.isDiagonal() || dashDir == Direction.NONE) {
			Global.log(Tags.INFOS, "Unexpected state in " + getClass() + "::getDashSuggestion", true);
			return result;
		}
		result.append(
				"You seem to be in great danger… You should quickly escape by doing a dash move to the ",
				null);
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
		result.append(enDir + ". For that, you should ", null);
		switch (platform) {
		case ANDROID:
			result.append("press the '", null);
			result.append("Dash", t);
			result.append(" button on the screen's left, and then do a move to the " + enDir + ".", null);
			break;
		case DESKTOP:
		case DESKTOP_IOS:
		case HTML:
			result.append("press ", null);
			result.append("shift", t);
			result.append(" and ", null);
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
			result.append(".", null);
			break;
		}
		return result;
	}

}
