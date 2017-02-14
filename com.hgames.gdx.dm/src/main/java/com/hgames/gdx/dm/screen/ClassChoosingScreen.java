package com.hgames.gdx.dm.screen;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.dm.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.item.Item;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.messages.IClassesDescriptions;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.player.Class;
import com.hgames.gdx.actor.ActorBorderer;
import com.hgames.gdx.actor.ActorLiner;
import com.hgames.gdx.actor.FixedWidthTextActor;
import com.hgames.gdx.color.Colors;

import squidpony.ColoredStringList;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil.CornerStyle;

/**
 * @author smelC
 */
public final class ClassChoosingScreen extends ScrollPaneScreen<Color, VerticalGroup> {

	protected /* @Nullable */ ScrollPane scrollPane;

	/** Initially null */
	protected /* @Nullable */ com.hgames.core.dm.player.Class chosen = Class.CONJUROR_OF_CHEAP_TRICKS;

	protected boolean back = false;

	protected final IMarkup<Color> markup = new GDXMarkup();

	private ShapeRenderer renderer;

	public ClassChoosingScreen(AbstractScreen.ScreenInput<Color> si) {
		super(si);
	}

	@Override
	protected VerticalGroup getMaster() {
		return new VerticalGroup();
	}

	@Override
	protected void init(VerticalGroup all) {
		final BitmapFont titleFont = HighScoresScreen.getTitleFont(this);
		final BitmapFont subtitleFont = AchievementsScreen.getSubTitleFont(this);
		final BitmapFont textFont = HighScoresScreen.getTextFont(this);

		final Color black = colorCenter.getBlack();
		final Color grey = colorCenter.get(50, 50, 50);
		final Color white = colorCenter.getWhite();

		final float borderSize = HighScoresScreen.getBorderSize(this);
		final float externalWidth = HighScoresScreen.getExternalWidth(this, borderSize);

		all.padTop(borderSize);
		all.space((borderSize * 2) + 4);
		all.padBottom(borderSize);

		final VerticalGroup classg = new VerticalGroup();
		classg.align(Align.left);
		addClasses(classg, titleFont, subtitleFont, textFont,
				AchievementsScreen.toColor(colorCenter, AchievementDifficulty.PLATINUM), white, grey,
				externalWidth, borderSize);
		all.addActor(classg);
		all.align(Align.left);
	}

	@Override
	protected EventListener getInputListener() {
		return new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* Wanna receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				dispose();
			}

			@Override
			public boolean keyTyped(InputEvent event, char c) {
				if (isEscapeOrBackspace(c)) {
					ClassChoosingScreen.this.back = true;
					ClassChoosingScreen.this.dispose();
					return true;
				} else
					return false;
			}

			private boolean isEscapeOrBackspace(char c) {
				return c == '' || c == '';
			}

		};
	}

	private void addClasses(VerticalGroup group, BitmapFont titleFont, BitmapFont subtitleFont,
			BitmapFont textFont, Color titleColor, Color textColor, Color grey, float externalWidth,
			float borderSize) {
		final IMessages msgs = global.messages;
		if (renderer == null)
			renderer = new ShapeRenderer();
		final Color borderColor = Color.WHITE;
		final IClassesDescriptions classesDescs = msgs.getClassesDescriptions();
		final float w = externalWidth - (borderSize * 2);
		for (com.hgames.core.dm.player.Class clazz : com.hgames.core.dm.player.Class.values()) {
			final boolean selected = chosen == clazz;
			final float rest = selected ? (w * 0.15f) : 0;
			final float cw = w - rest;
			final Actor clazzActor = buildClassActor(classesDescs, clazz, subtitleFont, textFont,
					selected ? titleColor : grey, grey, !selected, cw);
			final Actor wrapped;
			if (selected) {
				final HorizontalGroup hgroup = new HorizontalGroup();
				hgroup.addActor(clazzActor);
				final Actor button = new Label("Go!", new Label.LabelStyle(titleFont, borderColor));
				final ActorBorderer<?> buttonWrapper = new ActorBorderer<Actor>(renderer, button,
						CornerStyle.ROUNDED, borderSize, getColorCenter().getActionPanelBorderColor());
				buttonWrapper.yoffset = textFont.getDescent();
				hgroup.addActor(buttonWrapper);
				wrapped = hgroup;
			} else {
				wrapped = clazzActor;
			}
			final ActorLiner<?> wrapper = new ActorLiner<Actor>(renderer, wrapped, Align.top | Align.bottom,
					1, selected ? borderColor : grey);
			group.addActor(wrapper);
		}
	}

	private Actor buildClassActor(IClassesDescriptions classesDescs, Class clazz, BitmapFont subtitleFont,
			BitmapFont textFont, Color titleColor, Color grey, boolean greify, float width) {
		final VerticalGroup singleClazz = new VerticalGroup();
		final Label title = new Label(classesDescs.name(clazz, false),
				new Label.LabelStyle(subtitleFont, titleColor));
		title.setWidth(width);
		singleClazz.addActor(title);
		final Actor descActor = describeClass(classesDescs, clazz, textFont, grey, greify);
		descActor.setWidth(width);
		singleClazz.addActor(descActor);

		singleClazz.left();
		singleClazz.setWidth(width);

		return singleClazz;
	}

	private Actor describeClass(IClassesDescriptions classesDescs, Class clazz, BitmapFont font, Color grey,
			boolean greify) {
		font.getData().markupEnabled |= true;

		final ColoredStringList<Color> text = ColoredStringList.create();
		final HColorCenter<Color> hcc = getColorCenter();
		text.add(hcc.translate(classesDescs.describe(clazz)));

		final List<Item> acc = new ArrayList<Item>(3);
		clazz.addItems(acc);

		final ItemPresenter<Color> ip = new ItemPresenter<>(hcc, global.messages);

		if (!acc.isEmpty()) {
			text.addText(" ");
			text.addText(classesDescs.startWithTheFollowingEquipment(clazz) + ": ");
			final Iterator<Item> it = acc.iterator();
			while (it.hasNext()) {
				text.addTextOnNewLine("  ");
				text.addText(ip.present(it.next(), 1));
			}
			// For padding. Required, otherwise looks bad :-(
			text.addTextOnNewLine("");
		}

		final ColoredStringList<Color> finalText;
		if (greify)
			finalText = Colors.greify(text, grey, false);
		else
			finalText = text;
		final FixedWidthTextActor<Color> actor = new FixedWidthTextActor<Color>(font, finalText, markup);
		return actor;
	}

	@Override
	public void dispose() {
		super.dispose();

		if (renderer != null && !renderer.isDrawing())
			renderer.dispose();
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		if (back)
			return new StartupScreen(toScreenInput());
		else
			return new GameScreen(toScreenInput(), null, chosen == null ? Class.OPTIMIST : chosen);
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new ClassChoosingScreen(toScreenInput());
	}

}
