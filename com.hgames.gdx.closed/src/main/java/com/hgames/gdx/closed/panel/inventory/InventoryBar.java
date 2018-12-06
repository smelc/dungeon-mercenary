package com.hgames.gdx.closed.panel.inventory;

import java.util.EnumMap;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.IInventory.Equipped;
import com.hgames.core.item.inventory.IInventory.StackableItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.actions.GDXActions;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.backend.pixels.IPixelsBackend;
import com.hgames.gdx.closed.backend.pixels.StandaloneTileActor;
import com.hgames.gdx.closed.panel.InventoryBarWrapper;
import com.hgames.gdx.closed.screen.AbstractScreen;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 *
 */
public final class InventoryBar extends AbstractInventoryPanel implements InventoryBarWrapper {

	protected final TextureRegion pixmap;

	protected boolean needScrollPane;
	/** Whether to turn the dual highlight ON */
	protected boolean downlight;
	protected int phantomPosition = -1;

	protected final float scrollPaneWidth;

	/** Whether to show decorations on the left and right. */
	@Deprecated
	protected final boolean showDeco;

	/** The maximum number of items shown */
	protected final int slots;

	protected final StandaloneTileMachine tileMachine;

	protected Actor topLevelActor;

	private final int xoffset = 2;
	private final int yoffset = 2;

	private static final float ANIM_DURATION = 1f;
	private static final boolean DEBUG = false;
	private static final int DECO_LEFT_SIZE = 2;
	@SuppressWarnings("unused")
	private static final int DECO_RIGHT_SIZE = DECO_LEFT_SIZE;

	/**
	 * @param game
	 * @param animate
	 * @param slts
	 * 			The base number of slots
	 */
	protected InventoryBar(IInventoryPanelCaller game, IAnimate animate, int slts) {
		super(game, animate);

		if (game.isBackendAsciiOrPixels())
			Global.errLog(Tags.RENDER, getClass().getSimpleName() + " doesn't honor the ascii backend");

		this.pixmap = game.getScreen().getAssetManager().getTextureRegion(TextureKind.PIXMAP);
		this.tileMachine = new StandaloneTileMachine(game.getScreen().getTitle());
		this.topLevelActor = this; /* the default */

		final int cellPixelsWidth = game.getCellPixelsWidth();

		final float width;
		if (animate.getInventory() == null) {
			Global.errLog(Tags.INVENTORY, "Inventory bar should be applied to animate with an inventory");
			width = slts * (cellPixelsWidth + xoffset);
			this.slots = slts;
		} else {
			final int capacity = animate.getInventory().capacity();
			width = getSlotWidth() * capacity;
			Global.infoLog(Tags.UI, "Full width of inventory bar: " + width + " pixel" + (width == 1 ? "" : "s"));
			this.slots = Math.min(slts, capacity);
		}

		setSize(width, getSlotHeight());
		this.scrollPaneWidth = slots * getSlotWidth();
		this.needScrollPane = scrollPaneWidth < width;
		Global.infoLog(Tags.UI, "Inventory bar " + (needScrollPane ? "needs" : "doesn't need") + " a scrollpane");
		this.showDeco = false;
		// scrollPaneWidth + (cellPixelsWidth * (DECO_LEFT_SIZE + DECO_RIGHT_SIZE)) <
		// szm.mapMaximumVisibleHorizontalPixels;

		setDebug(DEBUG);

		addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				if (DEBUG)
					Global.infoLog(Tags.UI, "Click on " + x + "," + y);
				final int index = MathUtils.floor(x / getSlotWidth());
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
		/* Nothing done for the moment. In pixels game there are no runics */
		// final InventoryBarSlotActor actor =
		// findActor(IRunic.Util.getReadOnlyLevel1(rk));
		// add some Action on the actor. It should likely go like this:
		// if the runic has count 1 in the inventory, fade it out,
		// with a shrinking red rectangle around the slot. If it will still
		// have a > 1 count after the popdown, tint the count from x to x-1
		// going to red, and then transition x-1 from red to white.
	}

	@Override
	public void addRunicPopupAnimation(EnumMap<RunicKind, Integer> map) {
		/* Nothing done for the moment. In pixels game there are no runics */
		// see addRunicPopDown. Instead of using red we would use green
	}

	@Override
	public void addSpellCooldownEndAnimation(Spell spell) {
		final InventoryBarSlotActor actor = findActor(spell);
		if (actor == null)
			/* Weird */
			return;
		actor.addAction(GDXActions.tintAction(actor, Color.RED, ANIM_DURATION));
	}

