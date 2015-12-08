package com.hgames.shared.grid;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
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

	private DrawOptions(Coord pov, ITeam team, int infuriation) {
		this.pov = pov;
		this.team = team;
		this.infuriation = infuriation;
	}

	public @Nullable IColor getLighting() {
		if (infuriation == 0)
			return null;
		else {
			final int opacity = Math.min(255, 50 + (infuriation * 25));
			return new IColor.Impl(255, 0, 0, opacity);
		}
	}

	public static DrawOptions create(IAnimateElement ae) {
		return new DrawOptions(Coord.get(ae.getX(), ae.getY()), ae.getTeam(),
				IAnimateElement.Util.getFuryLevel(ae));
	}

	public static DrawOptions create(Coord c, IAnimateElement ae) {
		return new DrawOptions(c, ae.getTeam(), IAnimateElement.Util.getFuryLevel(ae));
	}
}
