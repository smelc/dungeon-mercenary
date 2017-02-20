package com.hgames.core.dm.grid;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Utils;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.IMapCell;
import com.hgames.core.dm.gridelement.IAnimate.Attributes;
import com.hgames.core.dm.gridelement.floor.FloorTerrain;
import com.hgames.core.dm.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.core.dm.level.Level;
import com.hgames.core.dm.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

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
	/** Whether {@link #pov} is telepathic. */
	public boolean telepathic;
	/** Whether {@link #pov} is on fire. */
	public boolean onFire;
	/** Whether buried corpses should be shown */
	public boolean showBurieds;

	/** Whether drawing is solely required for a perlin update */
	public boolean perlin;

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
		this.telepathic = false;
		this.onFire = false;
		this.showBurieds = false;
		this.perlin = false;
		this.inWater = false;
	}

	private void update(Level<?> level, Coord pov, Team team, boolean perlin, int infuriation, int paralysis,
			int poisoning, boolean telepathic, boolean inWater, boolean onFire, boolean showBurieds) {
		this.level = level;
		this.pov = pov;
		this.team = team;
		this.perlin = perlin;
		this.infuriation = infuriation;
		this.paralysis = paralysis;
		this.poisoning = poisoning;
		this.telepathic = telepathic;
		this.inWater = inWater;
		this.onFire = onFire;
		this.showBurieds = showBurieds;
	}

	private static final IColor WATER_COLOR = new ImmutableIColor(58, 178, 255, 125);
	private static final IColor FIRE_COLOR = new ImmutableIColor(255, 63, 0, 125);

	private static final List<IColor> BUF = new ArrayList<IColor>();

	public/* @Nullable */IColor getLighting(double perlinCounter) {
		BUF.clear();

		if (infuriation != 0)
			BUF.add(TemporaryEffectKind.FURY.toColor(infuriation));
		if (paralysis != 0)
			BUF.add(TemporaryEffectKind.PARALYSIS.toColor(paralysis));
		if (poisoning != 0)
			BUF.add(TemporaryEffectKind.POISON.toColor(poisoning));
		if (inWater)
			BUF.add(WATER_COLOR);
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

	public static DrawOptions create(Level<?> level, Coord c, IAnimate ae, boolean perlin,
			boolean showBurieds) {
		final Attributes attrs = ae.getAttributes();
		final IMapCell mc = level.grid.map[c.x][c.y];
		final boolean inWater = isDeepWater(mc);
		final boolean telepathic = ae.getAttributes().isTelepathic();
		INSTANCE.update(level, c, ae.getTeam(), perlin, attrs.getFuryLevel(), attrs.getParalysisLevel(),
				attrs.getPoisoningLevel(), telepathic, inWater, attrs.isOnFire(), showBurieds);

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
