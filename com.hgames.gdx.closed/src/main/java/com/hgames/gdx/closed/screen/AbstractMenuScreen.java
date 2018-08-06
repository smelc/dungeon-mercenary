package com.hgames.gdx.closed.screen;

import static com.hgames.gdx.closed.assets.HAssetManager.NPD_BORDER_SIZE;

import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation;
import com.hgames.core.KeysInterpretation;
import com.hgames.core.Utils;
import com.hgames.core.persistent.HProperties;
import com.hgames.core.persistent.HPropertiesKeys;
import com.hgames.gdx.closed.AnywhereInputProcessor;
import com.hgames.gdx.closed.HPanelBuilder;
import com.hgames.gdx.closed.IPlatformDependent;
import com.hgames.gdx.closed.PlatformDependent;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.widget.TextMenu;
import com.hgames.gdx.closed.widget.TextMenu.TextMenuStyle;
import com.hgames.gdx.closed.widget.ZoomSpinner;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * A screen that displays a menu.
 * 
 * @author smelC
 */
public abstract class AbstractMenuScreen<I extends ILevelIdentifier> extends AbstractScreen<I, Color> {

	protected final IKeysInterpretation keysInterpretation;

	/**
	 * Reset to {@code null} if you want to change the menu's content without
	 * changing the Screen
	 */
	protected/* @Nullable */TextMenu menu;

	protected AbstractMenuScreen(ScreenInput<I, Color> si) {
		super(si);
		this.keysInterpretation = new KeysInterpretation();
	}

	@Override
	public void dispose() {
		super.dispose();

		if (menu != null)
			menu.dispose();
	}

	/**
	 * @param plusOrMinus
	 *            Whether cell size must be increased or decreased.
	 * @return Whether the resize is accepted.
	 */
	public boolean internalResize(boolean plusOrMinus) {
		/* Because this method is called by the ZSpinner which is built after menus */
		assert menu != null;

		final HPanelBuilder hpb = getPanelBuilder();
		final IPlatformDependent<I> platDep = getIPlatformDependent();
		final int smallestCellSize = hpb.getSmallestCellSize();
		final int largestCellSize = hpb.getLargestCellSize();

		/*
		 * Valid call, because called after buildMenu hence preferred cell size has been
		 * saved
		 */
		final int cellSizeNow = getCellSize();
		final int newCellSize = cellSizeNow + ((plusOrMinus ? 1 : -1) * hpb.getCellJump());
		if (plusOrMinus) {
			if (newCellSize > largestCellSize)
				return false;
		} else {
			if (newCellSize < smallestCellSize)
				return false;
		}
		final BitmapFont font = hpb.getFontSafely(false, newCellSize);
		if (font == null)
			/* No change */
			return false;

		/* Store new desired cell size, which will make next screen change its size */
		Global.infoLog(Tags.LAYOUT, "Changing desired cell size: " + cellSizeNow + "->" + newCellSize);
		final HProperties props = platDep.getProperties();
		props.setProperty(HPropertiesKeys.DESIRED_CELL_SIZE, String.valueOf(newCellSize));
		platDep.writePreferences(props);

		resize(sizeManager.screenWidth, sizeManager.screenHeight);

		return true;
	}

