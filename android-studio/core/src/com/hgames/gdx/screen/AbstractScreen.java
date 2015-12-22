package com.hgames.gdx.screen;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.IPlatformDependent;
import com.hgames.shared.Global;
import com.hgames.shared.color.HColorCenter;

import squidpony.squidgrid.gui.gdx.AbstractSquidScreen;
import squidpony.squidgrid.gui.gdx.IPanelBuilder;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public abstract class AbstractScreen<T extends Color> extends AbstractSquidScreen<T> {

	public final IPlatformDependent ipd;

	protected final Global global = new Global();
	protected final Color marginColor;

	protected final HColorCenter<T> hcc;

	public AbstractScreen(ScreenInput<T> si) {
		super(new ScreenSizeManager(si.screenSize.x, si.screenSize.y, si.mapCellSize, si.mapCellSize),
				si.colorCenter, si.hpb);
		this.ipd = si.ipd;
		this.marginColor = colorCenter.get(30, 30, 30);
		this.hcc = si.colorCenter;
	}

	public ScreenInput<T> toScreenInput() {
		return new ScreenInput<T>(ipd, sizeManager.toScreenSize(), sizeManager.cellWidth, hcc, ipb);
	}

	public void setCellSize(int cellSize) {
		this.sizeManager = new ScreenSizeManager(sizeManager.screenWidth, sizeManager.screenHeight, cellSize,
				cellSize);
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

	@Override
	public final @Nullable AbstractScreen<T> getNext() {
		if (!disposed)
			clearScreen();
		/* else done in super.dispose() */
		return resized ? getNextAfterResize() : getNext0();
	}

	protected abstract @Nullable AbstractScreen<T> getNext0();

	protected abstract AbstractScreen<T> getNextAfterResize();

	/**
	 * Stuff to do that is common to all subclasses in {@link #resize(int, int)}
	 * .
	 * 
	 * @param width
	 * @param height
	 */
	/* FIXME CH DELETE ME */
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
		public final IPanelBuilder hpb;

		public ScreenInput(IPlatformDependent ipd, Coord screenSize, int mapCellSize,
				HColorCenter<T> colorCenter, IPanelBuilder hpb) {
			this.ipd = ipd;
			this.screenSize = screenSize;
			this.mapCellSize = mapCellSize;
			this.colorCenter = colorCenter;
			this.hpb = hpb;
		}

	}
}
