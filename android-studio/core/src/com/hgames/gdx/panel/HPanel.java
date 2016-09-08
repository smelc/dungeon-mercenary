package com.hgames.gdx.panel;

import com.badlogic.gdx.scenes.scene2d.Actor;

/**
 * @author smelC
 */
public interface HPanel {

	public PanelKind getPanelKind();

	public Actor getActor();

	public boolean isActing();

	/**
	 * @author smelC
	 */
	public static enum PanelKind {
		INVENTORY,
		DROP,
		OTHER
	}

}
