package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.shared.color.HColorCenter;

import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors.
 */
public abstract class AbstractScreen<T extends Color> extends ScreenAdapter {

	protected final ScreenSizeManager sizeManager;
	protected final HColorCenter<T> colorCenter;
	protected final T marginColor;

	protected final Stage stage;

	protected boolean disposed;

	public AbstractScreen(Coord screenSize, int mapCellSize, HColorCenter<T> colorCenter) {
		this.sizeManager = new ScreenSizeManager(screenSize, mapCellSize);
		this.colorCenter = colorCenter;
		this.marginColor = colorCenter.get(30, 30, 30);
		this.stage = new Stage(new ScreenViewport());
	}

	@Override
	public abstract void render(float delta);

	/**
	 * @return The next screen to show or {@code null} to quit. Called when this
	 *         one is disposed.
	 */
	public abstract @Nullable AbstractScreen<T> getNext();

	@Override
	public void dispose() {
		if (!disposed) {
			disposed = true;
			/*
			 * Either we're moving to a new screen, in which case this avoids
			 * glitches if the new screen does not paint everything; or we're
			 * leaving in which case we don't care.
			 */
			drawRectangle(0, 0, sizeManager.screenWidth, sizeManager.screenHeight, ShapeType.Filled,
					colorCenter.getBlack());
			stage.dispose();
		}
	}

	public boolean isDisposed() {
		return disposed;
	}

	protected void drawMargin(Coord bottomLeft, int width, int height) {
		drawRectangle(bottomLeft.x, bottomLeft.y, width, height, ShapeType.Filled, marginColor);
	}

	/**
	 * @param desiredCellSize
	 * @return A screen wide squid panel, margins-aware, and with its position
	 *         set.
	 */
	protected final SquidPanel buildScreenWideSquidPanel(int desiredCellSize) {
		final int sz = SquidPanelBuilder.adjustCellSize(desiredCellSize);
		final int hcells = sizeManager.screenWidth / sz;
		final int vcells = sizeManager.screenHeight / sz;
		final SquidPanel result = buildSquidPanel(hcells, vcells, sz);
		final int vmargin = sizeManager.screenHeight - (vcells * sz);
		final int hmargin = sizeManager.screenWidth - (hcells * sz);
		result.setPosition(hmargin / 2, vmargin / 2);
		/* TODO CH Draw margins ? */
		return result;
	}

	/**
	 * @return A screen wide squid panel, margins-aware, and with its position
	 *         set.
	 */
	protected final SquidPanel buildScreenWideSquidPanel() {
		final SquidPanel result = buildSquidPanel(sizeManager.wCells, sizeManager.hCells);
		/* TODO CH Draw margins ? */
		result.setPosition(sizeManager.leftMargin, sizeManager.botMargin);
		return result;
	}

	/**
	 * @param width
	 * @param height
	 * @return A panel of size {@code (width, height)} that uses the default
	 *         cell size. Its position isn't set.
	 */
	protected final SquidPanel buildSquidPanel(int width, int height) {
		return buildSquidPanel(width, height, sizeManager.cellSize);
	}

	/**
	 * @param width
	 * @param height
	 * @param cellSize
	 * @return A panel of size {@code (width, height)} that has {@code cellSize}
	 *         . Its position isn't set.
	 */
	protected final SquidPanel buildSquidPanel(int width, int height, int cellSize) {
		return SquidPanelBuilder.build(width, height, cellSize, cellSize);
	}

	protected void drawRectangle(float botLeftX, float botLeftY, float width, float height, ShapeType st,
			T color) {
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(st);
		sRender.setColor(color);
		sRender.rect(botLeftX, botLeftY, width, height);
		sRender.end();
		sRender.dispose();
	}
}
