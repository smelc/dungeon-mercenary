package com.hgames.shared.grid;

import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes;
import com.hgames.shared.gridelement.IStackedGridElements.TerrainKind;
import com.hgames.shared.item.TemporaryEffect.TemporaryEffectKind;
import com.hgames.shared.level.Level;
import com.hgames.shared.team.ITeam;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class DrawOptions {

	/** The point of view */
	public final Coord pov;
	/** The team of {@link #pov} */
	public final ITeam team;
	/** The level of fury of {@link #pov}. {@code 0} if none. */
	public final int infuriation;
	/** The level of paralysis of {@link #pov}. {@code 0} if none. */
	public final int paralysis;
	/** The level of poisoning of {@link #pov}. {@code 0} if none. */
	public final int poisoning;
	/** Whether {@link #pov} is telepathic. */
	public final boolean telepathic;

	/** Whether drawing is solely required for a perlin update */
	public final boolean perlin;

	/** Whether {@link #pov} is in (deep) water */
	private final boolean inWater;

	private DrawOptions(Coord pov, ITeam team, boolean perlin, int infuriation, int paralysis, int poisoning,
			boolean telepathic, boolean inWater) {
		this.pov = pov;
		this.team = team;
		this.perlin = perlin;
		this.infuriation = infuriation;
		this.paralysis = paralysis;
		this.poisoning = poisoning;
		this.telepathic = telepathic;
		this.inWater = inWater;
	}

	public/* @Nullable */IColor getLighting() {
		final List<IColor> colors = Utils.newArrayListWithCapacity(1);
		if (infuriation != 0)
			colors.add(TemporaryEffectKind.FURY.toColor(infuriation));
		if (paralysis != 0)
			colors.add(TemporaryEffectKind.PARALYSIS.toColor(paralysis));
		if (poisoning != 0)
			colors.add(TemporaryEffectKind.POISON.toColor(poisoning));
		if (inWater)
			colors.add(new IColor.Impl(58, 178, 255, 125));
		switch (colors.size()) {
		case 0:
			return null;
		case 1:
			return colors.get(0);
		default:
			return IColor.Impl.mean(colors);
		}
	}

	public static DrawOptions create(IAnimateElement ae, /* @Nullable */Level<?> aeLevel, boolean perlin) {
		return create(ae.toCoord(), ae, aeLevel, perlin);
	}

	public static DrawOptions create(Coord c, IAnimateElement ae, /* @Nullable */Level<?> aeLevel,
			boolean perlin) {
		final Attributes attrs = ae.getAttributes();
		Boolean inWater = null;
		if (aeLevel == null)
			inWater = false;
		else {
			final TerrainKind tk = aeLevel.grid.getMap()[c.x][c.y].getTerrainKind();
			switch (tk) {
			case CHEST:
			case DOOR:
			case EMPTY:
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
		}
		final boolean telepathic = ae.getAttributes().hasTelepathy();
		return new DrawOptions(c, ae.getTeam(), perlin, attrs.getFuryLevel(), attrs.getParalysisLevel(),
				attrs.getPoisoningLevel(), telepathic, inWater);
	}
}
