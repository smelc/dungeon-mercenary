package com.hgames.core.generation;

import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.persistent.ITextMapsInAssetsLoader;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 *
 * @param <I>
 * @param <T>
 *            The type of colors
 */
public abstract class SkeletalLevelGenerator<I extends ILevelIdentifier, T> implements LevelGenerator<I, T> {

	protected transient HTitle<I> title;

	private static final long serialVersionUID = 1936820556850277195L;

	protected static final double TORCHES_BASE_DISTRIBUTION = 0.025;

	protected SkeletalLevelGenerator(HTitle<I> title) {
		this.title = title;
	}

	@Override
	public final IGridConfiguration getGridConfig(I depth) {
		return IGridConfiguration.DEFAULT_CONFIG;
	}

	@Override
	public final BarrelKind getNextBarrelKind(IRNG rng) {
		return rng.nextBoolean() ? BarrelKind.VANILLA : rng.getRandomElement(BarrelKind.values());
	}

	@Override
	public final double getTorchesRadius() {
		return 3;
	}

	@Override
	public final int getWallTaintingProbability(I depth) {
		return 2;
	}

	@Override
	public boolean isInitialized() {
		return title != null;
	}

	@Override
	public void reinit(HTitle<I> t, ITextMapsInAssetsLoader textMaploader) {
		this.title = t;
	}

}
