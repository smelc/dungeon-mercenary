package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * @author smelC
 */
public class CreditsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	public CreditsScreen(ScreenInput<I, Color> si) {
		super(si);
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		return new StartupScreen<I>(toScreenInput());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new CreditsScreen<I>(toScreenInput());
	}

	@Override
	protected Actor buildMaster() {
		final BitmapFont font = getPanelBuilder().getFontSafely(false, getCellSize());
		final IColoredString<Color> text = buildCredits(getColorCenter());
		final Label result = new Label(text.presentWithMarkup(new GDXMarkup()), new LabelStyle(font, null));
		result.setWrap(true);
		final ScreenSizeManager ssm = getScreenSizeManager();
		result.setWidth(ssm.screenWidth);
		return result;
	}

	private static IColoredString<Color> buildCredits(HColorCenter<Color> hcc) {
		final Color me = hcc.get(Colors.DESCRIPTION_DAMAGE);
		final Color people = hcc.get(Colors.DESCRIPTION_PROTECTION);
		final Color link = hcc.get(61, 115, 227);

		final IColoredString<Color> result = IColoredString.Impl.<Color>create();
		result.append("Dungeon Mercenary is a solo project, by me, that is: ");
		result.append("smelC", me);
		result.append(".");
		if (!Global.PIXELS) {
			result.append(
					" I did receive some help though: the colorful descriptions of monsters have been kindly written by ");
			result.append("Brendan Hayworth (@Haywritealot)", people);
			result.append(" and ");
			result.append("Roni Saari", people);
			result.append(" provided feedback - at some point - on my (broken) English.");
		}
		result.append(" The person I would like to thank most is ");
		result.append("Tommy Ettinger", me);
		result.append(", the main developer and maintainer of the SquidLib library (");
		result.append("https://github.com/SquidPony/SquidLib", link);
		result.append("), that solved numerous problems for me. Thanks to him.");
		result.append("\n");
		result.append("I've taken a lot of inspiration from brogue, by Brian Walker (");
		result.append("sites.google.com/site/broguegame/", link);
		result.append(") and Sil (");
		result.append("www.amirrorclear.net/flowers/game/sil/", link);
		result.append("). Please try those awesome games!");
		result.append("\n");
		result.append("Visit ");
		result.append("/hgames", link);
		result.append(" for the latest news about Dungeon Mercenary. Thanks for playing and supporting an indie game!");
		return result;
	}

}
