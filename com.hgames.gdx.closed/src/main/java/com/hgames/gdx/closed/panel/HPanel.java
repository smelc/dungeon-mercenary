package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.core.Utils;

/**
 * @author smelC
 */
public interface HPanel {

	/** @return The top-level {@link ScrollPane} or null if none. */
	public ScrollPane getScrollPane();

	public PanelKind getPanelKind();

	public Actor getActor();

	public float getBorderSize();

	public boolean isActing();

	/**
	 * return true if this menu is meant to capture events, besides usual panel
	 * events (hjkl, arrows, and mouse for scrollbars).
	 */
	public boolean isInputCapturing();

	/**
	 * Draws the border. You have to call this method manually, because the
	 * border can be outside the actor and hence should be drawn at the very
	 * end, otherwise it can get overwritten by UI element.
	 * 
	 * @param batch
	 */
	public void drawBorder(Batch batch);

	public void dispose();

	/**
	 * @author smelC
	 */
	public static enum PanelKind {
		/** The kind identifying {@link InventoryPanel} */
		INVENTORY,
		/** The kind identifying {@link CastPanel} */
		CAST,
		/** The kind identifying {@link DropPanel} */
		DROP,
		/** The kind identifying the help panel */
		HELP,
		/** The kind identifying {@link QuaffPanel} */
		QUAFF,
		/** The kind identifying {@link ThrowPanel} */
		THROW,
		/**
		 * To use if none of the others fit. It's the standard for panels
		 * displayed fullscreen.
		 */
		OTHER_NO_INNER_MARGIN,
		/**
		 * To use if none of the others fit. It's the standard for panels
		 * displayed on top of the map
		 */
		OTHER;

		public boolean shouldDrawInnerMargins() {
			switch (this) {
			case HELP:
			case OTHER_NO_INNER_MARGIN:
				return false;
			case CAST:
			case DROP:
			case INVENTORY:
			case THROW:
			case QUAFF:
			case OTHER:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
