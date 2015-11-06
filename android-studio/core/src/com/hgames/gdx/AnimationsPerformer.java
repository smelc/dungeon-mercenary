package com.hgames.gdx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.IAnimation;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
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

		/* Reset the lights panel */
		{
			final int w = game.mapLightsPanel.gridWidth();
			final int h = game.mapLightsPanel.gridHeight();

			final IColorCenter<Color> cc = game.getColorCenter();

			for (int x = 0; x < w; x++) {
				for (int y = 0; y < h; y++)
					game.mapLightsPanel.put(x, y, cc.getTransparent());
			}
		}

		for (IAnimation todo : todos)
			perform(todo);
	}

	private void perform(IAnimation todo) {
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

		switch (todo.getAnimationKind()) {
		case QUIETUS:
			final IAnimation.Standard a = (IAnimation.Standard) todo;
			source = a.source.toCoord();
			target = a.target.toCoord();
			if (!source.isAdjacent(target))
				return;
			final int strength = a.strength;
			final Direction d = source.toGoTo(target);
			// for (int i = 0; i < strength; i++)
			// target = target.translate(d);
			// // final double radius = Radius.CIRCLE.radius(origin, target);
			// quietusAOE = new ConeAOE(source, target, strength,
			// Radius.CIRCLE);
			// quietusAOE = new BurstAOE(source, 6, Radius.CIRCLE, 1, 6);
			// technique = new Technique("qietus", quietusAOE);
			// technique.setMap(current.getRawMap());
			application = new IAOE.ExplosionAOE(target, d, strength < 2 ? strength : 2).effect();
			tinter = cc.get(IRunic.Kind.QUIETUS.getColor());
			break;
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

		final int w = game.mapLightsPanel.gridWidth();
		final int h = game.mapLightsPanel.gridHeight();

		for (CoordNDouble cnd : relative) {
			final int x = cnd.c.x;
			if (w <= x)
				/* Outside the viewport */
				continue;
			final int y = cnd.c.y;
			if (h <= y)
				/* Outside the viewport */
				continue;
			put(x, y, tinter, cnd.d);
		}
	}

	private void put(int x, int y, Color tinter, double d) {
		game.mapBGPanel.tint(x, y, tinter, 0.5f);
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

}
