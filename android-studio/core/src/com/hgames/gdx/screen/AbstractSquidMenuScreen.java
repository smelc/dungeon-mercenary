package com.hgames.gdx.screen;

import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.hgames.gdx.AnywhereInputProcessor;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidgrid.gui.gdx.SquidPanel;

/**
 * A screen that displays a menu.
 * 
 * @author smelC
 */
@Deprecated
public abstract class AbstractSquidMenuScreen extends AbstractScreen<Color> {

	protected/* @Nullable */ButtonsPanel<Color> buttonsPanel;

	/* Initially set to true if this panel slides */
	protected boolean acting = false;

	protected boolean drawnNonActing = false;

	public AbstractSquidMenuScreen(ScreenInput<Color> si) {
		super(si);
	}

	@Override
	public void render(float delta) {
		if (buttonsPanel != null && stage != null) {
			if (isActing()) {
				stage.act();
				stage.draw();
				/* Must be done after drawing */
				buttonsPanel.putButtonsMarginsAndBorder();
			}
			if (drawnNonActing)
				return;
		}

		drawnNonActing = true;

		final List<IColoredString<Color>> buttonsText = buildButtonsText(global.messages);
		final int cellSize = getCellSize(ipb, buttonsText, sizeManager, getXPadding());

		final SquidPanel bg = buildScreenWideSquidPanel(cellSize);
		final SquidPanel fg = buildScreenWideSquidPanel(cellSize);
		/*
		 * TODO CH: Here 'bg' and 'fg' have a position that indicates the screen
		 * margins they require. Use that.
		 */
		buttonsPanel = new ButtonsPanel.PreAllocatedPanels<Color>(bg, fg, buttonsText) {
			@Override
			protected void selectedButton(int i) {
				AbstractSquidMenuScreen.this.selectedButton(i);
			}
		};
		buttonsPanel.insideButtonBGColor = hcc.getButtonsInside();
		buttonsPanel.buttonsMarginColor = hcc.getButtonsMargin();
		buttonsPanel.interButtonMargin = 2;
		buttonsPanel.xpadding = getXPadding();
		buttonsPanel.buttonMargin = cellSize / 3;
		buttonsPanel.shortcutCharacterColor = hcc.getShortcutColor();
		buttonsPanel.bgColor = hcc.getDefaultBackgroundColor();
		postPanelBuildHook();
		stage = buildStage();
		stage.addActor(buttonsPanel);
		final InputProcessor pi = buttonsPanel.putAll(false, /* see below */ false);
		Global.logIfDebug(Tags.INFOS, "Setting " + buttonsPanel + " as the input processor");
		Gdx.input.setInputProcessor(new InputMultiplexer(new AnywhereInputProcessor(this), pi));
		stage.draw();
		/* Must be done after 'draw()' */
		buttonsPanel.putButtonsMarginsAndBorder();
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

	@Override
	public void resume() {
		// XXX CH Useless for dekstop and GWT. Was useful for Android ?
		// if (buttonsPanel != null)
		// buttonsPanel.putAll(false, true);
	}

	/**
	 * @return Whether this menu is acting now.
	 */
	public boolean isActing() {
		return acting;
	}

	protected abstract List<IColoredString<Color>> buildButtonsText(IMessages msgs);

	/**
	 * @return A cardinal direction, or {@link Direction#NONE} if no sliding.
	 */
	protected abstract Direction getSlidingDirection();

	/**
	 * Method called after the buttons panel has been built, but before
	 * displaying it.
	 */
	protected void postPanelBuildHook() {
		final Direction d = getSlidingDirection();
		if (d != null && d != Direction.NONE) {
			switch (d) {
			case RIGHT:
				buttonsPanel.setPosition(-sizeManager.screenWidth, 0);
				break;
			case UP:
				buttonsPanel.setPosition(sizeManager.leftMargin, -sizeManager.screenHeight);
				break;
			case LEFT:
				buttonsPanel.setPosition(sizeManager.screenWidth, 0);
				break;
			case DOWN:
				buttonsPanel.setPosition(sizeManager.leftMargin, sizeManager.screenHeight);
				break;
			case DOWN_LEFT:
			case DOWN_RIGHT:
			case NONE:
			case UP_LEFT:
			case UP_RIGHT:
				throw Utils.newUnmatchedISE(d);
			}
			buttonsPanel.addAction(
					Actions.sequence(Actions.moveTo(sizeManager.leftMargin, sizeManager.botMargin, 0.5f),
							Actions.run(new Runnable() {
								@Override
								public void run() {
									AbstractSquidMenuScreen.this.acting = false;
								}
							})));
		}
	}

	protected int getXPadding() {
		return 1;
	}

	/**
	 * Callback done when the {@code i}-th button is pressed.
	 * 
	 * @param i
	 */
	protected abstract void selectedButton(int i);

	public static int getCellSize(IPanelBuilder ipb, List<IColoredString<Color>> buttonsText,
			ScreenSizeManager sizeManager, int xpadding) {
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
				throw Utils.newBugComputationSize();
		}

		return cellSize;
	}

}
