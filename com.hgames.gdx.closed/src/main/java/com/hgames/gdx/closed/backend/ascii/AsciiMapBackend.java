package com.hgames.gdx.closed.backend.ascii;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.core.level.draw.ascii.AsciiLayers;
import com.hgames.core.level.draw.ascii.AsciiLayersDrawer;
import com.hgames.gdx.closed.ColorArrayBuilder;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.pixels.AbstractMapBackend;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class AsciiMapBackend extends AbstractMapBackend<Color> {

	/*
	 * The panels, that have the size of the viewport (min(visibleHorizontalCells,
	 * levelWidth), etc.)
	 */
	private /* @Nullable */ SquidPanel bg;

	private /* @Nullable */ SquidPanel fg;
	private /* @Nullable */ SquidPanel fow;
	private final AsciiLayersDrawer<Color> ldrawer;
	private /* @Nullable */SquidPanel lights;
	private /* @Nullable */SquidPanel lightsUnderFow;

	private Group mapGroup;

	public AsciiMapBackend(GDXGame<?> game) {
		super(game);
		this.ldrawer = new AsciiLayersDrawer<Color>(ColorArrayBuilder.INSTANCE);
	}

	@Override
	public void addAction(Action a) {
		final MapPanelKind pkind = MapPanelKind.BG;
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor addAction request on " + pkind);
		else
			panel.addAction(a);
	}

	@Override
	public void dispose() {
		bg = null;
		fg = null;
		lightsUnderFow = null;
		fow = null;
		lights = null;
	}

	@Override
	public AbstractLayersDrawer<?> getLayersDrawer() {
		return ldrawer;
	}

	@Override
	public boolean hasActiveAnimations() {
		if (bg != null && bg.hasActiveAnimations())
			return true;
		if (fg != null && fg.hasActiveAnimations())
			return true;
		if (lightsUnderFow != null && lightsUnderFow.hasActiveAnimations())
			return true;
		if (fow != null && fow.hasActiveAnimations())
			return true;
		if (lights != null && lights.hasActiveAnimations())
			return true;
		return false;
	}

	@Override
	public int height() {
		return bg == null ? -1 : bg.gridHeight();
	}

	@Override
	public void highlight(MapPanelKind pkind, int x, int y, Color cl) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor put request on " + pkind);
		else
			panel.put(x, y, cl);
	}

	@Override
	public boolean isASCII() {
		return true;
	}

	@Override
	public void putMaps(Level<?, Color> current, DrawOptions opts, double perlinCounter, int horizontalVisibleCells,
			int verticalVisibleCells) {
		ldrawer.setLevelAndViewport(current, horizontalVisibleCells, verticalVisibleCells);

		assert ldrawer.getLayers().getNumberOfHorizontalVisibleCells() <= current.getWidth();
		assert ldrawer.getLayers().getNumberOfVerticalVisibleCells() <= current.getHeight();

		final boolean done = ldrawer.draw(game, opts, perlinCounter);

		if (!done)
			return;

		ensurePanels(horizontalVisibleCells, verticalVisibleCells);

		// if (Global.DEBUG) {
		// System.out.println("Displaying:");
		// System.out.println(Grids.printc(layers.symbols));
		// }

		final AsciiLayers<Color> layers = ldrawer.getLayers();
		if (layers == null) {
			assert false;
			return;
		}

		assert hasVisibleMapSize(current, layers.bgColors);
		assert hasVisibleMapSize(current, layers.fow);
		assert hasVisibleMapSize(current, layers.symColors);

		final int w = layers.getNumberOfHorizontalVisibleCells();
		final int h = layers.getNumberOfVerticalVisibleCells();

		if (bg.gridWidth() != w || bg.gridHeight() != h) {
			Global.infoLog(Tags.LAYOUT, "Map panels need reallocating, because size of level changed.");
			// buildPanels(w, h, false);
			// buildGDXActors(false);
			return;
		}

		/* Foreground map */
		fg.put(layers.symbols, layers.symColors);

		/* background */
		bg.put(null, layers.bgColors);

		lights.put(null, layers.lights);
		fow.put(null, layers.fow);

		final PathChoosingMode throwMode = game.getThrowMode();

		if (throwMode != null) {
			// This code is also present in PixelsMapBackend
			final HColorCenter<Color> colorCenter = game.getColorCenter();
			final Color redc = colorCenter.getMessagesRedish();
			final Color orangec = colorCenter.getThrowEndColor();
			final Color pinkc = colorCenter.getThrowEffectAreaColor();
			final Global global = game.getGlobal();
			if (throwMode.showPath()) {
				final ArrayList<Coord> buf = global.pool.obtainALC();
				try {
					/* Highlight affected area */
					throwMode.pourCoveredArea(current, buf);
					final int bound = buf.size();
					for (int i = 0; i < bound; i++) {
						final Coord c = buf.get(i);
						setMeanColorInLayer(layers.lightsUnderFow, c, pinkc);
					}
					for (Coord orangeCoord : throwMode.orangePath) {
						if (!buf.contains(orangeCoord) && !orangeCoord.equals(throwMode.impactPoint)) {
							setMeanColorInLayer(layers.lightsUnderFow, orangeCoord, orangec);
						}
					}
					// Yes complicated. No way around that my friend.
					if (throwMode.impactPoint != null && !buf.contains(throwMode.impactPoint)
							&& !throwMode.impactPoint.equals(throwMode.userCursor))
						setMeanColorInLayer(layers.lightsUnderFow, throwMode.impactPoint, orangec);
				} finally {
					global.pool.freeALC(buf);
				}
			}
			if (throwMode.userCursor != null) {
				setMeanColorInLayer(layers.lightsUnderFow, throwMode.userCursor, redc);
				setColorInLayer(layers.fow, throwMode.userCursor, colorCenter.getTransparent());
			}
		}

		lightsUnderFow.put(null, layers.lightsUnderFow);
	}

	@Override
	public void setMapGroup(Group g) {
		this.mapGroup = g;
	}

	@Override
	public void slide(MapPanelKind pkind, Coord absoluteSrc, int xsrc, int ysrc,
			/* @Nullable */ StandaloneTileMachine tiles, String s, Color color, Coord absoluteDst, int xdst, int ydst,
			float duration, Runnable post) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor slide request on " + pkind);
		else
			panel.slide(xsrc, ysrc, s, color, xdst, ydst, duration, post);
	}

	@Override
	public void tint(MapPanelKind pkind, float delay, Coord absolute, int relativex, int relativey, Color tinter,
			float duration, Runnable post) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor tint request on " + pkind);
		else
			panel.tint(delay, relativex, relativey, tinter, duration, post);
	}

	@Override
	public int width() {
		return bg == null ? -1 : bg.gridWidth();
	}

	@Override
	protected Actor createActor(Item item) {
		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		if (tcf == null)
			return null;
		final String str = String.valueOf(item.toDraw());
		final HColorCenter<Color> colorCenter = game.getColorCenter();
		return tcf.makeActor(str, colorCenter.getFGColor(item));
	}

	@Override
	protected Actor createActor(StandaloneTileMachine tiles, String str, Color color) {
		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		return tcf == null ? null : tcf.makeActor(str, color);
	}

	@Override
	protected /* @Nullable */ Group getSupport() {
		return bg;
	}

	private void addPanelToGroup(MapPanelKind pkind) {
		if (mapGroup == null) {
			assert false;
			return;
		}
		switch (pkind) {
		case BG:
			mapGroup.addActorAt(0, bg);
			return;
		case FG:
			mapGroup.addActorAt(1, fg);
			return;
		case LIGHTS_UNDER_FOW:
			mapGroup.addActorAt(2, lightsUnderFow);
			return;
		case FOW:
			mapGroup.addActorAt(3, fow);
			return;
		case LIGHTS:
			mapGroup.addActorAt(4, lights);
			return;
		}
		throw Utils.newUnmatchedISE(pkind);
	}

	private void ensurePanels(int horizontalVisibleCells, int verticalVisibleCells) {
		for (MapPanelKind pkind : MapPanelKind.values()) {
			SquidPanel panel = getPanel(pkind);
			final boolean build;
			if (panel == null)
				build = true;
			else if (panel.gridWidth() != horizontalVisibleCells || panel.gridHeight() != verticalVisibleCells) {
				build = true;
				mapGroup.removeActor(panel);
			} else
				build = false;
			if (build) {
				panel = game.buildSquidPanel(horizontalVisibleCells, verticalVisibleCells, getAlreadyAllocatedTCF());
				setPanel(pkind, panel);
				if (Global.DEBUG)
					Global.infoLog(Tags.RENDER, "Built " + SquidPanel.class.getSimpleName() + ": " + pkind + " ("
							+ getPanel(pkind).gridWidth() + "x" + getPanel(pkind).gridHeight() + ")");
				addPanelToGroup(pkind);
			}
		}
	}

	/**
	 * @return A {@link TextCellFactory} with a font used by the map, if any.
	 */
	private TextCellFactory getAlreadyAllocatedTCF() {
		if (bg != null)
			return bg.getTextCellFactory();
		else if (fg != null)
			return fg.getTextCellFactory();
		else if (lightsUnderFow != null)
			return lightsUnderFow.getTextCellFactory();
		else if (fow != null)
			return fow.getTextCellFactory();
		else if (lights != null)
			return lights.getTextCellFactory();
		else
			return null;
	}

	private SquidPanel getPanel(MapPanelKind pkind) {
		switch (pkind) {
		case BG:
			return bg;
		case FG:
			return fg;
		case FOW:
			return fow;
		case LIGHTS:
			return lights;
		case LIGHTS_UNDER_FOW:
			return lightsUnderFow;
		}
		throw Exceptions.newUnmatchedISE(pkind);
	}

	private <U> boolean hasVisibleMapSize(Level<?, ?> current, U[][] objs) {
		final SizeManager sizeManager = game.getSizeManager();
		final int width = sizeManager.getVisibleHorizontalCellsOfMap(current.getWidth());
		final int height = sizeManager.getVisibleVerticalCellsOfMap(current.getHeight());

		if (objs.length != width) {
			Global.errLog(Tags.RENDER, "Layer's width should be " + width + ", but it is " + objs.length);
			return false;
		}
		if (width == 0)
			/*
			 * We don't check 'height' == 0, because well height cannot be honored (because
			 * objs[] is a Java 2D array, its height must be 0). See comment in SizeManager
			 * too.
			 */
			return true;
		if (objs[0].length != height) {
			Global.errLog(Tags.RENDER, "Layer's height should be " + height + ", but it is " + objs[0].length);
			return false;
		}
		return true;
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	private void setColorInLayer(Color[][] layer, Coord where, Color new_) {
		final Coord vp = game.getExtras().absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		layer[vp.x][vp.y] = new_;
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	private void setMeanColorInLayer(Color[][] layer, Coord where, Color new_) {
		final Coord vp = game.getExtras().absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		final Color in = layer[vp.x][vp.y];
		layer[vp.x][vp.y] = (in == null) ? new_ : game.getColorCenter().mean(in, new_);
	}

	private void setPanel(MapPanelKind pkind, SquidPanel panel) {
		switch (pkind) {
		case BG:
			bg = panel;
			return;
		case FG:
			fg = panel;
			return;
		case FOW:
			fow = panel;
			return;
		case LIGHTS:
			lights = panel;
			return;
		case LIGHTS_UNDER_FOW:
			lightsUnderFow = panel;
			return;
		}
		throw Exceptions.newUnmatchedISE(pkind);
	}

}
