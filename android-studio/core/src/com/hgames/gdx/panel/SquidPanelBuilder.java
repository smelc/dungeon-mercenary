package com.hgames.gdx.panel;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.hgames.shared.Utils;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;

/**
 * @author Clément Hurlin
 */
public class SquidPanelBuilder {

	protected final IColorCenter<Color> icc;
	public final @Nullable AssetManager assetManager;

	public SquidPanelBuilder(IColorCenter<Color> icc, @Nullable AssetManager assetManager) {
		this.icc = icc;
		this.assetManager = assetManager;
	}

	/**
	 * @param screenWidth
	 * @param screenHeight
	 * @param desiredCellSize
	 * @return A screen wide squid panel, margins-aware, and with its position
	 *         set.
	 */
	public SquidPanel build(int screenWidth, int screenHeight, int desiredCellSize,
			@Nullable TextCellFactory tcf) {
		final int sz = SquidPanelBuilder.adjustCellSize(desiredCellSize);
		final int hcells = screenWidth / sz;
		final int vcells = screenHeight / sz;
		final SquidPanel result = buildByCells(hcells, vcells, sz, sz, tcf);
		final int vmargin = screenHeight - (vcells * sz);
		final int hmargin = screenWidth - (hcells * sz);
		result.setPosition(hmargin / 2, vmargin / 2);
		/* TODO CH Draw margins ? */
		return result;
	}

	/**
	 * @param hCells
	 *            The number of horizontal cells of the panel to build.
	 * @param vCells
	 *            The number of vertical cells of the panel to build.
	 * @param cellWidth
	 *            The width of a cell (in pixels).
	 * @param cellHeight
	 *            The height of a cell (in pixels).
	 * @param tcf_
	 *            The text cell factory to use, if any.
	 * @return A freshly built panel.
	 */
	public SquidPanel buildByCells(int hCells, int vCells, int cellWidth, int cellHeight,
			@Nullable TextCellFactory tcf_) {
		final TextCellFactory tcf = tcf_ == null ? new TextCellFactory(assetManager) : tcf_;

		if (cellWidth == cellHeight) {
			final int fontSize = fontSizeForCellSize(cellWidth);
			if (!hasFontOfSize(fontSize))
				throw new IllegalStateException(String.format("Not font of size %d", fontSize));

			final String fontFile = String.format("font-%d.fnt", fontSize);

			// if (Global.DEBUG)
			// System.out.println("Using font file: " + fontFile);

			if (tcf_ == null) {
				/* Initialize it */
				tcf.font(fontFile);
				for (TextureRegion region : tcf.font().getRegions())
					region.getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
				tcf.initByFont();
				tcf.width(cellWidth).height(cellHeight);
			}
			final SquidPanel result = new SquidPanel(hCells, vCells, tcf);
			result.setColorCenter(icc);
			return result;
		} else
			throw new IllegalStateException("Non square cells aren't supported");
	}

	/**
	 * @param sz
	 * @return A valid cell size, as close as possible to {@code sz}.
	 */
	public static int adjustCellSize(int sz) {
		int result = Utils.isEven(sz) ? sz : sz - 1;
		if (hasFontForCellOfSize(result))
			return result;
		if (cellSizeTooBig(sz)) {
			final int offset = -2;
			while (0 < result) {
				result += offset;
				if (hasFontForCellOfSize(result))
					return result;
			}
			throw Utils.newBugComputationSize();
		} else if (cellSizeTooSmall(result)) {
			final int offset;
			offset = 2;
			while (/* It's better to stop one day */ result < 512) {
				result += offset;
				if (hasFontForCellOfSize(result))
					return result;
			}
			throw Utils.newBugComputationSize();
		} else
			throw Utils.newBugComputationSize();

	}

	public static boolean cellSizeTooBig(int cellSize) {
		return LARGEST_FONT < fontSizeForCellSize(cellSize);
	}

	public static boolean cellSizeTooSmall(int cellSize) {
		return fontSizeForCellSize(cellSize) < SMALLEST_FONT;
	}

	public static boolean hasFontForCellOfSize(int cellSize) {
		return hasFontOfSize(fontSizeForCellSize(cellSize));
	}

	public static int fontSizeForCellSize(int cellSize) {
		return cellSize + FONT_OFFSET;
	}

	public static boolean hasFontOfSize(int sz) {
		return Utils.isEven(sz) && SMALLEST_FONT <= sz && sz <= LARGEST_FONT;
	}

	private static final int SMALLEST_FONT = 6;
	private static final int LARGEST_FONT = 50;

	private static final int FONT_OFFSET = -4;
}
