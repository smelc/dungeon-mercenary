package com.hgames.core.level.colors;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.pair.Pair;

/**
 * An unsurprising implementation of {@link ILevelColors}.
 * 
 * @author smelC
 * @see LevelColorsBuilder a builder for this class
 */
public class LevelColors<C> implements ILevelColors<C> {

	protected final ColorTheme theme;
	protected final IPixelsTheme pixels;

	protected final Pair<C, C> allyHealths;
	protected final C chasmBG;
	protected final C chasmFG;
	protected final C chasmNeighborBG;
	protected final List<C> closedDoorsBG;
	protected final List<C> deepWatersBG;
	protected final List<C> deepWatersFG;
	protected final C doorsFG;
	protected final List<C> floorsBG;
	protected final List<C> grasses;
	protected final Pair<C, C> healths;
	protected final C openDoorsBG;
	protected final C pedestalBG;
	protected final C poisonFG;
	protected final List<C> redCarpetBG;
	protected final List<C> shallowWatersBG;
	protected final List<C> shallowWatersFG;
	protected final C tomb;
	protected final C torch;
	protected final List<C> wallsFG;
	protected final List<C> wallsBG;

	/**
	 * @param wallsFG
	 *            The foreground colors of walls.
	 * @param wallsBG
	 *            The background colors of walls.
	 * @param floorsBG
	 *            The foreground colors of empty, walkable cells.
	 * @param grasses
	 *            The colors of grasses (see {@link FloorTerrain}).
	 * @param healths
	 *            The colors for health bars.
	 * @param deepWatersBG
	 * @param deepWatersFG
	 */
	public LevelColors(ColorTheme theme, List<C> wallsFG, List<C> wallsBG, List<C> floorsBG, List<C> grasses,
			Pair<C, C> healths, Pair<C, C> allyHealths, List<C> deepWatersBG, List<C> deepWatersFG,
			List<C> shallowWatersBG, List<C> shallowWatersFG, /* @Nullable */ C doorsFG, /* @Nullable */ C openDoorsBG,
			List<C> closedDoorsBG, C tomb, C torch, List<C> redCarpetBG, C chasmBG, C chasmFG, C chasmNeighborBG,
			C pedestalBG, C poisonFG) {
		this.theme = theme;
		this.pixels = new PixelsTheme(theme);

		this.chasmBG = chasmBG;
		this.chasmFG = chasmFG;
		this.chasmNeighborBG = chasmNeighborBG;
		this.closedDoorsBG = closedDoorsBG;
		this.deepWatersBG = deepWatersBG;
		this.deepWatersFG = deepWatersFG;
		this.doorsFG = doorsFG == null ? wallsFG.get(0) : doorsFG;
		this.floorsBG = floorsBG;
		this.grasses = grasses;
		this.healths = healths;
		this.allyHealths = allyHealths;
		this.openDoorsBG = openDoorsBG == null ? wallsBG.get(0) : openDoorsBG;
		this.pedestalBG = pedestalBG;
		this.poisonFG = poisonFG;
		this.redCarpetBG = redCarpetBG;
		this.shallowWatersBG = shallowWatersBG;
		this.shallowWatersFG = shallowWatersFG;
		this.tomb = tomb;
		this.torch = torch;
		this.wallsFG = wallsFG;
		this.wallsBG = wallsBG;
	}

	@Override
	public ILevelColors<C> applyFilter(EndoFilter<C> f) {
		return new LevelColors<C>(theme, applyFilter(f, wallsFG), applyFilter(f, wallsBG), applyFilter(f, floorsBG),
				applyFilter(f, grasses), applyFilter(f, healths), applyFilter(f, allyHealths),
				applyFilter(f, deepWatersBG), applyFilter(f, deepWatersFG), applyFilter(f, shallowWatersBG),
				applyFilter(f, shallowWatersFG), f.alter(doorsFG), f.alter(openDoorsBG), applyFilter(f, closedDoorsBG),
				f.alter(tomb), f.alter(torch), applyFilter(f, redCarpetBG), f.alter(chasmBG), f.alter(chasmFG),
				f.alter(chasmNeighborBG), f.alter(pedestalBG), f.alter(poisonFG));
	}

	@Override
	public C getChasm(ILevelColors.Layer layer) {
		switch (layer) {
		case BG:
			return chasmBG;
		case FG:
			return chasmFG;
		}
		throw Utils.newUnmatchedISE(layer);
	}

	@Override
	public C getChasmNeighborBG() {
		return chasmNeighborBG;
	}

	@Override
	public List<C> getClosedDoorsBG() {
		return closedDoorsBG;
	}

	@Override
	public ColorTheme getTheme() {
		return theme;
	}

	@Override
	public C getDoorFG() {
		return doorsFG;
	}

	@Override
	public List<C> getFloorBG() {
		return floorsBG;
	}

	@Override
	public C getGrass(int i) {
		final int sz = grasses.size();
		if (i < sz)
			return grasses.get(i);
		else
			return grasses.get(sz - 1);
	}

	@Override
	public Pair<C, C> getHealths(boolean ally) {
		return ally ? allyHealths : healths;
	}

	@Override
	public C getOpenDoorsBG() {
		return openDoorsBG;
	}

	@Override
	public C getPedestalBG() {
		return pedestalBG;
	}

	@Override
	public IPixelsTheme getPixelsTheme() {
		return pixels;
	}

	@Override
	public C getPoisonFG() {
		return poisonFG;
	}

	@Override
	public List<C> getRedCarpetBG() {
		return redCarpetBG;
	}

	@Override
	public C getTombs() {
		return tomb;
	}

	@Override
	public C getTorches() {
		return torch;
	}

	@Override
	public List<C> getWalls(Layer layer) {
		switch (layer) {
		case BG:
			return wallsBG;
		case FG:
			return wallsFG;
		}
		throw Exceptions.newUnmatchedISE(layer);
	}

	@Override
	public List<C> getWaters(boolean shallow, Layer layer) {
		switch (layer) {
		case BG:
			return shallow ? shallowWatersBG : deepWatersBG;
		case FG:
			return shallow ? shallowWatersFG : deepWatersFG;
		}
		throw Exceptions.newUnmatchedISE(layer);
	}

	@Override
	public C getWater(boolean shallow, Layer l, int i) {
		final List<C> waters = getWaters(shallow, l);
		final int sz = waters.size();
		return waters.get(i < sz ? i : i % sz);
	}

	private List<C> applyFilter(EndoFilter<C> f, List<C> l) {
		final int bound = l.size();
		final List<C> result = new ArrayList<C>(bound);
		for (int i = 0; i < bound; ++i) {
			result.add(f.alter(l.get(i)));
		}
		return result;
	}

	private Pair<C, C> applyFilter(EndoFilter<C> f, Pair<C, C> p) {
		return new Pair<C, C>(f.alter(p.fst), f.alter(p.snd));
	}
}