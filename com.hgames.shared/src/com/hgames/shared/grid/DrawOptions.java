package com.hgames.shared.grid;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IMapCell.AllTerrainKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class DrawOptions {

	/** The level to draw */
	public final Level<?> level;
	/** The point of view */
	public final Coord pov;
	/** The team of {@link #pov} */
	public final Team team;
	/** The level of fury of {@link #pov}. {@code 0} if none. */
	public final int infuriation;
	/** The level of paralysis of {@link #pov}. {@code 0} if none. */
	public final int paralysis;
	/** The level of poisoning of {@link #pov}. {@code 0} if none. */
	public final int poisoning;
	/** Whether {@link #pov} is telepathic. */
	public final boolean telepathic;
	/** Whether {@link #pov} is on fire. */
	public final boolean onFire;

	/** Whether drawing is solely required for a perlin update */
	public final boolean perlin;

	/** Whether {@link #pov} is in (deep) water */
	private final boolean inWater;

	private DrawOptions(Level<?> level, Coord pov, Team team, boolean perlin, int infuriation, int paralysis,
			int poisoning, boolean telepathic, boolean inWater, boolean onFire) {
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
	}

	private static final IColor WATER_COLOR = new IColor.Impl(58, 178, 255, 125);
	private static final IColor FIRE_COLOR = new IColor.Impl(255, 63, 0, 125);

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
			BUF.add(IColor.Impl.clampedAddition(FIRE_COLOR, rgbnoise, rgbnoise, rgbnoise, 0));
		}
		switch (BUF.size()) {
		case 0:
			return null;
		case 1:
			return BUF.get(0);
		default:
			return IColor.Impl.mean(BUF);
		}
	}

	public static DrawOptions create(IAnimateElement ae, boolean perlin) {
		return create(ae.getLevel(), ae.toCoord(), ae, perlin);
	}

	public static DrawOptions create(Level<?> level, Coord c, IAnimateElement ae, boolean perlin) {
		final Attributes attrs = ae.getAttributes();
		Boolean inWater = null;
		final AllTerrainKind tk = level.grid.map[c.x][c.y].getTerrainKind();
		switch (tk) {
		case ALTAR:
		case BARREL:
		case CHASM:
		case CHEST:
		case DOOR:
		case EMPTY:
		case FORGE:
		case GRASS:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
			inWater = false;
			break;
		case WATER:
			inWater = true;
			break;
		}
		if (inWater == null)
			throw Utils.newUnmatchedISE(tk);
		final boolean telepathic = ae.getAttributes().hasTelepathy();
		return new DrawOptions(level, c, ae.getTeam(), perlin, attrs.getFuryLevel(),
				attrs.getParalysisLevel(), attrs.getPoisoningLevel(), telepathic, inWater, attrs.isOnFire());
	}
}
