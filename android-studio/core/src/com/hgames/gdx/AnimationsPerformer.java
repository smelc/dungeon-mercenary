package com.hgames.gdx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IAnimation.AnimationKind;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.level.Level;
import com.hgames.shared.technique.IAOE;
import com.hgames.shared.technique.IAOE.CoordNDouble;

import squidpony.IColorCenter;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class AnimationsPerformer {

	protected final GDXGame game;
	protected Level<?> current;

	protected final List<IAnimation> todos;

	protected static final float DEFAULT_DURATION = 0.5f;

	public AnimationsPerformer(GDXGame game, Collection<? extends IAnimation> as) {
		this.game = game;
		this.todos = new ArrayList<IAnimation>(as);
	}

	void doIt() {
		if (game.mapLightsPanel == null || todos.isEmpty())
			return;

		final Level<?> now = game.getCurrentLevel();
		if (now == null)
			/* Sorry can't do */
			return;

		if (current == null)
			current = now;
		else if (current != now)
			current = now;

		// resetLightsPanel();

		for (IAnimation todo : todos) {
			float delay = 0f;
			if (todo.getAnimationKind() == AnimationKind.SEQUENCE) {
				for (IAnimation sub : ((IAnimation.Sequence) todo).getSubs()) {
					final float duration = clampDuration(sub.getDuration());
					perform(sub, delay, duration);
					delay += duration;
				}

			} else {
				final float duration = clampDuration(todo.getDuration());
				perform(todo, delay, duration);
			}
		}
	}

	private void perform(IAnimation todo, float delay, float duration) {
		if (todo == null) {
			Gdx.app.log(Tags.ANIMATIONS,
					"received a null " + IAnimation.class.getSimpleName() + " animation. Skipping it.");
			return;
		}

		Coord source = null;
		Coord target = null;

		Color tinter = null;

		final HColorCenter<Color> cc = game.getColorCenter();

		List<CoordNDouble> application = null;

		final int viewPortWidth = game.mapLightsPanel.gridWidth();
		final int viewPortHeight = game.mapLightsPanel.gridHeight();

		switch (todo.getAnimationKind()) {
		case FORCE:
			final IAnimation.Force f = (IAnimation.Force) todo;
			tinter = cc.get(IRunic.RunicKind.FORCE.getColor());
			/* A copy, to be mutable for #filterWalls */
			application = new IAOE.BeamAOE(f.start, f.end).effect();
			filterFOV(application, f.source);
			/*
			 * I made a tentative to move the monster's symbol when force
			 * triggers. This is not satisfying, because if the symbol is slided
			 * to a FOW-covered area, the FOW isn't shown. Plus there's an
			 * offset in the destination (is SquidPanel missing borders here ?)
			 * plus the monster at the destination receives the grass' color (if
			 * any).
			 */
			break;
		case NINE:
			final IAnimation.Nine nine = (IAnimation.Nine) todo;
			tinter = cc.get(nine.tinter);
			application = nine.effect();
			filterWalls(application);
			break;
		case ORIENTED:
			final IAnimation.Oriented a = (IAnimation.Oriented) todo;
			source = a.source.toCoord();
			target = a.target.toCoord();
			if (!source.isAdjacent(target))
				return;
			final int strength = a.strength;
			final Direction d = source.toGoTo(target);
			/* A copy, to be mutable for #filterWalls */
			application = new IAOE.ExplosionAOE(target, d, strength < 2 ? strength : 2).effect();
			filterWalls(application);
			tinter = cc.get(IRunic.RunicKind.QUIETUS.getColor());
			break;
		case SEQUENCE:
			System.err.println("AnimationsPerformer: This case should have been handled in the caller");
			return;
		case TINT: {
			final IAnimation.Tint t = (IAnimation.Tint) todo;
			application = new IAOE.ExplosionAOE(t.target, Direction.NONE, 1).effect();
			filterWalls(application);
			tinter = cc.get(t.tint);
			break;
		}
		}

		if (application == null)
			/* Can't do */
			return;

		/* Because we mute it below */
		tinter = new Color(tinter.r, tinter.g, tinter.b, tinter.a);

		final List<CoordNDouble> relative = toViewPort(application);
		if (relative.isEmpty())
			/* Outside the viewport */
			return;

		for (CoordNDouble cnd : relative) {
			final int x = cnd.c.x;
			if (viewPortWidth <= x)
				/* Outside the viewport */
				continue;
			final int y = cnd.c.y;
			if (viewPortHeight <= y)
				/* Outside the viewport */
				continue;
			put(x, y, tinter, cnd.d, delay, duration);
		}
	}

	private void put(int x, int y, Color tinter, double d, float delay, float duration) {
		game.mapBGPanel.tint(delay, x, y, tinter, duration);
	}

	/**
	 * @param application
	 *            A mutable collection.
	 */
	private void filterWalls(List<CoordNDouble> application) {
		final Level<?> l = game.getCurrentLevel();
		if (l != null) {
			final IStackedGridElements[][] map = l.grid.getMap();
			final Iterator<CoordNDouble> it = application.iterator();
			while (it.hasNext()) {
				final CoordNDouble cnd = it.next();
				if (map[cnd.c.x][cnd.c.y].isWall())
					it.remove();
			}
		}
	}

	/**
	 * @param application
	 *            A mutable collection.
	 */
	private void filterFOV(List<CoordNDouble> application, IAnimateElement viewer) {
		if (!viewer.isPlayer())
			return;
		final Level<?> l = game.getCurrentLevel();
		if (l != null) {
			final Iterator<CoordNDouble> it = application.iterator();
			while (it.hasNext()) {
				final CoordNDouble cnd = it.next();
				final Boolean b = l.visibleByPlayers(cnd.c);
				if (b != null && !b)
					it.remove();
			}
		}
	}

	/**
	 * @return {@code application} translated into the game's actual viewport.
	 *         May be smaller than {@code application}.
	 */
	private List<CoordNDouble> toViewPort(Collection<? extends CoordNDouble> application) {
		final List<CoordNDouble> result = Utils.newArrayListWithCapacity(application.size());

		for (CoordNDouble entry : application) {
			final Coord relative = game.absoluteToSquidMapViewPort(entry.c);
			if (relative.x < 0 || relative.y < 0)
				/* Not visible */
				continue;
			result.add(new CoordNDouble(relative, entry.d));
		}

		return result;
	}

	@SuppressWarnings("unused")
	private void resetLightsPanel() {
		final int w = game.mapLightsPanel.gridWidth();
		final int h = game.mapLightsPanel.gridHeight();

		final IColorCenter<Color> cc = game.getColorCenter();

		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++)
				game.mapLightsPanel.put(x, y, cc.getTransparent());
		}
	}

	private float clampDuration(float duration) {
		return duration <= 0f ? DEFAULT_DURATION : duration;
	}

}
