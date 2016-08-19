package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pool.Poolable;
import com.badlogic.gdx.utils.Pools;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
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
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.item.Shield;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidmath.Coord;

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
	public final BitmapFont font;

	/** An item thats book a cell, but isnt't displayed */
	/*
	 * We only support one phantom at a time. It would be too complex otherwise.
	 */
	private /* @Nullable */ Item phantom;

	/**
	 * The phantom's position, computed during
	 * {@link #draw(Batch, float, boolean)}. It is in terms of
	 * {@code columns[x][y]}.
	 */
	private /* @Nullable */ Coord phantomPosition;

	private final boolean showTitle;

	private final Pool<ToDraw> pool = new Pool<ToDraw>() {
		@Override
		protected ToDraw newObject() {
			return new ToDraw(null, null);
		}
	};

	/**
	 * The columns that are displayed. This list has a fixed size of
	 * {@link #cellsWidth}, but the size of inner lists can vary.
	 */
	private final List<List<ToDraw>> columns;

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
		this.columns = new ArrayList<List<ToDraw>>(cellsWidth);
		final int columnHeight = getColumnHeight();
		for (int i = 0; i < cellsWidth; i++)
			this.columns.add(new ArrayList<ToDraw>(columnHeight));

		game.getMenusManager().rootPanelIsTemporaryInventory = false;

		font.getData().markupEnabled |= true;

		addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final SizeManager szm = PermanentInventoryPanel.this.game.getSizeManager();
				final int column = MathUtils.floor(x / szm.cellWidth);
				if (columns.size() <= column) {
					Global.log(Tags.INVENTORY, "Seeing a too large column index: " + column, true);
					return;
				}
				int itemIndex = (cellsHeight - (MathUtils.floor(y / szm.cellHeight))) - 1;
				if (itemIndex < 0) {
					if (Global.DEBUG)
						Global.log(Tags.INVENTORY, "Seeing a negative item index: " + itemIndex, true);
					return;
				}
				if (showTitle) {
					if (itemIndex == 0) {
						/* The title has been selected, do nothing */
						return;
					}
					itemIndex--;
				}

				if (Global.DEBUG)
					Global.log(Tags.INVENTORY, "Coordinate in inventory: " + column + "," + itemIndex, false);

				PermanentInventoryPanel.this.clicked(column, itemIndex);
			}
		});
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		draw(batch, parentAlpha, false);
	}

	/**
	 * @param batch
	 *            Can be null if {@code dry} holds.
	 */
	private void draw(/* @Nullable */ Batch batch, float parentAlpha, boolean dry) {
		if (cellsWidth == 0)
			return;

		final Item psave = phantom;

		if (showTitle && !dry) {
			/* Display title */
			final GlyphLayout glyph = Pools.obtain(GlyphLayout.class);
			final String title = game.getGlobal().messages.inventory();
			glyph.setText(font, title, 0, title.length(), game.getColorCenter().getWhite(), pixelsWidth,
					Align.center, /* do not wrap */ false, "…");
			font.draw(batch, glyph, getX(), getY() + pixelsHeight);
			Pools.free(glyph);
		}

		clearColumns();

		int y = 0;

		if (cellsWidth == 1) {
			/* Display everything on one column */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
		} else if (cellsWidth == 2) {
			/*
			 * column #1: equipped stuff, then weapons, then armors, then shield
			 */
			/* column #2: runics, potions, bombs */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
		} else if (cellsWidth == 3) {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics, potions, bombs */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
		} else if (cellsWidth == 4) {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics, potions */
			/* column #4: bombs */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			y++;
			addToColumn(y, ItemKind.BOMB);
		} else {
			/* column #1: equipped stuff, then weapons */
			/* column #2: armors, then shield */
			/* column #3: runics */
			/* column #4: potions */
			/* column #5: bombs */
			addEquippedToColumn(0);
			addToColumn(y, ItemKind.WEAPON);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.RUNIC);
			y++;
			addToColumn(y, ItemKind.POTION);
			y++;
			addToColumn(y, ItemKind.BOMB);
		}

		for (int i = 0; i < y + 1; i++)
			pdraw(batch, i, dry);

		/*
		 * It is important not to free #columns now, because it is used by
		 * listeners to know the panel's state.
		 */

		phantom = psave;
	}

	/**
	 * @param item
	 * @return The phantom's position, in terms of {@code columns[x][y]}; if
	 *         found.
	 */
	public /* @Nullable */ Coord setPhantom(Item item) {
		phantom = item;
		if (item == null)
			return null;
		draw(null, 1, true);
		return phantomPosition;
	}

	public void removePhantom() {
		phantom = null;
	}

	public boolean showsTitle() {
		return showTitle;
	}

	/**
	 * Callback done when {@code columns[x][y]} has been selected.
	 */
	protected void clicked(int x, int y) {
		assert x < columns.size();
		final List<ToDraw> column = columns.get(x);
		if (column.size() <= y)
			/* Nothing there */
			return;
		final ToDraw selected = column.get(y);
		if (selected == null)
			return;
		if (selected.item == null) {
			Global.log(Tags.INVENTORY, "Seeing a badly formed " + ToDraw.class.getSimpleName() + " instance: "
					+ selected + ", skipping it.", true);
		}
		if (Global.DEBUG)
			Global.log(Tags.INVENTORY, "Selected: " + selected.toString(), false);

		final MenusManager mm = game.getMenusManager();
		mm.closeAnyMenu();

		mm.openItemActionPanel(game.getPlayers(false).get(0), selected.item, true);
	}

	/**
	 * This method doesn't add equipped items.
	 * 
	 * @return Whether the column can still accept something.
	 */
	private boolean addToColumn(int idx, ItemKind kind) {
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
					if (!addToColumn(idx, a, false))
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
				if (!addToColumn(idx, b, false))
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
					if (!addToColumn(idx, Potions.getReadOnly(pk), false))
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
					if (!addToColumn(idx, IRunic.Util.getReadOnlyLevel1(pk), false))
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
					if (!addToColumn(idx, s, false))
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
					if (!addToColumn(idx, w, false))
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
	private boolean addEquippedToColumn(int idx) {
		final Inventory inventory = element.getInventory();
		if (!addToColumn(idx, inventory.getFirstHand(), true))
			return false;
		if (!addToColumn(idx, inventory.getSecondHand(), true))
			return false;
		if (!addToColumn(idx, inventory.getWornArmor(), true))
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
	private boolean addToColumn(int idx, /* @Nullable */ Item i, boolean equipped) {
		if (i == null)
			return true;
		else {
			final ToDraw td = pool.obtain();
			td.item = i;
			td.equipped = equipped;
			final List<ToDraw> column = columns.get(idx);
			column.add(td);
			return column.size() < getColumnHeight();
		}
	}

	private void clearColumns() {
		final int xbound = columns.size();
		for (int x = 0; x < xbound; x++) {
			final List<ToDraw> inner = columns.get(x);
			final int ybound = inner.size();
			for (int y = 0; y < ybound; y++) {
				final ToDraw td = inner.get(y);
				if (td != null) {
					pool.free(td);
				}
			}
			inner.clear();
		}
	}

	/**
	 * Display the content of {@code columns[index]}.
	 * 
	 * @param batch
	 *            Can be null if {@code dry} holds.
	 * @param index
	 *            The column index.
	 */
	/* This name, to avoid overloading with the public draw */
	private void pdraw(Batch batch, int index, boolean dry) {
		final List<ToDraw> column = columns.get(index);
		final int nbi = column.size();
		final SizeManager szm = game.getSizeManager();
		float y = getY() + (pixelsHeight - szm.cellHeight);
		final float x = getX() + (index * szm.cellWidth);
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (int i = 0; i < nbi; i++) {
			final ToDraw toDraw = column.get(i);
			if (toDraw == null) {
				Global.log(Tags.INVENTORY, "Seeing a null " + ToDraw.class.getSimpleName() + " instance: "
						+ toDraw + ", skipping it.", true);
				continue;
			}
			if (toDraw.item == null || toDraw.equipped == null) {
				Global.log(Tags.INVENTORY,
						"Seeing a badly formed " + ToDraw.class.getSimpleName() + " instance, skipping it.",
						true);
				continue;
			}
			if (isPhantom(toDraw.item)) {
				/* Will be restored by caller before returning from draw */
				phantom = null;
				phantomPosition = Coord.get(index, i);
			} else {
				if (!dry) {
					final Color color = toDraw.equipped && equippedColor != null ? equippedColor
							: hcc.getColor(toDraw.item);
					final String string = MARKUP.getMarkup(color) + toDraw.item.toDraw()
							+ MARKUP.closeMarkup();
					font.draw(batch, string, x, y);
				}
			}
			y -= szm.cellHeight;
			// Useless, the call in clearColumn suffices
			// pool.free(toDraw);
		}
	}

	private int getColumnHeight() {
		return cellsHeight - (showTitle ? 1 : 0);
	}

	private boolean isPhantom(Item i) {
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
		case POTION:
			return ((Potion) phantom).getPotionKind() == ((Potion) i).getPotionKind();
		case RUNIC:
			return ((IRunic) phantom).getRunicKind() == ((IRunic) i).getRunicKind();
		case ARMOR:
		case SHIELD:
		case WEAPON:
			return i == phantom;
		}
		throw Utils.newUnmatchedISE(iik);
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

		@Override
		public String toString() {
			return getClass().getSimpleName() + "[item=" + toStr(item) + ",equipped=" + toStr(equipped) + "]";
		}

		private String toStr(Object o) {
			return o == null ? "null" : o.toString();
		}

	}

}
