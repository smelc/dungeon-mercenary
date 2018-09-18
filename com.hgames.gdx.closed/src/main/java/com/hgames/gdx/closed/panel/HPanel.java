package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.Utils;
import com.hgames.gdx.closed.InfoPanel;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.panel.items.CastPanel;
import com.hgames.gdx.closed.panel.items.DropPanel;
import com.hgames.gdx.closed.panel.items.QuaffPanel;
import com.hgames.gdx.closed.panel.items.ThrowPanel;

/**
 * @author smelC
 */
public interface HPanel {

	public void dispose();

	/** @return What to do when this panel is closed */
	public /* @Nullable */ Runnable getAtClosing();

	/** @return The actor to which keyboard focus should be given */
	public Actor getKeyboardFocus();

	/**
	 * This method solely matters for {@link GameMenusManager}.
	 */
	public PanelKind getPanelKind();

	/**
	 * return true if this menu is meant to capture events, besides usual panel
	 * events (hjkl, arrows, and mouse for scrollbars).
	 */
	public boolean isInputCapturing();

	public boolean needsBorder();

	/**
	 * I'd like to get rid of this enum which is imprecise, but it's quite difficult
	 * (I've tried it twice already).
	 * 
	 * @author smelC
	 */
	public static enum PanelKind {
		/**
		 * The kind identifying the panel atop the {@link InfoPanel} when in cast throw
		 * mode
		 */
		CANCEL_CAST_THROW,
		/** The kind identifying {@link CastPanel} */
		CAST,
		/** The kind identifying {@link DropPanel} */
		DROP, FULLSCREEN,
		/** The kind identifying the help panel */
		HELP, INGAME,
		/** The kind identifying {@link InventoryPanel} */
		INVENTORY,
		/** The kind identifying {@link QuaffPanel} */
		QUAFF,
		/** The kind identifying {@link ThrowPanel} */
		THROW;

		public NinePatchFlavor getNinePatchFlavor() {
			switch (this) {
			case CANCEL_CAST_THROW:
				return NinePatchFlavor.TRANS_CENTER;
			case INVENTORY:
				return NinePatchFlavor.INVENTORY;
			case CAST:
			case DROP:
			case HELP:
			case INGAME:
			case FULLSCREEN:
			case QUAFF:
			case THROW:
				return NinePatchFlavor.VANILLA;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return Whether the game's screen inner margins should be drawn. It's the
		 *         case if the panel is not fullscreen.
		 */
		public boolean shouldDrawGameInnerMargins() {
			switch (this) {
			case HELP:
			case FULLSCREEN:
				return false;
			case CANCEL_CAST_THROW:
			case CAST:
			case DROP:
			case INVENTORY:
			case THROW:
			case QUAFF:
			case INGAME:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