	@Override
	public void render(float delta) {
		assert (menu == null) == (stage == null);
		if (menu != null && stage != null) {
			clearScreen();
			stage.act();
			stage.draw();
			return;
		}

		stage = buildStage();
		menu = buildMenu();
		menu.setPosition(sizeManager.screenWidth / 3, 0);
		stage.addActor(menu);
		stage.addActor(buildZSpinner());

		menu.addListener(buildMenuInputListener());

		stage.setKeyboardFocus(menu);
		stage.setScrollFocus(menu);

		Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), stage));
		Gdx.graphics.requestRendering();
	}

	protected abstract List<IColoredString<Color>> buildButtonsText();

	/**
	 * Callback done when Cancel is called in the menu (mouse right click)
	 */
	protected abstract void cancel();

	/**
	 * Callback done after creating the menu
	 * 
	 * @param buttons
	 *            TODO
	 */
	protected void interceptShortcutsHelper(List<IColoredString<Color>> buttons,
			@SuppressWarnings("unused") MenuShortcutsHelper helper) {
		/* Nothing done */
	}

	/**
	 * Callback done when the {@code i}-th button is pressed.
	 * 
	 * @param i
	 */
	protected abstract void selectedButton(int i);

	protected abstract boolean showCancelInTip();

	/** This method stores a preferred cell size */
	private TextMenu buildMenu() {
		final HPanelBuilder hpb = getPanelBuilder();
		final List<IColoredString<Color>> buttons = buildButtonsText();
		final int cellSize = getCellSize(buttons);
		final BitmapFont menuFont = hpb.getFontSafely(false, cellSize);
		final MenuShortcutsHelper helper = new MenuShortcutsHelper(getColorCenter());
		interceptShortcutsHelper(buttons, helper);
		return new TextMenu(getAssetManager(),
				new TextMenuStyle(menuFont, sizeManager.screenWidth / 3, sizeManager.screenHeight, false), buttons,
				helper) {
			@Override
			public PanelKind getPanelKind() {
				return PanelKind.OTHER_NO_INNER_MARGIN;
			}

			@Override
			public boolean isInputCapturing() {
				return true;
			}

			@Override
			protected void back() {
				AbstractMenuScreen.this.cancel();
			}

			@Override
			protected void selectedButton(int idx) {
				AbstractMenuScreen.this.selectedButton(idx);
			}
		};
	}

	private InputListener buildMenuInputListener() {
		return new InputListener() {

			@Override
			public boolean keyDown(InputEvent event, int keycode) {
				/* To receive keyUp */
				return true;
			}

			@Override
			public boolean keyTyped(InputEvent event, char character) {
				final Boolean offset = keysInterpretation.isOffset(character);
				return offset != null && internalResize(offset.booleanValue());
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.ESCAPE || keycode == Keys.BACKSPACE) {
					AbstractMenuScreen.this.dispose();
					return true;
				} else
					return false;
			}

			@Override
			public boolean scrolled(InputEvent event, float x, float y, int amount) {
				return internalResize(amount < 0);
			}

		};
	}

	private Actor buildZSpinner() {
		/*
		 * Valid call, because called after buildMenu hence preferred cell size has been
		 * saved
		 */
		final int cellSize = getCellSize();
		final ZoomSpinner zspinner = new ZoomSpinner(this, cellSize);
		final float x = sizeManager.screenWidth - (cellSize * 2) - NPD_BORDER_SIZE;
		final float y = sizeManager.cellHeight;
		final Table borderer = new Table();
		borderer.add(zspinner);
		borderer.setSize(zspinner.getWidth() + NPD_BORDER_SIZE, zspinner.getHeight() + NPD_BORDER_SIZE);
		borderer.setBackground(getAssetManager().getButtonNinePatch(NinePatchFlavor.TRANS_CENTER));
		final Actor result = borderer;
		result.setPosition(x, y);
		return borderer;
	}

	/** This method saves a preferred cell size */
	private int getCellSize(List<IColoredString<Color>> buttons) {
		final IPlatformDependent<I> ipd = getIPlatformDependent();
		final HProperties props = ipd.getProperties();
		final int desiredCellSize = PlatformDependent.getDesiredCellSize(props);
		if (desiredCellSize < 0) {
			/* No preferred cell size */
			final int cellSize = guessCellSize(ipb, buttons, getScreenSizeManager(), 0);
			props.setProperty(HPropertiesKeys.DESIRED_CELL_SIZE, String.valueOf(cellSize));
			ipd.writePreferences(props);
			Global.infoLog(Tags.LAYOUT,
					"Chosen default cell size: " + cellSize + " and stored it as the preferred one");
			return cellSize;
		} else {
			/* There's a cell size in the preferences */
			return desiredCellSize;
		}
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

	private static int computeVCells(Collection<? extends IColoredString<?>> buttonsText) {
		final int nbButtons = buttonsText.size();
		/* nbButtons + inter buttons padding + margins */
		return nbButtons + (nbButtons - 1) + (nbButtons * 2);
	}

	private static int guessCellSize(IPanelBuilder ipb, List<IColoredString<Color>> buttonsText,
			ScreenSizeManager sizeManager, int xpadding) {
		/*
		 * If values are changed below, or if subclassers can set more parameters of
		 * ButtonPanel, these two methods must be changed.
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

		int cellSize = -1;

		int mean = (vCells + hCells) / 2;
		cellSize = screenWidth < screenHeight ? screenWidth / mean : screenHeight / mean;
		if (!Utils.isEven(cellSize))
			cellSize--;
		if (ipb.acceptsCellOfSize(cellSize))
			return cellSize;
		return ipb.adjustCellSize(cellSize);
	}

}
