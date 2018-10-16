package com.hgames.core.level.colors;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Colors;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

/**
 * A handy builder for instances of {@link ILevelColors}.
 * 
 * @author smelC
 * @see ILevelColors
 */
public class LevelColorsBuilder {

	private final ColorTheme theme;

	/* /!\ If a field is added, don't forget to update 'mean' /!\ */

	private IColor chasmFG = Colors.CHASM_FG;
	private IColor chasmBG = Colors.CHASM_BG;
	private List<IColor> closedDoorsBG;
	protected final List<IColor> deepWatersBG;
	protected final List<IColor> deepWatersFG;
	/* Foreground of opened doors */
	// Top image of http://imgur.com/a/1Fg4O // new IColor.Impl(178, 153, 95);
	protected /* @Nullable */ IColor doorsFG = null;
	private List<IColor> floorBG;
	protected final List<IColor> grasses;
	private final Pair<IColor, IColor> healths;
	private final Pair<IColor, IColor> allyHealths;
	private IColor openDoorsBG = null;
	private final IColor pedestalBG = Colors.PEDESTAL;
	private final IColor poisonFG = Colors.POISON_FG;;
	private List<IColor> redCarpetBG;
	protected IColor tombs = Colors.TOMBS;
	protected IColor torches = Colors.TORCHES;
	private List<IColor> wallsFG;
	private List<IColor> wallsBG;

	/* /!\ If a field is added, don't forget to update 'mean' /!\ */

	/** A fresh empty builder */
	public LevelColorsBuilder(ColorTheme theme) {
		this.theme = theme;

		grasses = new ArrayList<IColor>(8);
		grasses.add(new ImmutableIColor(90, 227, 0));
		grasses.add(new ImmutableIColor(80, 201, 0));
		grasses.add(new ImmutableIColor(74, 185, 0));
		grasses.add(new ImmutableIColor(62, 156, 0));
		grasses.add(new ImmutableIColor(50, 125, 0));
		grasses.add(new ImmutableIColor(40, 99, 0));
		grasses.add(new ImmutableIColor(32, 79, 0));

		final IColor remaining = new ImmutableIColor(100, 20, 20);
		final IColor full = new ImmutableIColor(200, 40, 40);
		healths = Pair.of(remaining, full);
		allyHealths = Pair.<IColor, IColor>of(new ImmutableIColor(0, 0, 255), new ImmutableIColor(63, 160, 255));

		this.deepWatersBG = new ArrayList<IColor>(5);
		deepWatersBG.add(new ImmutableIColor(28, 43, 137));
		deepWatersBG.add(new ImmutableIColor(45, 66, 153));
		deepWatersBG.add(new ImmutableIColor(48, 58, 147));
		deepWatersBG.add(new ImmutableIColor(17, 38, 112));
		deepWatersBG.add(new ImmutableIColor(30, 35, 135));

		this.deepWatersFG = new ArrayList<IColor>(deepWatersBG);

		this.redCarpetBG = new ArrayList<IColor>(3);
	}

	public void addWallFG(IColor c) {
		if (wallsFG == null)
			wallsFG = new ArrayList<>();
		wallsFG.add(c);
	}

	public void addWallBG(IColor c) {
		if (wallsBG == null)
			wallsBG = new ArrayList<>();
		wallsBG.add(c);
	}

	public void addFloorBG(IColor c) {
		if (floorBG == null)
			floorBG = new ArrayList<>();
		floorBG.add(c);
	}

	public void addClosedDoorBG(IColor c) {
		if (closedDoorsBG == null)
			closedDoorsBG = new ArrayList<>();
		closedDoorsBG.add(c);
	}

	public void addRedCarpetBG(IColor c) {
		if (redCarpetBG == null)
			redCarpetBG = new ArrayList<>();
		redCarpetBG.add(c);
	}

	public ColorTheme getTheme() {
		return theme;
	}

	public void setDoorFG(IColor c) {
		doorsFG = c;
	}

	public List<IColor> getShallowWaters(Layer l) {
		List<IColor> source = null;
		switch (l) {
		case BG:
			source = deepWatersBG;
			break;
		case FG:
			source = deepWatersFG;
			break;
		}
		if (source == null)
			throw Utils.newUnmatchedISE(l);

		final int bound = source.size();
		final List<IColor> result = new ArrayList<IColor>(bound);
		final int lighter = getShallowWaterLighter();
		for (int i = 0; i < bound; ++i) {
			final IColor src = source.get(i);
			result.add(ImmutableIColor.whiteify(src, lighter));
		}
		return result;
	}

