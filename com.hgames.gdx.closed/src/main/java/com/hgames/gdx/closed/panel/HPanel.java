package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.Utils;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;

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
	 * Implementation should likely return a constant at is called very early on in
	 * constructors
	 */
	public PanelKind getPanelKind();

	/**
	 * return true if this menu is meant to capture events, besides usual panel
	 * events (hjkl, arrows, and mouse for scrollbars).
	 */
	public boolean isInputCapturing();

	public boolean needsBorder();

	/**
	 * @author smelC
	 */
	public static enum PanelKind {
		/** The kind identifying {@link CastPanel} */
		CAST,
		/** The kind identifying {@link DropPanel} */
		DROP,
		FULLSCREEN,
		/** The kind identifying the help panel */
		HELP,
		INGAME,
		/** The kind identifying {@link InventoryPanel} */
		INVENTORY, /** The kind identifying {@link QuaffPanel} */
		QUAFF, /** The kind identifying {@link ThrowPanel} */
		THROW;

		public NinePatchFlavor getNinePatchFlavor() {
			switch (this) {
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

		public boolean shouldDrawInnerMargins() {
			switch (this) {
			case HELP:
			case FULLSCREEN:
				return false;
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