	@Override
	public void dispose() {
		/* Nothing done */
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		phantomPosition = -1; /* reset value */
		downlight = false; /* reset value */
		draw0(batch, parentAlpha);
	}

	@Override
	public float getGdxPosition(Item item, boolean xOrY) {
		if (xOrY) {
			/* Is the element visible ? */
			final SnapshotArray<Actor> children = getChildren();
			final int sz = children.size;
			for (int i = 0; i < sz; i++) {
				final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[i];
				if (actor != null && actor.toDraw.itemMatches(item)) {
					/* Yes it is */
					return actor.getX();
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
		if (needScrollPane || hasActions())
			return true;
		for (Actor child : getChildren()) {
			if (child.hasActions())
				return true;
		}
		return false;
	}

	public boolean needScrollPane() {
		return needScrollPane(true) || needScrollPane(false);
	}

	@Override
	public boolean setPhantom(/* @Nullable */ Item item, /* @Nullable */ Vector2 vec2,
			boolean flyToInventoryOrFlyFrom) {
		phantom = item;
		if (item == null)
			return false;
		phantomPosition = -1; /* reset value */
		if (!flyToInventoryOrFlyFrom)
			/* When flying from this inventory, there's nothing special to do */
			return true;
		/* Compute the phantom position */
		draw0(null, 1f);
		// assert 0 <= phantomPosition; <- nope
		if (vec2 != null && 0 <= phantomPosition) {
			vec2.x = phantomPosition * getSlotWidth();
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
	protected void draw0(/* @Nullable */ Batch batch, float parentAlpha) {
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
					actor.isPhantom = false; // reset
					if (actor.toDraw != null) {
						pool.free(actor.toDraw); // reset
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
			/* Draw the items */
			super.draw(batch, parentAlpha);
			/* then the border here, but to no avail */
			batch.setColor(save);
		}
	}

	protected boolean needScrollPane(boolean xOrY) {
		/* Because scrolling is only horizontal */
		return xOrY ? needScrollPane : false;
	}

	/** This method may set {@link #phantomPosition} */
	private void addItem(int childIndex, Item item, IInventory.Equipped equipped, int count) {
		assert 1 <= count;
		final ToDraw td = pool.obtain();
		td.item = item;
		td.equipped = equipped;
		td.count = count;
		final SnapshotArray<Actor> children = getChildren();
		final InventoryBarSlotActor actor;
		if (childIndex < children.size) {
			/* Reuse actor */
			actor = (InventoryBarSlotActor) children.items[childIndex];
		} else {
			actor = new InventoryBarSlotActor(caller.getPixelsBackend(), tileMachine);
			actor.setPosition(childIndex * getSlotWidth(), 0);
			if (DEBUG)
				Global.infoLog(Tags.UI, "Creating " + actor.getClass().getSimpleName() + " at index " + childIndex);
			addActor(actor);
			assert childIndex < getChildren().size;
		}
		actor.toDraw = td;
		if (phantomPosition < 0 && isPhantom(item)) {
			/* Phantom wasn't set yet, and this one matches; setting it */
			phantomPosition = childIndex;
			actor.isPhantom = true;
		}
	}

	/** This method may set {@link #phantomPosition} */
	private void addStackableItems(final int childIndex, Item item, IInventory.Equipped equipped, int count) {
		final boolean stackItems = caller.getScreen().getTitle().stackItemsInInventoryBar();
		if (stackItems) {
			addItem(childIndex, item, equipped, count);
		} else {
			int childIndexCpy = childIndex;
			for (int i = 0; i < count; i++) {
				addItem(childIndexCpy, item, equipped, 1);
				childIndexCpy++;
			}
		}
	}

	/**
	 * Draw slots borders. This method cannot use the actors, since they are lazily
	 * allocated, they may not cover all slots.
	 * 
	 * @param batch
	 */
	private void drawSlots(Batch batch, boolean border, boolean inside) {
		final Color save = batch.getColor();
		final float basex = getXBase();
		final float basey = getYBase();

		for (int i = 0; i < slots; i++) {
			final float width = getSlotWidth();
			final float height = getSlotHeight();
			final float x = basex + (i * width);
			final float y = basey + height;
			if (inside) {
				// grey
				batch.setColor(0.5f, 0.5f, 0.5f, 0.5f);
				GDXUtils.drawRectangle(batch, pixmap, null, x, y, width, height);
			}
			if (border) {
				// white
				batch.setColor(1, 1, 1, 1);
				GDXUtils.drawRectangleFrame(batch, pixmap, null, x, y, width, height);
			}
		}

		/* Restore */
		batch.setColor(save);
	}

	/** This method may set {@link #phantomPosition} */
	private void fillListToDraw() {
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return;
		int childIndex = 0;

		/* (INVENTORY-ORDER) */

		final Item fstHand = inventory.getFirstHand();
		if (fstHand != null)
			addItem(childIndex++, fstHand, inventory.isEquippedStatus(fstHand), 1);
		final Item sndHand = inventory.getSecondHand();
		if (sndHand != null && fstHand != sndHand)
			addItem(childIndex++, sndHand, inventory.isEquippedStatus(sndHand), 1);
		final Armor armor = inventory.getWornArmor();
		if (armor != null)
			addItem(childIndex++, armor, Equipped.ARMOR, 1);
		final List<Ring> rings = inventory.getRings();
		if (rings != null) {
			final int nbr = rings.size();
			for (int i = 0; i < nbr; i++) {
				final Ring ring = rings.get(i);
				if (ring == null) assert false;
				else if (inventory.isOnFinger(ring))
					addItem(childIndex++, ring, inventory.isEquippedStatus(ring), 1);
			}
		}

		childIndex += fillNonStackableNonEquipped(inventory.getWeapons(), childIndex);
		childIndex += fillNonStackableNonEquipped(inventory.getArmors(), childIndex);
		childIndex += fillNonStackableNonEquipped(inventory.getShields(), childIndex);
		childIndex += fillNonStackableNonEquipped(inventory.getRings(), childIndex);
		childIndex += fillRunics(inventory.getRunics(), childIndex);
		childIndex += fillBombs(inventory.getBombs(), childIndex);
		childIndex += fillPotions(inventory.getPotions(), childIndex);
		childIndex += fillNonStackableNonEquipped(inventory.getMiscs(), childIndex);
	}

	private int fillNonStackableNonEquipped(List<? extends Item> items, int childIndex) {
		if (items == null)
			return 0;
		int result = 0;
		final IInventory inventory = animate.getInventory();
		final int sz = items.size();
		for (int i = 0; i < sz; i++) {
			final Item item = items.get(i);
			if (item == null) {
				// (GWT-ASSERT-BUG) brackets needed
				assert false;
			} else if (inventory.isEquippedStatus(item) == Equipped.UNEQUIPPED) {
				assert StackableItem.of(item.getItemKind()) == null;
				addItem(childIndex + result, item, inventory.isEquippedStatus(item), 1);
				result++;
			}
		}
		return result;
	}

	private int fillRunics(EnumMultiset<RunicKind> runics, int childIndex) {
		int result = 0;
		final IInventory inventory = animate.getInventory();
		if (inventory == null || runics == null || runics.isEmpty()) return result;
		for (RunicKind kind : RunicKind.values()) {
			final int count = inventory.count(kind);
			if (0 < count) {
				final IRunic runic = IRunic.Util.getReadOnlyLevel1(kind);
				addStackableItems(childIndex + result, runic, IInventory.Equipped.UNEQUIPPED, count);
				result += count;
			}
		}
		return result;
	}

	private int fillBombs(EnumMultiset<BombKind> bombs, int childIndex) {
		int result = 0;
		final IInventory inventory = animate.getInventory();
		if (inventory == null || bombs == null || bombs.isEmpty()) return result;
		for (BombKind kind : BombKind.values()) {
			final int count = inventory.count(kind);
			if (0 < count) {
				final Bomb bomb = Bombs.getReadOnly(kind);
				addStackableItems(childIndex + result, bomb, IInventory.Equipped.UNEQUIPPED, count);
				result += count;
			}
		}
		return result;
	}

	private int fillPotions(EnumMultiset<Potion> potions, int childIndex) {
		int result = 0;
		final IInventory inventory = animate.getInventory();
		if (inventory == null || potions == null || potions.isEmpty()) return result;
		for (Potion kind : Potion.values()) {
			final int count = inventory.count(kind);
			if (0 < count) {
				addStackableItems(childIndex + result, kind, IInventory.Equipped.UNEQUIPPED, count);
				result += count;
			}
		}
		return result;
	}

	private /* @Nullable */ InventoryBarSlotActor findActor(Item item) {
		final SnapshotArray<Actor> children = getChildren();
		for (int i = 0; i < children.size; i++) {
			final InventoryBarSlotActor actor = (InventoryBarSlotActor) children.items[i];
			if (actor == null || actor.toDraw == null)
				continue;
			if (actor.toDraw.itemMatches(item))
				return actor;
		}
		/* Not found */
		return null;
	}

	private float getSlotHeight() {
		return caller.getCellPixelsHeight() + yoffset;
	}

	private float getSlotWidth() {
		return caller.getCellPixelsWidth() + xoffset;
	}

	private float getXBase() {
		// -1: set debug to see why
		return getX() - 1;
	}

	private float getYBase() {
		// - 1: set debug to see the need
		return getY() - getSlotHeight() - 1;
	}

	public static InventoryBarWrapper create(GDXGame<?> game, IAnimate animate) {
		final SizeManager szm = game.getSizeManager();
		final int slts = (szm.horizontalCells / 3) * 2;
		final InventoryBar bar = new InventoryBar(new GameInventoryPanelCaller(game), animate, slts);
		{
			final float width = bar.getWidth();
			bar.setPosition((szm.screenPixelsWidth - (bar.needScrollPane ? bar.scrollPaneWidth : width)) / 2,
					szm.getMapPixelsBottomLeftIfTakingWholeSpace().y);
		}
		final InventoryBarWrapper result;
		if (bar.needScrollPane(true) || bar.needScrollPane(false)) {
			final WrappingScrollPane scrollPane = new WrappingScrollPane(bar);
			result = scrollPane;
			UI.installScrollPaneStyle(game, scrollPane);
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

		protected boolean isPhantom = false;
		protected ToDraw toDraw;

		InventoryBarSlotActor(IPixelsBackend pixelsBackend, StandaloneTileMachine tileMachine) {
			super(pixelsBackend, tileMachine);
			setDebug(DEBUG);
		}

		@Override
		public void draw(Batch batch, float parentAlpha) {
			if (toDraw == null || toDraw.item == null || isPhantom)
				return;
			tileMachine.clear();
			tileMachine.pushItem(toDraw.item, false);
			super.draw(batch, parentAlpha);
			tileMachine.clear();
			if (1 < toDraw.count) {
				final BitmapFont font = caller.getSubscriptFont();
				final String str = String.valueOf(toDraw.count);
				writeSubscript(batch, font, str, null, Align.bottomRight);
			}
			final /* @Nuullable */ Character binding = shortcutsSubscripts == null || toDraw.item == null ? null
					: shortcutsSubscripts.get(toDraw.item);
			final HColorCenter<Color> hcc = caller.getScreen().getColorCenter();
			if (binding != null) {
				final BitmapFont font = caller.getSubscriptFont();
				final String str = String.valueOf(binding);
				writeSubscript(batch, font, str, hcc.getShortcutColor(), Align.bottomLeft);
			}
			final IColor equipc = toDraw.equipped == null ? null : toDraw.equipped.color();
			if (equipc != null) {
				GDXUtils.drawRectangleFrame(batch, pixmap, hcc.get(equipc),
									        getX() - 1, getY() - 1,
									        getSlotWidth(), getSlotHeight());
			}
			if (highlight != null) {
				if (highlight == toDraw.item && !downlight) {
					/*
					 * The item to highlight, do nothing but record that all items following should
					 * not be highlight.
					 */
					downlight = true;
				} else if (highlight != toDraw.item || downlight) {
					/*
					 * Either an element that is not highlighted or the element to highlight was
					 * shown already and all next ones should be downlighted.
					 */
					final AbstractScreen<?,Color> screen = caller.getScreen();
					GDXUtils.drawRectangle(batch, pixmap,
							screen.getColorCenter().get(150, 150, 150, 150),
							getX(), getY(),
							getSlotWidth(), getSlotHeight());
				}
			}
		}

		private void writeSubscript(Batch batch, final BitmapFont font, final CharSequence str,
				/* @Nullable */ Color color, int align) {
			final float lineHeight = font.getLineHeight();
			final Color save = color == null ? null : font.getColor();
			if (color != null)
				font.setColor(color);
			font.draw(batch, str, getX(), lineHeight / 2, str.length(), align, false);
			if (save != null)
				/* Reset */
				font.setColor(save);

		}

		boolean hasItem() {
			return toDraw != null && toDraw.item != null;
		}

		void setToDraw(/* @Nullable */ ToDraw toDraw) {
			this.toDraw = toDraw;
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
