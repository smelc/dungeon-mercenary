package com.hgames.gdx.closed.panel.inventory;

import java.util.Map;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pool.Poolable;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.panel.InventoryPanel;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.Arrays;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public abstract class AbstractInventoryPanel extends Group implements InventoryPanel {

	/** The font with which to draw items */
	public final BitmapFont itemFont;

	protected final GDXGame<?> game;

	protected /* @Nullable */ Item highlight;
	protected /* @Nullable */ Map<Item, Character> shortcutsSubscripts;

	/** An item thats books a cell, but isnt't displayed */
	/* We only support one phantom at a time. It would be too complex otherwise. */
	protected /* @Nullable */ Item phantom;

	/** The animate to which the {@link Inventory} shown belongs */
	protected final IAnimate animate;

	protected final Pool<AbstractInventoryPanel.ToDraw> pool = new Pool<AbstractInventoryPanel.ToDraw>() {
		@Override
		protected AbstractInventoryPanel.ToDraw newObject() {
			return new AbstractInventoryPanel.ToDraw(null, null);
		}
	};

	protected final static ItemKind[] BASE_DRAWING_ORDER;

	static {
		BASE_DRAWING_ORDER = new ItemKind[ItemKind.values().length];
		int i = 0;
		/* (ITEMKIND-EXTEND) */
		BASE_DRAWING_ORDER[i++] = ItemKind.WEAPON;
		BASE_DRAWING_ORDER[i++] = ItemKind.RING;
		BASE_DRAWING_ORDER[i++] = ItemKind.ARMOR;
		BASE_DRAWING_ORDER[i++] = ItemKind.SHIELD;
		BASE_DRAWING_ORDER[i++] = ItemKind.SPELL;
		BASE_DRAWING_ORDER[i++] = ItemKind.RUNIC;
		BASE_DRAWING_ORDER[i++] = ItemKind.POTION;
		BASE_DRAWING_ORDER[i++] = ItemKind.BOMB;
		BASE_DRAWING_ORDER[i++] = ItemKind.MISC;
		assert !Arrays.anyNull(BASE_DRAWING_ORDER);
	}

	protected AbstractInventoryPanel(GDXGame<?> game, IAnimate animate) {
		this.game = game;
		this.animate = animate;
		final SizeManager szm = game.getSizeManager();
		this.itemFont = game.getPanelBuilder().serifFontForCellSize(szm.cellPixelsWidth);
	}

	/** @return The actor to add to the stage. */
	public abstract Actor getTopLevelActor();

	@Override
	public final void removePhantom() {
		phantom = null;
	}

	@Override
	public final void setHighlight(/* @Nullable */ Item item) {
		this.highlight = item;
	}

	/**
	 * @param item
	 *            Give null to remove the phantom
	 * @param vec2
	 *            Where to set the phantom's position, relative to this panel's (x,
	 *            y) gdx coordinates; or null if not needed.
	 * @param flyToInventoryOrFlyFrom
	 * @return Whether {@code vec2} was filled with something meaningful (can be
	 *         true even if vec2 is null)
	 */
	public abstract boolean setPhantom(/* @Nullable */ Item item, /* @Nullable */ Vector2 vec2,
			boolean flyToInventoryOrFlyFrom);

	public abstract boolean setsPositionItself();

	@Override
	public void setShortcutsSubscripts(/* @Nullable */ Map<Item, Character> map) {
		this.shortcutsSubscripts = map;
	}

	protected boolean isPhantom(Item i) {
		if (phantom == null)
			return false;
		if (i == null)
			return false;

		final ItemKind iik = i.getItemKind();
		final ItemKind pik = phantom.getItemKind();
		if (iik != pik)
			return false;
		switch (iik) {
		case BOMB:
			return ((Bomb) phantom).getBombKind() == ((Bomb) i).getBombKind();
		case RUNIC:
			return ((IRunic) phantom).getRunicKind() == ((IRunic) i).getRunicKind();
		case ARMOR:
		case MISC:
		case POTION:
		case RING:
		case SHIELD:
		case SPELL:
		case WEAPON:
			return i.equals(phantom);
		}
		throw Utils.newUnmatchedISE(iik);
	}

	protected void clickedItem(/* @Nullable */ Item item) {
		if (item != null) {
			final GameMenusManager<?> mm = game.getMenusManager();
			mm.closeAnyMenu();
			mm.openItemActionPanel(game.getPlayerService().getPlayers(false).get(0), item, false);
		}
	}

	/**
	 * @author smelC
	 */
	protected static class ToDraw implements Poolable {

		Boolean equipped;
		Item item;
		/**
		 * The number of items, for stackable ones, in the inventory bar.
		 */
		int count;

		protected ToDraw(Item item, Boolean equipped) {
			if (Global.DEBUG)
				Global.log(Tags.MEMORY, "Allocating an instance of " + getClass().getSimpleName(), false);
			this.item = item;
			this.equipped = equipped;
		}

		@Override
		public void reset() {
			this.item = null;
			this.equipped = null;
			this.count = 1;
		}

		@Override
		public String toString() {
			return getClass().getSimpleName() + "[item=" + toStr(item) + ",equipped=" + toStr(equipped) + "]";
		}

		/*
		 * This method must match points commented with 'Must match ToDraw::itemMatches'
		 */
		boolean itemMatches(Item other) {
			return Item.Util.fuzzyMatch(item, other);
		}

		private String toStr(Object o) {
			return o == null ? "null" : o.toString();
		}

	}

}
