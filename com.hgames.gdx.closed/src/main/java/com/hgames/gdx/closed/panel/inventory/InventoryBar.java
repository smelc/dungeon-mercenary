package com.hgames.gdx.closed.panel.inventory;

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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.ColorAction;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.IInventory.NonStackableItem;
import com.hgames.core.item.inventory.IInventory.StackableItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.pixels.PixelsMapBackend;
import com.hgames.gdx.closed.backend.pixels.StandaloneTileActor;
import com.hgames.gdx.closed.panel.ConcreteTextPanel;
import com.hgames.gdx.closed.panel.InventoryBarWrapper;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 *
 */
public final class InventoryBar extends AbstractInventoryPanel implements InventoryBarWrapper {

	protected final Texture borders;
	/** Spells for which cooldown just finished */
	protected /* @Nullable */ Map<Spell, CoolupAction> coolups;

	protected boolean needScrollPane;
	protected int phantomPosition = -1;
	protected /* @Nullable */ List<PopAction> pops;

	protected final float scrollPaneWidth;
	/** Whether to show decorations on the left and right. */
	protected final boolean showDeco;

	/** The maximum number of items shown */
	protected final int slots;

	/** Font to draw the counts */
	protected final BitmapFont subscriptFont;

	protected final StandaloneTileMachine tileMachine;

	protected Actor topLevelActor;
	private final int xoffset = 2;

	private final int yoffset = 2;

	private static final boolean DEBUG = true;
	private static final float ANIM_DURATION = 1f;
	private static final int DECO_LEFT_SIZE = 2;
	private static final int DECO_RIGHT_SIZE = DECO_LEFT_SIZE;

