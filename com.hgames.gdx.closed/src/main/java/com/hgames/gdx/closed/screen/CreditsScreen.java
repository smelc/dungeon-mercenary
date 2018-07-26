package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IDescriptions;
import com.hgames.gdx.closed.input.UniformInputListener;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class CreditsScreen<I extends ILevelIdentifier> extends TextScreen<I> {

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
	protected List<IColoredString<Color>> getText() {
		return buildCredits(getColorCenter());
	}

	@Override
	protected void preDrawHook() {
		super.preDrawHook();

		if (scroller == null)
			return;

		scroller.addListener(new UniformInputListener() {

			boolean first = true;

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/*
				 * We need to override, because the super implementation checks the event's
				 * handleness, but it is always handled; because of the ActorGestureListener in
				 * ScrollPane whose handle method always handles().
				 */
				doIt();
				return true;
			}

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (first) {
					/*
					 * I don't get why, but this is received right after opening the panel. We need
					 * to skip it to avoid closing it right away.
					 */
					first = false;
					return true;
				}

				return super.keyUp(event, keycode);
			}

			@Override
			public boolean mouseMoved(InputEvent event, float x, float y) {
				/* Ignore */
				return false;
			}

			@Override
			protected void doIt() {
				CreditsScreen.this.dispose();
			}
		});
	}

	private static List<IColoredString<Color>> buildCredits(HColorCenter<Color> hcc) {
		final Color me = hcc.get(IDescriptions.Skeleton.DAMAGE);
		final Color people = hcc.get(IDescriptions.Skeleton.PROTECTION);
		final Color link = hcc.get(61, 115, 227);

		final ColoredStringList<Color> list = new ColoredStringList<Color>();
		list.addTextOnNewLine("Dungeon Mercenary is a solo project, by me, that is: ");
		list.addColoredText("smelC", me);
		list.addText(".");
		if (!Global.PIXELS) {
			list.addText(
					" I did receive some help though: the colorful descriptions of monsters have been kindly written by ");
			list.addColoredText("Brendan Hayworth (@Haywritealot)", people);
			list.addText(" and ");
			list.addColoredText("Roni Saari", people);
			list.addText(" provided feedback - at some point - on my (broken) English.");
		}
		list.addText(" The person I would like to thank most is ");
		list.addColoredText("Tommy Ettinger", me);
		list.addText(", the main developer and maintainer of the SquidLib library (");
		list.addColoredText("https://github.com/SquidPony/SquidLib", link);
		list.addText("), that solved numerous problems for me. Thanks to him.");
		list.addEmptyLine();
		list.addText("I've taken a lot of inspiration from brogue, by Brian Walker (");
		list.addColoredText("sites.google.com/site/broguegame/", link);
		list.addText(") and Sil (");
		list.addColoredText("www.amirrorclear.net/flowers/game/sil/", link);
		list.addText("). Please try those awesome games!");
		list.addEmptyLine();
		list.addText("Visit ");
		list.addColoredText("/hgames", link);
		list.addText(" for the latest news about Dungeon Mercenary. Thanks for playing and supporting an indie game!");
		return list;
	}

}
