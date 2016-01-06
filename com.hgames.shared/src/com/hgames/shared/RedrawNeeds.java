package com.hgames.shared;

/**
 * @author smelC
 */
public class RedrawNeeds {

	/* I know this isn't the most concise representation. I don't care */

	public final boolean infoPanel;
	public final boolean map;
	public final boolean statusPanel;
	public final boolean extraPanel;

	public static RedrawNeeds ALL = new RedrawNeeds(true, true, true, true);

	public static RedrawNeeds NONE = new RedrawNeeds(false, false, false, false);

	public RedrawNeeds(boolean infoPanel, boolean map, boolean statusPanel, boolean extraPanel) {
		this.infoPanel = infoPanel;
		this.map = map;
		this.statusPanel = statusPanel;
		this.extraPanel = extraPanel;
	}

	public RedrawNeeds setMap(boolean b) {
		if (map == b)
			return this;
		else
			return new RedrawNeeds(infoPanel, b, statusPanel, extraPanel);
	}

	public boolean hasAny() {
		return infoPanel || map || statusPanel || extraPanel;
	}
}
