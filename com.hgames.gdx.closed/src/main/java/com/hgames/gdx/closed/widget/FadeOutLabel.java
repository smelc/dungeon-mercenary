package com.hgames.gdx.closed.widget;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;

/**
 * Label showing a fading "scroll me!" label atop another actor.
 * 
 * @author smelC
 */
public class FadeOutLabel extends Label {

	private static final int FADEOUT_TIME = 3;

	/**
	 * @param atop
	 *            The actor on which to be centered or null not to set the position
	 * @param font
	 * @param hcc
	 * @param msgs
	 */
	public FadeOutLabel(/* @Nullable */ Actor atop, BitmapFont font, HColorCenter<? extends Color> hcc, String msg) {
		super(msg, new LabelStyle(font, hcc.getMessagesRedish()));
		if (atop != null)
			setPosition(atop.getX() + (atop.getWidth() / 2), atop.getY() + (atop.getHeight()) / 2, Align.center);
		addAction(Actions.fadeOut(FADEOUT_TIME));
	}

	/**
	 * @param atop
	 *            The actor on which to be centered or null not to set the position
	 * @param font
	 * @param hcc
	 * @param msgs
	 * @return A fadeout label whose text is "scroll me!"
	 */
	public static FadeOutLabel createScrollMeLabel(/* @Nullable */ Actor atop, BitmapFont font,
			HColorCenter<? extends Color> hcc, IMessages msgs) {
		return new FadeOutLabel(atop, font, hcc, msgs.scrollMe());
	}

	public void addEndAction(Action action) {
		addAction(Actions.sequence(Actions.delay(FADEOUT_TIME), action));
	}

}
