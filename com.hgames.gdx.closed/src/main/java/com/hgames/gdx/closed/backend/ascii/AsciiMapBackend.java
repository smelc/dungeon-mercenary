package com.hgames.gdx.closed.backend.ascii;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.DrawOptions;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.item.Item;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.ascii.AsciiLayers;
import com.hgames.core.level.draw.ascii.AsciiLayersDrawer;
import com.hgames.gdx.closed.AnimationsPerformer;
import com.hgames.gdx.closed.ColorArrayBuilder;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.input.MapInputListener;
import com.hgames.gdx.closed.panel.PermanentInventoryPanel;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidgrid.gui.gdx.TextCellFactory;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class AsciiMapBackend implements FullMapBackend<Color> {

	private final GDXGame<?> game;

	private Group mapGroup;

	/*
	 * The panels, that have the size of the viewport (min(visibleHorizontalCells,
	 * levelWidth), etc.)
	 */
	private /* @Nullable */ SquidPanel bg;
	private /* @Nullable */ SquidPanel fg;
	private /* @Nullable */SquidPanel lightsUnderFow;
	private /* @Nullable */ SquidPanel fow;
	private /* @Nullable */SquidPanel lights;

	private AsciiLayersDrawer<Color> ldrawer;

	public AsciiMapBackend(GDXGame<?> game) {
		this.game = game;
	}

	@Override
	public void addAction(MapPanelKind pkind, Action a) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor addAction request on " + pkind);
		else
			panel.addAction(a);
	}

	@Override
	public void addActors(Group group) {
		group.addActorAt(0, bg);
		group.addActorAt(1, fg);
		group.addActorAt(2, lightsUnderFow);
		group.addActorAt(3, fow);
		group.addActorAt(4, lights);
	}

	@Override
	public void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder) {
		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		if (tcf == null)
			return;

		final HColorCenter<Color> colorCenter = game.getColorCenter();
		assert toAddTo == null != (orToAddTo == null);

		final String str = String.valueOf(item.toDraw());
		final Actor a = tcf.makeActor(str, colorCenter.getFGColor(item));
		a.setPosition(srcx, srcy);
		final float duration = IAnimation.AtomicAnimation.DEFAULT_DURATION;
		if (toAddTo == null)
			orToAddTo.addActor(a);
		else
			toAddTo.addActor(a);
		final MoveToAction moveTo = new MoveToAction() {
			@Override
			protected void end() {
				if (toAddTo == null)
					orToAddTo.removeActor(a);
				else
					toAddTo.getActors().removeValue(a, true);
				final PermanentInventoryPanel inventoryPanel = game.getPermanentInventoryPanel();
				inventoryPanel.removePhantom();
				if (phantomHolder != null) {
					phantomHolder.phantom = null;
					/* So that the phantom reappears */
					game.putMapsForPlayersOnScreen();
				}
				super.end();
				/* So that the actor disappears */
				Gdx.graphics.requestRendering();
			}
		};
		moveTo.setPosition(dstx, dsty);
		moveTo.setDuration(duration);
		final Action recall = game.getAnimationsPerformer().addGdxAnimatedActor(a,
				destIsMapViewPortDependent ? moveTo : null);
		a.addAction(Actions.sequence(moveTo, recall));
	}

	@Override
	public void addProjectileAnimation(float delay, Coord src, char sym, Coord dest, final Color color, float duration,
			boolean destIsMapViewPortDependent, Runnable post, final /* @Nullable */
			/* @Nullable */ IMapCellAffector affector, final boolean light) {
		final Level<?, ?> current = game.getCurrentLevel();
		if (current == null)
			/* Should not happen */
			return;

		final TextCellFactory tcf = getAlreadyAllocatedTCF();
		if (tcf == null)
			return;

		final SizeManager sizeManager = game.getSizeManager();

		final Coord gdxSrc = current.absoluteToGdxViewPort(sizeManager, src, true);
		if (gdxSrc == null)
			/* Weird */
			return;
		final Coord gdxDst = current.absoluteToGdxViewPort(sizeManager, dest, true);
		if (gdxDst == null)
			/* Weird */
			return;

		float srcx = gdxSrc.x;
		float srcy = gdxSrc.y;

		float dstx = gdxDst.x;
		float dsty = gdxDst.y;

		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Projectile will fly from " + srcx + "," + srcy + " to " + dstx + "," + dsty);

		final HColorCenter<Color> colorCenter = game.getColorCenter();

		final String str = String.valueOf(sym);
		final Actor actor = tcf.makeActor(str, color);

		actor.setPosition(srcx, srcy);
		final SquidPanel spTarget = bg;
		spTarget.addActor(actor);
		final IColor ic = colorCenter.toIColor(color);
		final IColor tint = new ImmutableIColor(ic.getRed(), ic.getGreen(), ic.getBlue(), 50);
		final MoveToAction moveTo = new MoveToAction() {

			private final Set<Coord> lit = new HashSet<Coord>();
			private final Set<Coord> affected = new HashSet<Coord>();

			@Override
			protected void update(float percent) {
				super.update(percent);

				/* Those are pixels */
				final Coord gdxCenter = Coord.get(MathUtils.round(target.getX()), MathUtils.round(target.getY()));
				if (!MapInputListener.canTranslateXorY(current))
					return;

				/* Translate to squid cells */
				final Coord cellCenter = Coord.get(MapInputListener.xToSquidMapCell(sizeManager, current, gdxCenter.x),
						MapInputListener.yToSquidMapCell(sizeManager, current, gdxCenter.y));

				final ILevelFovService fovService = current.getFovService();
				// Do not draw if not in FOV of players
				final boolean visible = fovService.visibleByPlayersFOV(cellCenter);
				actor.setVisible(visible);

				if (affector != null) {
					final boolean added = affected.add(cellCenter);
					if (added && current.grid.isInGrid(cellCenter))
						affector.affect(cellCenter, current.grid.getCellAt(cellCenter), false);
				}

				if (!light)
					return;

				final IAnimationsPerformer aperformer = game.getAnimationsPerformer();
				for (Direction dir : Direction.OUTWARDS) {
					final Coord around = cellCenter.translate(dir);
					if (lit.add(around) && fovService.visibleByPlayersFOV(around)) {
						/* Cell wasn't lit yet */
						aperformer.enqueueAnimation(new IAnimation.Tint(current, 0.2f, around, tint, null));
					}
				}
			}
		};
		moveTo.setPosition(dstx, dsty);
		moveTo.setDuration(duration);
		final AnimationsPerformer animationsPerformer = game.getAnimationsPerformer();
		final Action recall = animationsPerformer.addGdxAnimatedActor(actor,
				destIsMapViewPortDependent ? moveTo : null);
		final Action[] sequence = new Action[3 + (0 < delay ? 1 : 0) + (post == null ? 0 : 1)];
		int i = 0;
		if (0 < delay)
			sequence[i++] = Actions.delay(delay);
		sequence[i++] = moveTo;
		if (post != null)
			sequence[i++] = Actions.run(post);
		final MustRunnable mr = new MustRunnable() {
			@Override
			protected void run0() {
				spTarget.removeActor(actor);
				/* So that the actor disappears */
				game.requestRendering();
			}
		};
		animationsPerformer.addMustRun(mr);
		sequence[i++] = Actions.run(mr);
		sequence[i++] = recall;
		actor.addAction(Actions.sequence(sequence));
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
	public boolean isASCII() {
		return true;
	}

	@Override
	public void put(MapPanelKind pkind, int x, int y, Color cl) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor put request on " + pkind);
		else
			panel.put(x, y, (Color) cl);
	}

	@Override
	public void putMaps(Level<?, Color> current, DrawOptions opts, double perlinCounter, int horizontalVisibleCells,
			int verticalVisibleCells) {
		if (ldrawer == null)
			ldrawer = new AsciiLayersDrawer<Color>(ColorArrayBuilder.INSTANCE);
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
	public void tint(MapPanelKind pkind, float delay, int relativex, int relativey, Color tinter, float duration,
			Runnable post) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor tint request on " + pkind);
		else
			panel.tint(delay, relativex, relativey, tinter, duration, post);
	}

	@Override
	public void setMapGroup(Group g) {
		this.mapGroup = g;
	}

	@Override
	public void slide(MapPanelKind pkind, int xsrc, int ysrc, String s, Color color, int xdst, int ydst, float duration,
			Runnable post) {
		final SquidPanel panel = getPanel(pkind);
		if (panel == null)
			Global.errLog(Tags.RENDER, "Cannot honor slide request on " + pkind);
		else
			panel.slide(xsrc, ysrc, s, color, xdst, ydst, duration, post);
	}

	@Override
	public int width() {
		return bg == null ? -1 : bg.gridWidth();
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
	private void setMeanColorInLayer(Color[][] layer, Coord where, Color new_) {
		final Coord vp = game.getExtras().absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		final Color in = layer[vp.x][vp.y];
		layer[vp.x][vp.y] = (in == null) ? new_ : game.getColorCenter().mean(in, new_);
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