	public IColor getChasmNeighborBG() {
		return floorBG.get(0);
	}

	public IColor getOpenDoorsBG() {
		return openDoorsBG == null ? wallsBG.get(0) : openDoorsBG;
	}

	public <T> ILevelColors<T> build(HColorCenter<T> hcc) {
		return new LevelColors<T>(theme, hcc.copyOf(wallsFG), hcc.copyOf(wallsBG), hcc.copyOf(floorBG),
				hcc.copyOf(grasses), copyOf(hcc, healths), copyOf(hcc, allyHealths), hcc.copyOf(deepWatersBG),
				hcc.copyOf(deepWatersFG), hcc.copyOf(getShallowWaters(Layer.BG)),
				hcc.copyOf(getShallowWaters(Layer.FG)), doorsFG == null ? null : hcc.get(doorsFG),
				hcc.get(getOpenDoorsBG()), hcc.copyOf(closedDoorsBG), hcc.get(tombs), hcc.get(torches),
				hcc.copyOf(redCarpetBG), hcc.get(chasmBG), hcc.get(chasmFG), hcc.get(getChasmNeighborBG()),
				hcc.get(pedestalBG), hcc.get(poisonFG));
	}

	protected int getShallowWaterLighter() {
		return 50;
	}

	protected IColor buildOpaque(int r, int g, int b) {
		return new ImmutableIColor(r, g, b, 255);
	}

	public static LevelColorsBuilder mean(LevelColorsBuilder l, int lweight, LevelColorsBuilder r, int rweight) {
		final LevelColorsBuilder result = new LevelColorsBuilder(l.theme);
		result.wallsFG = mean(l.wallsFG, lweight, r.wallsFG, rweight);
		result.wallsBG = mean(l.wallsBG, lweight, r.wallsBG, rweight);
		result.floorBG = mean(l.floorBG, lweight, r.floorBG, rweight);
		result.closedDoorsBG = mean(l.closedDoorsBG, lweight, r.closedDoorsBG, rweight);
		result.openDoorsBG = ImmutableIColor.weightedMean(l.openDoorsBG, lweight, r.openDoorsBG, rweight);
		clearAndMean(result.grasses, l.grasses, lweight, r.grasses, rweight);
		result.redCarpetBG = mean(l.redCarpetBG, lweight, r.redCarpetBG, rweight);
		clearAndMean(result.deepWatersBG, l.deepWatersBG, lweight, r.deepWatersBG, rweight);
		clearAndMean(result.deepWatersFG, l.deepWatersFG, lweight, r.deepWatersFG, rweight);
		result.tombs = ImmutableIColor.weightedMean(l.tombs, lweight, r.tombs, rweight);
		result.torches = ImmutableIColor.weightedMean(l.torches, lweight, r.torches, rweight);
		result.chasmBG = ImmutableIColor.weightedMean(l.chasmBG, lweight, r.chasmBG, rweight);
		result.chasmFG = ImmutableIColor.weightedMean(l.chasmFG, lweight, r.chasmFG, rweight);
		result.doorsFG = ImmutableIColor.weightedMean(l.doorsFG, lweight, r.doorsFG, rweight);
		return result;
	}

	public static List<IColor> computeLights(IColor stem) {
		final int start = 2;
		final int increase = 5;
		final int size = 10;

		final List<IColor> result = new ArrayList<IColor>(size);
		IColor prev = ImmutableIColor.setAlpha(stem, start);
		result.add(prev);
		for (int i = 1; i < size; i++) {
			final IColor next = ImmutableIColor.addAlpha(prev, increase);
			result.add(next);
			prev = next;
		}
		return result;
	}

	private static void clearAndMean(List<IColor> acc, List<IColor> l, int lweight, List<IColor> r, int rweight) {
		acc.clear();
		acc.addAll(mean(l, lweight, r, rweight));
	}

	private static List<IColor> mean(List<IColor> l, int lweight, List<IColor> r, int rweight) {
		if (l == null)
			return r;
		if (r == null)
			return l;
		final int lsz = l.size();
		final int rsz = r.size();
		final int bound = Math.min(lsz, rsz);
		final List<IColor> result = new ArrayList<IColor>(bound);
		for (int i = 0; i < bound; i++) {
			final IColor lc = l.get(i);
			final IColor rc = r.get(i);
			result.add(ImmutableIColor.weightedMean(lc, lweight, rc, rweight));
		}
		return result;
	}

	private static <T> Pair<T, T> copyOf(HColorCenter<T> hcc, Pair<IColor, IColor> pair) {
		return Pair.of(hcc.get(pair.fst), hcc.get(pair.snd));
	}
}