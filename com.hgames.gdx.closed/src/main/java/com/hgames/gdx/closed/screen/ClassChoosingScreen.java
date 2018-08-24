package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.achievements.Achievement.AchievementDifficulty;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.messages.IClassesDescriptions;
import com.hgames.core.player.Class;
import com.hgames.core.player.PlayerInput;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.gdx.color.Colors;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * Screen to choose the class, between {@link StartupScreen} and
 * {@link GameScreen}.
 * 
 * @author smelC
 */
public final class ClassChoosingScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	protected /* @Nullable */ ScrollPane scrollPane;

	/** Initially null */
	protected /* @Nullable */ Class chosen = null;

	protected boolean back = false;

	protected final IMarkup<Color> markup = new GDXMarkup();
	private final EnumMap<Class, Actor> classToActor;

	private final BitmapFont titleFont;
	private final BitmapFont subtitleFont;
	private final BitmapFont textFont;
	private final float padSize;

	private final Color titleColor;
	private final Color borderColor;
	private final Color grey;

	private final IClassesDescriptions classesDescs;

	private ShapeRenderer renderer;

	public ClassChoosingScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
		this.classToActor = new EnumMap<Class, Actor>(Class.class);

		this.titleFont = HighScoresScreen.getTitleFont(this);
		this.subtitleFont = AchievementsScreen.getSubTitleFont(this);
		this.textFont = HighScoresScreen.getTextFont(this);
		this.padSize = HighScoresScreen.getPadSize(this);

		this.classesDescs = msgs.getClassesDescriptions();

		this.titleColor = AchievementsScreen.toColor(colorCenter, AchievementDifficulty.PLATINUM);
		this.borderColor = Color.WHITE;
		this.grey = colorCenter.get(100, 100, 100);
	}

	@Override
	protected Actor buildMaster() {
		final Table all = new Table();
		all.defaults().align(Align.left);

		addIntro(all);
		// addClasses(all);

		return all;
	}

	@SuppressWarnings("unused")
	private EventListener getInputListener() {
		return new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* Wanna receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				if (button == Buttons.BACK || button == Buttons.RIGHT)
					goBack();
			}

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.ESCAPE || keycode == Keys.BACK || keycode == Keys.BACKSPACE) {
					goBack();
					return true;
				} else if (keycode == Keys.ENTER && chosen != null) {
					dispose();
					return true;
				} else
					return false;
			}

			private void goBack() {
				ClassChoosingScreen.this.back = true;
				dispose();
			}
		};
	}

	private void addIntro(Table parent) {
		final IClassesDescriptions cDescs = msgs.getClassesDescriptions();
		final float w = parent.getWidth();
		{
			final Color gold = AchievementsScreen.toColor(colorCenter, AchievementDifficulty.GOLD);
			final Label title = new Label(cDescs.introductionTitle(), new LabelStyle(titleFont, gold));
			// title.setWrap(true);
			// title.setWidth(w);
			parent.add(title);
			parent.row();
		}
		{
			final Label then = new Label(cDescs.introductionText(), new LabelStyle(textFont, Color.WHITE));
			// then.setWidth(w);
			parent.add(then);
			parent.row();
		}
	}

	private void addClasses(Table parent) {
		if (renderer == null)
			renderer = new ShapeRenderer();
		final float w = parent.getWidth();
		final com.hgames.core.player.Class[] all = com.hgames.core.player.Class.values();
		final int nbClasses = all.length;
		final List<com.hgames.core.player.Class> allList = Lists.newArrayListWithExpectedSize(nbClasses);
		com.hgames.lib.Arrays.pourInto(all, allList);
		Collections.sort(allList, new Comparator<com.hgames.core.player.Class>() {
			@Override
			public int compare(com.hgames.core.player.Class o1, com.hgames.core.player.Class o2) {
				return getClassTitle(o1).compareTo(getClassTitle(o2));
			}
		});
		for (int i = 0; i < nbClasses; i++) {
			final Class clazz = allList.get(i);
			final boolean greify = false;
			final boolean go = false;
			final Actor classActor = buildClassActor(clazz, greify, go, w);
			classActor.addListener(buildClassActorInputListener(parent, clazz, w));
			// final ActorLiner<?> wrapper = buildClassActorWrapper(parent, clazz, lined,
			// greify, w);
			classToActor.put(clazz, classActor);
			parent.add(classActor);
			parent.row();
		}
	}

	private InputListener buildClassActorInputListener(final WidgetGroup parent, final Class clazz, final float width) {
		return new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				/* To receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				if (ClassChoosingScreen.this.isDisposed())
					/* Needed because received after Go! was hit */
					return;

				if (button != Buttons.LEFT)
					return;

				Global.infoLog(Tags.MENUS, "Selected " + clazz);

				final Class now = ClassChoosingScreen.this.chosen;
				final boolean becomeActive = now != clazz;

				if (now == null) {
					assert becomeActive;

					/* The first selection */

					for (Class some : Class.values()) {
						final boolean greify_ = some != clazz;
						setActorForClass(some, greify_, !greify_);
					}

					ClassChoosingScreen.this.chosen = clazz;
				} else {
					final boolean enable = now != clazz;
					/*
					 * Toggling: either make this one active, or reactive everyone;
					 */
					for (Class some : Class.values()) {
						setActorForClass(some, some == clazz ? false : enable, some == clazz ? enable : false);
					}
					ClassChoosingScreen.this.chosen = enable ? clazz : null;
				}
			}

			private void setActorForClass(Class c, boolean greify_, boolean go_) {
				final Actor toRemove = classToActor.get(c);
				final Actor novel = buildClassActor(c, greify_, go_, width);
				if (toRemove == null)
					parent.addActor(novel);
				else {
					parent.addActorAfter(toRemove, novel);
					parent.removeActor(toRemove);
				}
				classToActor.put(c, novel);
			}
		};
	}

	private Actor buildClassActor(final Class clazz, final boolean grey_, final boolean go, float width) {
		if (Global.DEBUG)
			Global.infoLog(Tags.MENUS, "Building Actor for " + clazz + ", grey:" + grey_ + ", go:" + go);
		if (go) {
			final Actor goButton = new Label("Go!", new Label.LabelStyle(titleFont, borderColor));
			goButton.addListener(new InputListener() {
				@Override
				public boolean touchDown(InputEvent event, float x, float y, int pointer, int __) {
					/* To receive touchUp */
					return true;
				}

				@Override
				public void touchUp(InputEvent event, float x, float y, int pointer, int button_) {
					Global.infoLog(Tags.MENUS, "Go! button selected on " + clazz);
					if (button_ == Buttons.LEFT)
						ClassChoosingScreen.this.dispose();
				}
			});
			final Container<?> goPadder = new Container<Actor>(goButton);
			goPadder.padLeft(padSize);
			goPadder.padRight(padSize * 2);

			final float clazzWidth = Math.max(0, width - goPadder.getPrefWidth());
			final Actor clazzActor = buildClassDescriptionActor(clazz, grey_, clazzWidth);

			final HorizontalGroup hgroup = new HorizontalGroup();
			hgroup.addActor(clazzActor);
			hgroup.addActor(goPadder);

			return hgroup;
		} else {
			final Actor clazzActor = buildClassDescriptionActor(clazz, grey_, width);
			return clazzActor;
		}
	}

	private Actor buildClassDescriptionActor(Class clazz, boolean greify, float width) {
		final VerticalGroup singleClazz = new VerticalGroup();
		final Label title = new Label(getClassTitle(clazz),
				new Label.LabelStyle(subtitleFont, greify ? grey : titleColor));
		title.setWidth(width);
		singleClazz.addActor(title);
		final Actor descActor = describeClass(clazz, greify);
		descActor.setWidth(width);
		singleClazz.addActor(descActor);

		singleClazz.left();
		singleClazz.setWidth(width);

		return singleClazz;
	}

	private Actor describeClass(Class clazz, boolean greify) {
		final BitmapFont font = textFont;
		font.getData().markupEnabled |= true;

		final List<IColoredString<Color>> text = new ArrayList<IColoredString<Color>>();
		final HColorCenter<Color> hcc = getColorCenter();
		text.add(hcc.translate(classesDescs.describe(clazz)));

		final List<Item> acc = new ArrayList<Item>(3);
		clazz.addItems(getTitle().getFoundry(), acc);

		final ItemPresenter<Color> ip = new ItemPresenter<>(hcc, msgs);

		if (!acc.isEmpty()) {
			text.add(IColoredString.Impl.<Color>create(classesDescs.startWithTheFollowingEquipment(clazz) + ": "));
			final Iterator<Item> it = acc.iterator();
			while (it.hasNext()) {
				text.add(hcc.translate(ip.present(it.next(), 1, 1, true)));
			}
		}

		final List<IColoredString<Color>> finalText = greify ? Colors.greify(text, grey, false) : text;
		return TextPanel.createNonGameWrappingPanel(markup, font, finalText);
	}

	@Override
	public void dispose() {
		super.dispose();

		Disposables.safeDisposeRenderer(renderer);
		renderer = null;
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (back)
			return new StartupScreen<I>(toScreenInput());
		else {
			final PlayerInput playerInput = new PlayerInput(chosen == null ? Class.getDefaultClass() : chosen);
			return new GameScreen<I>(getTitle(), toScreenInput(), /* no save */ null,
					Lists.newSingletonArrayList(playerInput));
		}
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new ClassChoosingScreen<I>(toScreenInput());
	}

	private String getClassTitle(com.hgames.core.player.Class clazz) {
		return classesDescs.name(clazz, false);
	}
}
