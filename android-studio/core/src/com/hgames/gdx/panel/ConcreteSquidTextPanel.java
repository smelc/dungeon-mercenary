package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.HPanelBuilder;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.SquidTextPanel;

/**
 * The implementation of {@link SquidTextPanel} you need to use.
 * 
 * @author smelC
 */
@Deprecated
public class ConcreteSquidTextPanel extends SquidTextPanel<Color> {

	protected final GDXGame game;

	protected Boolean smallFontMode = null;

	public ConcreteSquidTextPanel(GDXGame game) {
		this.game = game;

		final HColorCenter<Color> hcc = game.getColorCenter();

		this.backgroundColor = hcc.getActionPanelBackgroundColor();
		this.borderColor = hcc.getActionPanelBorderColor();
		this.borderSize = game.getSizeManager().cellWidth / 4;
	}

	@Override
	public void init(List<IColoredString<Color>> text) {
		this.text = new ArrayList<IColoredString<Color>>(text);

		/*
		 * This is a fuzzy computation, to try using the map's font is the
		 * display is large
		 */
		int totalLength = 0;
		for (IColoredString<?> ics : text)
			totalLength += ics.length();

		{
			final SizeManager szm = game.getSizeManager();

			/* -1/2 for the border */
			maxHeight = szm.getVisibleVerticalCellsOfMap() - 1;
			maxWidth = szm.getVisibleHorizontalCellsOfMap() - 2;
		}

		final int availableLength = maxHeight * maxWidth;
		if (totalLength * 3 < availableLength) {
			/* It seems there's some space. Use map cell size. */
			smallFontMode = false;
		} else {
			smallFontMode = true;
			/*
			 * We use a smaller font size, so we can have more cells. This
			 * computation must be consistent with 'buildPanel' below.
			 */
			maxHeight = Math.round(maxHeight * 1.3f);
			maxWidth = Math.round(maxWidth * 1.3f);
		}

		prepare();
	}

	@Override
	protected ISquidPanel<Color> buildPanel(int width, int height) {
		if (smallFontMode == null) {
			Global.log(SquidTags.LAYOUT, getClass().getSimpleName()
					+ ".smallFontMode should not be null at this point. Recovering.");
			/* Don't try something fancy */
			smallFontMode = false;
		}

		final ISquidPanel<Color> result;

		if (smallFontMode) {
			/* It seems there's not that much space */
			final SizeManager szm = game.getSizeManager();
			/*
			 * Computation must be consistent with assignment of .max* fields in
			 * init above
			 */
			int szw = (szm.cellWidth * 2) / 3;
			int szh = (szm.cellHeight * 2) / 3;
			assert szw == szh;
			if (szw % 2 != 0) {
				/* Not even! */
				if (HPanelBuilder.SMALLEST_FONT_SZ < szw) {
					/*
					 * Make it smaller, this is safe w.r.t. computation in init
					 */
					szw--;
					szh--;
				} else {
					/* Make it bigger, pray for the best... */
					szw++;
					szh++;
				}
			}
			result = game.buildSquidPanel(width, height, szw, szh, null);

			if (Global.DEBUG) {
				Global.log(SquidTags.LAYOUT,
						"Chosen cell width and height in smallFontMode: " + szw + "x" + szh);
			}
		} else {
			/* It seems there's some space */
			result = game.buildSquidPanel(width, height, game.getAlreadyAllocatedTCF());
		}

		if (Global.DEBUG) {
			final int pixelWidth = width * result.cellWidth();
			final int pixelHeight = height * result.cellHeight();
			final int screenw = Gdx.graphics.getWidth();
			final int screenh = Gdx.graphics.getHeight();
			Global.log(SquidTags.LAYOUT, "panel width in pixels: " + pixelWidth
					+ (screenw < pixelWidth ? " (larger than the screen: " + screenw + "!)" : ""));
			Global.log(SquidTags.LAYOUT, "panel height in pixels: " + pixelHeight
					+ (screenw < pixelHeight ? " (higher than the screen: " + screenh + "!)" : ""));
		}

		return result;
	}

}
