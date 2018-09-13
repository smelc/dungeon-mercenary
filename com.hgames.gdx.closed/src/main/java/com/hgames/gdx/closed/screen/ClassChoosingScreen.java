package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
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
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.actor.UniformActor;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.widget.TextPanel;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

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
	private final EnumMap<Class, ClassActors> classToActors;

	private final BitmapFont titleFont;
	private final BitmapFont subtitleFont;
	private final BitmapFont textFont;

	private final Color titleColor;
	private final Color borderColor;
	private final Color grey;

	private final IClassesDescriptions classesDescs;

	private Texture line;

	public ClassChoosingScreen(AbstractScreen.ScreenInput<I, Color> si) {
		super(si);
		this.classToActors = new EnumMap<Class, ClassActors>(Class.class);

		this.titleFont = getTitleFont();
		this.subtitleFont = getSubTitleFont();
		this.textFont = getTextFont();

		this.classesDescs = msgs.getClassesDescriptions();

		this.titleColor = AchievementsScreen.toColor(colorCenter, AchievementDifficulty.PLATINUM);
		this.borderColor = Color.WHITE;
		this.grey = colorCenter.get(100, 100, 100);
	}

	@Override
	protected void addInputProcessors(List<InputProcessor> processors) {
		processors.add(new InputAdapter() {
			@Override
			public boolean keyDown(int keycode) {
				/* To receive keyUp */
				return keycode == Keys.ENTER;
			}

			@Override
			public boolean keyUp(int keycode) {
				if (keycode == Keys.ENTER) {
					if (classToActors != null) {
						for (ClassActors classActor : classToActors.values()) {
							if (classActor.goContainer.isVisible()) {
								/* That's the one */
								handleGo();
								return true;
							}
						}
					}
				}
				return false;
			}
		});
	}

	@Override
	protected Actor buildMaster() {
		final Table all = new Table();
		final ScreenSizeManager ssm = getScreenSizeManager();
		all.setWidth(ssm.screenWidth);
		all.defaults().align(Align.left).expandX();

		addIntro(all);
		addClasses(all);

		return all;
	}

	protected void handleGo() {
		ClassChoosingScreen.this.dispose();
	}

	private void addIntro(Table parent) {
		final IClassesDescriptions cDescs = msgs.getClassesDescriptions();
		final float width = parent.getWidth();
		{
			final Color gold = AchievementsScreen.toColor(colorCenter, AchievementDifficulty.GOLD);
			final Label title = new Label(cDescs.introductionTitle(), new LabelStyle(titleFont, gold));
			title.setWrap(true);
			parent.add(title).prefWidth(width);
			parent.row();
		}
		{
			final Label then = new Label(cDescs.introductionText(), new LabelStyle(textFont, Color.WHITE));
			then.setWrap(true);
			parent.add(then).prefWidth(width);
			parent.row();
		}
	}

	private void addClasses(Table parent) {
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
		final int cellSize = getCellSize() / 2;
		for (int i = 0; i < nbClasses; i++) {
			final Class clazz = allList.get(i);
			final ClassActors actors = new ClassActors();
			final Actor classActor = buildClassActor(clazz, w, actors);
			classToActors.put(clazz, actors);
			parent.add(classActor).padTop(cellSize);
			parent.row();
		}
	}

	private static class ClassActors {

		private UniformActor topLine;
		private Table goContainer;
		private Label goButton;
		private Label classTitle;
		private Label classDesc;
		private UniformActor botLine;

		protected void setColor(Color color) {
			topLine.setColor(color);
			goButton.setColor(color);
			classTitle.setColor(color);
			classDesc.setColor(color);
			botLine.setColor(color);
		}

	}

	private Actor buildClassActor(final Class clazz, float width, ClassActors actors) {
		final Table result = new Table();
		result.defaults().align(Align.left);
		result.setWidth(width);
		if (line == null)
			line = GDXUtils.createTexture(null);
		actors.topLine = new UniformActor(width, 1, line);
		result.add(actors.topLine);
		result.row();
		result.add(buildClassActor0(clazz, width, actors));
		result.row();
		actors.botLine = new UniformActor(width, 1, line);
		result.add(actors.botLine);
		return result;
	}

	private Actor buildClassActor0(final Class clazz, float width, ClassActors actors) {
		final Label goButton = new Label("Go!", new Label.LabelStyle(titleFont, borderColor));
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
					handleGo();
			}
		});
		actors.goButton = goButton;
		final Table goContainer = UI.createBorderer(getAssetManager(), goButton, NinePatchFlavor.TRANS_CENTER);
		actors.goContainer = goContainer;
		/* Padding will get distributed left and right (see below) */
		final float padSize = HighScoresScreen.getPadSize(this);
		goContainer.setWidth(goButton.getWidth() + (padSize * 2));
		goContainer.setVisible(false);

		final float clazzWidth = Math.max(0, width - goContainer.getPrefWidth());
		final Actor clazzActor = buildClassDescriptionActor(clazz, clazzWidth, actors);

		final Table table = new Table();
		table.setWidth(width);
		table.defaults().align(Align.left);
		table.add(clazzActor);
		/* This distributes the padding */
		table.add(goContainer).prefWidth(goContainer.getWidth());

		table.addListener(new InputListener() {

			/*
			 * Not handling keyboard here (see addInputProcessors), because this Table may
			 * not have the keyboard focus if there's a scroller.
			 */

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
						updateClassActor(some, greify_, true);
					}

					ClassChoosingScreen.this.chosen = clazz;
				} else {
					final boolean enable = now != clazz;
					/*
					 * Toggling: either make this one active, or reactive everyone;
					 */
					for (Class some : Class.values()) {
						updateClassActor(some, some == clazz ? false : enable, some == clazz ? enable : false);
					}
					ClassChoosingScreen.this.chosen = enable ? clazz : null;
				}
			}

			private void updateClassActor(Class clz, boolean greify, boolean go) {
				final ClassActors clzActors = classToActors.get(clz);
				final Color color = greify ? grey : getColorCenter().getWhite();
				clzActors.goContainer.setVisible(go);
				clzActors.setColor(color);
				Gdx.graphics.requestRendering();
			}
		});

		return table;
	}

	private Actor buildClassDescriptionActor(Class clazz, float width, ClassActors actors) {
		final Table vgroup = new Table();
		vgroup.setWidth(width);

		final Label title = new Label(getClassTitle(clazz), new Label.LabelStyle(subtitleFont, titleColor));
		title.setAlignment(Align.center);
		title.setWrap(true);
		title.setWidth(width);
		vgroup.add(title);
		vgroup.row();
		actors.classTitle = title;

		final Label desc = describeClass(clazz);
		desc.setWrap(true);
		desc.setWidth(width);
		vgroup.add(desc).align(Align.left).prefWidth(width);
		actors.classDesc = desc;

		return vgroup;
	}

	private Label describeClass(Class clazz) {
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

		return TextPanel.createNonGameWrappingPanel(markup, font, text);
	}

	@Override
	public void dispose() {
		super.dispose();
		Disposables.safeDispose(line);
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		if (back || backPressed)
			return new StartupScreen<I>(toScreenInput());
		else {
			final PlayerInput playerInput = new PlayerInput(chosen == null ? Class.getDefaultClass() : chosen);
			assert !getTitle().useWorldMap();
			return new GameScreen<I>(toScreenInput(), /* no save */ null, /* no world save */ null,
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
