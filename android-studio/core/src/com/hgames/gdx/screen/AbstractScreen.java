package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.gdx.panel.SquidPanelBuilder;
import com.hgames.shared.Global;
import com.hgames.shared.color.HColorCenter;

import squidpony.IColorCenter;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class AbstractScreen<T extends Color> extends ScreenAdapter {

	public final IPlatformDependent ipd;

	protected ScreenSizeManager sizeManager;
	protected final Global global = new Global();
	protected final HColorCenter<T> colorCenter;
	protected final Color marginColor;

	/**
	 * It is up to subclassers to initialize this field. Beware that is disposed
	 * if non-null in {@link #dispose()}.
	 */
	protected Stage stage;

	protected boolean disposed;

	public final SquidPanelBuilder spb;

	protected boolean resized = false;

	@SuppressWarnings("unchecked")
	public AbstractScreen(ScreenInput<T> si) {
		this.ipd = si.ipd;
		this.sizeManager = new ScreenSizeManager(si.screenSize, si.mapCellSize);
		this.colorCenter = si.colorCenter;
		this.marginColor = colorCenter.get(30, 30, 30);
		/*
		 * XXX CH Remove this cast, by removing the type parameter of
		 * AbstractScreen
		 */
		this.spb = new SquidPanelBuilder((IColorCenter<Color>) colorCenter, si.assetManager);
	}

	public ScreenInput<T> toScreenInput() {
		return new ScreenInput<T>(ipd, sizeManager.toScreenSize(), sizeManager.cellSize, colorCenter,
				spb.assetManager);
	}

	public void setCellSize(int cellSize) {
		this.sizeManager = new ScreenSizeManager(sizeManager.toScreenSize(), cellSize);
		sizeManager.log();
	}

	@Override
	public abstract void render(float delta);

	@Override
	/* Default implementation, subclassers may override */
	public void resize(int width, int height) {
		resized |= true;
		resize0(width, height);
		dispose();
	}

	public final @Nullable AbstractScreen<T> getNext() {
		return resized ? getNextAfterResize() : getNext0();
	}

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
			if (stage != null)
				stage.dispose();
		}
	}

	public boolean isDisposed() {
		return disposed;
	}

	protected abstract @Nullable AbstractScreen<T> getNext0();

	protected abstract AbstractScreen<T> getNextAfterResize();

	protected Stage buildStage() {
		return new Stage(new ScreenViewport());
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
		return spb.buildScreenWide(sizeManager.screenWidth, sizeManager.screenHeight, desiredCellSize, null);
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
		return spb.buildByCells(width, height, cellSize, cellSize, null);
	}

	protected void drawRectangle(float botLeftX, float botLeftY, float width, float height, ShapeType st,
			Color color) {
		final ShapeRenderer sRender = new ShapeRenderer();
		sRender.begin(st);
		sRender.setColor(color);
		sRender.rect(botLeftX, botLeftY, width, height);
		sRender.end();
		sRender.dispose();
	}

	/**
	 * Stuff to do that is common to all subclasses in {@link #resize(int, int)}
	 * .
	 * 
	 * @param width
	 * @param height
	 */
	protected void resize0(int width, int height) {
		sizeManager = sizeManager.changeScreenSize(width, height);
	}

	/**
	 * A dumb container holding the state to build an {@link AbstractScreen}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class ScreenInput<T> {

		public final IPlatformDependent ipd;
		public final Coord screenSize;
		public final int mapCellSize;

		public final HColorCenter<T> colorCenter;
		public final AssetManager assetManager;

		public ScreenInput(IPlatformDependent ipd, Coord screenSize, int mapCellSize,
				HColorCenter<T> colorCenter, AssetManager assetManager) {
			this.ipd = ipd;
			this.screenSize = screenSize;
			this.mapCellSize = mapCellSize;
			this.colorCenter = colorCenter;
			this.assetManager = assetManager;
		}

	}
}
