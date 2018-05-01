package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pool.Poolable;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.IInventory.NonStackableItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.panel.IPermanentInventoryPanel;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class PermanentInventoryPanel extends Actor implements IPermanentInventoryPanel {

	protected final GDXGame<?> game;

	/** The width of this panel, in terms of cells */
	protected final int cellsWidth;

	/** The width of this panel, in pixel */
	protected final int pixelsWidth;

	/** The height of this panel, in terms of cells */
	protected final int cellsHeight;

	/** The height of this panel, in pixel */
	protected final int pixelsHeight;

	/** The animate to which the {@link Inventory} shown belongs */
	protected final IAnimate element;

	/** The font with which to draw items */
	public final BitmapFont font;

	/** An item thats book a cell, but isnt't displayed */
	/*
	 * We only support one phantom at a time. It would be too complex otherwise.
	 */
	private /* @Nullable */ Item phantom;

	private /* @Nullable */EnumMap<RunicKind, Integer> runicsPopup;

	/**
	 * The phantom's position, computed during {@link #draw(Batch, float, boolean)}.
	 * It is in terms of {@code columns[x][y]}.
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

	/** Spell at index {@code i} should be bound to shortcut <b>i+1</b> */
	private /* @Nullable */ Spell[] spellBindings;

	private final Map<Spell, Float> spellToY = new HashMap<Spell, Float>();
	protected final Texture texture;

	private final /* Nullable */ Color equippedColor;

	private static final IMarkup<Color> MARKUP = new GDXMarkup();

	/**
	 * @param game
	 * @param element
	 *            The element whose inventory should be displayed.
	 */
	public PermanentInventoryPanel(GDXGame<?> game, IAnimate element) {
		this.game = game;

		final SizeManager szm = game.getSizeManager();

		this.cellsWidth = szm.inventoryHorizontalCells;
		this.pixelsWidth = szm.inventoryPixelsWidth;

		this.cellsHeight = szm.inventoryVerticalCells;
		this.pixelsHeight = szm.inventoryPixelsHeight;

		setSize(pixelsWidth, pixelsHeight);

		this.font = game.getPanelBuilder().serifFontForCellSize(szm.cellPixelsWidth);

		this.element = element;
		this.equippedColor = null;
		this.texture = GDXUtils.createTexture(null);

		this.showTitle = 1 < this.cellsHeight;
		this.columns = new ArrayList<List<ToDraw>>(cellsWidth);
		for (int i = 0; i < cellsWidth; i++)
			this.columns.add(new ArrayList<ToDraw>());

		game.getMenusManager().rootPanelIsTemporaryInventory = Boolean.FALSE;

		font.getData().markupEnabled |= true;

		addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final SizeManager curSzm = PermanentInventoryPanel.this.game.getSizeManager();
				final int column = MathUtils.floor(x / curSzm.cellPixelsWidth);
				if (columns.size() <= column) {
					Global.log(Tags.INVENTORY, "Seeing a too large column index: " + column, true);
					return;
				}
				if (column < 0) {
					Global.errLog(Tags.INVENTORY, "Seeing a negative column index: " + column);
					assert false;
					return;
				}
				int itemIndex = (cellsHeight - (MathUtils.floor(y / curSzm.cellPixelsHeight))) - 1;
				if (itemIndex < 0) {
					if (Global.DEBUG)
						Global.log(Tags.INVENTORY, "Seeing a negative item index: " + itemIndex, true);
					return;
				}
				if (showTitle) {
					if (itemIndex == 0) {
						/* The title has been selected: toggle the inventory */
						final MenusManager<?> mm = PermanentInventoryPanel.this.game.getMenusManager();
						mm.toggleMenu(ToggableMenu.INVENTORY);
						return;
					}
					itemIndex--;
				}

				if (Global.DEBUG)
					Global.log(Tags.INVENTORY, "Coordinate in inventory: " + column + "," + itemIndex, false);

				final int columnHeight = getColumnHeight(false);
				if (itemIndex < columnHeight)
					PermanentInventoryPanel.this.clicked(column, itemIndex);
				else {
					/* A lower index, i.e. on a spell */
					final int excess = itemIndex - columnHeight;
					PermanentInventoryPanel.this.clickedSpell(excess);
				}
			}
		});
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		draw(batch, parentAlpha, false);

		doRunicsPopup();

		final Array<Action> actions = getActions();
		if (actions != null) {
			final int nba = actions.size;
			for (int i = 0; i < nba; i++) {
				final Action action = actions.get(i);
				if (action != null && action instanceof PipAction) {
					final PipAction sca = (PipAction) action;
					if (sca.drawAtDrawOrAtAct())
						sca.draw(batch);
				}
			}
		}
	}

	/**
	 * @param item
	 * @return The position of {@code item}, w.r.t. to {@code this}'s position.
	 */
	public /* @Nullable */ Vector2 getGdxPosition(Item item) {
		final int xbound = columns.size();
		for (int x = 0; x < xbound; x++) {
			final List<ToDraw> column = columns.get(x);
			final int ybound = column.size();
			for (int y = 0; y < ybound; y++) {
				final ToDraw td = column.get(y);
				/* Equality should work (see caller to Game#flyFromInventory) */
				if (td.itemMatches(item)) {
					final SizeManager szm = game.getSizeManager();
					final float resx = x * szm.cellPixelsWidth;
					float resy = getHeight();
					if (showsTitle())
						resy -= szm.cellPixelsHeight;
					resy -= (szm.cellPixelsHeight * y);
					return new Vector2(resx, resy);
				}
			}
		}
		return null;
	}

	/**
	 * @param i
	 *            An index in [1, 9].
	 * @return The spell bound, or null if none.
	 */
	public /* @Nullable */ Spell getSpellBoundBy(int i) {
		if (i < 1 || spellBindings == null || spellBindings.length < i)
			return null;
		else
			return spellBindings[i - 1];
	}

	public /* @Nullable */ String getSpellBinding(Spell spell) {
		if (spellBindings == null)
			return null;
		else {
			for (int i = 0; i < spellBindings.length; i++) {
				if (spellBindings[i] == spell)
					return "F" + (i + 1);
			}
			return null;
		}
	}

	/**
	 * @param batch
	 *            Can be null if {@code dry} holds.
	 */
	private void draw(/* @Nullable */ Batch batch, @SuppressWarnings("unused") float parentAlpha, boolean dry) {
		if (cellsWidth == 0)
			return;

		final Item psave = phantom;

		if (showTitle && !dry) {
			/* Display title */
			final String title = showTitleBinding(game.getGlobal().messages.inventory());
			UIUtil.drawPossiblyElipsedText(batch, font, title, game.getColorCenter().getWhite(), Align.center,
					pixelsWidth, getX(), getY() + pixelsHeight);
		}

		clearColumns();

		int y = 0;

		if (cellsWidth == 1) {
			/* Display everything on one column */
			addEquippedToColumn(y);
			/* (ITEMKIND-EXTEND) */
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.RING);
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			addToColumn(y, ItemKind.SPELL);
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
			addToColumn(y, ItemKind.MISC);
		} else if (cellsWidth == 2) {
			/*
			 * column #1: equipped stuff, then weapons, then armors, then shield, then rings
			 */
			/* column #2: blank spells, runics, potions, bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.RING);
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.SPELL);
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
			addToColumn(y, ItemKind.MISC);
		} else if (cellsWidth == 3) {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells, runics, potions, bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.RING);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.SPELL);
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			addToColumn(y, ItemKind.BOMB);
			addToColumn(y, ItemKind.MISC);
		} else if (cellsWidth == 4) {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells, runics, potions */
			/* column #4: bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.RING);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.SPELL);
			addToColumn(y, ItemKind.RUNIC);
			addToColumn(y, ItemKind.POTION);
			y++;
			addToColumn(y, ItemKind.BOMB);
			addToColumn(y, ItemKind.MISC);
		} else {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells and runics */
			/* column #4: potions */
			/* column #5: bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(0);
			addToColumn(y, ItemKind.WEAPON);
			addToColumn(y, ItemKind.RING);
			y++;
			addToColumn(y, ItemKind.ARMOR);
			addToColumn(y, ItemKind.SHIELD);
			y++;
			addToColumn(y, ItemKind.SPELL);
			addToColumn(y, ItemKind.RUNIC);
			y++;
			addToColumn(y, ItemKind.POTION);
			y++;
			addToColumn(y, ItemKind.BOMB);
			addToColumn(y, ItemKind.MISC);
		}

		for (int i = 0; i < y + 1; i++)
			pdraw(batch, i, dry);

		if (!dry)
			drawSpells(batch);

		/*
		 * It is important not to free #columns now, because it is used by listeners to
		 * know the panel's state.
		 */

		phantom = psave;
	}

	private void drawSpells(Batch batch) {
		spellToY.clear();
		final IInventory inventory = element.getInventory();
		final int nbs = inventory.getNbNonBlankSpells();
		if (nbs == 0) {
			/* Nothing to do */
			return;
		}
		final List<Spell> spells = inventory.getSpells();
		final int maxSpellsShown = getMaxSpellsShown();
		int nbSpellsShown = Math.min(nbs, maxSpellsShown);
		final boolean lastIsDot = maxSpellsShown < nbs;

		final SizeManager szm = game.getSizeManager();
		float y = getY() + (nbSpellsShown * szm.cellPixelsHeight) - font.getData().descent;
		int si = 0;
		int j = 0;
		clearSpellBindings();
		while (j < nbSpellsShown) {
			Spell spell = null;
			/* Find spell to draw */
			final int nb = spells == null ? 0 : spells.size();
			for (int i = si; i < nb; i++) {
				spell = spells.get(i);
				if (spell != null && !spell.isBlank()) {
					/* For next time */
					si = i + 1;
					break;
				}
			}
			if (spell == null || spell.isBlank()) {
				assert false;
				si++;
				j++;
				continue;
			}
			if (lastIsDot && j == maxSpellsShown - 1)
				/* The last one */
				font.draw(batch, "…", getX(), y);
			else {
				setSpellBinding(j, spell);
				final boolean showLevel = SpellKind.differingLevel(spells, spell.getSpellKind(),
						spell.getEffectiveLevel()) && 0 < spell.getDisplayedLevel();
				drawSpell(batch, y, spell, j, showLevel);
				spellToY.put(spell, Float.valueOf(y));
			}
			y -= szm.cellPixelsHeight;
			j++;
		}
	}

	private IColoredString<Color> buf;

	private void drawSpell(Batch batch, float y, Spell spell, int spellIdx, boolean showLevel) {
		assert !spell.isBlank();
		final SpellKind sk = spell.getSpellKind();
		assert sk != null;
		final Color color;
		final HColorCenter<Color> hcc = game.getColorCenter();
		final String name = game.getGlobal().messages.presentSpellKind(sk);
		if (buf == null)
			buf = IColoredString.Impl.create();
		else
			buf.clear();
		/* F1...F9 bindings or not. Starts at F1, hence the + 1 below. */
		final boolean isKeyboardAvail = game.getPlatformHandler().getPlatform().isKeyboardAvailable();
		final String spellIdxString = String.valueOf(spellIdx + 1);
		if (spell.isReady()) {
			color = hcc.getWhite();
			/* Show shortcut */
			if (isKeyboardAvail) {
				buf.append("F" + spellIdxString, hcc.getShortcutColor());
				buf.append(" ", null);
			}
			buf.append(name, null);
		} else {
			final String toShow = isKeyboardAvail ? ("F" + spellIdxString + " " + name) : name;
			appendCooldowningSpell(hcc, buf, spell, toShow);
			color = hcc.getDisabledButtonColor();
		}
		if (showLevel) {
			assert 0 < spell.getDisplayedLevel();
			buf.append(" +" + spell.getDisplayedLevel());
		}
		assert buf != null;
		final String text = buf.presentWithMarkup(MARKUP);
		UIUtil.drawPossiblyElipsedText(batch, font, text, color, Align.left, getWidth(), getX(), y);
	}

	private void clearSpellBindings() {
		if (spellBindings != null) {
			for (int i = 0; i < spellBindings.length; i++) {
				spellBindings[i] = null;
			}
		}
	}

	/**
	 * @param i
	 *            x if spell must be bound by x + 1 (recall that bindings start at
	 *            1).
	 * @param spell
	 */
	private void setSpellBinding(int i, Spell spell) {
		final int reqLen = i + 1;
		if (spellBindings == null)
			spellBindings = new Spell[reqLen];
		if (spellBindings.length < reqLen) {
			/* Enlarge it */
			final Spell[] save = spellBindings;
			spellBindings = new Spell[reqLen];
			for (int j = 0; j < save.length; j++)
				spellBindings[j] = save[j];
		}
		assert i < spellBindings.length;
		spellBindings[i] = spell;
	}

	/**
	 * @param spell
	 *            A non-blank spell.
	 */
	public static void appendCooldowningSpell(HColorCenter<Color> hcc, IColoredString<Color> acc, Spell spell,
			String toShow) {
		if (spell.isBlank()) {
			assert false;
			return;
		}
		final int availableChars = toShow.length();
		final int cooldown = spell.getActualCooldown();
		final int formalCooldown = spell.getFormalCooldown();
		final float ratio = ((float) cooldown) / ((float) formalCooldown);
		assert ratio <= 1;
		final int greyChars = MathUtils.floor(availableChars * ratio);
		final Color grey = hcc.getDisabledButtonColor();
		acc.append(toShow.charAt(0), grey);
		final int whiteBound = greyChars + (greyChars < availableChars - 1 ? 1 : 0);
		acc.append(toShow.substring(1, whiteBound), grey);
		final int tsl = toShow.length();
		if (whiteBound < tsl)
			/* Show rest in white */
			acc.append(toShow.substring(whiteBound, tsl), hcc.getWhite());
	}

	/**
	 * @param item
	 * @return The phantom's position, in terms of {@code columns[x][y]}; if found.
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

	public void addRunicPopDown(RunicKind rk) {
		final EnumMap<RunicKind, Integer> map = new EnumMap<RunicKind, Integer>(RunicKind.class);
		map.put(rk, Integer.valueOf(-1));
		doRunicsPopup0(map);
	}

	public void queueRunicPopupAnimation(EnumMap<RunicKind, Integer> map) {
		this.runicsPopup = map;
	}

	@Override
	public void addSpellCooldownEndAnimation(Spell spell) {
		final Float y = spellToY.get(spell);
		if (y == null)
			return;
		IColor color = spell.getSpellKind().getIColor(SpellColorClient.COOLDOWN_END_ANIMATION);
		if (color == null) {
			assert false;
			color = Colors.WHITE;
		}
		final HColorCenter<Color> hcc = game.getColorCenter();
		final float lineHeight = font.getLineHeight();
		addAction(new SpellCoolupAction(hcc.get(color), getX(), y.floatValue() - lineHeight, getWidth(), lineHeight));
	}

	public boolean isActing() {
		final Array<Action> actions = getActions();
		return actions != null && 0 < actions.size;
	}

	public boolean showsTitle() {
		return showTitle;
	}

	public void invalidateColoredText() {
		typesetTitle = null;
	}

	public void dispose() {
		Disposables.safeDispose(texture);
	}

	/** Callback done when {@code columns[x][y]} has been selected. */
	protected void clicked(int x, int y) {
		if (x < 0) {
			assert false;
			return;
		}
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

		final MenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();

		mm.openItemActionPanel(game.getPlayerService().getPlayers(false).get(0), selected.item, false);
	}

	/**
	 * Callback done when the y-th spell has been selected. 0 means that the highest
	 * spell (display wise) has been selected.
	 */
	protected void clickedSpell(int y) {
		if (y < 0) {
			Global.errLog(Tags.INPUT, "Invalid spell index in " + getClass().getSimpleName() + ": " + y);
			return;
		}
		GameInputProcessor.handleSpellSelection(game, getSpellBoundBy(y + 1));
	}

	/**
	 * This method doesn't add equipped items.
	 * 
	 * @return Whether the column can still accept something.
	 */
	private boolean addToColumn(int idx, ItemKind kind) {
		final IInventory inventory = element.getInventory();
		switch (kind) {
		case ARMOR:
		case MISC:
		case SHIELD:
		case WEAPON:
		case SPELL:
		case RING: {
			final List<? extends Item> items = inventory.getItemsOfKind(NonStackableItem.of(kind));
			final int nb = items.size();
			for (int i = 0; i < nb; i++) {
				final Item item = items.get(i);
				if (item == null) {
					assert false;
					continue;
				}
				if (kind == ItemKind.SPELL) {
					final Spell spell = (Spell) item;
					if (!spell.isBlank())
						continue;
				}
				if (!inventory.isEquipped(item)) {
					if (!addToColumn(idx, item, false))
						return false;
				}
			}
			return true;
		}
		case BOMB: {
			final EnumMultiset<BombKind> bombs = inventory.getBombs();
			if (bombs == null)
				return true;
			for (BombKind k : BombKind.values()) {
				final int nb = bombs.count(k);
				if (nb <= 0)
					continue;
				for (int i = 0; i < nb; i++) {
					/* Must match ToDraw::itemMatches */
					if (!addToColumn(idx, Bombs.getReadOnly(k), false))
						return false;
				}
			}
			return true;
		}
		case POTION: {
			final EnumMultiset<Potion> potions = inventory.getPotions();
			if (potions == null)
				return true;
			for (Potion k : Potion.values()) {
				final int nb = potions.count(k);
				if (nb <= 0)
					continue;
				for (int i = 0; i < nb; i++) {
					/* Must match ToDraw::itemMatches */
					if (!addToColumn(idx, k, false))
						return false;
				}
			}
			return true;
		}
		case RUNIC: {
			final EnumMultiset<RunicKind> runics = inventory.getRunics();
			if (runics == null)
				return true;
			for (RunicKind k : RunicKind.values()) {
				final int nb = runics.count(k);
				if (nb <= 0)
					continue;
				for (int i = 0; i < nb; i++) {
					/* Must match ToDraw::itemMatches */
					if (!addToColumn(idx, IRunic.Util.getReadOnlyLevel1(k), false))
						return false;
				}
			}
			return true;
		}
		}
		throw Utils.newUnmatchedISE(kind);

	}

	/**
	 * @return Whether the column can still accept something, if something was put.
	 */
	private boolean addEquippedToColumn(int idx) {
		final IInventory inventory = element.getInventory();
		if (!addToColumn(idx, inventory.getFirstHand(), true))
			return false;
		if (!addToColumn(idx, inventory.getSecondHand(), true))
			return false;
		if (!addToColumn(idx, inventory.getWornArmor(), true))
			return false;
		// FIXME CH This is burning allocation-wise
		final List<Ring> wornRings = inventory.getWornRings();
		if (wornRings != null) {
			final int sz = wornRings.size();
			for (int i = 0; i < sz; i++) {
				final Ring wornRing = wornRings.get(i);
				if (wornRing != null) {
					if (!addToColumn(idx, wornRing, true))
						return false;
				}
			}
		}
		return true;
	}

	/**
	 * @param i
	 * @param equipped
	 *            Whether {@code i} is equipped.
	 * @return Whether the column can still accept something, if something was put.
	 */
	private boolean addToColumn(int idx, /* @Nullable */ Item i, boolean equipped) {
		if (i == null)
			return true;
		else {
			final ToDraw td = pool.obtain();
			td.item = i;
			td.equipped = Boolean.valueOf(equipped);
			final List<ToDraw> column = columns.get(idx);
			column.add(td);
			return column.size() < getColumnHeight(false);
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
		float y = getY() + (pixelsHeight - szm.cellPixelsHeight);
		final float x = getX() + (index * szm.cellPixelsWidth);
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (int i = 0; i < nbi; i++) {
			final ToDraw toDraw = column.get(i);
			if (toDraw == null) {
				Global.log(Tags.INVENTORY,
						"Seeing a null " + ToDraw.class.getSimpleName() + " instance: " + toDraw + ", skipping it.",
						true);
				continue;
			}
			if (toDraw.item == null || toDraw.equipped == null) {
				Global.log(Tags.INVENTORY,
						"Seeing a badly formed " + ToDraw.class.getSimpleName() + " instance, skipping it.", true);
				continue;
			}
			if (isPhantom(toDraw.item)) {
				/* Will be restored by caller before returning from draw */
				phantom = null;
				phantomPosition = Coord.get(index, i);
			} else {
				if (!dry) {
					final Color color = Boolean.TRUE.equals(toDraw.equipped) && equippedColor != null ? equippedColor
							: hcc.getFGColor(toDraw.item);
					final String string = colorize(String.valueOf(toDraw.item.toDraw()), color);
					font.draw(batch, string, x, y);
				}
			}
			y -= szm.cellPixelsHeight;
			// Useless, the call in clearColumn suffices
			// pool.free(toDraw);
		}
	}

	private int getColumnHeight(boolean ignoreSpells) {
		int result = cellsHeight;
		if (showTitle)
			result--;
		if (!ignoreSpells) {
			final IInventory inventory = element.getInventory();
			final int nbs = inventory == null ? 0 : inventory.getNbNonBlankSpells();
			if (0 < nbs)
				result -= Math.min(getMaxSpellsShown(), nbs);
		}
		return Math.max(0, result);
	}

	private int getMaxSpellsShown() {
		return getColumnHeight(true) / 3;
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

	private String typesetTitle = null;

	private String showTitleBinding(String title) {
		if (typesetTitle == null) {
			/* Need to compute it */

			final int idx = firstIndexOf(title, 'I');
			if (idx < 0) {
				typesetTitle = title;
			} else {
				final char c = title.charAt(idx);
				assert c == 'i' || c == 'I';
				/* Can show binding to 'i' */
				final IColoredString<Color> ics = IColoredString.Impl.create();
				if (0 < idx)
					ics.append(title.substring(0, idx), null);
				final HColorCenter<Color> hcc = game.getColorCenter();
				ics.append(c, hcc.filter(hcc.getShortcutColor()));
				if (idx != title.length() - 1)
					/* Not the last one */
					ics.append(title.substring(idx + 1), null);
				typesetTitle = ics.presentWithMarkup(MARKUP);
			}
			assert typesetTitle != null;
		}
		return typesetTitle;
	}

	private static int firstIndexOf(String s, char high) {
		final int idx = s.indexOf(high);
		return 0 <= idx ? idx : s.indexOf(Character.toLowerCase(high));
	}

	private void doRunicsPopup() {
		if (runicsPopup == null)
			return;

		try {
			doRunicsPopup0(runicsPopup);
		} finally {
			runicsPopup = null;
		}
	}

	private void doRunicsPopup0(EnumMap<RunicKind, Integer> map) {
		final Set<RunicKind> popupDomain = map.keySet();

		final SizeManager szm = game.getSizeManager();
		final BitmapFontData data = font.getData();
		final float xpos = getX() + (szm.cellPixelsWidth / 2);
		final float ypos = getY() + getHeight() - (szm.cellPixelsHeight * (showsTitle() ? 2 : 1));

		List<float[]> growingTodos = null;
		List<float[]> shrinkingTodos = null;

		final int xbound = columns.size();
		for (int x = 0; x < xbound; ++x) {
			final List<ToDraw> column = columns.get(x);
			if (column == null)
				continue;
			final int ybound = column.size();
			for (int y = 0; y < ybound; y++) {
				final ToDraw td = column.get(y);
				if (td == null || /* should not happen */ td.item == null)
					continue;
				if (td.item.getItemKind() == ItemKind.RUNIC) {
					final IRunic available = ((IRunic) td.item);
					final int availLevel = available.getLevel();
					if (availLevel < 0)
						continue;
					final RunicKind availableRK = available.getRunicKind();
					if (!popupDomain.contains(availableRK))
						continue;
					final Integer toConsume = map.get(availableRK);
					if (toConsume == null || toConsume.intValue() == 0)
						continue;
					final List<float[]> target;
					final int toConsumeInt = toConsume.intValue();
					final boolean growing = 0 < toConsumeInt;
					if (growing) {
						if (growingTodos == null)
							growingTodos = new ArrayList<float[]>();
						target = growingTodos;
					} else {
						if (shrinkingTodos == null)
							shrinkingTodos = new ArrayList<float[]>();
						target = shrinkingTodos;
					}
					final float curx = xpos + (x * szm.cellPixelsWidth) - (data.getGlyph(td.item.toDraw()).width / 2);
					final float cury = ypos - (y * szm.cellPixelsHeight);
					final float[] pos = { curx, cury };
					target.add(pos);
					if (toConsumeInt == 1 || toConsumeInt == -1)
						/* Done with popups for this runic */
						map.remove(availableRK);
					else {
						/* Still some popups for this runic */
						map.put(availableRK, Integer.valueOf(toConsumeInt + (growing ? -1 : 1)));
					}
				}
			}
		}

		addRunicsPopUpOrDownActions(growingTodos, true);
		addRunicsPopUpOrDownActions(shrinkingTodos, false);
	}

	private void addRunicsPopUpOrDownActions(List<float[]> todos, boolean up) {
		if (todos == null)
			return;
		final int sz = todos.size();
		if (0 < sz) {
			final SizeManager szm = game.getSizeManager();
			final HColorCenter<Color> hcc = game.getColorCenter();
			final float[][] positions = new float[sz][];
			for (int i = 0; i < sz; i++)
				positions[i] = todos.get(i);
			addAction(new PopUpOrDownAction(szm, hcc.getActionPanelBorderColor(), positions, up));
		}
	}

	static String colorize(String text, Color color) {
		return MARKUP.getMarkup(color) + text + MARKUP.closeMarkup();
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

	/**
	 * @author smelC
	 */
	protected abstract class PipAction extends TemporalAction {

		protected final ShapeRenderer renderer;
		protected final Color baseColor;
		protected final Color whiterColor;

		protected PipAction(Color color) {
			super(0.7f);
			this.renderer = new ShapeRenderer();
			this.baseColor = color.cpy();
			this.whiterColor = this.baseColor.cpy().mul(2f);
		}

		protected abstract void draw(Batch batch);

		protected abstract boolean drawAtDrawOrAtAct();

		@Override
		protected void end() {
			Disposables.safeDisposeRenderer(renderer);
			PermanentInventoryPanel.this.removeAction(this);
		}

	}

	/**
	 * @author smelC
	 */
	private final class PopUpOrDownAction extends PipAction {

		/** x,y positions of popups */
		private final float[][] positions;

		private final float initialSize;
		private final float targetSize;

		private float percent;

		protected PopUpOrDownAction(SizeManager szm, Color color, float[][] positions, boolean grow) {
			/* Duration, in seconds */
			super(color);
			this.positions = positions;

			final float small = szm.cellPixelsWidth * 0.8f;
			final float big = small * 2f;

			this.initialSize = grow ? small : big;
			this.targetSize = grow ? big : small;
		}

		@Override
		protected void update(float p) {
			this.percent = p;

			/*
			 * Hence drawing is done during act(), as this method is called during act().
			 */
			draw(null);
		}

		@Override
		protected boolean drawAtDrawOrAtAct() {
			/* Drawing is done during act() */
			return false;
		}

		@Override
		protected void draw(/* @Nullable */ Batch batch) {
			baseColor.a = percent;

			renderer.begin(ShapeType.Line);

			final float sizeDiff = targetSize - initialSize;
			final float currentSize = initialSize + (sizeDiff * percent);

			draw0(baseColor, currentSize);
			draw0(whiterColor, currentSize + 1);

			renderer.end();
		}

		private void draw0(Color color, float size) {
			renderer.setColor(color);

			for (int i = 0; i < positions.length; i++) {
				final float[] position = positions[i];
				renderer.circle(position[0], position[1], size);
			}
		}

	}

	/**
	 * @author smelC
	 */
	private final class SpellCoolupAction extends PipAction {

		/*
		 * When the animation ends, the rectangle width is initialWidth * 1.5 and its
		 * height is initialHeight * 2.
		 */

		private final float x;
		private final float y;
		private final float initialWidth;
		private final float initialHeight;
		private float percent;

		protected SpellCoolupAction(Color color, float x, float y, float initialWidth, float initialHeight) {
			super(color);
			this.x = x;
			this.y = y;
			this.initialWidth = initialWidth;
			this.initialHeight = initialHeight;
		}

		@Override
		protected void update(float p) {
			this.percent = p;
		}

		@Override
		protected boolean drawAtDrawOrAtAct() {
			/* Drawing is done during draw(SpriteBatch) */
			return true;
		}

		@Override
		protected void draw(Batch batch) {
			final float extraWidth = (initialWidth * percent) / 2;
			final float width = initialWidth + extraWidth;
			final float extraHeight = initialHeight * percent;
			final float height = initialHeight + extraHeight;
			final float xNow = Math.max(1, x - (extraWidth / 2));
			final float yNow = Math.max(1, y - (extraHeight / 2));
			GDXUtils.drawRectangleFrame(batch, texture, baseColor, xNow, yNow, width, height);
			GDXUtils.drawRectangleFrame(batch, texture, whiterColor, xNow - 1, yNow - 1, width + 2, height + 2);
		}
	}

}
