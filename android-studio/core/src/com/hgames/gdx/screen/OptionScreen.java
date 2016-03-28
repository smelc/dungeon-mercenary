package com.hgames.gdx.screen;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import com.hgames.gdx.HPanelBuilder;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.gdx.panel.ConcreteHVerticalMenu;
import com.hgames.shared.messages.Language;
import com.hgames.shared.persistent.HProperties;

import squidpony.panel.IColoredString;

/**
 * The screen to display options.
 * 
 * @author smelC
 */
public class OptionScreen extends AbstractScreen<Color> {

	protected ConcreteHVerticalMenu menu;

	public OptionScreen(AbstractScreen.ScreenInput<Color> si) {
		super(si);
	}

	@Override
	public void render(float delta) {
		if (menu == null) {
			if (stage == null)
				stage = buildStage();
			buildMenu();
			final ScrollPane master = menu.getMasterGroup();
			stage.addActor(master);
			final VerticalGroup group = menu.getGroup();
			group.align(Align.center);
			master.setSize(sizeManager.screenWidth, sizeManager.screenHeight);
			master.layout();
			stage.draw();
			menu.drawHelpTip(stage.getBatch(), global.messages, true);
		}
	}

	protected void buildMenu() {
		assert stage != null;

		final Language[] languages = Language.values();

		final HPanelBuilder hpb = getHPanelBuilder();
		menu = new ConcreteHVerticalMenu(hpb, sizeManager, hcc) {
			@Override
			protected void selectedButton(int idx) {
				final Language l = languages[idx];
				global.setLanguage(l);
				HProperties prefs = ipd.getPreferences();
				if (prefs == null)
					prefs = ipd.getEmptyProperties();
				prefs.setProperty(IPlatformDependent.Impl.PREFERRED_LANGUAGE, l.name().toLowerCase());
				ipd.writePreferences(prefs);
				/* Will go back to startup screen */
				OptionScreen.this.dispose();
			}
		};

		final Color white = hcc.getWhite();

		for (Language l : languages)
			menu.addButton(IColoredString.Impl.create("  " + global.messages.language(l) + "  ", white));

		{
			List<IColoredString<Color>> buttonsText = menu.getButtonsText();
			final int cellSize = AbstractMenuScreen.getCellSize(hpb, buttonsText, sizeManager, 0);
			menu.setMainFont(cellSize);
			assert menu.helpFont != null;
		}

		final WidgetGroup group = menu.getGroup();
		group.setSize(sizeManager.screenWidth, sizeManager.screenHeight);

		group.addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* To receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.ESCAPE || keycode == Keys.BACKSPACE) {
					OptionScreen.this.dispose();
					return true;
				} else
					return false;
			}
		});

		menu.prepare();

		stage.setKeyboardFocus(group);

		Gdx.input.setInputProcessor(stage);
	}

	@Override
	protected AbstractScreen<Color> getNext0() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected AbstractScreen<Color> getNextAfterResize() {
		return new OptionScreen(toScreenInput());
	}

}
