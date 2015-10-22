package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.shared.color.HColorCenter;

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

	public AbstractScreen(Coord screenSize, int desiredMapCellSize, HColorCenter<T> colorCenter) {
		this.sizeManager = new ScreenSizeManager(screenSize, desiredMapCellSize);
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
			stage.dispose();
		}
	}

	public boolean isDisposed() {
		return disposed;
	}

	protected void drawMargin(Coord bottomLeft, int width, int height) {
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(ShapeType.Filled);
		sRender.setColor(marginColor);
		sRender.rect(bottomLeft.x, bottomLeft.y, width, height);
		sRender.end();
		sRender.dispose();
	}

	protected final SquidPanel buildScreenWideSquidPanel() {
		final SquidPanel result = buildSquidPanel(sizeManager.wCells, sizeManager.hCells);
		result.setPosition(sizeManager.leftMargin, sizeManager.botMargin);
		return result;
	}

	protected final SquidPanel buildSquidPanel(int width, int height) {
		return SquidPanelBuilder.build(width, height, sizeManager.cellSize, sizeManager.cellSize);
	}
}
