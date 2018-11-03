package com.hgames.gdx.closed;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.hgames.core.Global;
import com.hgames.core.MustRunnable;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.animations.AOEs;
import com.hgames.core.animations.CoordNDouble;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.animations.IAnimation.AnimationKind;
import com.hgames.core.animations.IAnimationsPerformer;
import com.hgames.core.animations.statuspanel.StatusPanelAnimation;
import com.hgames.core.backend.IMapBackend;
import com.hgames.core.backend.IMapBackend.MapPanelKind;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.GameExtras;
import com.hgames.core.game.InputService;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.level.ILevelFovService;
import com.hgames.core.level.Level;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.panel.StatusPanel;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class AnimationsPerformer implements IAnimationsPerformer {

	protected final GDXGame<?> game;

	protected final List<IAnimation> toPerform = new ArrayList<IAnimation>();

	/**
	 * Runnable related to animations that MUST be run, even if the Stage is
	 * disposed or {@code this} is disposed etc.
	 */
	protected final List<MustRunnable> mustRun = new ArrayList<>();

	/**
	 * Actors in this list aren't animated by this class, but it keeps tracks of
	 * them. These animations concern Actors other than {@link SquidPanel}.
	 */
	protected final List<Actor> gdxAnimations;

	protected final List<MoveToAction> mapViewPortDependent;

	public AnimationsPerformer(GDXGame<?> game) {
		this.game = game;
		this.gdxAnimations = new ArrayList<Actor>();
		this.mapViewPortDependent = new ArrayList<MoveToAction>();
	}

	public void addMustRun(MustRunnable mr) {
		this.mustRun.add(mr);
	}

	@Override
	public void enqueueAnimation(IAnimation animation) {
		final boolean lockInput = animation.isLockingInput();
		final boolean lockScheduling = animation.isIgnoringScheduling();
		final IAnimation toAdd;
		if (lockInput || lockScheduling) {
			final InputService is = game.getInputService();
			/*
			 * We wanna lock as soon as this call is done, not when the animation begins:
			 * That's the trick to chaint the scheduler
			 */
			if (lockInput) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GAME, "Locking the input");
				is.ignoreInput();
			}
			if (lockScheduling) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GAME, "Locking the scheduling");
				is.ignoreScheduling();
			}
			final Runnable unlock = new MustRunnable() {
				@Override
				protected void run0() {
					final InputService is_ = game.getInputService();
					if (lockInput) {
						if (Global.DEBUG)
							Global.infoLog(Tags.GAME, "Unlocking the input");
						is_.considerInput();
					}
					if (lockScheduling) {
						if (Global.DEBUG)
							Global.infoLog(Tags.GAME, "Unlocking the scheduling");
						is_.considerScheduling();
						/*
						 * This was there in the past because it was causing monsters to avoid a
						 * dragon's breath while it is being animated. Although I don't understand why,
						 * because if we're here the animation should be finished. But also, if there
						 * are multiple locking animations running, the first one would unlock too
						 * early. But then I guess it'rare to have two locking animations running at the
						 * same time. They would need to be enqueue by a single animate, because if an
						 * animate locks the scheduling; then the next animates won't proceed until the
						 * animation is over.
						 */
						/*
						 * Also I don't see why it's necessary because the player can trigger the
						 * scheduler by doing some input.
						 */
						// /* To give control back to the player */
						// final boolean put = game.playUntilPlayerTurn();
						// assert put;
						// if (!put) {
						/*
						 * Users of IAnimation and friends should not rely on that to consider that the
						 * game has been appropriately redrawn. Indeed, it may not be the case if the
						 * action was to an Actor of SquidPanel (tint), because this Runnable is added
						 * to SquidPanel itself, and a parent's action run before its children action
						 * (see Group::act).
						 */
						game.putAllOnScreen();
						// }
					}
				}

				@Override
				public String toString() {
					return "Runnable to unlock input and/or scheduling";
				}
			};
			if (animation.getPost() == null) {
				/* Use the given animation as career */
				animation.setPost(unlock);
				toAdd = animation;
			} else {
				/* Create a sequence */
				final IAnimation post = new IAnimation.Nop(0);
				post.setPost(unlock);
				toAdd = IAnimation.Sequence.create(animation, post);
			}
		} else
			toAdd = animation;
		this.toPerform.add(toAdd);
	}

	@Override
	public void enqueueAllAnimations(List<IAnimation> animations) {
		final int sz = animations.size();
		for (int i = 0; i < sz; i++)
			enqueueAnimation(animations.get(i));
	}

	@Override
	public void enqueueStatusPanelAnimation(StatusPanelAnimation animation) {
		final StatusPanel statusPanel = this.game.statusPanel;
		if (statusPanel == null)
			/* Cannot do */
			return;
		statusPanel.addAnimation(animation);
	}

	@Override
	public void perform() {
		if (game.getMapBackend() == null) {
			assert false;
			return;
		}

		final int sz = mustRun.size();
		if (0 < sz) {
			/* Try to clean up, to avoid this list growing during the session */
			final Iterator<MustRunnable> it = mustRun.iterator();
			while (it.hasNext()) {
				if (it.next().ranAlready()) {
					Global.infoLog(Tags.ANIMATIONS, "Removing a " + getClass().getSimpleName() + " that ran already");
					it.remove();
				}
			}
		}

		final int nbas = toPerform.size();

		for (int i = 0; i < nbas; i++) {
			perform(toPerform.get(i), 0f);
		}

		toPerform.clear();
	}

	protected void perform(IAnimation todo, float baseDelay) {
		final AnimationKind ak = todo.getAnimationKind();
		switch (ak) {
		case NOP:
		case BEAM:
		case BREATH:
		case BURN:
		case NINE:
		case PATH:
		case SLIDE:
		case TINT: {
			perform0(todo, baseDelay);
			return;
		}
		case PARALLEL: {
			final IAnimation.Parallel par = (IAnimation.Parallel) todo;
			final List<? extends IAnimation> subs = par.getSubs();
			final int nbs = subs.size();
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				perform0(sub, baseDelay);
			}
			final /* @Nullable */ Runnable post = par.getPost();
			if (post != null) {
				registerMustRunnableIfAny(par);
				final float postDelay = baseDelay + par.getDuration();
				if (Global.DEBUG)
					Global.infoLog(Tags.ANIMATIONS,
							"Posting runnable: " + post.toString() + " with delay: " + postDelay);
				addAction(delayAction(postDelay, Actions.run(post)));
			}
			return;
		}
		case SEQUENCE:
			final IAnimation.Sequence sequence = (IAnimation.Sequence) todo;
			final List<? extends IAnimation> subs = sequence.getSubs();
			final int nbs = subs.size();
			float delay = baseDelay;
			for (int j = 0; j < nbs; j++) {
				final IAnimation sub = subs.get(j);
				perform0(sub, delay);
				// Add duration to delay of post
				delay += sub.getDuration();
			}
			final /* @Nullable */ Runnable post = sequence.getPost();
			if (post != null) {
				registerMustRunnableIfAny(sequence);
				assert delay - baseDelay == sequence.getDuration();
				if (Global.DEBUG)
					Global.infoLog(Tags.ANIMATIONS, "Posting runnable: " + post.toString() + " with delay: " + delay);
				addAction(delayAction(delay, Actions.run(post)));
			}
			return;
		}
		throw Utils.newUnmatchedISE(ak);
	}

	public boolean isGdxAnimating() {
		return !gdxAnimations.isEmpty();
	}

	/**
	 * @param a
	 * @param moveTo
	 *            The action to remove when recalling, or null if none.
	 * @return The recalling action.
	 */
	public Action addGdxAnimatedActor(final Actor a, final
	/* @Nullable */ MoveToAction moveTo) {
		gdxAnimations.add(a);
		if (moveTo != null)
			mapViewPortDependent.add(moveTo);
		return Actions.run(new Runnable() {
			@Override
			public void run() {
				gdxAnimations.remove(a);
				if (moveTo != null)
					mapViewPortDependent.remove(moveTo);
			}
		});
	}

	public void handleMapViewPortChange(int deltax, int deltay) {
		if (deltax == 0 && deltay == 0)
			return;
		final int bound = mapViewPortDependent.size();
		final SizeManager szm = game.getSizeManager();
		final int pixelDeltaX = deltax * szm.cellPixelsWidth;
		final int pixelDeltaY = deltay * szm.cellPixelsHeight;
		for (int i = 0; i < bound; i++) {
			final MoveToAction moveTo = mapViewPortDependent.get(i);
			final float x = moveTo.getX();
			final float y = moveTo.getY();
			final float newx = x + pixelDeltaX;
			final float newy = y + pixelDeltaY;
			moveTo.setX(newx);
			moveTo.setY(newy);
		}
	}

	public void flushMustRunnable() {
		final int bound = mustRun.size();
		for (int i = 0; i < bound; i++) {
			final MustRunnable r = mustRun.get(i);
			if (!r.ranAlready()) {
				Global.infoLog(Tags.INFOS, "Popping a must Runnable");
				r.run();
			}
		}
		mustRun.clear();
	}

	private void addAction(Action a) {
		final FullMapBackend<Color> backend = game.getMapBackend();
		if (backend == null)
			Global.errLog(Tags.ANIMATIONS, "Map backend is missing, not adding action");
		else
			backend.addAction(a);
	}

	private void addSlide(MapPanelKind pkind, Coord absoluteSrc, int xsrc, int ysrc,
			/* @Nullable */ StandaloneTileMachine tiles, String s, Color color, Coord absoluteDst, int xdst, int ydst,
			float duration, Runnable post) {
		final FullMapBackend<Color> backend = game.getMapBackend();
		if (backend == null)
			Global.errLog(Tags.ANIMATIONS, "Map backend is missing, not adding action");
		else
			backend.slide(pkind, absoluteSrc, xsrc, ysrc, tiles, s, color, absoluteDst, xdst, ydst, duration, post);
	}

	/**
	 * @param absolute
	 *            The absolute squid coordinate
	 * @param relativex
	 *            The x coordinate, relative to the viewport
	 * @param relativey
	 *            The x coordinate, relative to the viewport
	 */
	private void addTint(MapPanelKind pkind, float delay, Coord absolute, int relativex, int relativey, Color tinter,
			/* @Nullable */ StandaloneTileMachine tile, float duration, Runnable runnable) {
		final FullMapBackend<Color> backend = game.getMapBackend();
		if (backend == null)
			Global.errLog(Tags.ANIMATIONS, "Map backend is missing, not tinting");
		else
			backend.tint(pkind, delay, absolute, relativex, relativey, tinter, tile, duration, runnable);
	}

	private void perform0(IAnimation todo, float delay) {
		if (todo == null) {
			Global.errLog(Tags.ANIMATIONS,
					"received a null " + IAnimation.class.getSimpleName() + " animation. Skipping it.");
			return;
		}

		switch (todo.getAnimationKind()) {
		case PARALLEL:
		case SEQUENCE:
			/* Recurse */
			perform(todo, delay);
			return;
		case BEAM:
		case BREATH:
		case BURN:
		case NINE:
		case NOP:
		case PATH:
		case SLIDE:
		case TINT:
			break;
		}

		registerMustRunnableIfAny(todo);

		Color tinter = null;
		StandaloneTileMachine machine = null;

		final HColorCenter<Color> cc = game.getColorCenter();
		final /* @Nullable */ Level<?, ?> level;
		if (todo instanceof IAnimation.AtomicAnimation) {
			level = ((IAnimation.AtomicAnimation) todo).getLevel();
		} else {
			/* By switch on getAnimationKind above */
			assert false;
			return;
		}
		assert level != null || todo.getAnimationKind() == AnimationKind.NOP;

		/* @Nullable */ List<CoordNDouble> application = null;
		/* Cells on which animation should be done (but the affector should be done!) */
		/* Should be a subset of application's Coords. Is absolute. */
		/* @Nullable */ Set<Coord> skipTint = null;
		/* An optional Map to specify extra delay for tinting a cell */
		Map<Coord, Float> customDelay = null;

		final FullMapBackend<Color> mapBackend = game.getMapBackend();

		final int viewPortWidth = mapBackend.width();
		final int viewPortHeight = mapBackend.height();

		IMapCellAffector affector = null;

		switch (todo.getAnimationKind()) {
		case BREATH: {
			final IAnimation.Breath b = (IAnimation.Breath) todo;
			affector = b.affector;
			final int approxNbCells = b.distance2Cells.size() * 2;
			application = new ArrayList<CoordNDouble>(approxNbCells);
			customDelay = new HashMap<>(approxNbCells);
			for (Map.Entry<Integer, List<Coord>> entry : b.distance2Cells.entrySet()) {
				final Integer odistance = entry.getKey();
				final int distance = odistance.intValue();
				final List<Coord> cs = entry.getValue();
				for (Coord c : cs) {
					final float cdelay = distance * 0.15f;
					customDelay.put(c, Float.valueOf(cdelay));
					application.add(new CoordNDouble(c, 1.0));
				}
			}
			tinter = cc.get(b.color);
			machine = b.tile == null ? null : StandaloneTileMachine.create(game.getTitle(), b.tile);
			skipTint = b.notVisibleByPlayers;
			break;
		}
		case BEAM:
			final IAnimation.Beam f = (IAnimation.Beam) todo;
			tinter = cc.get(f.tinter);
			application = AOEs.beam(f.line);
			if (f.filterPlayersFOV)
				filterPlayersFOV(application);
			/*
			 * I made a tentative to move the monster's symbol when force triggers. This is
			 * not satisfying, because if the symbol is slided to a FOW-covered area, the
			 * FOW isn't shown. Plus there's an offset in the destination (is SquidPanel
			 * missing borders here ?) plus the monster at the destination receives the
			 * grass' color (if any).
			 */
			break;
		case BURN:
			final IAnimation.Burn burn = (IAnimation.Burn) todo;
			application = AOEs.at(burn.where);
			// FIXME CH Handle burning
			break;
		case NINE:
			final IAnimation.Nine nine = (IAnimation.Nine) todo;
			tinter = cc.get(nine.tinter);
			application = AOEs.nine(nine.center);
			break;
		case NOP:
			application = Collections.emptyList();
			affector = ((IAnimation.Nop) todo).affector;
			break;
		case PATH:
			final IAnimation.Path p = (IAnimation.Path) todo;
			tinter = cc.get(p.tinter);
			application = AOEs.path(p.path);
			if (p.filterPlayersFOV)
				filterPlayersFOV(application);
			break;
		case PARALLEL:
		case SEQUENCE:
			System.err.println("AnimationsPerformer: This case should have been handled before");
			return;
		case SLIDE: {
			final IAnimation.Slide slide = (IAnimation.Slide) todo;
			final Color color = cc.get(slide.color);
			final float duration = slide.getDuration();
			final char sym = slide.sym;
			final Coord end = slide.end;
			if (slide.createLight) {
				game.getMapBackend().addProjectileAnimation(delay, slide.start, slide.tiles, sym, end, color, duration,
						true, todo.getPost(), slide.affector, slide.createLight);
			} else {
				final GameExtras<Color> gextras = game.getExtras();
				final Coord vpStart = vpClamp(gextras.absoluteToSquidMapViewPort(slide.start));
				final Coord vpEnd = vpClamp(gextras.absoluteToSquidMapViewPort(end));
				// affector is not supported in this handler
				assert slide.affector == null;
				addSlide(MapPanelKind.FG, slide.start, vpStart.x, vpStart.y, slide.tiles, String.valueOf(sym), color,
						slide.end, vpEnd.x, vpEnd.y, duration, todo.getPost());
			}
			return;
		}
		case TINT: {
			final IAnimation.Tint t = (IAnimation.Tint) todo;
			affector = t.affector;
			application = AOEs.explosion(t.target, Direction.NONE, 1);
			tinter = cc.get(t.tint);
			machine = t.machine;
			break;
		}
		}

		if (application == null)
			/* Can't do */
			/*
			 * Do not leave on application.isEmpty(), as it is used by the NOP animation
			 */
			return;

		assert todo.supportFilterWalls();
		final Boolean fw = todo.filterWalls();
		if (fw == null || fw.booleanValue())
			handleWalls(level, application, fw != null);

		/* Because we mute it below */
		tinter = tinter == null ? null : tinter.cpy();

		final Map<CoordNDouble, CoordNDouble> absolute2Relative = toViewPort(application, viewPortWidth,
				viewPortHeight);

		CoordNDouble lastToTerminate = null;

		final Runnable post = todo.getPost();
		final float duration = todo.getDuration();

		if (post != null || affector != null) {
			float max = 0;
			final int asz = application.size();
			for (int i = 0; i < asz; i++) {
				final CoordNDouble abs = application.get(i);
				if (abs == null) {
					assert false;
					continue;
				}
				final CoordNDouble cnd = absolute2Relative.get(abs);
				if (cnd == null)
					continue;
				final float extraDelay;
				if (customDelay == null)
					extraDelay = 0f;
				else
					/*
					 * Using 'abs' here, because 'customDelay' is in terms of 'applications' *keys*
					 */
					extraDelay = customDelay.containsKey(abs.c) ? customDelay.get(abs.c).floatValue() : 0f;
				final float endingTime = delay + extraDelay + duration;
				if (max < endingTime) {
					max = endingTime;
					lastToTerminate = abs;
				}
			}
		}

		if (application.isEmpty()) {
			/* Happens for IAnimation.Nop */
			if (post != null) {
				final float postDelay = delay + duration;
				if (Global.DEBUG)
					Global.infoLog(Tags.ANIMATIONS,
							"Posting runnable: " + post.toString() + " with delay: " + postDelay);
				addAction(delayAction(postDelay, Actions.run(post)));
			}
		} else {
			final int asz = application.size();
			for (int i = 0; i < asz; i++) {
				final CoordNDouble abs = application.get(i);
				if (abs == null) {
					assert false;
					continue;
				}
				final CoordNDouble cnd = absolute2Relative.get(abs);
				if (cnd == null)
					continue;
				final int x = cnd.c.x;
				assert 0 <= x && x < viewPortWidth;
				final int y = cnd.c.y;
				assert 0 <= y && y < viewPortHeight;
				final float extraDelay;
				if (customDelay == null)
					extraDelay = 0f;
				else
					/*
					 * Using 'abs' here, because 'customDelay' is in terms of 'applications' *keys*
					 */
					extraDelay = customDelay.containsKey(abs.c) ? customDelay.get(abs.c).floatValue() : 0f;
				put(level, abs.c, x, y, tinter, machine, delay + extraDelay, duration, affector, skipTint,
						lastToTerminate == abs ? post : null);
			}
		}
	}

	private void put(final Level<?, ?> level, final Coord absolute, int relativex, int relativey, Color tinter,
			/* @Nullable */ StandaloneTileMachine machine, float delay, float duration,
			final /* @Nullable */ IMapCellAffector affector,
			/* @Nullable */ Collection<Coord> skipTint, final /* @Nullable */ Runnable post) {
		final Runnable raffector = affector == null ? null : new Runnable() {
			@Override
			public void run() {
				final IMapCell mc = level.getMapCellAt(absolute.x, absolute.y);
				if (mc != null)
					affector.affect(absolute, mc, false);
			}
		};

		final /* @Nullable */ Runnable runnable;
		if (post == null)
			runnable = raffector;
		else if (raffector == null)
			runnable = post;
		else {
			/* Need to combine the two runnables */
			runnable = new Runnable() {
				@Override
				public void run() {
					raffector.run();
					post.run();
				}
			};
		}

		if (skipTint == null || !skipTint.contains(absolute)) {
			// System.out.println(
			// "Tinting " + relativex + "," + relativey + (delay == 0 ? " now" : (" with
			// delay " + delay)));
			addTint(MapPanelKind.BG, delay, absolute, relativex, relativey, tinter, machine, duration, runnable);
		} else {
			assert skipTint.contains(absolute);
			// System.out.println("Skipping " + absolute);
			if (runnable != null)
				addAction(delayAction(delay, Actions.run(runnable)));
			/* else nothing to do */
		}
	}

	/**
	 * @param application
	 *            A mutable collection.
	 * @param filterOrKeepOnly
	 *            If true, filter walls out; if false keep only walls.
	 */
	private void handleWalls(Level<?, ?> level, Collection<CoordNDouble> application, boolean filterOrKeepOnly) {
		if (level == null)
			return;
		final IMapCell[][] map = level.grid.map;
		final Iterator<CoordNDouble> it = application.iterator();
		while (it.hasNext()) {
			final CoordNDouble cnd = it.next();
			if (!level.grid.isInGrid(cnd.c))
				continue;
			final IMapCell mc = map[cnd.c.x][cnd.c.y];
			switch (mc.getMapCellKind()) {
			case CHASM:
			case FLOOR:
				if (!filterOrKeepOnly)
					it.remove();
				continue;
			case WALL:
				if (filterOrKeepOnly)
					it.remove();
				continue;
			}
			throw Utils.newUnmatchedMapCellKind(mc);
		}
	}

	private void filterPlayersFOV(Collection<CoordNDouble> application) {
		if (Global.OMNISCIENT)
			/* So that effect of spell is shown */
			return;
		final Level<?, ?> level = game.getCurrentLevel();
		if (level == null)
			/* Cannot do */
			return;
		final Iterator<CoordNDouble> it = application.iterator();
		final ILevelFovService fov = level.getFovService();
		while (it.hasNext()) {
			final CoordNDouble cnd = it.next();
			if (!fov.visibleByPlayersFOV(cnd.c))
				it.remove();
		}
	}

	/**
	 * @param viewPortHeight
	 * @param viewPortWidth
	 * @return {@code application} translated into the game's actual viewport. May
	 *         be smaller than {@code application}.
	 */
	private Map<CoordNDouble, CoordNDouble> toViewPort(List<? extends CoordNDouble> application, int viewPortWidth,
			int viewPortHeight) {
		final int asz = application.size();
		final Map<CoordNDouble, CoordNDouble> result = new HashMap<CoordNDouble, CoordNDouble>(asz);

		final GameExtras<Color> gextras = game.getExtras();
		for (int i = 0; i < asz; i++) {
			final CoordNDouble entry = application.get(i);
			final Coord relative = gextras.absoluteToSquidMapViewPort(entry.c);
			if (relative == null)
				/* Unavailable */
				continue;
			if (relative.x < 0 || relative.y < 0)
				/* Not visible */
				continue;
			if (viewPortWidth <= relative.x || viewPortHeight <= relative.y)
				/* Not visible */
				continue;
			result.put(entry, new CoordNDouble(relative, entry.d));
		}

		return result;
	}

	private void registerMustRunnableIfAny(IAnimation a) {
		final Runnable post = a.getPost();
		if (post != null && post instanceof MustRunnable) {
			Global.infoLog(Tags.INFOS, "Registering a must Runnable");
			mustRun.add((MustRunnable) post);
		}
	}

	/**
	 * @param c
	 * @return Clamp {@code c} w.r.t. to the viewport.
	 */
	private Coord vpClamp(Coord c) {
		final IMapBackend<?> mapBackend = game.getMapBackend();
		final int clampedx = c.x < 0 ? 0 : Math.min(c.x, mapBackend.width());
		final int clampedy = c.y < 0 ? 0 : Math.min(c.y, mapBackend.height());
		return Coord.get(clampedx, clampedy);
	}

	private static Action delayAction(float delay, Action a) {
		float d = delay;
		if (d < 0) {
			Global.errLog(Tags.ANIMATIONS, "Seeing a negative delay: " + delay + ". Using 0 instead.");
			d = 0;
		}
		return d == 0 ? a : Actions.delay(d, a);
	}
}
