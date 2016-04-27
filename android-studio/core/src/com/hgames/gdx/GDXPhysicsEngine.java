package com.hgames.gdx;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import com.hgames.shared.SizeManager;
import com.hgames.shared.attack.IPhysicsEngine;
import com.hgames.shared.color.IColor;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class GDXPhysicsEngine implements IPhysicsEngine {

	protected final SizeManager szm;
	protected final GDXShapeDrawer isd;

	protected final Pool<Vector2> pool;

	protected final int POINT_DRAW_SIZE = 2;

	protected boolean debug = true;

	GDXPhysicsEngine(SizeManager szm, GDXShapeDrawer isd) {
		this.szm = szm;
		this.isd = isd;
		this.pool = new Pool<Vector2>(64) {
			@Override
			protected Vector2 newObject() {
				return new Vector2();
			}
		};
	}

	@Override
	public Set<Coord> breath(Coord start, Collection<? extends Coord> cells2East, Coord target) {
		final float angle = MathUtils.atan2(target.y - start.y, target.x - start.x);
		final Vector2 center = middle(start);
		final Set<Coord> result = new HashSet<Coord>(cells2East.size());
		for (Coord cell2East : cells2East) {
			final Vector2 middle = middle(cell2East);
			if (debug)
				isd.drawPoint(middle, POINT_DRAW_SIZE, IColor.Impl.RED, true);
			/* Mutes 'middle' */
			final Vector2 clone = middle.cpy();
			radianRotate(center, middle, middle, angle);
			System.out.println("Rotated " + clone + " around " + center + " by " + angle + " yielded " + middle);
			if (debug)
				isd.drawPoint(middle, POINT_DRAW_SIZE, IColor.Impl.GREEN, true);
			result.add(toCoord(middle));
			pool.free(middle);
		}
		pool.free(center);
		return result;
	}

	protected void radianRotate(Vector2 center, Vector2 point, Vector2 dest, float angle_) {
		rotate(center, point, dest, angle_, true);
	}

	/**
	 * @param center
	 * @param point
	 * @param dest
	 * @param angle_
	 * @param radians
	 *            {@code true} if {@code angle_} is in radians, {@code false} if
	 *            in degrees.
	 */
	protected void rotate(Vector2 center, Vector2 point, Vector2 dest, float angle_, boolean radians) {
		final float angle = radians ? angle_ : angle_ * MathUtils.degreesToRadians;
		final float rotatedX = MathUtils.cos(angle) * (point.x - center.x)
				- MathUtils.sin(angle) * (point.y - center.y) + center.x;
		final float rotatedY = MathUtils.sin(angle) * (point.x - center.x)
				+ MathUtils.cos(angle) * (point.y - center.y) + center.y;
		dest.x = rotatedX;
		dest.y = rotatedY;
	}

	protected Vector2 middle(Coord c) {
		return point((c.x * szm.cellWidth) + (szm.cellWidth / 2),
				(c.y * szm.cellHeight) + (szm.cellHeight / 2));
	}

	protected Coord toCoord(Vector2 p) {
		return Coord.get(MathUtils.floor(p.x / szm.cellWidth), MathUtils.floor(p.y / szm.cellHeight));
	}

	protected Vector2 point(float x, float y) {
		final Vector2 v = pool.obtain();
		v.x = x;
		v.y = y;
		return v;
	}

	protected Polygon polygonOfRectangle(Coord c) {
		final Polygon p = new Polygon(
				new float[] { 0, 0, szm.cellWidth, 0, szm.cellWidth, szm.cellHeight, 0, szm.cellHeight });
		p.setPosition(c.x, c.y);
		return p;
	}

}