	protected InventoryBar(GDXGame<?> game, IAnimate animate) {
		super(game, animate);

		if (game.isBackendAsciiOrPixels())
			Global.errLog(Tags.RENDER, getClass().getSimpleName() + " doesn't honor the ascii backend");

		this.borders = GDXUtils.createTexture(null);
		this.tileMachine = game.getPool().obtainSTM(); /* Freed in dispose() */
		this.topLevelActor = this; /* the default */

		final SizeManager szm = game.getSizeManager();

		int slts = (szm.horizontalCells / 3) * 2;
		this.subscriptFont = game.getPanelBuilder().getAsciiMapFontSafely(szm.cellPixelsWidth / 4);

		final float width;
		if (animate.getInventory() == null) {
			Global.errLog(Tags.INVENTORY, "Inventory bar should be applied to animate with an inventory");
			width = slts * (szm.pixelsWidth + xoffset);
			this.slots = slts;
		} else {
			final int capacity = animate.getInventory().capacity();
			width = (szm.cellPixelsWidth + xoffset) * capacity;
			Global.infoLog(Tags.UI, "Full width of inventory bar: " + width + " pixel" + (width == 1 ? "" : "s"));
			this.slots = Math.min(slts, capacity);
		}

		setSize(width, szm.cellPixelsHeight + yoffset);
		this.scrollPaneWidth = slots * (szm.cellPixelsWidth + xoffset);
		this.needScrollPane = scrollPaneWidth < width;
		Global.infoLog(Tags.UI, "Inventory bar " + (needScrollPane ? "needs" : "doesn't need") + " a scrollpane");
		setPosition((szm.screenPixelsWidth - (needScrollPane ? scrollPaneWidth : width)) / 2,
				szm.botMargin + szm.statusPanelPixelsHeight + szm.statusPanelMapMarginHeight + 1);
		this.showDeco = scrollPaneWidth
				+ (szm.cellPixelsWidth * (DECO_LEFT_SIZE + DECO_RIGHT_SIZE)) < szm.mapMaximumVisibleHorizontalPixels;

		setDebug(DEBUG);

		addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				if (DEBUG)
					Global.infoLog(Tags.UI, "Click on " + x + "," + y);
				final int index = MathUtils
						.floor(x / (InventoryBar.this.game.getSizeManager().cellPixelsWidth + xoffset));
				if (DEBUG)
					Global.infoLog(Tags.UI, "Item index: " + index);
				final SnapshotArray<Actor> children = getChildren();
				final int dsz = children.size;
				if (dsz <= index)
					/* Index is out of bounds */
					return;
				final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[index];
				if (actor == null || !actor.hasItem())
					return;
				clickedItem(actor.toDraw.item);
			}
		});
	}

	@Override
	public void addRunicPopDown(RunicKind rk) {
		addPopIfAbsent(IRunic.Util.getReadOnlyLevel1(rk), false);
	}

	@Override
	public void addRunicPopupAnimation(EnumMap<RunicKind, Integer> map) {
		final Set<RunicKind> rks = map.keySet();
		for (RunicKind rk : RunicKind.values()) {
			if (rks.contains(rk))
				addPopIfAbsent(IRunic.Util.getReadOnlyLevel1(rk), true);
		}
	}

	@Override
	public void addSpellCooldownEndAnimation(Spell spell) {
		if (coolups == null)
			coolups = new HashMap<Spell, CoolupAction>();
		TemporalAction action = coolups.get(spell);
		if (action == null) {
			final CoolupAction a = new CoolupAction(spell);
			a.setEndColor(Color.RED);
			coolups.put(spell, a);
			addAction(a);
		} else
			action.restart();
	}

	@Override
	public void dispose() {
		borders.dispose();
		game.getPool().freeSTM(tileMachine);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		draw0(batch);
	}

	@Override
	public float getGdxPosition(Item item, boolean xOrY) {
		if (xOrY) {
			final SizeManager szm = game.getSizeManager();
			/* Is the element visible ? */
			final SnapshotArray<Actor> children = getChildren();
			final int sz = children.size;
			for (int i = 0; i < sz; i++) {
				final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[i];
				if (actor != null && actor.toDraw.itemMatches(item)) {
					/* Yes it is */
					return i * (szm.cellPixelsWidth + xoffset);
				}
			}
			/* Not found: We use the bar's center */
			return getWidth() / 2;
		} else
			return 0;
	}

	@Override
	public InventoryBar getInventoryBar() {
		return this;
	}

	@Override
	public String getSpellBinding(Spell s) {
		return null;
	}

	@Override
	public Spell getSpellBoundBy(int nb) {
		return null;
	}

	@Override
	public Actor getTopLevelActor() {
		return this;
	}

	@Override
	public void invalidateColoredText() {
		/* Nothing to do */
	}

	@Override
	public boolean isActing() {
		return needScrollPane || hasActions();
	}

	public boolean needScrollPane() {
		return needScrollPane(true) || needScrollPane(false);
	}

	@Override
	public boolean setPhantom(/* @Nullable */ Item item, /* @Nullable */ Vector2 vec2) {
		phantom = item;
		if (item == null)
			return false;
		/* Compute the phantom position */
		draw0(null);
		// assert 0 <= phantomPosition; <- nope
		if (vec2 != null && 0 <= phantomPosition) {
			final SizeManager szm = game.getSizeManager();
			vec2.x = phantomPosition * (szm.cellPixelsWidth + xoffset);
			assert vec2.y == 0;
		}
		return true;
	}

	@Override
	public boolean setsPositionItself() {
		return true;
	}

	@Override
	public boolean showsTitle() {
		return false;
	}

	/**
	 * @param batch
	 *            null is given when computing the phantom's position
	 */
	protected void draw0(/* @Nullable */ Batch batch) {
		phantomPosition = -1; /* reset value */

		final Color save = batch == null ? null : batch.getColor();
		{
			/* To avoid https://badlogicgames.com/forum/viewtopic.php?f=11&t=4672 */
			if (batch != null)
				batch.setColor(1, 1, 1, 1);
			/* Free ToDraw instances within children */
			{
				final SnapshotArray<Actor> children = getChildren();
				final int sz = children.size;
				for (int i = 0; i < sz; i++) {
					final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[i];
					if (actor.toDraw != null) {
						pool.free(actor.toDraw);
						actor.toDraw = null;
					}
				}
			}
			/* Fill ToDraw instances again */
			fillListToDraw();
		}
		if (batch != null) {
			/* I tried drawing the inner first */
			drawSlots(batch, true, true);
			drawItems(batch);
			/* then the border here, but to no avail */
			batch.setColor(save);
		}
	}

	protected boolean needScrollPane(boolean xOrY) {
		/* Because scrolling is only horizontal */
		return xOrY ? needScrollPane : false;
	}

	private void addItem(int childIndex, Item item, boolean equipped, int count) {
		assert 1 <= count;
		final ToDraw td = pool.obtain();
		td.item = item;
		td.equipped = Boolean.valueOf(equipped);
		td.count = count;
		final SnapshotArray<Actor> children = getChildren();
		final InventoryBarSlotActor actor;
		if (childIndex < children.size) {
			/* Reuse actor */
			actor = (InventoryBarSlotActor) children.items[childIndex];
		} else {
			actor = new InventoryBarSlotActor((PixelsMapBackend) game.getMapBackend(), tileMachine);
			if (DEBUG)
				Global.infoLog(Tags.UI, "Creating " + actor.getClass().getSimpleName() + " at index " + childIndex);
			addActor(actor);
			assert childIndex < getChildren().size;
		}
		actor.toDraw = td;
		if (isPhantom(item))
			phantomPosition = childIndex;
	}

	private void addPopIfAbsent(Item item, boolean upOrDown) {
		if (pops == null)
			pops = new ArrayList<PopAction>();
		final int sz = pops.size();
		for (int i = 0; i < sz; i++) {
			final PopAction action = pops.get(i);
			if (action.upOrDown == upOrDown && Item.Util.fuzzyMatch(item, action.item)) {
				action.restart();
				return;
			}
		}
		/* Not found: add it */
		pops.add(new PopAction(item, upOrDown));
	}

	/**
	 * Draw items atop the borders
	 * 
	 * @param batch
	 */
	private void drawItems(Batch batch) {
		final boolean ascii = game.isBackendAsciiOrPixels();
		final SizeManager szm = game.getSizeManager();

		final SnapshotArray<Actor> children = getChildren();
		final int sz = children.size;

		final float basex = getXBase();
		final float basey = getYBase() + szm.cellPixelsHeight;

		for (int i = 0; i < sz; i++) {
			final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[i];
			if (actor == null || actor.toDraw == null)
				continue;
			else {
				final ToDraw td = actor.toDraw;
				final int count = td.count;
				final boolean isPhantom = isPhantom(td.item);
				if (isPhantom && count == 1)
					continue;
				final float x = basex + (i * (szm.cellPixelsWidth)) + ((i + 1) * xoffset);
				final float y = basey + (yoffset + 1);
				if (ascii) {
					final String str = String.valueOf(td.item.toDraw());
					itemFont.draw(batch, str, x, y);
				} else {
					tileMachine.pushItem(td.item);
					final float coolup = getCoolup(td.item);
					Color save = null;
					if (coolup != -1f) {
						save = batch.getColor();
						batch.setColor(coolup, 0f, 0f, 1f);
					}
					final PixelsMapBackend backend = (PixelsMapBackend) game.getMapBackend();
					backend.drawStack(batch, tileMachine.getStack(), x, y, getAlphaFromPopAction(td.item));
					tileMachine.clear();
					if (save != null)
						batch.setColor(save);
					// if (DEBUG)
					// Global.infoLog(Tags.UI, "Drawing " + tile + " at " + x + "," + y);
				}
				if (1 < td.count) {
					final String str = String.valueOf(td.count - (isPhantom ? 1 : 0));
					subscriptFont.draw(batch, str, x, y, str.length(), Align.bottomRight, false);
				}
			}
		}
	}

	/**
	 * Draw slots borders
	 * 
	 * @param batch
	 */
	private void drawSlots(Batch batch, boolean border, boolean inside) {
		final SizeManager szm = game.getSizeManager();

		final Color save = batch.getColor();
		final float basex = getXBase();
		final float basey = getYBase();

		for (int i = 0; i < slots; i++) {
			final float width = szm.cellPixelsWidth + xoffset;
			final float height = szm.cellPixelsHeight + yoffset;
			final float x = basex + (i * width);
			final float y = basey + height;
			if (inside) {
				// grey
				batch.setColor(0.5f, 0.5f, 0.5f, 0.5f);
				GDXUtils.drawRectangle(batch, borders, null, x, y, width, height);
			}
			if (border) {
				// white
				batch.setColor(1, 1, 1, 1);
				GDXUtils.drawRectangleFrame(batch, borders, null, x, y, width, height);
			}
		}

		/* Restore */
		batch.setColor(save);
	}

	private void fillListToDraw() {
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return;
		int childIndex = 0;
		for (ItemKind ik : BASE_DRAWING_ORDER) {
			final StackableItem si = StackableItem.of(ik);
			if (si == null) {
				/* A non stackable item */
				final List<? extends Item> items = inventory.getItemsOfKind(NonStackableItem.of(ik));
				if (items == null)
					continue;
				final int sz = items.size();
				for (int i = 0; i < sz; i++) {
					final Item item = items.get(i);
					if (item == null)
						assert false;
					else {
						addItem(childIndex, item, inventory.isEquipped(item), 1);
						childIndex++;
					}
				}
			} else {
				switch (si) {
				case BOMB:
					for (BombKind kind : BombKind.values()) {
						final int count = inventory.count(kind);
						if (0 < count) {
							addItem(childIndex, Bombs.getReadOnly(kind), false, count);
							childIndex++;
						}
					}
					continue;
				case POTION:
					for (Potion kind : Potion.values()) {
						final int count = inventory.count(kind);
						if (0 < count) {
							addItem(childIndex, kind, false, count);
							childIndex++;
						}
					}
					continue;
				case RUNIC:
					for (RunicKind kind : RunicKind.values()) {
						final int count = inventory.count(kind);
						if (0 < count) {
							addItem(childIndex, IRunic.Util.getReadOnlyLevel1(kind), false, count);
							childIndex++;
						}
					}
					continue;
				}
				throw Exceptions.newUnmatchedISE(si);
			}
		}
	}

	private float getAlphaFromPopAction(Item item) {
		if (pops == null)
			return PixelsMapBackend.DEFAUT_ALPHA;
		for (PopAction action : pops) {
			if (Item.Util.fuzzyMatch(item, action.item))
				return action.upOrDown ? 1 : action.percent;
		}
		return PixelsMapBackend.DEFAUT_ALPHA;
	}

	private float getCoolup(Item item) {
		if (!(item instanceof Spell) || coolups == null)
			return -1f;
		final Spell spell = (Spell) item;
		final CoolupAction action = coolups.get(spell);
		return action == null ? -1f : action.percent;
	}

	/**
	 * @return The number of items to draw. Stackable items are counted as stacked.
	 */
	@SuppressWarnings("unused")
	private int getNumbersOfItemsToDraw() {
		int result = 0;
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return result;
		for (ItemKind ik : ItemKind.values()) {
			switch (ik) {
			case ARMOR:
			case MISC:
			case SHIELD:
			case WEAPON:
			case SPELL:
			case RING:
				final List<? extends Item> items = inventory.getItemsOfKind(NonStackableItem.of(ik));
				assert Lists.noNull(items);
				result += Lists.nbNonNull(items);
				continue;
			case BOMB:
			case POTION:
			case RUNIC:
				result += inventory.countKinds(StackableItem.of(ik));
				continue;
			}
		}
		return result;
	}

	private float getXBase() {
		// -1: set debug to see why
		return getX() - 1;
	}

	private float getYBase() {
		final SizeManager szm = game.getSizeManager();
		// - (yoffset + 1): set debug to see the need
		return getY() - szm.cellPixelsHeight - (yoffset + 1);
	}

	public static InventoryBarWrapper create(GDXGame<?> game, IAnimate animate) {
		final InventoryBar bar = new InventoryBar(game, animate);
		final InventoryBarWrapper result;
		if (bar.needScrollPane(true) || bar.needScrollPane(false)) {
			final WrappingScrollPane scrollPane = new WrappingScrollPane(bar);
			result = scrollPane;
			ConcreteTextPanel.installScrollPaneStyle(game, scrollPane);
			final SizeManager szm = game.getSizeManager();
			scrollPane.setPosition(bar.getX(), bar.getY());
			scrollPane.setSize(szm.inventoryPixelsWidth, bar.getHeight());
			/* Override */
			bar.topLevelActor = scrollPane;
		} else
			result = bar;
		return result;
	}

	/**
	 * @author smelC
	 */
	protected class InventoryBarSlotActor extends StandaloneTileActor {

		protected ToDraw toDraw;

		InventoryBarSlotActor(PixelsMapBackend pixelsMapBackend, StandaloneTileMachine tileMachine) {
			super(pixelsMapBackend, tileMachine);
			setDebug(DEBUG);
		}

		void setToDraw(/* @Nullable */ ToDraw toDraw) {
			this.toDraw = toDraw;
		}

		@Override
		public void draw(Batch batch, float parentAlpha) {
			if (toDraw == null || toDraw.item == null)
				return;
			tileMachine.clear();
			tileMachine.pushItem(toDraw.item);
			super.draw(batch, parentAlpha);
			tileMachine.clear();
		}

		boolean hasItem() {
			return toDraw != null && toDraw.item != null;
		}

	}

	/**
	 * @author smelC
	 */
	protected class CoolupAction extends ColorAction {

		protected final Spell spell;
		protected float percent;
		protected final boolean go;

		protected CoolupAction(Spell spell) {
			this(spell, true);
		}

		private CoolupAction(Spell spell, boolean go) {
			setDuration(ANIM_DURATION);
			this.spell = spell;
			this.go = go;
		}

		@Override
		protected void update(float p) {
			this.percent = p;
		}

		@Override
		protected void end() {
			final Map<Spell, CoolupAction> map = InventoryBar.this.coolups;
			if (map != null) {
				if (go) {
					/* Add the end action */
					final CoolupAction end = new CoolupAction(spell, false);
					end.setColor(Color.WHITE);
					end.setReverse(true);
					map.put(spell, end);
					InventoryBar.this.addAction(end);
				} else
					map.remove(spell);
			}
			super.end();
		}

	}

	/**
	 * @author smelC
	 */
	protected static class PopAction extends TemporalAction {

		protected final Item item;
		protected float percent;
		protected final boolean upOrDown;

		protected PopAction(Item concerned, boolean upOrDown) {
			this.item = concerned;
			this.upOrDown = upOrDown;
		}

		@Override
		protected void update(float p) {
			this.percent = p;
		}

	}

	/**
	 * @author smelC
	 *
	 */
	private static final class WrappingScrollPane extends ScrollPane implements InventoryBarWrapper {

		private final InventoryBar bar;

		public WrappingScrollPane(InventoryBar widget) {
			super(widget);
			this.bar = widget;
		}

		@Override
		public InventoryBar getInventoryBar() {
			return bar;
		}

	}

}
