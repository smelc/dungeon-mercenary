package com.hgames.gdx.closed.panel.inventory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.IInventory.Equipped;
import com.hgames.core.item.inventory.IInventory.NonStackableItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.input.GameInputProcessor;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class PermanentInventoryPanel extends AbstractInventoryPanel {

	protected final GDXGame<?> game;

	/** The height of this panel, in terms of cells */
	protected final int cellsHeight;

	/** The width of this panel, in terms of cells */
	protected final int cellsWidth;

	/** The height of this panel, in pixel */
	protected final int pixelsHeight;

	/** The width of this panel, in pixel */
	protected final int pixelsWidth;

	protected final TextureRegion pixmap;

	private IColoredString<Color> buf;

	/**
	 * The columns that are displayed. This list has a fixed size of
	 * {@link #cellsWidth}, but the size of inner lists can vary.
	 */
	private final List<List<AbstractInventoryPanel.ToDraw>> columns;

	private final /* Nullable */ Color equippedColor;

	/**
	 * The phantom's position, computed during {@link #draw(Batch, float, boolean)}.
	 * It is in terms of {@code columns[x][y]}.
	 */
	private /* @Nullable */ Coord phantomPosition;

	private /* @Nullable */EnumMap<RunicKind, Integer> runicsPopup;
	private final boolean showTitle;

	/** Spell at index {@code i} should be bound to shortcut <b>i+1</b> */
	private /* @Nullable */ Spell[] spellBindings;

	private final Map<Spell, Float> spellToY = new HashMap<Spell, Float>();

	private String typesetTitle = null;

	/**
	 * @param game
	 * @param element
	 *            The element whose inventory should be displayed.
	 */
	public PermanentInventoryPanel(GDXGame<?> game, IAnimate element) {
		super(new GameInventoryPanelCaller(game), element);

		this.game = game;

		if (!game.isBackendAsciiOrPixels())
			Global.errLog(Tags.RENDER, getClass().getSimpleName() + " doesn't honor the pixels backend");

		final SizeManager szm = game.getSizeManager();

		this.cellsWidth = szm.inventoryHorizontalCells;
		this.pixelsWidth = szm.inventoryPixelsWidth;

		this.cellsHeight = szm.inventoryVerticalCells;
		this.pixelsHeight = szm.inventoryPixelsHeight;

		setSize(pixelsWidth, pixelsHeight);

		this.equippedColor = null;
		this.pixmap = game.gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP);

		this.showTitle = 1 < this.cellsHeight;
		this.columns = new ArrayList<List<AbstractInventoryPanel.ToDraw>>(cellsWidth);
		for (int i = 0; i < cellsWidth; i++)
			this.columns.add(new ArrayList<AbstractInventoryPanel.ToDraw>());

		game.getMenusManager().rootPanelIsTemporaryInventory = Boolean.FALSE;

		itemFont.getData().markupEnabled |= true;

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
						final GameMenusManager<?> mm = PermanentInventoryPanel.this.game.getMenusManager();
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
	public void addRunicPopDown(RunicKind rk) {
		final EnumMap<RunicKind, Integer> map = new EnumMap<RunicKind, Integer>(RunicKind.class);
		map.put(rk, Integer.valueOf(-1));
		doRunicsPopup0(map);
	}

	@Override
	public void addRunicPopupAnimation(EnumMap<RunicKind, Integer> map) {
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
		final float lineHeight = itemFont.getLineHeight();
		addAction(new SpellCoolupAction(hcc.get(color), getX(), y.floatValue() - lineHeight, getWidth(), lineHeight));
	}

	@Override
	public void dispose() {
		/* Nothing to do */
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

	@Override
	public float getGdxPosition(Item item, boolean xOrY) {
		final int xbound = columns.size();
		for (int x = 0; x < xbound; x++) {
			final List<AbstractInventoryPanel.ToDraw> column = columns.get(x);
			final int ybound = column.size();
			for (int y = 0; y < ybound; y++) {
				final AbstractInventoryPanel.ToDraw td = column.get(y);
				/* Equality should work (see caller to Game#flyFromInventory) */
				if (td.itemMatches(item)) {
					final SizeManager szm = game.getSizeManager();
					final float resx = x * szm.cellPixelsWidth;
					float resy = getHeight();
					if (showsTitle())
						resy -= szm.cellPixelsHeight;
					resy -= (szm.cellPixelsHeight * y);
					return xOrY ? resx : resy;
				}
			}
		}
		return -1f;
	}

	@Override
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
	 * @param i
	 *            An index in [1, 9].
	 * @return The spell bound, or null if none.
	 */
	@Override
	public /* @Nullable */ Spell getSpellBoundBy(int i) {
		if (i < 1 || spellBindings == null || spellBindings.length < i)
			return null;
		else
			return spellBindings[i - 1];
	}

	@Override
	public final Actor getTopLevelActor() {
		return this;
	}

	@Override
	public void invalidateColoredText() {
		typesetTitle = null;
	}

	@Override
	public boolean isActing() {
		final Array<Action> actions = getActions();
		return actions != null && 0 < actions.size;
	}

	@Override
	public boolean setPhantom(Item item, /* @Nullable */ Vector2 vec2, boolean flyToInventoryOrFlyFrom) {
		phantom = item;
		if (item == null)
			return false;
		draw(null, 1, true);
		if (vec2 != null && phantomPosition != null) {
			final SizeManager szm = game.getSizeManager();
			vec2.x = phantomPosition.x * szm.cellPixelsWidth;
			vec2.y = phantomPosition.y + getHeight()
					- ((phantomPosition.y + 1 + (showsTitle() ? 1 : 0)) * szm.cellPixelsHeight)
					+ (itemFont.getDescent() / 2);
		}
		return true;
	}

	@Override
	public boolean setsPositionItself() {
		return false;
	}

	@Override
	public boolean showsTitle() {
		return showTitle;
	}

	/**
	 * @param i
	 * @param equipped
	 *            Whether {@code i} is equipped.
	 * @return Whether the column can still accept something, if something was put.
	 */
	protected boolean addItem(int idx, /* @Nullable */ Item i) {
		if (i == null)
			return true;
		else {
			final AbstractInventoryPanel.ToDraw td = pool.obtain();
			td.item = i;
			td.equipped = animate.getInventory().isEquippedStatus(i);
			td.count = 1;
			final List<AbstractInventoryPanel.ToDraw> column = columns.get(idx);
			column.add(td);
			return column.size() < getColumnHeight(false);
		}
	}

	/**
	 * This method doesn't add equipped items.
	 * 
	 * @param idx
	 *            Some index. In {@link PermanentInventoryPanel} it's the index of
	 *            the column.
	 * @return Whether the column can still accept something.
	 */
	protected boolean addItem(int idx, ItemKind kind) {
		final IInventory inventory = animate.getInventory();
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
					if (!addItem(idx, item))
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
					if (!addItem(idx, Bombs.getReadOnly(k)))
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
					if (!addItem(idx, k))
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
					if (!addItem(idx, IRunic.Util.getReadOnlyLevel1(k)))
						return false;
				}
			}
			return true;
		}
		}
		throw Utils.newUnmatchedISE(kind);
	}

	/** Callback done when {@code columns[x][y]} has been selected. */
	protected void clicked(int x, int y) {
		if (x < 0) {
			assert false;
			return;
		}
		assert x < columns.size();
		final List<AbstractInventoryPanel.ToDraw> column = columns.get(x);
		if (column.size() <= y)
			/* Nothing there */
			return;
		final AbstractInventoryPanel.ToDraw selected = column.get(y);
		if (selected == null)
			return;
		if (selected.item == null) {
			Global.log(Tags.INVENTORY, "Seeing a badly formed " + AbstractInventoryPanel.ToDraw.class.getSimpleName()
					+ " instance: " + selected + ", skipping it.", true);
		}
		if (Global.DEBUG)
			Global.log(Tags.INVENTORY, "Selected: " + selected.toString(), false);

		clickedItem(selected.item);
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
	 * @return Whether the column can still accept something, if something was put.
	 */
	private boolean addEquippedToColumn(int idx) {
		final IInventory inventory = animate.getInventory();
		if (!addItem(idx, inventory.getFirstHand()))
			return false;
		if (!addItem(idx, inventory.getSecondHand()))
			return false;
		if (!addItem(idx, inventory.getWornArmor()))
			return false;
		// FIXME CH This is burning allocation-wise
		final List<Ring> wornRings = inventory.getWornRings();
		if (wornRings != null) {
			final int sz = wornRings.size();
			for (int i = 0; i < sz; i++) {
				final Ring wornRing = wornRings.get(i);
				if (wornRing != null) {
					if (!addItem(idx, wornRing))
						return false;
				}
			}
		}
		return true;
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

	private void clearColumns() {
		final int xbound = columns.size();
		for (int x = 0; x < xbound; x++) {
			final List<AbstractInventoryPanel.ToDraw> inner = columns.get(x);
			final int ybound = inner.size();
			for (int y = 0; y < ybound; y++) {
				final AbstractInventoryPanel.ToDraw td = inner.get(y);
				if (td != null) {
					pool.free(td);
				}
			}
			inner.clear();
		}
	}

	private void clearSpellBindings() {
		if (spellBindings != null) {
			for (int i = 0; i < spellBindings.length; i++) {
				spellBindings[i] = null;
			}
		}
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
		final BitmapFontData data = itemFont.getData();
		final float xpos = getX() + (szm.cellPixelsWidth / 2);
		final float ypos = getY() + getHeight() - (szm.cellPixelsHeight * (showsTitle() ? 2 : 1));

		List<float[]> growingTodos = null;
		List<float[]> shrinkingTodos = null;

		final int xbound = columns.size();
		for (int x = 0; x < xbound; ++x) {
			final List<AbstractInventoryPanel.ToDraw> column = columns.get(x);
			if (column == null)
				continue;
			final int ybound = column.size();
			for (int y = 0; y < ybound; y++) {
				final AbstractInventoryPanel.ToDraw td = column.get(y);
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

	/**
	 * @param batch
	 *            Can be null if {@code dry} holds.
	 */
	@SuppressWarnings("deprecation")
	private void draw(/* @Nullable */ Batch batch, @SuppressWarnings("unused") float parentAlpha, boolean dry) {
		if (cellsWidth == 0)
			return;

		final Item psave = phantom;

		if (showTitle && !dry) {
			/* Display title */
			final String title = showTitleBinding(game.getMessages().bundle_get("Inventory"));
			UIUtil.drawPossiblyElipsedText(batch, itemFont, title, game.getColorCenter().getWhite(), Align.center,
					pixelsWidth, getX(), getY() + pixelsHeight);
		}

		clearColumns();

		int y = 0;

		if (cellsWidth == 1) {
			/* Display everything on one column */
			addEquippedToColumn(y);
			/* (ITEMKIND-EXTEND) */
			for (ItemKind ik : BASE_DRAWING_ORDER)
				addItem(y, ik);
		} else if (cellsWidth == 2) {
			/*
			 * column #1: equipped stuff, then weapons, then armors, then shield, then rings
			 */
			/* column #2: blank spells, runics, potions, bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addItem(y, ItemKind.WEAPON);
			addItem(y, ItemKind.RING);
			addItem(y, ItemKind.ARMOR);
			addItem(y, ItemKind.SHIELD);
			y++;
			addItem(y, ItemKind.SPELL);
			addItem(y, ItemKind.RUNIC);
			addItem(y, ItemKind.POTION);
			addItem(y, ItemKind.BOMB);
			addItem(y, ItemKind.MISC);
		} else if (cellsWidth == 3) {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells, runics, potions, bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addItem(y, ItemKind.WEAPON);
			addItem(y, ItemKind.RING);
			y++;
			addItem(y, ItemKind.ARMOR);
			addItem(y, ItemKind.SHIELD);
			y++;
			addItem(y, ItemKind.SPELL);
			addItem(y, ItemKind.RUNIC);
			addItem(y, ItemKind.POTION);
			addItem(y, ItemKind.BOMB);
			addItem(y, ItemKind.MISC);
		} else if (cellsWidth == 4) {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells, runics, potions */
			/* column #4: bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(y);
			addItem(y, ItemKind.WEAPON);
			addItem(y, ItemKind.RING);
			y++;
			addItem(y, ItemKind.ARMOR);
			addItem(y, ItemKind.SHIELD);
			y++;
			addItem(y, ItemKind.SPELL);
			addItem(y, ItemKind.RUNIC);
			addItem(y, ItemKind.POTION);
			y++;
			addItem(y, ItemKind.BOMB);
			addItem(y, ItemKind.MISC);
		} else {
			/* column #1: equipped stuff, then weapons, then rings */
			/* column #2: armors, then shield */
			/* column #3: blank spells and runics */
			/* column #4: potions */
			/* column #5: bombs, misc */
			/* (ITEMKIND-EXTEND) */
			addEquippedToColumn(0);
			addItem(y, ItemKind.WEAPON);
			addItem(y, ItemKind.RING);
			y++;
			addItem(y, ItemKind.ARMOR);
			addItem(y, ItemKind.SHIELD);
			y++;
			addItem(y, ItemKind.SPELL);
			addItem(y, ItemKind.RUNIC);
			y++;
			addItem(y, ItemKind.POTION);
			y++;
			addItem(y, ItemKind.BOMB);
			addItem(y, ItemKind.MISC);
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

	private void drawSpell(Batch batch, float y, Spell spell, int spellIdx, boolean showLevel) {
		assert !spell.isBlank();
		final SpellKind sk = spell.getSpellKind();
		assert sk != null;
		final Color color;
		final HColorCenter<Color> hcc = game.getColorCenter();
		final String name = game.getMessages().presentSpellKind(sk);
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
		final IMarkup<Color> markup = game.gameScreen.getMarkup();
		final String text = buf.presentWithMarkup(markup);
		UIUtil.drawPossiblyElipsedText(batch, itemFont, text, color, Align.left, getWidth(), getX(), y);
	}

	private void drawSpells(Batch batch) {
		spellToY.clear();
		final IInventory inventory = animate.getInventory();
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
		float y = getY() + (nbSpellsShown * szm.cellPixelsHeight) - itemFont.getData().descent;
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
				itemFont.draw(batch, "…", getX(), y);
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

	private int getColumnHeight(boolean ignoreSpells) {
		int result = cellsHeight;
		if (showTitle)
			result--;
		if (!ignoreSpells) {
			final IInventory inventory = animate.getInventory();
			final int nbs = inventory == null ? 0 : inventory.getNbNonBlankSpells();
			if (0 < nbs)
				result -= Math.min(getMaxSpellsShown(), nbs);
		}
		return Math.max(0, result);
	}

	private int getMaxSpellsShown() {
		return getColumnHeight(true) / 3;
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
		final List<AbstractInventoryPanel.ToDraw> column = columns.get(index);
		final int nbi = column.size();
		final SizeManager szm = game.getSizeManager();
		float y = getY() + (pixelsHeight - szm.cellPixelsHeight);
		final float x = getX() + (index * szm.cellPixelsWidth);
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (int i = 0; i < nbi; i++) {
			final AbstractInventoryPanel.ToDraw toDraw = column.get(i);
			if (toDraw == null) {
				Global.log(Tags.INVENTORY, "Seeing a null " + AbstractInventoryPanel.ToDraw.class.getSimpleName()
						+ " instance: " + toDraw + ", skipping it.", true);
				continue;
			}
			if (toDraw.item == null || toDraw.equipped == null) {
				Global.log(Tags.INVENTORY, "Seeing a badly formed "
						+ AbstractInventoryPanel.ToDraw.class.getSimpleName() + " instance, skipping it.", true);
				continue;
			}
			if (isPhantom(toDraw.item)) {
				/* Will be restored by caller before returning from draw */
				phantom = null;
				phantomPosition = Coord.get(index, i);
			} else {
				if (!dry) {
					final Color color = toDraw.equipped != Equipped.UNEQUIPPED && equippedColor != null ? equippedColor
							: hcc.getFGColor(toDraw.item);
					final String string = colorize(String.valueOf(toDraw.item.toDraw()), color);
					itemFont.draw(batch, string, x, y);
				}
			}
			y -= szm.cellPixelsHeight;
			// Useless, the call in clearColumn suffices
			// pool.free(toDraw);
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
				typesetTitle = ics.presentWithMarkup(game.gameScreen.getMarkup());
			}
			assert typesetTitle != null;
		}
		return typesetTitle;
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

	private String colorize(String text, Color color) {
		final IMarkup<Color> markup = game.gameScreen.getMarkup();
		return markup.getMarkup(color) + text + markup.closeMarkup();
	}

	private static int firstIndexOf(String s, char high) {
		final int idx = s.indexOf(high);
		return 0 <= idx ? idx : s.indexOf(Character.toLowerCase(high));
	}

	/**
	 * @author smelC
	 */
	protected abstract class PipAction extends TemporalAction {

		protected final Color baseColor;
		protected final ShapeRenderer renderer;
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

		private final float initialSize;

		private float percent;
		/** x,y positions of popups */
		private final float[][] positions;

		private final float targetSize;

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
		protected void draw(/* @Nullable */ Batch batch) {
			baseColor.a = percent;

			renderer.begin(ShapeType.Line);

			final float sizeDiff = targetSize - initialSize;
			final float currentSize = initialSize + (sizeDiff * percent);

			draw0(baseColor, currentSize);
			draw0(whiterColor, currentSize + 1);

			renderer.end();
		}

		@Override
		protected boolean drawAtDrawOrAtAct() {
			/* Drawing is done during act() */
			return false;
		}

		@Override
		protected void update(float p) {
			this.percent = p;

			/*
			 * Hence drawing is done during act(), as this method is called during act().
			 */
			draw(null);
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

		private final float initialHeight;
		private final float initialWidth;
		private float percent;
		private final float x;
		private final float y;

		protected SpellCoolupAction(Color color, float x, float y, float initialWidth, float initialHeight) {
			super(color);
			this.x = x;
			this.y = y;
			this.initialWidth = initialWidth;
			this.initialHeight = initialHeight;
		}

		@Override
		protected void draw(Batch batch) {
			final float extraWidth = (initialWidth * percent) / 2;
			final float width = initialWidth + extraWidth;
			final float extraHeight = initialHeight * percent;
			final float height = initialHeight + extraHeight;
			final float xNow = Math.max(1, x - (extraWidth / 2));
			final float yNow = Math.max(1, y - (extraHeight / 2));
			GDXUtils.drawRectangleFrame(batch, pixmap, baseColor, xNow, yNow, width, height);
			GDXUtils.drawRectangleFrame(batch, pixmap, whiterColor, xNow - 1, yNow - 1, width + 2, height + 2);
		}

		@Override
		protected boolean drawAtDrawOrAtAct() {
			/* Drawing is done during draw(SpriteBatch) */
			return true;
		}

		@Override
		protected void update(float p) {
			this.percent = p;
		}
	}

}
