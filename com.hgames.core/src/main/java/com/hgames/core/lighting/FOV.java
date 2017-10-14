package com.hgames.core.lighting;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.lib.collection.array.ArrayBuilder;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.fov.ShadowCastingObjectFOV;

/**
 * Do not call {@link #computeFOV(List)} directly, go through
 * {@link #computeFOV(HColorCenter, List)} instead.
 * 
 * @author smelC
 * @param <T>
 *            The type of colors
 */
// FIXME UPDATE ME TO DO ONLY THE VIEWPORT
public class FOV<T> extends ShadowCastingObjectFOV<HLightSource, FOVCell> {

	// FIXME CH Forward me to the methods that use me, instead of storing
	// me in a field
	private final ArrayBuilder<T> ab;
	/* Lazily allocated */
	protected /* @Nullable */ T[][] colorLighting;

	private /* @Nullable */ HColorCenter<T> hcc;

	public FOV(ArrayBuilder<T> ab, double[][] resistanceMap) {
		super(FOVCellsArrayBuilder.INSTANCE, resistanceMap);
		this.ab = ab;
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
		this.hcc = null;
	}

	/**
	 * @return The projection of the last computed FOV.
	 */
	public /* @Nullable */ T[][] getColorLighting() {
		return colorLighting;
	}

	@Override
	protected FOVCell buildCell() {
		return new FOVCell();
	}

	/* This is the point of this whole class */
	@Override
	protected void unionLight(HLightSource source, FOVCell cell, double v) {
		super.unionLight(source, cell, v);
	}
}
