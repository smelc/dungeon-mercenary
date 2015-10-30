package com.hgames.shared;

/**
 * @author Clément Hurlin
 */
public class RedrawNeeds {

	public final boolean infoPanel;
	public final boolean map;
	public final boolean statusPanel;

	public static RedrawNeeds ALL = new RedrawNeeds(true, true, true);

	public RedrawNeeds(boolean infoPanel, boolean map, boolean statusPanel) {
		this.infoPanel = infoPanel;
		this.map = map;
		this.statusPanel = statusPanel;
	}
}
