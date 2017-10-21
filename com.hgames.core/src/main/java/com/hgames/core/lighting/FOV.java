package com.hgames.core.lighting;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.TotemKind;
import com.hgames.lib.GwtIncompatible;
import com.hgames.lib.Ints;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.fov.ShadowCastingObjectFOV;

import squidpony.squidmath.Coord;

/**
 * Do not call {@link #computeFOV(List)} directly, go through
 * {@link #computeFOV(HColorCenter, List)} instead.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class FOV<T> extends ShadowCastingObjectFOV<HLightSource, FOVCell> {

	private final ArrayBuilder<T> colorAB;
	/* Lazily allocated */
	protected /* @Nullable */ T[][] colorLighting;

	private /* @Nullable */ HColorCenter<T> hcc;

	private Set<Coord> totemAffectedCells;

	public FOV(ArrayBuilder<T> ab, double[][] resistanceMap) {
		super(FOVCellsArrayBuilder.INSTANCE, resistanceMap);
		this.colorAB = ab;
		this.colorLighting = null;
	}

	/** Discard any data computed previously. */
	public void clear() {
		if (colorLighting != null) {
			/* Clear projection onto T (libgdx's Color) */
			for (int x = 0; x < width; x++) {
				final T[] ys = colorLighting[x];
				if (ys == null)
					continue;
				assert ys.length == height;
				for (int y = 0; y < height; y++)
					ys[y] = null;
			}
		}
		if (totemAffectedCells != null)
			totemAffectedCells.clear();
		/* Clear inner state */
		super.clearLightMap();
	}

	@Override
	public void computeFOV(List<? extends HLightSource> sources) {
		Global.errLog(Tags.GAME, "Do not call com.hgames.core.lighting.FOV::computeFOV(List) directly");
		Global.errLog(Tags.GAME, "Use com.hgames.core.lighting.FOV::computeFOV(HColorCenter<T>, List) instead.");
	}

	public void computeFOV(HColorCenter<T> colorCenter, List<? extends HLightSource> sources) {
		/* This pattern to avoid having to update the colorCenter */
		this.hcc = colorCenter;
		super.computeFOV(sources);
		if (Global.DEBUG)
			System.out.println(toString());
		this.hcc = null;
	}

	/**
	 * @return The projection of the last computed FOV.
	 */
	public /* @Nullable */ T[][] getColorLighting() {
		return colorLighting;
	}

	public /* @Nullable */ Set<Coord> getTotemAffectedCells() {
		return totemAffectedCells;
	}

	@Override
	protected FOVCell buildCell() {
		return new FOVCell();
	}

	/* This is the point of this whole class */
	@Override
	protected boolean unionLight(HLightSource source, FOVCell cell, double v, int x, int y) {
		final boolean chosen = super.unionLight(source, cell, v, x, y);
		if (chosen) {
			/* Update #totemAffectedCells */
			switch (source.getLightSourceKind()) {
			case ANIMATE:
				final IAnimate animate = (IAnimate) source;
				final TotemKind tk = animate.getMonsterKind().toTotemKind();
				if (tk != null) {
					if (totemAffectedCells == null)
						totemAffectedCells = new HashSet<Coord>();
					totemAffectedCells.add(Coord.get(x, y));
				}
				break;
			}

			/* Update #colorLighting */
			if (colorLighting == null)
				colorLighting = colorAB.build(width, height, true);
			T[] ys = colorLighting[x];
			if (ys == null) {
				ys = colorAB.build(height);
				colorLighting[x] = ys;
			}
			// FIXME CH use an unfiltered color
			final int sx = source.getX();
			final int sy = source.getY();
			final Coord sourceCoord = Coord.get(sx, sy);
			final double dist = sourceCoord.distance(x, y);
			final IColor c = source.getLightColor();
			final int fullOpacity = 255;
			final int minOpacity = 0;
			assert minOpacity <= fullOpacity;
			final int intensity = source.getLightIntensity();
			assert dist <= intensity;
			final int opacityChunk = (fullOpacity - minOpacity) / intensity;
			final int opacity_ = minOpacity + opacityChunk * (intensity - (int) Math.ceil(dist));
			assert Ints.inInterval(0, opacity_, 255);
			final int opacity = Math.max(0, opacity_); // Math.max: defense
			ys[y] = hcc.get(c.getRed(), c.getGreen(), c.getBlue(), opacity);
		}
		return chosen;
	}

	@Override
	@GwtIncompatible
	public String toString() {
		final StringBuilder builder = new StringBuilder();
		final String EOL = System.getProperty("line.separator");
		for (int x = 0; x < width; x++) {
			final T[] ys = colorLighting == null ? null : colorLighting[x];
			for (int y = 0; y < height; y++) {
				final T t = ys == null ? null : ys[y];
				builder.append(t == null ? "." : "L");
			}
			if (x < width - 1)
				builder.append(EOL);
		}
		return builder.toString();
	}
}
