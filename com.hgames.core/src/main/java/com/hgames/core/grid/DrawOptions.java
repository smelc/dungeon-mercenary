package com.hgames.core.grid;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.level.Level;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.level.colors.ILevelColors.Layer;
import com.hgames.core.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;
import com.hgames.lib.color.MutableIColor;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class DrawOptions {

	/** The level to draw */
	public Level<?> level;
	/** The point of view */
	public Coord pov;
	/** The team of {@link #pov} */
	public Team team;
	/** The level of fury of {@link #pov}. {@code 0} if none. */
	public int infuriation;
	/** The level of paralysis of {@link #pov}. {@code 0} if none. */
	public int paralysis;
	/** The level of poisoning of {@link #pov}. {@code 0} if none. */
	public int poisoning;
	/**
	 * The distance up to which awareness of {@link #pov} applies, or 0 if none.
	 */
	public int awareness;
	/** Whether {@link #pov} is telepathic. */
	public boolean telepathic;
	/** Whether {@link #pov} is on fire. */
	public boolean onFire;
	/** Whether buried corpses should be shown */
	public boolean showBurieds;

	/** Whether drawing is solely required for a perlin update */
	public boolean perlin;

	/** The only coordinate being highlight */
	public /* @Nullable */ Coord highlight;

	/** Whether {@link #pov} is in (deep) water */
	private boolean inWater;

	private static final DrawOptions INSTANCE = new DrawOptions();

	private DrawOptions() {
		this.level = null;
		this.pov = null;
		this.team = null;
		this.infuriation = 0;
		this.paralysis = 0;
		this.poisoning = 0;
		this.awareness = 0;
		this.telepathic = false;
		this.onFire = false;
		this.showBurieds = false;
		this.perlin = false;
		this.inWater = false;
		this.highlight = null;
	}

	@SuppressWarnings("hiding")
	private void update(Level<?> level, Coord pov, Team team, boolean perlin, int infuriation, int paralysis,
			int poisoning, int awareness, boolean telepathic, boolean inWater, boolean onFire, boolean showBurieds,
			/* @Nullable */ Coord highlight) {
		this.level = level;
		this.pov = pov;
		this.team = team;
		this.perlin = perlin;
		this.infuriation = infuriation;
		this.paralysis = paralysis;
		this.poisoning = poisoning;
		this.awareness = awareness;
		this.telepathic = telepathic;
		this.inWater = inWater;
		this.onFire = onFire;
		this.showBurieds = showBurieds;
		this.highlight = highlight;
	}

	private static final MutableIColor WATER_COLOR = MutableIColor.create(0, 0, 0, 0);
	private static final IColor FIRE_COLOR = new ImmutableIColor(255, 63, 0, 125);

	private static final List<IColor> BUF = new ArrayList<IColor>();

	public <T> /* @Nullable */IColor getLighting(HColorCenter<T> hcc, double perlinCounter) {
		BUF.clear();

		if (infuriation != 0)
			BUF.add(EffectKind.FURY.toColor(infuriation, EffectColorClient.MAP_OVERLAY));
		if (paralysis != 0)
			BUF.add(EffectKind.PARALYSIS.toColor(paralysis, EffectColorClient.MAP_OVERLAY));
		if (poisoning != 0)
			BUF.add(EffectKind.POISONED.toColor(poisoning, EffectColorClient.MAP_OVERLAY));
		if (inWater && hcc != null) {
			final ILevelColors<T> lcolors = hcc.getLevelColors();
			if (lcolors != null) {
				final List<T> waters = lcolors.getWaters(false, Layer.BG);
				if (waters != null && !waters.isEmpty()) {
					// Taking a random color gives a flickering feeling, hence:
					final IColor ic = hcc.toIColor(waters.get(0));
					WATER_COLOR.copy(ic);
					WATER_COLOR.setAlpha(125);
					BUF.add(WATER_COLOR);
				}
			}
		}
		if (onFire) {
			/* Copied from SquidLib's DungeonUtility */
			final float noise = Utils.getNoise(perlinCounter, pov.x, pov.y);
			final int rgbnoise = Math.round(noise * 255);
			BUF.add(ImmutableIColor.clampedAddition(FIRE_COLOR, rgbnoise, rgbnoise, rgbnoise, 0));
		}
		switch (BUF.size()) {
		case 0:
			return null;
		case 1:
			return BUF.get(0);
		default:
			return ImmutableIColor.mean(BUF);
		}
	}

	public static DrawOptions create(Level<?> level, Coord c, IAnimate ae, boolean perlin, boolean showBurieds,
			/* @ Nullable */ Coord highlight) {
		final Attributes attrs = ae.getAttributes();
		final IMapCell mc = level.grid.map[c.x][c.y];
		final boolean inWater = isDeepWater(mc);
		final IInventory inventory = ae.getInventory();
		final boolean telepathic = ae.getAttributes().isTelepathic();
		final int awareness = inventory.getAwareness();
		final int aware = awareness == 0 ? 0
				: (awareness * RingKind.AWARENESS_MULTIPLIER) + (int) Math.floor(ae.getSightDistance());
		INSTANCE.update(level, c, ae.getTeam(), perlin, attrs.getFuryLevel(true, true),
				attrs.getLevel(EffectKind.PARALYSIS), attrs.getLevel(EffectKind.POISONED), aware, telepathic, inWater,
				attrs.hasEffect(EffectKind.ON_FIRE), showBurieds, highlight);
		return INSTANCE;
	}

	private static final boolean isDeepWater(IMapCell cell) {
		switch (cell.getMapCellKind()) {
		case CHASM:
		case WALL:
			return false;
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) cell;
			final FloorTerrain lop = floor.getLiquidOrPlant();
			if (lop == null)
				return false;
			else {
				switch (lop.kind) {
				case BENCH:
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					return false;
				case DEEP_WATER:
					return true;
				}
				throw Utils.newUnmatchedISE(lop.kind);
			}
		}
		throw Utils.newUnmatchedISE(cell.getMapCellKind());
	}
}
