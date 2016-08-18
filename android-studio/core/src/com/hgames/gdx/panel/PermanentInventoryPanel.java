package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pool.Poolable;
import com.badlogic.gdx.utils.Pools;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemKind;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.item.Shield;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 */
public class PermanentInventoryPanel extends Actor {

	protected final GDXGame game;

	/** The width of this panel, in terms of cells */
	protected final int cellsWidth;

	/** The width of this panel, in pixel */
	protected final int pixelsWidth;

	/** The height of this panel, in terms of cells */
	protected final int cellsHeight;

	/** The height of this panel, in pixel */
	protected final int pixelsHeight;

	protected final IAnimateElement element;

	/** The font with which to draw items */
	protected final BitmapFont font;

	private final boolean showTitle;

	private final Pool<ToDraw> pool = new Pool<ToDraw>() {
		@Override
		protected ToDraw newObject() {
			return new ToDraw(null, null);
		}
	};

	/**
	 * An object shared for subsequent invocations of
	 * {@link #draw(Batch, float)}.
	 */
	private final List<ToDraw> column = new ArrayList<ToDraw>(8);

	private final /* Nullable */ Color equippedColor;

	private static final IMarkup<Color> MARKUP = new GDXMarkup();

	/**
	 * @param game
	 * @param element
	 *            The element whose inventory should be displayed.
	 */
	public PermanentInventoryPanel(GDXGame game, IAnimateElement element) {
		this.game = game;

		final SizeManager szm = game.getSizeManager();

		this.cellsWidth = szm.getInventoryWidth();
		this.pixelsWidth = this.cellsWidth * szm.cellWidth;

		this.cellsHeight = szm.getInventoryHeight();
		this.pixelsHeight = this.cellsHeight * szm.cellHeight;

		setSize(pixelsWidth, pixelsHeight);

		this.font = game.getPanelBuilder().serifFontForCellSize(szm.cellWidth);

		this.element = element;
		this.equippedColor = null; // game.getColorCenter().getShortcutColor();

		this.showTitle = 1 < this.cellsHeight;

		font.getData().markupEnabled |= true;
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		if (cellsWidth == 0)
			return;

		if (showTitle) {
			/* Display title */
			final GlyphLayout glyph = Pools.obtain(GlyphLayout.class);
			final String title = game.getGlobal().messages.inventory();
			glyph.setText(font, title, 0, title.length(), game.getColorCenter().getWhite(), pixelsWidth,
					Align.center, /* do not wrap */ false, "…");
			font.draw(batch, glyph, getX(), getY() + pixelsHeight);
			Pools.free(glyph);
		}

		if (cellsWidth == 1) {
			/* Display everything on one column */
			clearColumn();
			addEquippedToColumn();
			addToColumn(ItemKind.WEAPON);
			addToColumn(ItemKind.ARMOR);
			addToColumn(ItemKind.SHIELD);
			addToColumn(ItemKind.RUNIC);
			addToColumn(ItemKind.POTION);
			addToColumn(ItemKind.BOMB);
			pdraw(batch, 0);
		} else if (cellsWidth == 2) {
			/*
			 * column #1: equipped stuff, then weapons, then armors, then shield
			 */
			/* column #2: runics, potions, bombs */
			clearColumn();
			addEquippedToColumn();
			addToColumn(ItemKind.WEAPON);
			addToColumn(ItemKind.ARMOR);
			addToColumn(ItemKind.SHIELD);
			pdraw(batch, 0);
			clearColumn();
			addToColumn(ItemKind.RUNIC);
			addToColumn(ItemKind.POTION);
			addToColumn(ItemKind.BOMB);
			pdraw(batch, 1);
		} else if (cellsWidth == 3) {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics, potions, bombs */
			clearColumn();
			addEquippedToColumn();
			addToColumn(ItemKind.WEAPON);
			pdraw(batch, 0);
			clearColumn();
			addToColumn(ItemKind.ARMOR);
			addToColumn(ItemKind.SHIELD);
			pdraw(batch, 1);
			clearColumn();
			addToColumn(ItemKind.RUNIC);
			addToColumn(ItemKind.POTION);
			addToColumn(ItemKind.BOMB);
			pdraw(batch, 2);
		} else if (cellsWidth == 4) {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics, potions */
			/* column #4: bombs */
			clearColumn();
			addEquippedToColumn();
			addToColumn(ItemKind.WEAPON);
			pdraw(batch, 0);
			clearColumn();
			addToColumn(ItemKind.ARMOR);
			addToColumn(ItemKind.SHIELD);
			pdraw(batch, 1);
			clearColumn();
			addToColumn(ItemKind.RUNIC);
			addToColumn(ItemKind.POTION);
			pdraw(batch, 2);
			clearColumn();
			addToColumn(ItemKind.BOMB);
			pdraw(batch, 3);
		} else {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics */
			/* column #4: potions */
			/* column #5: bombs */
			clearColumn();
			addEquippedToColumn();
			addToColumn(ItemKind.WEAPON);
			pdraw(batch, 0);
			clearColumn();
			addToColumn(ItemKind.ARMOR);
			addToColumn(ItemKind.SHIELD);
			pdraw(batch, 1);
			clearColumn();
			addToColumn(ItemKind.RUNIC);
			pdraw(batch, 2);
			clearColumn();
			addToColumn(ItemKind.POTION);
			pdraw(batch, 3);
			clearColumn();
			addToColumn(ItemKind.BOMB);
			pdraw(batch, 4);
		}
	}

