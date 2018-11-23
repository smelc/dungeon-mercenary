package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Colors;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CreditsScreen<I extends ILevelIdentifier> extends AbstractTextScreen<I, Color> {

	public CreditsScreen(ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected IColoredString<Color> buildText() {
		final HColorCenter<Color> hcc = getColorCenter();
		final Color me = hcc.get(Colors.DESCRIPTION_DAMAGE);
		final Color people = hcc.get(Colors.DESCRIPTION_PROTECTION);
		final Color link = hcc.get(61, 115, 227);

		final HTitle<I> title = getTitle();
		final String name = title.getName();

		final IColoredString<Color> result = IColoredString.Impl.<Color>create();
		result.append(name + " is a solo project, by me, that is ");
		result.append("@hgamesdev", me);
		result.append(".");
		switch (title.getKind()) {
		case DM:
			result.append("\n\n");
			result.append(
					"I did receive some help though: the colorful descriptions of monsters have been kindly written by ");
			result.append("Brendan Hayworth (@Haywritealot)", people);
			result.append(" and ");
			result.append("Roni Saari", people);
			result.append(" provided feedback - at some point - on my (broken) English.");
			break;
		case RVE:
			break;
		}
		result.append("\n\n");
		result.append("The person I would like to thank most is ");
		result.append("Tommy Ettinger", me);
		result.append(", the main developer and maintainer of the SquidLib library (");
		result.append("https://github.com/SquidPony/SquidLib", link);
		result.append("), that solved numerous problems for me when I first started gamedev. Thanks to him.");
		result.append("\n\n");
		result.append("I've been inspired by brogue, by Brian Walker (");
		result.append("sites.google.com/site/broguegame/", link);
		result.append(") and Sil (");
		result.append("www.amirrorclear.net/flowers/game/sil/", link);
		result.append("). Please try those awesome games!");
		if (!getPlatformHandler().isBackendAsciiOrPixels()) {
			result.append("\n\n");
			result.append("Most tiles have been authored by ");
			result.append("@oryxdesignlab", hcc.get(239, 64, 35));
			result.append(": ");
			result.append("www.oryxdesignlab.com", hcc.get(222, 179, 5));
		}
		result.append("\n\n");
		result.append("Visit ");
		result.append("/hgames", hcc.get(0, 255, 0));
		result.append(" for the latest news about " + name + ". Thanks for playing and supporting an indie game!");
		return result;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new CreditsScreen<I>(toScreenInput());
	}

}
