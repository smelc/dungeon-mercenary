package com.hgames.gdx.dm.screen;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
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

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 */
public final class ClassChoosingScreen extends ScrollPaneScreen<Color, VerticalGroup> {

	protected /* @Nullable */ ScrollPane scrollPane;

	protected com.hgames.core.dm.player.Class chosen = com.hgames.core.dm.player.Class.OPTIMIST;

	protected final IMarkup<Color> markup = new GDXMarkup();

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

		final VerticalGroup classg = new VerticalGroup();
		classg.align(Align.left);
		addClasses(classg, titleFont, subtitleFont, textFont,
				AchievementsScreen.toColor(colorCenter, AchievementDifficulty.PLATINUM), white, externalWidth,
				borderSize);
		all.addActor(classg);
		all.align(Align.left);
	}

	@Override
	protected EventListener getInputListener() {
		return null;
	}

	private void addClasses(VerticalGroup group, BitmapFont titleFont, BitmapFont subtitleFont,
			BitmapFont textFont, Color titleColor, Color textColor, float externalWidth, float borderSize) {
		final IMessages msgs = global.messages;
		final IClassesDescriptions classesDescs = msgs.getClassesDescriptions();
		final float w = externalWidth - (borderSize * 2);
		for (com.hgames.core.dm.player.Class clazz : com.hgames.core.dm.player.Class.values()) {
			final VerticalGroup singleClazz = new VerticalGroup();
			final Label title = new Label(classesDescs.name(clazz, false),
					new Label.LabelStyle(subtitleFont, titleColor));
			title.setWidth(w);
			singleClazz.addActor(title);
			final Actor descActor = describeClass(classesDescs, clazz, textFont);
			descActor.setWidth(w);
			singleClazz.addActor(descActor);

			singleClazz.left();
			singleClazz.setWidth(w);
			group.addActor(singleClazz);
		}
	}

	private Actor describeClass(IClassesDescriptions classesDescs, Class clazz, BitmapFont font) {
		font.getData().markupEnabled |= true;

		final ColoredStringList<Color> text = ColoredStringList.create();
		final HColorCenter<Color> hcc = getColorCenter();
		text.add(hcc.translate(classesDescs.describe(clazz)));

		final List<Item> acc = new ArrayList<Item>(3);
		clazz.addItems(acc);

		final ItemPresenter<Color> ip = new ItemPresenter<>(hcc, global.messages);

		if (!acc.isEmpty()) {
			text.addTextOnNewLine(classesDescs.startWithTheFollowingEquipment(clazz) + ": ");
			final Iterator<Item> it = acc.iterator();
			while (it.hasNext())
				text.addTextOnNewLine("  " + ip.present(it.next(), 1));
		}

		final String EOL = "\n"; // as expected by Label's wrapping

		final StringBuilder builder = new StringBuilder();
		final Iterator<IColoredString<Color>> it = text.iterator();
		while (it.hasNext()) {
			builder.append(it.next().presentWithMarkup(markup));
			if (it.hasNext())
				builder.append(EOL);
		}

		final Label label = new Label(builder.toString(), new Label.LabelStyle(font, null));
		/*
		 * This call invalidates the layout of the GUI hierarchy so it's
		 * important to do it before registering the Label anywhere.
		 */
		label.setWrap(true);
		return label;
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new GameScreen(toScreenInput(), null, chosen);
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new ClassChoosingScreen(toScreenInput());
	}

}
