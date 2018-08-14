package com.hgames.gdx.closed.backend.pixels;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.SizeManager;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.backend.AbstractCellHighlighter;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.item.Item;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.core.level.draw.AbstractLayersDrawer;
import com.hgames.gdx.closed.AnimationsPerformer;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.backend.GdxMapBackend;
import com.hgames.gdx.closed.backend.ascii.AsciiMapBackend;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 * @param <T>
 * 
 * @see AsciiMapBackend
 * @see PixelsMapBackend
 */
public abstract class AbstractMapBackend<T> implements FullMapBackend<T> {

	protected final GDXGame<?> game;
	protected final AbstractCellHighlighter<T> highlighter;

	protected AbstractMapBackend(GDXGame<?> game) {
		this.game = game;
		this.highlighter = createHighlighter();
	}

	@Override
	public final void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder) {
		assert toAddTo == null != (orToAddTo == null);
		final Actor a = createMapActor(item);
		if (a == null)
			return;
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
				if (game.hasInventoryPanel())
					game.getInventoryPanel().removePhantom();
				if (phantomHolder != null) {
					phantomHolder.phantom = null;
					/* So that the phantom reappears */
					game.putMapsForPlayersOnScreen();
				}
				super.end();
				if (actor instanceof StandaloneTileActor) {
					final StandaloneTileActor sta = (StandaloneTileActor) actor;
					/* (STM-createActor-free) */
					game.getPool().freeSTM(sta.getTileMachine());
				}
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
	public final void addProjectileAnimation(float delay, Coord src, /* @Nullable */ StandaloneTileMachine tiles,
			char sym, Coord dest, T color, float duration, boolean destIsMapViewPortDependent, Runnable post,
			final /* @Nullable */ IMapCellAffector affector, final boolean light) {
		final Level<?, ?> current = game.getCurrentLevel();
		if (current == null)
			/* Should not happen */
			return;

		final SizeManager sizeManager = game.getSizeManager();

		final AbstractLayersDrawer<?> ldrawer = getLayersDrawer();

		final Coord gdxSrc = ldrawer.absoluteToGdxViewPort(sizeManager, src, true);
		if (gdxSrc == null)
			/* Weird */
			return;
		final Coord gdxDst = ldrawer.absoluteToGdxViewPort(sizeManager, dest, true);
		if (gdxDst == null)
			/* Weird */
			return;

		float srcx = gdxSrc.x;
		float srcy = gdxSrc.y;

		float dstx = gdxDst.x;
		float dsty = gdxDst.y;

		if (Global.DEBUG)
			Global.infoLog(Tags.GAME, "Projectile will fly from " + srcx + "," + srcy + " to " + dstx + "," + dsty);

		@SuppressWarnings("unchecked")
		final HColorCenter<T> colorCenter = (HColorCenter<T>) game.getColorCenter();

		final String str = String.valueOf(sym);
		final Actor actor = createActor(tiles, str, color);
		if (actor == null)
			/* Cannot do */
			return;

		actor.setPosition(srcx, srcy);
		if (!isASCII()) {
			/* Set rotation */
			final double degrees = Coord.degrees(gdxSrc, gdxDst) - 90;
			actor.setRotation((float) degrees);
		}
		final Group support = getSupport();
		if (support == null)
			/* Cannot do */
			return;
		support.addActor(actor);
		final IColor ic = colorCenter.toIColor(color);
		final IColor tint = new ImmutableIColor(ic.getRed(), ic.getGreen(), ic.getBlue(), 50);
		final MoveToAction moveTo = new MoveToAction() {

			private final Set<Coord> affected = new HashSet<Coord>();
			private final Set<Coord> lit = new HashSet<Coord>();

			@Override
			protected void update(float percent) {
				super.update(percent);

				/* Those are pixels */
				final Coord gdxCenter = Coord.get(MathUtils.round(target.getX()), MathUtils.round(target.getY()));
				if (!game.canTranslateCoords())
					return;

				/* Translate to squid cells */
				final Coord cellCenter = Coord.get(game.xToSquidMapCell(gdxCenter.x),
						game.yToSquidMapCell(current, gdxCenter.y));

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
				support.removeActor(actor);
				/* So that the actor disappears */
				game.requestRendering();
			}
		};
		animationsPerformer.addMustRun(mr);
		sequence[i++] = Actions.run(mr);
		sequence[i++] = recall;
		actor.addAction(Actions.sequence(sequence));
	}

	/**
	 * Contrary to {@link GdxMapBackend#createStandaloneActor}, this method is tied
	 * to maps.
	 * 
	 * @param item
	 * @return The actor to draw a flying item
	 */
	protected /* @Nullable */ abstract Actor createMapActor(Item item);

	protected abstract /* @Nullable */ Actor createActor(StandaloneTileMachine tiles, String str, T color);

	protected abstract AbstractCellHighlighter<T> createHighlighter();

	/** @return Where to add animated actors */
	protected abstract /* @Nullable */ Group getSupport();

}
