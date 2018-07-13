package com.hgames.core.backend;

import java.util.ArrayList;

import com.hgames.core.Global;
import com.hgames.core.PathChoosingMode;
import com.hgames.core.backend.IMapBackend.MapPanelKind;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.level.Level;

import squidpony.squidmath.Coord;

/**
 * Class handling highlights some cells during drawing the map
 * 
 * @author smelC
 */
public abstract class AbstractCellHighlighter<T> {

	public void highlight(Game<?, T> game, Level<?, ?> level) {
		final PathChoosingMode throwMode = game.getThrowMode();

		if (throwMode != null) {
			// This code is also present in PixelsMapBackend
			final HColorCenter<T> colorCenter = game.getColorCenter();
			final T redc = colorCenter.getMessagesRedish();
			final T orangec = colorCenter.getThrowEndColor();
			final T pinkc = colorCenter.getThrowEffectAreaColor();
			final Global global = game.getGlobal();
			if (throwMode.showPath()) {
				final ArrayList<Coord> buf = global.pool.obtainALC();
				try {
					/* Highlight affected area */
					throwMode.pourCoveredArea(level, buf);
					final int bound = buf.size();
					for (int i = 0; i < bound; i++) {
						final Coord c = buf.get(i);
						highlight(MapPanelKind.LIGHTS_UNDER_FOW, c, true, pinkc);
					}
					for (Coord orangeCoord : throwMode.orangePath) {
						if (!buf.contains(orangeCoord) && !orangeCoord.equals(throwMode.impactPoint)) {
							highlight(MapPanelKind.LIGHTS_UNDER_FOW, orangeCoord, true, orangec);
						}
					}
					// Yes complicated. No way around that my friend.
					if (throwMode.impactPoint != null && !buf.contains(throwMode.impactPoint)
							&& !throwMode.impactPoint.equals(throwMode.userCursor))
						highlight(MapPanelKind.LIGHTS_UNDER_FOW, throwMode.impactPoint, true, orangec);
				} finally {
					global.pool.freeALC(buf);
				}
			}
			if (throwMode.userCursor != null) {
				highlight(MapPanelKind.LIGHTS_UNDER_FOW, throwMode.userCursor, true, redc);
				highlight(MapPanelKind.FOW, throwMode.userCursor, false, colorCenter.getTransparent());
			}
		}
	}

	/**
	 * @param coord
	 * @param meanOrFull
	 *            Whether the highlight should mean the existing color with
	 *            {@code color} or use {@code color} only. May not be honored.
	 * @param color
	 */
	protected abstract void highlight(MapPanelKind pkind, Coord coord, boolean meanOrFull, T color);

}
