package com.hgames.gdx.panel;

import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;

import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.shared.Global;
import com.hgames.shared.Utils;

/**
 * @author Clément Hurlin
 */
public class SquidPanelBuilder {

	/**
	 * @param hCells
	 *            The number of horizontal cells of the panel to build.
	 * @param vCells
	 *            The number of vertical cells of the panel to build.
	 * @param cellWidth
	 *            The width of a cell (in pixels).
	 * @param cellHeight
	 *            The height of a cell (in pixels).
	 * @return A freshly built panel.
	 */
	public static SquidPanel build(int hCells, int vCells, int cellWidth, int cellHeight) {
		TextCellFactory tcf = new TextCellFactory();

		if (cellWidth == cellHeight) {
			final int fontSize = fontSizeForCellSize(cellWidth);
			if (!hasFontOfSize(fontSize))
				throw new IllegalStateException(String.format("Not font of size %d", fontSize));

			final String fontFile = String.format("font-%d.fnt", fontSize);

			if (Global.DEBUG)
				System.out.println("Using font file: " + fontFile);

			tcf = tcf.font(fontFile);
			for (TextureRegion region : tcf.font().getRegions())
				region.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
			tcf = tcf.initByFont();
			tcf = tcf.width(cellWidth).height(cellHeight);
			return new SquidPanel(hCells, vCells, tcf);
		} else
			throw new IllegalStateException("Non square cells aren't supported");
	}

	public static boolean hasFontForCellOfSize(int cellSize) {
		return hasFontOfSize(fontSizeForCellSize(cellSize));
	}

	public static int fontSizeForCellSize(int cellSize) {
		return cellSize - 4;
	}

	public static boolean hasFontOfSize(int sz) {
		return Utils.isEven(sz) && 6 <= sz && sz <= 50;
	}

}