	/**
	 * This method doesn't add equipped items.
	 * 
	 * @return Whether the column can still accept something.
	 */
	private boolean addToColumn(ItemKind kind) {
		if (cellsHeight <= column.size())
			/* Cannot do more */
			return false;

		final Inventory inventory = element.getInventory();
		switch (kind) {
		case ARMOR: {
			final IArmor[] armors = inventory.getArmors();
			final IArmor worn = inventory.getWornArmor();
			for (int i = 0; i < armors.length; i++) {
				final IArmor a = armors[i];
				if (a == null)
					continue;
				if (armors[i] != worn) {
					if (!addToColumn(a, false))
						return false;
				}
			}
			return true;
		}
		case BOMB: {
			final Bomb[] bombs = inventory.getBombs();
			for (int i = 0; i < bombs.length; i++) {
				final Bomb b = bombs[i];
				if (b == null)
					continue;
				if (!addToColumn(b, false))
					return false;
			}
			return true;
		}
		case POTION: {
			final EnumMap<PotionKind, Integer> potions = inventory.getPotions();
			if (potions == null)
				return true;
			/* Can iterate on the EnumMap, it has a constant key ordering */
			for (PotionKind pk : PotionKind.values()) {
				final Integer nb = potions.get(pk);
				if (nb == null || nb == 0)
					continue;
				for (int i = 0; i < nb; i++) {
					if (!addToColumn(Potions.getReadOnly(pk), false))
						return false;
				}
			}
			return true;
		}
		case RUNIC: {
			final EnumMap<RunicKind, Integer> runics = inventory.getRunics();
			if (runics == null)
				return true;
			/* Can iterate on the EnumMap, it has a constant key ordering */
			for (RunicKind pk : RunicKind.values()) {
				final Integer nb = runics.get(pk);
				if (nb == null || nb == 0)
					continue;
				for (int i = 0; i < nb; i++) {
					if (!addToColumn(IRunic.Util.getReadOnlyLevel1(pk), false))
						return false;
				}
			}
			return true;
		}
		case SHIELD: {
			final Shield[] shields = inventory.getShields();
			final ItemWithRunics firstHand = inventory.getFirstHand();
			for (int i = 0; i < shields.length; i++) {
				final Shield s = shields[i];
				if (s == null)
					continue;
				if (shields[i] != firstHand) {
					if (!addToColumn(s, false))
						return false;
				}
			}
			return true;
		}
		case WEAPON: {
			final IWeapon[] weapons = inventory.getWeapons();
			final ItemWithRunics firstHand = inventory.getFirstHand();
			final ItemWithRunics secondHand = inventory.getSecondHand();
			for (int i = 0; i < weapons.length; i++) {
				final IWeapon w = weapons[i];
				if (w == null)
					continue;
				if (weapons[i] != firstHand && weapons[i] != secondHand) {
					if (!addToColumn(w, false))
						return false;
				}
			}
			return true;
		}
		}
		throw Utils.newUnmatchedISE(kind);
	}

	/**
	 * @return Whether the column can still accept something, if something was
	 *         put.
	 */
	private boolean addEquippedToColumn() {
		final Inventory inventory = element.getInventory();
		if (!addToColumn(inventory.getFirstHand(), true))
			return false;
		if (!addToColumn(inventory.getSecondHand(), true))
			return false;
		if (!addToColumn(inventory.getWornArmor(), true))
			return false;
		return true;
	}

	/**
	 * @param i
	 * @param equipped
	 *            Whether {@code i} is equipped.
	 * @return Whether the column can still accept something, if something was
	 *         put.
	 */
	private boolean addToColumn(/* @Nullable */ Item i, boolean equipped) {
		if (i == null)
			return true;
		else {
			final ToDraw td = pool.obtain();
			td.item = i;
			td.equipped = equipped;
			column.add(td);
			return column.size() < cellsHeight - (showTitle ? 1 : 0);
		}
	}

	private void clearColumn() {
		final int bound = column.size();
		for (int i = 0; i < bound; i++) {
			final ToDraw td = column.get(i);
			if (td != null)
				pool.free(td);
		}
		column.clear();
	}

	/**
	 * Display the content of {@link #column}.
	 * 
	 * @param batch
	 * @param index
	 *            The column index.
	 */
	/* This name, to avoid overloading with the public draw */
	private void pdraw(Batch batch, int index) {
		final int nbi = column.size();
		final SizeManager szm = game.getSizeManager();
		float y = getY() + (pixelsHeight - szm.cellHeight);
		final float x = getX() + (index * szm.cellWidth);
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (int i = 0; i < nbi; i++) {
			final ToDraw toDraw = column.get(i);
			if (toDraw == null) {
				Global.log(Tags.INVENTORY,
						"Seeing a null " + ToDraw.class.getSimpleName() + " instance, skipping it.", true);
				continue;
			}
			if (toDraw.item == null || toDraw.equipped == null) {
				Global.log(Tags.INVENTORY,
						"Seeing a badly formed " + ToDraw.class.getSimpleName() + " instance, skipping it.",
						true);
				continue;
			}
			final Color color = toDraw.equipped && equippedColor != null ? equippedColor
					: hcc.getColor(toDraw.item);
			final String string = MARKUP.getMarkup(color) + toDraw.item.toDraw() + MARKUP.closeMarkup();
			font.draw(batch, string, x, y);
			y -= szm.cellHeight;
			// Useless, the call in clearColumn suffices
			// pool.free(toDraw);
		}
	}

	/**
	 * @author smelC
	 */
	private static class ToDraw implements Poolable {

		private Item item;
		private Boolean equipped;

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
		}

	}

}
