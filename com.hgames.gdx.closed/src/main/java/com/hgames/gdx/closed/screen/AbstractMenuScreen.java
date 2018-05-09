package com.hgames.gdx.closed.screen;

import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.panel.ConcreteTextMenu;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * A screen that displays a menu.
 * 
 * @author smelC
 */
public abstract class AbstractMenuScreen<I extends ILevelIdentifier> extends AbstractScreen<I, Color> {

	/**
	 * Reset to {@code null} if you want to change the menu's content without
	 * changing the Screen
	 */
	protected/* @Nullable */ConcreteTextMenu menu;

	/* Initially set to true if this panel slides */
	protected boolean acting = false;

	protected boolean drawnNonActing = false;

	/** A cardinal direction, or {@link Direction#NONE} if no sliding. */
	protected final Direction slidingDirection;

	protected AbstractMenuScreen(ScreenInput<I, Color> si) {
		super(si);
		this.slidingDirection = null;
	}

	protected AbstractMenuScreen(ScreenInput<I, Color> si, Direction slidingDirection) {
		super(si);
		this.slidingDirection = slidingDirection;
	}

	@Override
	public void render(float delta) {
		if (menu != null && stage != null) {
			clearScreen();
			stage.act();
			drawStage();
			return;
		}

		drawnNonActing = true;

		final HPanelBuilder hpb = getPanelBuilder();
		final HColorCenter<Color> hcc = getColorCenter();
		menu = new ConcreteTextMenu(hpb, hcc, sizeManager.screenWidth, sizeManager.screenHeight) {
			@Override
			protected void selectedButton(int idx) {
				AbstractMenuScreen.this.selectedButton(idx);
			}

			@Override
			protected void cancel() {
				AbstractMenuScreen.this.cancel();
			}
		};
		stage = buildStage();
		// menu.bgColor = hcc.getDefaultBackgroundColor();
		final List<IColoredString<Color>> buttonsText = buildButtonsText(global.messages);
		menu.setButtons(buttonsText);
		{
			final int cellSize;
			try {
				cellSize = AbstractMenuScreen.getCellSize(hpb, buttonsText, sizeManager, 0);
			} catch (CannotLayoutScreenException e) {
				final String msg = "Please make the window bigger";
				/* Let's try to write a message */
				final int size = sizeManager.screenWidth / (msg.length() / 2);
				try {
					final int adjusted = ipb.adjustCellSize(size);
					final BitmapFont font = hpb.serifFontForCellSize(adjusted);
					final Label label = new Label(msg, new Label.LabelStyle(font, hcc.getWhite()));
					label.layout(); // so that 'glyph' is meaningful
					final GlyphLayout glyph = label.getGlyphLayout();
					label.setX(Math.max((sizeManager.screenWidth - glyph.width), 0) / 2);
					label.setY(sizeManager.screenHeight / 2);
					stage.addActor(label);
				} catch (Exception __) {
					/* Ignore */
				}
				Gdx.graphics.requestRendering();
				stage.draw();
				/*
				 * Things will go back to normal if user resizes the window
				 * appropriately
				 */
				return;
			}
			menu.setMainFont(cellSize);
			assert menu.helpFont != null;
		}
		final ScrollPane master = menu.getMasterGroup();
		stage.addActor(master);
		final VerticalGroup group = menu.getGroup();
		group.align(Align.center);
		master.layout();

		group.addListener(new InputListener() {
			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* To receive keyUp */
				return true;
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.ESCAPE || keycode == Keys.BACKSPACE) {
					AbstractMenuScreen.this.dispose();
					return true;
				} else
					return false;
			}
		});

		prePanelBuildHook();

		menu.prepare();

		postPanelBuildHook();

		stage.setKeyboardFocus(master);

		Global.logIfDebug(Tags.INFOS,
				"[" + getClass().getSimpleName() + "] Setting the stage as the input processor", false);
		Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), stage));

		Gdx.graphics.requestRendering();
		drawStage();
	}

	/**
	 * @return Whether this menu is acting now.
	 */
	public boolean isActing() {
		return acting;
	}

	@Override
	public void dispose() {
		super.dispose();

		if (menu != null)
			menu.dispose();
	}

	protected abstract List<IColoredString<Color>> buildButtonsText(IMessages msgs);

	/**
	 * Callback done when Cancel is called in the menu (mouse right click)
	 */
	protected abstract void cancel();

	protected abstract boolean showCancelInTip();

	protected void prePanelBuildHook() {
		/* Subclassers can override */
	}

	/**
	 * Method called after the buttons panel has been built, but before
	 * displaying it.
	 */
	protected void postPanelBuildHook() {
		final WidgetGroup master = menu.getMasterGroup();
		final Direction d = slidingDirection;
		if (d != null && d != Direction.NONE) {
			switch (d) {
			case RIGHT:
				master.setPosition(-sizeManager.screenWidth, 0);
				break;
			case UP:
				master.setPosition(0, -sizeManager.screenHeight);
				break;
			case LEFT:
				master.setPosition(sizeManager.screenWidth, 0);
				break;
			case DOWN:
				master.setPosition(0, sizeManager.screenHeight);
				break;
			case DOWN_LEFT:
			case DOWN_RIGHT:
			case NONE:
			case UP_LEFT:
			case UP_RIGHT:
				throw Utils.newUnmatchedISE(d);
			}
			master.addAction(Actions.sequence(Actions.moveTo(0, 0, 0.5f), Actions.run(new Runnable() {
				@Override
				public void run() {
					AbstractMenuScreen.this.acting = false;
				}
			})));
		}
	}

	protected int getXPadding() {
		return 2;
	}

	protected void drawStage() {
		if (menu == null)
			return;
		if (stage == null)
			stage = buildStage();
		if (stage == null)
			return;
		stage.draw();
		menu.drawHelpTip(stage.getBatch(), global.messages, true);
		menu.needsDrawing = false;
	}

	/**
	 * Callback done when the {@code i}-th button is pressed.
	 * 
	 * @param i
	 */
	protected abstract void selectedButton(int i);

	public static int getCellSize(IPanelBuilder ipb, List<IColoredString<Color>> buttonsText,
			ScreenSizeManager sizeManager, int xpadding) throws CannotLayoutScreenException {
		/*
		 * If values are changed below, or if subclassers can set more
		 * parameters of ButtonPanel, these two methods must be changed.
		 */
		final int minVCells = computeVCells(buttonsText);
		final int minHCells = computeHCells(buttonsText, xpadding);
		final int idealVCells = minVCells + buttonsText.size();
		final int idealHCells = minHCells + 2;
		int vCells = idealVCells;
		int hCells = idealHCells;

		if (!Utils.isEven(vCells))
			vCells--;
		if (!Utils.isEven(hCells))
			hCells--;

		final int screenWidth = sizeManager.screenWidth;
		final int screenHeight = sizeManager.screenHeight;

		boolean acceptable = false;
		int cellSize = -1;

		while (!acceptable) {
			int mean = (vCells + hCells) / 2;
			cellSize = screenWidth < screenHeight ? screenWidth / mean : screenHeight / mean;
			if (!Utils.isEven(cellSize))
				cellSize--;
			if (ipb.hasFontForCellOfSize(cellSize)) {
				acceptable = true;
				break;
			}
			if (ipb.cellSizeTooBig(cellSize)) {
				/* Increase number of cells, to make the font smaller */
				if (vCells < hCells)
					hCells += 2;
				else if (hCells < vCells)
					vCells += 2;
				else {
					assert hCells == vCells;
					vCells += 2;
					hCells += 2;
				}
			} else
				throw new CannotLayoutScreenException();
		}

		return cellSize;
	}

	private static int computeVCells(Collection<? extends IColoredString<?>> buttonsText) {
		final int nbButtons = buttonsText.size();
		/* nbButtons + inter buttons padding + margins */
		return nbButtons + (nbButtons - 1) + (nbButtons * 2);
	}

	private static int computeHCells(Iterable<? extends IColoredString<?>> buttonsText, int xpadding) {
		int max = 0;
		for (IColoredString<?> cs : buttonsText) {
			final int local = cs.length();
			if (max < local)
				max = local;
		}
		return max + (xpadding * 2);
	}

}
