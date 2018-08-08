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
	 * @param font
	 * @param hcc
	 * @param msgs
	 */
	public FadeOutLabel(Actor atop, BitmapFont font, HColorCenter<Color> hcc, String msg) {
		super(msg, new LabelStyle(font, hcc.getMessagesRedish()));
		setPosition(atop.getX() + (atop.getWidth() / 2), atop.getY() + (atop.getHeight()) / 2, Align.center);
		addAction(Actions.fadeOut(FADEOUT_TIME));
	}

	/**
	 * @param atop
	 * @param font
	 * @param hcc
	 * @param msgs
	 * @return A fadeout label whose text is "scroll me!"
	 */
	public static FadeOutLabel createScrollMeLabel(Actor atop, BitmapFont font, HColorCenter<Color> hcc,
			IMessages msgs) {
		return new FadeOutLabel(atop, font, hcc, msgs.scrollMe());
	}

	public void addEndAction(Action action) {
		addAction(Actions.sequence(Actions.delay(3), action));
	}

}
