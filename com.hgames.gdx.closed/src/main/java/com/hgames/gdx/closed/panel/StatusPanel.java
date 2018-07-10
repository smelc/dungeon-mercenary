package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pools;
import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.InRightPartElement.BarrelRPE;
import com.hgames.core.InRightPartElement.DoorRPE;
import com.hgames.core.InRightPartElement.RightPartKind;
import com.hgames.core.SizeManager;
import com.hgames.core.Utils;
import com.hgames.core.animations.statuspanel.HealthPotionAnimation;
import com.hgames.core.animations.statuspanel.LifeOrStoneHeartPotionAnimation;
import com.hgames.core.animations.statuspanel.StatusPanelAnimation;
import com.hgames.core.animations.statuspanel.StatusPanelAnimation.StatusPanelAnimationKind;
import com.hgames.core.animations.statuspanel.VampirismAnimation;
import com.hgames.core.backend.tiles.IPixelsDrawingConfiguration;
import com.hgames.core.backend.tiles.ITileMachine;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.backend.tiles.TileMachine;
import com.hgames.core.backend.tiles.TileStack;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.Effect;
import com.hgames.core.effect.EffectColorClient;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.HEffect;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.Attributes;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Chest;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ItemOnWall;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.item.Item;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.level.colors.ILevelColors;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.panel.IStatusPanel;
import com.hgames.core.pool.HPool;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.GDXGame.UIElement;
import com.hgames.gdx.closed.backend.pixels.PixelsMapBackend;
import com.hgames.gdx.closed.input.MapInputListener;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.effect.IEffect;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * The panel that is below the map; or to its right. If below the map it
 * displays the player's information on the left, and the monsters/items on the
 * right. At the very left, it has the ON/OFF button that brings the
 * {@link ResumeSaveQuitPanel}.
 * 
 * If to the right of the map, it shows first the information about players;
 * then about monsters.
 * 
 * @author smelC
 */
public class StatusPanel extends Actor implements IStatusPanel {

	protected final GDXGame<?> game;
	protected final boolean vertical;
	protected final IAnimate player;
	protected final BitmapFont font;
	/** The number of (map) cells that this panel spans */
	protected final int cellsHeight;
	protected final int cellsWidth;

	protected final Texture texture;

	protected /* @Nullable */ List<? extends InRightPartElement> rightPart;

	/**
	 * The element drawn, from left to right, and from top to bottom. Include the
	 * player part (first inner list) and the monsters/world part (next inner
	 * lists). Members of inner lists may be null.
	 * 
	 * Inner lists are pooled.
	 */
	protected final List<ArrayList<InRightPartElement>> columns;

	// FIXME CH Use StandaloneTileMachine instead
	private final /* @Nullable */ ITileMachine tileMachine;
	private final /* @Nullable */ TileStack tileStack;
	private final /* @Nullable */ IPixelsDrawingConfiguration pixelsDrawingConfig;

	private /* @Nullable */ InRightPartElement internalHighlight;

	/** A collection that is externally muted. Do not modify here */
	private final List<InRightPartElement> externalHighlights;

	private InputListener currentIP;

	private final GDXMarkup markup = new GDXMarkup();

	private static final float HEALTH_BAR_ANIM_DURATION_SECONDS = 1.5f;

	public StatusPanel(GDXGame<?> game, IAnimate player, List<InRightPartElement> externalHighlights) {
		this.game = game;
		this.vertical = game.getTitle().useVerticalStatusPanel();
		this.player = player;
		this.externalHighlights = externalHighlights;
		this.columns = new ArrayList<ArrayList<InRightPartElement>>(4);
		if (game.isBackendAsciiOrPixels()) {
			this.tileMachine = null;
			this.tileStack = null;
			this.pixelsDrawingConfig = null;
		} else {
			final TileMachine tileMachine_ = new TileMachine();
			final TileStack stack = new TileStack.Impl();
			tileMachine_.setCurrentStack(stack);

			this.tileMachine = tileMachine_;
			this.tileStack = stack;
			this.pixelsDrawingConfig = new IPixelsDrawingConfiguration() {
				@Override
				public boolean getFogOfWar() {
					return false;
				}

				@Override
				public boolean ignoresWalker() {
					return false;
				}

				@Override
				public void setFogOfWar(boolean value) {
					assert false;
				}
			};
		}

		final SizeManager szm = game.getSizeManager();

		this.cellsWidth = szm.statusPanelHorizontalCells;
		this.cellsHeight = szm.statusPanelVerticalCells;

		setSize(cellsWidth * szm.cellPixelsWidth, cellsHeight * szm.cellPixelsHeight);

		this.font = game.getPanelBuilder().serifFontForCellSize(szm.cellPixelsWidth);
		this.texture = GDXUtils.createTexture(null);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		clearColumns();
		drawPlayerPart(batch);
		drawRightPart(batch);
	}

	/**
	 * Put on the display the part of the player.
	 */
	@Override
	public final void putPlayerPart() {
		/* Nothing to do */
	}

	public void addAnimation(StatusPanelAnimation animation) {
		addAction(new SPBarAction(HEALTH_BAR_ANIM_DURATION_SECONDS, animation));
		game.requestRendering();
	}

	public boolean isActing() {
		final Array<Action> actions = getActions();
		return actions != null && 0 < actions.size;
	}

	public void dispose() {
		texture.dispose();
		clearColumns();
		clearInternalHighlight();
	}

	protected void clearColumns() {
		final int nbc = columns.size();
		final HPool pool = game.getGlobal().getPool();
		for (int i = 0; i < nbc; i++) {
			final ArrayList<InRightPartElement> column = columns.get(i);
			if (column != null)
				pool.freeALRPE(column);
		}
		columns.clear();
	}

	private void drawPlayerPart(Batch batch) {
		final float width = getPlayerPartWidth();
		if (width == 0)
			/* Defense */
			return;
		final List<InRightPartElement> column = getClearColumn(0);
		assert column.isEmpty();
		final int cellHeight = game.getSizeManager().cellPixelsHeight;
		float y = getStartingY();
		final float x = getX();
		column.add(player);
		putHealthBar(batch, player, x, y, width, isHighlighted(player));
		y -= cellHeight;

		if (cellsHeight == 1)
			return;

		final Attributes attrs = player.getAttributes();

		int put = 0;
		outer: for (EffectKind tek : EffectKind.values()) {
			if (cellsHeight <= put + 1 || y < 0) // Checked below too
				break;
			final HEffect heffect = attrs.getEffect(tek);
			if (heffect == null)
				continue;

			switch (tek.getCategory()) {
			case CONTEXTUAL: {
				final boolean done = putPlayerEffect(batch, player, tek, x, y, 1f, 1f, width);
				if (done) {
					y -= cellHeight;
					column.add(player);
					put++;
				}
				continue;
			}
			case TEMPORARY:
				if (!(heffect instanceof Effect)) {
					Utils.logUnexpectedType(Tags.STATUS, heffect, Effect.class);
					continue;
				}
				final Effect effect = (Effect) heffect;
				for (Pair<Integer, Integer> pair : effect.getInProgress()) {
					final boolean done = putPlayerEffect(batch, player, tek, x, y, pair.fst.floatValue(),
							pair.snd.floatValue(), width);
					if (done) {
						y -= cellHeight;
						column.add(player);
						put++;
						if (cellsHeight <= put + 1 || y < 0) // Checked above too
							break outer;
					}
				}
				continue;
			case LASTING:
				/* Not shown in this manner */
				continue;
			}
			throw Exceptions.newUnmatchedISE(tek.getCategory());
		}
	}

	@Override
	public void putRightPart(List<? extends InRightPartElement> elements) {
		rightPart = elements;
	}

	private void drawRightPart(Batch batch) {
		if (rightPart == null)
			return;

		final int nb = rightPart.size();

		int currentNumberOfColums;
		final int minColumnWidth = getMinimumColumnWidth();
		final float rightPartWidth = getRightPartWidth();
		float columnWidth;

		if (nb <= cellsHeight || rightPartWidth <= minColumnWidth) {
			/* Use a single column */
			currentNumberOfColums = 1;
			columnWidth = rightPartWidth;
		} else {
			/* Span multiple columns */
			currentNumberOfColums = getMaximumNumberOfColumns();
			while (nb <= (currentNumberOfColums - 1) * cellsHeight) {
				/* 'rightPart' would fit with less columns */
				currentNumberOfColums--;
			}
			final int margin = getMarginBetweenColumns();
			columnWidth = (rightPartWidth - (1 < currentNumberOfColums ? ((currentNumberOfColums - 1) * margin) : 0))
					/ currentNumberOfColums;
		}

		if (currentNumberOfColums == 0) {
			Global.log(Tags.LAYOUT, "I ended up with 0 columns for the right part", true);
			return;
		}

		int j = 0;
		int ci = 1;
		float x = getX() + getPlayerPartWidth() + getMarginBetweenParts();
		final float lastPossibleX = getX() + getWidth() - getMinimumColumnWidth();
		final int marginBetweenColumns = getMarginBetweenColumns();
		for (int i = 0; i < currentNumberOfColums && j < nb && x <= lastPossibleX; i++) {
			putElementsVertically(batch, x, columnWidth, rightPart, j, Math.min(j + cellsHeight, nb),
					getClearColumn(ci));
			x += columnWidth;
			x += marginBetweenColumns;
			j += cellsHeight;
			ci++;
		}
	}

	/**
	 * Use this method to forward events from this panel to the map.
	 * 
	 * @param mil
	 *            The {@link MapInputListener} in use.
	 */
	public void setMapListener(final MapInputListener mil) {
		if (currentIP != null)
			removeListener(currentIP);

		currentIP = new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				touch(true, event, x, y, pointer, button);
				/* We wanna receive touchUp */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float gdxx, float gdxy, int pointer, int button) {
				touch(false, event, gdxx, gdxy, pointer, button);
			}

			private void touch(boolean downOrUp, InputEvent event, float gdxx, float gdxy, int pointer, int button) {
				/*
				 * We wanna forward to the map input listener, exactly as if it was larger and
				 * the player clicked in its low area. Except for the ON/OFF button.
				 */
				if (!downOrUp && game.getMenusManager().closeAnyMenu())
					/* Like unrecognized stuff in GameInputProcessor */
					return;
				final float screenXPos = game.getPosition(UIElement.STATUS_PANEL, true);
				final float screenYPos = game.getPosition(UIElement.STATUS_PANEL, false);
				if (screenXPos < 0 || screenYPos < 0)
					return;
				mil.touchFromTheOutside(downOrUp, screenXPos, screenYPos, event, gdxx, gdxy, pointer, button);
			}

			@Override
			public boolean mouseMoved(InputEvent event, float x, float y) {
				final boolean handled = mouseMoved0(x, y);
				if (!handled && clearInternalHighlight()) {
					update();
					return true;
				} else
					return false;
			}

			private boolean mouseMoved0(float x, float y) {
				if (columns.isEmpty())
					return false;
				final float playerPartWidth = getPlayerPartWidth();
				final boolean inPlayerPart = x < playerPartWidth;
				final int chosenColumn;
				if (inPlayerPart)
					/* Valid access by 'isEmpty' test above */
					chosenColumn = 0;
				else {
					float x_ = x - playerPartWidth;
					assert 0 <= x_;
					final int marginBetweenParts = getMarginBetweenParts();
					if (x_ < marginBetweenParts)
						/* In the margin between the parts */
						return false;
					x_ -= marginBetweenParts;
					assert 0 <= x_;
					final int nbRightPartColumns = columns.size() - 1;
					if (nbRightPartColumns == 0)
						return false;
					final float rightPartWidth = getRightPartWidth();
					final float columnWidth = rightPartWidth / nbRightPartColumns;
					chosenColumn = MathUtils.floor(x_ / columnWidth) + 1;
				}
				assert 0 <= chosenColumn;
				if (columns.size() <= chosenColumn)
					return false;
				final List<InRightPartElement> column = columns.get(chosenColumn);
				if (column == null)
					return false;
				/* Because our columns are ordered from top to bottom */
				final float y_ = StatusPanel.this.getHeight() - y;
				if (y_ < 0) {
					assert false;
					return false;
				}
				final int idx = MathUtils.floor(y_ / getBarRectangleHeight());
				if (idx < 0) {
					assert false;
					return false;
				}
				if (column.size() <= idx)
					return false;
				final InRightPartElement element = column.get(idx);
				final boolean update = element != internalHighlight;
				internalHighlight = element;
				if (update)
					update();
				return true;
			}

			@Override
			public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
				if (clearInternalHighlight())
					update();
			}

			private void update() {
				StatusPanel.this.game.putAllOnScreen();
			}

		};
		addListener(currentIP);
	}

	@Override
	public /* @Nullable */ InRightPartElement getHighlight() {
		return internalHighlight;
	}

	/** @return Whether something changed */
	protected boolean clearInternalHighlight() {
		final boolean res = internalHighlight != null;
		internalHighlight = null;
		return res;
	}

	private List<InRightPartElement> getClearColumn(int i) {
		while (columns.size() <= i)
			columns.add(game.getGlobal().pool.obtainALRPE());
		final List<InRightPartElement> result = columns.get(i);
		result.clear();
		return result;
	}

	/**
	 * @param x
	 *            The offset at which to put {@code monsters}.
	 * @param width
	 *            The width for the display
	 * @param monsters
	 * @param start
	 *            The starting index in {@code monsters} (inclusive)
	 * @param end
	 *            The ending index in {@code monsters} (exclusive)
	 * @param tracker
	 */
	private void putElementsVertically(Batch batch, float x, float width, List<? extends InRightPartElement> monsters,
			int start, int end, List<InRightPartElement> tracker) {
		assert start <= end;
		assert tracker.isEmpty();
		final SizeManager szm = game.getSizeManager();
		final int cellHeight = szm.cellPixelsHeight;
		float y = getStartingY();
		for (int i = start; i < end && 0 <= y; i++, y -= cellHeight) {
			final InRightPartElement next = monsters.get(i);
			if (next != null) {
				putElement(batch, next, x, y, width, isHighlighted(next));
				tracker.add(next);
			}
		}
	}

	private float getRightPartWidth() {
		/* Math.max is a defense */
		return Math.max(0, getWidth() - (getMarginBetweenParts() + getPlayerPartWidth()));
	}

	private float getStartingY() {
		return getY() + getHeight() - game.getSizeManager().cellPixelsHeight;
	}

	private int getMinimumColumnWidth() {
		return game.getSizeManager().cellPixelsWidth * 3;
	}

	private int getMarginBetweenParts() {
		return Math.max(getMarginBetweenColumns() * 2, game.getSizeManager().cellPixelsWidth / 2);
	}

	private int getMarginBetweenColumns() {
		return 1;
	}

	private float getPlayerPartWidth() {
		return getWidth() / 3;
	}

	/* Dont' add calls to this method */
	private float getRequiredSpaceForColumns(int nbOfColumns) {
		assert 0 <= nbOfColumns;
		if (nbOfColumns == 0)
			return 0;
		else if (nbOfColumns == 1) {
			return getRightPartWidth();
		} else {
			final int min = getMinimumColumnWidth();
			return (min * nbOfColumns) + ((nbOfColumns - 1) * getMarginBetweenColumns());
		}
	}

	private int getMaximumNumberOfColumns() {
		final float rightPartWidth = getRightPartWidth();
		final int minColumnWidth = getMinimumColumnWidth();
		int result = MathUtils.floor(rightPartWidth / minColumnWidth);
		while (0 <= result && rightPartWidth < getRequiredSpaceForColumns(result)) {
			result--;
		}
		/* Defense */
		return Math.max(0, result);
	}

	/**
	 * @param x
	 *            In pixels
	 * @param y
	 *            In pixels
	 */
	private boolean putPlayerEffect(Batch batch, IAnimate animate, EffectKind tek, float x, float y, float remaining,
			float duration, float width) {
		if (!shouldShowEffect(tek, true))
			return false;
		final IColor light = tek.toColor(1, EffectColorClient.STATUS_PANEL_BAR_LEFT);
		final IColor heavy = tek.toColor(1, EffectColorClient.STATUS_PANEL_BAR_RIGHT);
		// final IColor light = ImmutableIColor.setAlpha(tek.toColor(1), 255);
		// final IColor heavy = ImmutableIColor.blackify(light, 50);
		final HColorCenter<Color> hcc = game.getColorCenter();
		final Color fg = hcc.get(light);
		final Color bg = hcc.get(heavy);
		toDisplay.clear();
		final /* @Nullable */ IColor textColor = getEffectColor(animate, tek);
		toDisplay.append(getEffectText(animate, tek), textColor == null ? null : hcc.get(textColor));
		putBar(batch, x, y, fg, bg, remaining, duration, false, toDisplay, width);
		return true;
	}

	private void putElement(Batch batch, InRightPartElement e, float x, float y, float width, boolean highlight) {
		if (width <= 0 || e == null) {
			Global.errLog(Tags.STATUS, "Unexpected width when putting status panel: " + width);
			return;
		}

		final HColorCenter<Color> hcc = game.getColorCenter();
		final boolean ascii = game.isBackendAsciiOrPixels();
		if (!ascii)
			tileStack.clear();

		switch (e.getRightPartKind()) {
		case ALTAR:
			final Altar altar = (Altar) e;
			final AltarKind ak = altar.ak;
			if (!ascii)
				altar.pushTiles(tileMachine, pixelsDrawingConfig);
			putSymOrTileAndText(batch, Constants.ALTAR, hcc.get(ak.toColor()), game.getMessages().anAltar(ak),
					hcc.getWhite(), x, y, width, highlight);
			return;
		case CHEST:
			final Chest cs = (Chest) e;
			if (!ascii)
				cs.pushTiles(tileMachine, pixelsDrawingConfig);
			putSymOrTileAndText(batch, cs.getSymbol(), hcc.getFGColor(cs),
					game.getMessages().aChest(cs.openedByPlayer()), hcc.getWhite(), x, y, width, highlight);
			return;
		case FORGE:
			final Forge forge = (Forge) e;
			if (!ascii)
				forge.pushTiles(tileMachine, pixelsDrawingConfig);
			putSymOrTileAndText(batch, forge.getSymbol(), hcc.getFGColor(forge),
					game.getMessages().aForge(forge.getForgeKind()), hcc.getWhite(), x, y, width, highlight);
			return;
		case ANIMATE_ELEMENT:
			final IAnimate ae = (IAnimate) e;
			if (Animates.isHidden(ae))
				Global.errLog(Tags.GAME,
						"Showing an undiscovered (ninja I guess?) in the status panel. There's a bug.");
			putHealthBar(batch, ae, x, y, width, highlight);
			return;
		case BARREL: {
			toDisplay.clear();
			final BarrelRPE brpe = (BarrelRPE) e;
			/* The barrels's symbol */
			if (ascii)
				toDisplay.append(Constants.BARREL, hcc.getFGColor(brpe));
			else
				tileMachine.pushBarrel(brpe.t);
			toDisplay.append(' ', null);
			/* Some text */
			toDisplay.append(game.getMessages().aBarrel(brpe.t), hcc.getWhite());
			genericPut(batch, null, x, y, width, toDisplay, highlight);
			return;
		}
		case DOOR: {
			final DoorRPE drpe = (DoorRPE) e;
			toDisplay.clear();
			if (ascii)
				toDisplay.append(Constants.DOOR, drpe.closed ? hcc.get(drpe.bgColor) : hcc.getFGColor(drpe.door));
			else
				tileMachine.pushDoor(drpe.door);
			toDisplay.append(' ', null);
			toDisplay.append(game.getMessages().aDoor(drpe.closed), null);
			genericPut(batch, null, x, y, width, toDisplay, highlight);
			return;
		}
		case ITEM:
			putItem(batch, (Item) e, x, y, width, highlight);
			return;
		case BOOKSHELF:
		case ITEM_ON_RACK:
			final Item item = ((ItemOnWall) e).getItem();
			if (item != null)
				putItem(batch, item, x, y, width, highlight);
			else if (e.getRightPartKind() == RightPartKind.BOOKSHELF) {
				final Bookshelf bs = (Bookshelf) e;
				if (!ascii)
					tileMachine.pushBookshelf(bs);
				putSymOrTileAndText(batch, Constants.BOOKSHELF, hcc.getFGColor(bs), game.getMessages().aBookshelf(),
						hcc.getWhite(), x, y, width, highlight);
			}
			/* else do nothing */
			return;
		case STAIR: {
			final Stair stair = (Stair) e;
			toDisplay.clear();
			if (ascii)
				toDisplay.append(stair.getSymbol(), hcc.getArchOrEscapeOrStairColor());
			else
				tileMachine.pushStair(stair);
			toDisplay.append(' ', null);
			String str = null;
			final IMessages msgs = game.getMessages();
			switch (stair.getStairKind()) {
			case ARCH:
				str = msgs.aSpecialStair(true);
				break;
			case ESCAPE:
				str = msgs.aSpecialStair(false);
				break;
			case DOWN:
				str = msgs.aStair(true);
				break;
			case UP:
				str = msgs.aStair(false);
				break;
			}
			if (str == null && ascii)
				Global.errLog(Tags.MESSAGES, "Missing desc for " + stair.getStairKind());
			if (str != null)
				toDisplay.append(str, hcc.getWhite());
			genericPut(batch, null, x, y, width, toDisplay, highlight);
			return;
		}
		case STATUE: {
			final Statue statue = (Statue) e;
			if (!ascii)
				statue.pushTiles(tileMachine, pixelsDrawingConfig);
			putSymOrTileAndText(batch, statue.getSymbol(), hcc.getFGColor(statue), game.getMessages().aStatue(statue),
					hcc.getWhite(), x, y, width, highlight);
			return;
		}
		case TEXT_NOTE: {
			final TextNote tn = (TextNote) e;
			if (!ascii)
				tn.pushTiles(tileMachine, pixelsDrawingConfig);
			putSymOrTileAndText(batch, tn.getSymbol(), hcc.getFGColor(tn), game.getMessages().aTextNote(tn),
					hcc.getWhite(), x, y, width, highlight);
			return;
		}
		}
		throw Utils.newUnmatchedISE(e.getRightPartKind());
	}

	private void putSymOrTileAndText(Batch batch, char sym, Color symColor, String text, Color textColor, float x,
			float y, float width, boolean highlight) {
		toDisplay.clear();
		if (game.isBackendAsciiOrPixels())
			toDisplay.append(sym, symColor);
		toDisplay.append(' ', null);
		toDisplay.append(text, textColor);
		genericPut(batch, null, x, y, width, toDisplay, highlight);
	}

	private void putItem(Batch batch, Item item, float x, float y, float width, boolean highlight) {
		if (width <= 0)
			return;

		final HColorCenter<Color> hcc = game.getColorCenter();

		final int cellHeight = game.getSizeManager().cellPixelsHeight;
		GDXUtils.drawRectangle(batch, texture, hcc.getBlack(), x, y, width, cellHeight);

		final boolean ascii = game.isBackendAsciiOrPixels();
		if (!ascii)
			tileMachine.pushItem(item);
		final IColoredString<Color> display = game.getItemPresenter().present(item, 1, ascii);
		genericPut(batch, null, x, y, width, display, highlight);
	}

	/**
	 * @param bg
	 *            The background color to use, or {@code null} for black.
	 * @param tile
	 *            The tile to draw before {@code display}, or null.
	 */
	private void genericPut(Batch batch, /* @Nullable */Color bg, float x, float y, float width,
			IColoredString<Color> display, boolean highlight) {
		if (width <= 0)
			/* Should not happen */
			return;

		/* Paint the background */
		final HColorCenter<Color> colorCenter = game.getColorCenter();
		final SizeManager sizeManager = game.getSizeManager();
		GDXUtils.drawRectangle(batch, texture, bg == null ? colorCenter.getBlack() : bg, x, y, width,
				sizeManager.cellPixelsHeight);

		final Tile tile = tileStack == null || tileStack.isEmpty() ? null : tileStack.getLast();

		final float textx;
		final float textwidth;

		if (tile != null) {
			final PixelsMapBackend backend = (PixelsMapBackend) game.getMapBackend();
			backend.drawTile(batch, tile, colorCenter.getPixelsTheme(), x, y);
			textx = x + sizeManager.cellPixelsWidth;
			if (textx < 0)
				return;
			textwidth = width - sizeManager.cellPixelsWidth;
			if (textwidth < 0)
				return;
		} else {
			assert game.isBackendAsciiOrPixels();
			textx = x;
			textwidth = width;
		}

		drawText(batch, textx, y, textwidth, display, Align.left);
		if (highlight)
			drawMarginsAroundBar(batch, x, y, width);
	}

	/** A shared buffer */
	private final IColoredString<Color> toDisplay = IColoredString.Impl.create();
	private final IColoredString<Color> effects = IColoredString.Impl.create();

	private void putHealthBar(Batch batch, IAnimate ae, float x, float y, float width, boolean highlight) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final/* @Nullable */ILevelColors<Color> levelColors = hcc.getLevelColors();
		if (levelColors == null)
			/* We're initializing, should not happen */
			return;

		final Pair<Color, Color> healths = levelColors.getHealths();

		final int aeh = Math.max(0, ae.getHealth());
		final int aefh = Math.max(0, ae.getFullHealth());
		{
			final Color bg = healths.fst;
			final Color fg = healths.snd;

			final SPBarAction anim = getHealtBarAnimation(ae);
			if (anim != null) {
				final float percent = anim.percent;
				switch (anim.animation.getKind()) {
				case HEALTH_POTION:
					final HealthPotionAnimation hpa = (HealthPotionAnimation) anim.animation;
					/* Sanity checks */
					if (hpa.healthBefore <= aefh && hpa.healthAfter <= aefh && hpa.healthBefore < hpa.healthAfter
							&& 0 <= percent && percent <= 1 && 0 < hpa.healthAfter) {
						/* Sounds good */
						animateHealthOrLifePotion(batch, ae, x, y, width, fg, bg, percent, hpa.healthBefore,
								hpa.healthAfter, Boolean.TRUE);
						return;
					} else
						Global.errLog(Tags.ANIMATIONS, "Unexpected state when handling "
								+ hpa.getClass().getSimpleName() + ": " + hpa + " for " + ae);
					/* Fallback to default */
					break;
				case LIFE_POTION:
				case STONE_HEART_POTION:
					final Boolean healthOrLifeOrStoneHeart = anim.animation
							.getKind() == StatusPanelAnimationKind.LIFE_POTION ? Boolean.FALSE : null;
					final LifeOrStoneHeartPotionAnimation lpa = (LifeOrStoneHeartPotionAnimation) anim.animation;
					if (lpa.fullHealthBefore < lpa.fullHealthAfter) {
						/* Sounds good */
						animateHealthOrLifePotion(batch, ae, x, y, width, fg, bg, percent, lpa.fullHealthBefore,
								lpa.fullHealthAfter, healthOrLifeOrStoneHeart);
						return;
					} else
						Global.errLog(Tags.ANIMATIONS, "Unexpected state when handling "
								+ lpa.getClass().getSimpleName() + lpa + " for " + ae);
					/* Fallback to default */
					break;
				case VAMPIRISM:
					final VampirismAnimation va = (VampirismAnimation) anim.animation;
					final int fhp = va.getAnimate().getFullHealth();
					final int lowHP = Math.min(va.healthAfter, va.healthBefore);
					final int highHP = Math.max(va.healthAfter, va.healthBefore);
					if (lowHP != highHP && highHP <= fhp) {
						/* Sounds good */
						animateVampirism(batch, ae, x, y, width, fg, bg, percent, lowHP, highHP, fhp);
						return;
					} else
						Global.errLog(Tags.ANIMATIONS,
								"Unexpected state when handling " + va.getClass().getSimpleName() + va + " for " + ae);
					/* Fallback to default */
					break;
				}
			}
		}

		final Color bg;
		final Color fg;
		if (ae.getAttributes().hasEffect(EffectKind.STONE_HEART)) {
			bg = hcc.get(Colors.STONE_HEART_DARKER);
			fg = hcc.get(Colors.STONE_HEART);
		} else {
			bg = healths.fst;
			fg = healths.snd;
		}

		final float protectionWidth = drawProtection(batch, ae, x, y, width, aefh);
		assert protectionWidth <= width;
		final boolean text = prepareDisplayOfAnimateText(ae);
		assert text == !toDisplay.isEmpty();
		final boolean ascii = game.isBackendAsciiOrPixels();
		if (!ascii)
			tileMachine.pushAnimate(ae);
		putBar(batch, x, y, fg, bg, aeh, aefh, !ascii, toDisplay, width - protectionWidth);
		if (highlight)
			drawMarginsAroundBar(batch, x, y, width);
	}

	/**
	 * @param x
	 *            The bar's bottom left
	 * @param y
	 *            The bar's bottom left
	 * @param width
	 *            The bar's width
	 */
	private void drawMarginsAroundBar(Batch batch, float x, float y, float width) {
		final float barHeight = getBarRectangleHeight();
		final float margin = Math.min(5f, Math.max(1f, barHeight / 10));
		final Color white = game.getColorCenter().getWhite();
		/* Bottom rectangle */
		GDXUtils.drawRectangle(batch, texture, white, x, y, width, margin);
		/* Top rectangle */
		GDXUtils.drawRectangle(batch, texture, white, x, y + barHeight - margin, width, margin);
		/* Left rectangle */
		GDXUtils.drawRectangle(batch, texture, white, x, y, margin, barHeight);
		/* Right rectangle */
		GDXUtils.drawRectangle(batch, texture, white, x + width - margin, y, margin, barHeight);
	}

	/** @return Whether some text has to be displayed */
	private boolean prepareDisplayOfAnimateText(IAnimate ae) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		toDisplay.clear();
		boolean result = false;
		if (game.isBackendAsciiOrPixels()) {
			/* Show 'health' text */
			toDisplay.append(ae.getSymbol(), hcc.getFGColor(ae));
			final Color white = hcc.getWhite();
			toDisplay.append(':', white);

			final IMessages msgs = game.getMessages();
			if (ae.isPlayer())
				toDisplay.append(msgs.health(), white);
			else
				toDisplay.append(msgs.presentMonsterKind(ae.getMonsterKind()), white);
			result |= true;
		}
		result |= addEffects(ae);
		return result;
	}

	/**
	 * @param ae
	 * @return The width consumed by protection.
	 */
	private float drawProtection(Batch batch, IAnimate ae, float x, float y, float width, int aefh) {
		final Attributes attrs = ae.getAttributes();
		final IEffect protection = attrs.getEffect(EffectKind.PROTECTION);
		if (protection == null || !validProtection(protection))
			return 0.0f;
		/* Put protection on the right */
		/* Valid cast by 'validProtection' */
		final ProtectionEffect e = (ProtectionEffect) protection;
		final int absorb = e.getAbsorb();
		/* Valid by 'validProtection' */
		assert 0 < absorb;
		final float untouchedWidth = (width / (aefh + absorb)) * aefh;
		assert untouchedWidth <= width;
		final float protectionWidth = width - untouchedWidth;
		assert protectionWidth <= width;
		toDisplay.clear();
		final IMessages msgs = game.getMessages();
		toDisplay.append(msgs.presentEffectKind(EffectKind.PROTECTION, false));
		final HColorCenter<Color> hcc = game.getColorCenter();
		final Color pfg = hcc.get(EffectKind.PROTECTION.toColor(1, EffectColorClient.STATUS_PANEL_BAR_LEFT));
		putBar(batch, x + untouchedWidth, y, pfg, pfg, absorb, absorb, false, toDisplay, protectionWidth);
		return protectionWidth;
	}

	/** @return Whether an effect was shown */
	private boolean addEffects(IAnimate ae) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		effects.clear();

		final Color white = hcc.getWhite();
		final IMessages msgs = game.getMessages();

		if (!ae.isPlayer()) {
			final AI ai = ae.getAI();
			if (ai != null && ai.getState() == AIState.SLEEPING)
				addEffect(msgs.sleeping(), null);
		}

		if (0 < ae.getMonsterKind().getRegeneration()) {
			addEffect(msgs.regenerates(), null);
		}

		switch (ae.getTeam()) {
		case PLAYER:
			return false;
		case MONSTERS:
			break;
		case NEUTRAL:
			addEffect(msgs.neutral(), hcc.getNeutral());
			break;
		case PLAYER_ALLIES:
			addEffect(msgs.ally(), hcc.getWhite());
			break;
		}

		final Attributes attrs = ae.getAttributes();
		if (attrs != null) {
			for (EffectKind tek : EffectKind.values()) {
				final int level = attrs.getLevel(tek);
				/* 'false', coz we're sure it's a monster (see return from switch above) */
				if (0 < level && shouldShowEffect(tek, false)) {
					final IColor textColor = getEffectColor(ae, tek);
					addEffect(getEffectText(ae, tek), textColor == null ? null : hcc.get(textColor));
				}
			}
		}

		if (effects.isEmpty())
			return false;
		else {
			toDisplay.append(" (", white);
			toDisplay.append(effects);
			toDisplay.append(")", white);
			return true;
		}
	}

	private void addEffect(String text, /* @Nullable */ Color color) {
		if (!effects.isEmpty())
			effects.append(", ", null);
		effects.append(text, color);
	}

	/**
	 * @param fg
	 *            The left color, may be ignored because of stone heart
	 * @param bg
	 *            The right color, may be ignored because of stone heart
	 * @param healthOrLifeOrStoneHeart
	 *            true for health, false for life, null for stone heart
	 */
	private void animateHealthOrLifePotion(Batch batch, IAnimate ae, float x, float y, float width_, Color fg, Color bg,
			float percent, int lowHP, int highHP, Boolean healthOrLifeOrStoneHeart) {
		final float protectionWidth = drawProtection(batch, ae, x, y, width_, highHP);
		assert protectionWidth <= width_;
		final float width = width_ - protectionWidth;

		final float diff = highHP - lowHP;
		assert 0 <= diff;
		// This is the limit between the left and the right part
		final float curHealthLimit = lowHP + (diff * percent);
		assert curHealthLimit <= highHP;
		final float leftWidth;
		if (healthOrLifeOrStoneHeart != null && healthOrLifeOrStoneHeart.booleanValue()) {
			/* life or stone heart */
			final float fullHP = ae.getFullHealth();
			leftWidth = width * (curHealthLimit / fullHP);
		} else {
			/* health */
			final float leftWidthBase = width * (((float) lowHP) / ((float) highHP));
			final float rightWidthBase = width - leftWidthBase;
			leftWidth = leftWidthBase + (rightWidthBase * percent);
			assert leftWidth <= width;
		}
		/* Left part (growing one) */
		final float barRectangleHeight = getBarRectangleHeight();
		final HColorCenter<Color> hcc = game.getColorCenter();
		final boolean hasStoneHeart = Animates.drankStoneHeart(ae);
		GDXUtils.drawRectangle(batch, texture, hasStoneHeart ? hcc.get(Colors.STONE_HEART) : fg, x, y, leftWidth,
				barRectangleHeight);
		/* Right part (shrinking one) */
		if (leftWidth < width) {
			final Color rectColor;
			if (healthOrLifeOrStoneHeart == null || hasStoneHeart)
				/* Stone heart or health while a potion of stone heart has been drunk already */
				rectColor = hcc.get(Colors.STONE_HEART_DARKER);
			else if (healthOrLifeOrStoneHeart.booleanValue())
				/* Health */
				rectColor = bg;
			else
				/* Life */
				rectColor = game.getColorCenter().get(Potion.LIFE.getIColor());
			/* Right part (shrinking one) */
			GDXUtils.drawRectangle(batch, texture, rectColor, x + leftWidth, y, width - leftWidth, barRectangleHeight);
		}
		prepareDisplayOfAnimateText(ae);
		drawText(batch, x, y, width, toDisplay, Align.center);
	}

	private void animateVampirism(Batch batch, IAnimate ae, float x, float y, float width_, Color fg, Color bg,
			float percent, int lowHP, int highHP, int fullHP) {
		final float protectionWidth = drawProtection(batch, ae, x, y, width_, highHP);
		assert protectionWidth <= width_;
		final float width = width_ - protectionWidth;
		assert lowHP <= highHP;

		final float perPoint = width / fullHP;
		final float growing = percent * (highHP - lowHP);
		final float leftWidth = (lowHP + growing) * perPoint;
		final float rightWidth = width - leftWidth;
		final float barRectangleHeight = getBarRectangleHeight();
		GDXUtils.drawRectangle(batch, texture, fg, x, y, leftWidth, barRectangleHeight);
		GDXUtils.drawRectangle(batch, texture, bg, x + leftWidth, y, rightWidth, barRectangleHeight);

		prepareDisplayOfAnimateText(ae);
		drawText(batch, x, y, width, toDisplay, Align.center);
	}

	private void putBar(Batch batch, float x, float y, Color fg, Color bg, float current, float full, boolean showTile,
			/* @Nullable */ IColoredString<Color> display, float width) {
		putBarBG(batch, x, y, fg, bg, current, full, width);
		final float textx;
		final float textwidth;
		if (showTile) {
			assert !tileStack.isEmpty();
			final PixelsMapBackend backend = (PixelsMapBackend) game.getMapBackend();
			final SizeManager sizeManager = game.getSizeManager();
			final boolean someText = !toDisplay.isEmpty();
			final float tilex;
			final int halfCellWidth = sizeManager.cellPixelsWidth / 2;
			if (someText)
				tilex = x + halfCellWidth;
			else
				tilex = x + (width / 2) - halfCellWidth;
			backend.drawTile(batch, tileStack.getLast(), null, tilex, y);
			textx = x + sizeManager.cellPixelsWidth;
			textwidth = width - sizeManager.cellPixelsWidth;
		} else {
			textx = x;
			textwidth = width;
		}
		if (display != null)
			drawText(batch, textx, y, textwidth, display, Align.center);
	}

	/**
	 * @param x
	 *            The x-position to start.
	 * @param y
	 *            The y-position.
	 * @param fg
	 * @param bg
	 *            The background color. Only used if current < full;
	 * @param current
	 *            The value of the effect being considered, now.
	 * @param full
	 *            The maximum that {@code current} could be.
	 * @param width
	 *            The number of pixels that the bar should span.
	 */
	private void putBarBG(Batch batch, float x, float y, Color fg, Color bg, float current, float full, float width) {
		final float barHeight = getBarRectangleHeight();

		/* foreground color (left) */
		GDXUtils.drawRectangle(batch, texture, fg, x, y, width, barHeight);

		assert current <= full;

		if (current < full) {
			final float f = width / full;
			final float fgEnd = f * current;
			assert fgEnd <= width;
			if (fgEnd < width) {
				/* Background (right) */
				GDXUtils.drawRectangle(batch, texture, bg, x + fgEnd + 1, y, width - fgEnd, barHeight);
			}
		}
	}

	/**
	 * @param batch
	 * @param x
	 *            Where to draw
	 * @param y
	 *            Where to draw
	 * @param width
	 *            Available width to draw
	 * @param string
	 *            What to draw
	 */
	private void drawText(Batch batch, float x, float y, float width, IColoredString<Color> string, int align) {
		final int cellHeight = game.getSizeManager().cellPixelsHeight;
		final GlyphLayout glyph = Pools.obtain(GlyphLayout.class);
		final String sent = string.presentWithMarkup(markup);
		glyph.setText(font, sent, 0, sent.length(),
				/* For markupless parts of 'string' */game.getColorCenter().getWhite(), width, align,
				/* do not wrap */ false, "…");
		final float finaly = y + cellHeight - font.getDescent();
		// System.out.println("Drawing " + string + " at " + x + "," + finaly);
		font.draw(batch, glyph, x, finaly);
		Pools.free(glyph);
	}

	private String getEffectText(IAnimate animate, EffectKind tek) {
		final IMessages msgs = game.getMessages();
		switch (tek) {
		case POISONED:
			if (Animates.isPoisonedToDeath(animate))
				return msgs.poisonedToDeath();
			//$FALL-THROUGH$
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case MASTER_OF_RATS_POISONOUS:
		case MONOCHROMATISM:
		case NEGATED:
		case ON_FIRE:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case POISON_IMMUNE:
		case PROTECTION:
		case RELOADING:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			/* The default */
			return msgs.presentEffectKind(tek, true);
		}
		throw Exceptions.newUnmatchedISE(tek);
	}

	private /* @Nullable */ IColor getEffectColor(IAnimate animate, EffectKind tek) {
		switch (tek) {
		case POISONED:
			if (Animates.isPoisonedToDeath(animate) && animate.isPlayer())
				return com.hgames.lib.color.Colors.RED;
			//$FALL-THROUGH$
		case AIMING:
		case BLOOD_LUST:
		case DASH_COOLDOWN:
		case FURY:
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case MASTER_OF_RATS_POISONOUS:
		case MONOCHROMATISM:
		case NEGATED:
		case ON_FIRE:
		case PARALYSIS:
		case PERMANENTLY_TELEPATHIC:
		case POISON_IMMUNE:
		case PROTECTION:
		case RELOADING:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case STONE_HEART:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
			/* The default */
			return tek.toColor(1, animate.isPlayer() ? EffectColorClient.STATUS_PANEL_BAR_TEXT_PLAYER
					: EffectColorClient.STATUS_PANEL_BAR_TEXT_MONSTER);
		}
		throw Exceptions.newUnmatchedISE(tek);
	}

	/**
	 * @param animate
	 * @return The first action concerning {@code animate} that concerns its health
	 *         bar. Returning only the first one is correct, because there should
	 *         never be more than 1 such action.
	 */
	private /* @Nullable */ SPBarAction getHealtBarAnimation(IAnimate animate) {
		if (animate == null) {
			assert false;
			return null;
		}
		final Array<Action> actions = getActions();
		if (actions == null)
			return null;
		for (int i = 0; i < actions.size; i++) {
			final Action action = actions.get(i);
			if (action instanceof SPBarAction) {
				final SPBarAction spba = (SPBarAction) action;
				if (animate.equals(spba.animation.getAnimate()))
					return spba;
			}
		}
		return null;
	}

	private boolean isHighlighted(InRightPartElement elem) {
		if (elem == null)
			return false;
		if (externalHighlights == null || externalHighlights.isEmpty())
			return false;
		switch (elem.getRightPartKind()) {
		case ALTAR:
		case CHEST:
		case FORGE:
		case ANIMATE_ELEMENT:
		case ITEM:
		case STAIR:
		case STATUE:
		case TEXT_NOTE:
			return externalHighlights.contains(elem);
		case BARREL: {
			final BarrelRPE brpe = (BarrelRPE) elem;
			final int sz = externalHighlights.size();
			for (int i = 0; i < sz; i++) {
				final InRightPartElement hl = externalHighlights.get(i);
				if (hl.getRightPartKind() != InRightPartElement.RightPartKind.BARREL)
					continue;
				final BarrelRPE hlBarrel = (BarrelRPE) hl;
				if (hlBarrel.coord.equals(brpe.coord))
					return true;
			}
			return false;
		}
		case DOOR: {
			final DoorRPE drpe = (DoorRPE) elem;
			final int sz = externalHighlights.size();
			for (int i = 0; i < sz; i++) {
				final InRightPartElement hl = externalHighlights.get(i);
				if (hl.getRightPartKind() != InRightPartElement.RightPartKind.DOOR)
					continue;
				final DoorRPE hlDoor = (DoorRPE) hl;
				if (hlDoor.door.equals(drpe.door))
					return true;
			}
			return false;
		}
		case BOOKSHELF:
		case ITEM_ON_RACK:
			final Item item = ((ItemOnWall) elem).getItem();
			if (item != null)
				return externalHighlights.contains(item);
			else if (elem.getRightPartKind() == RightPartKind.BOOKSHELF) {
				final Bookshelf bs = (Bookshelf) elem;
				return externalHighlights.contains(bs);
			}
			/* else do nothing */
			return false;
		}
		throw Utils.newUnmatchedISE(elem.getRightPartKind());
	}

	private float getBarRectangleHeight() {
		return game.getSizeManager().cellPixelsHeight;
	}

	/**
	 * @param kind
	 * @param playerOrMonster
	 * @return Whether to show a bar for the player/text for monsters, for effect
	 *         {@code kind}.
	 */
	private static boolean shouldShowEffect(EffectKind kind, boolean playerOrMonster) {
		switch (kind) {
		case NEGATED:
			/*
			 * The effect of this effect is shown in another manner (light source capacity
			 * is removed).
			 */
		case PROTECTION:
			/* Protection is drawn with {@link #drawProtection} */
			return false;
		case PERMANENTLY_TELEPATHIC:
			/* It's visible in the map panel */
			return false;
		case STONE_HEART:
			/* Life bar is grey */
			return false;
		case BLOOD_LUST:
		case DASH_COOLDOWN:
			// Show only for players
			return playerOrMonster;
		case AIMING:
		case RELOADING:
			// Show only for monsters
			return !playerOrMonster;
		case FURY: // Shown with overlay, but bar shows duration
		case HATCHING:
		case LAYING_EGG:
		case MANY_COLORS:
		case MONOCHROMATISM:
		case ON_FIRE:
		case PARALYSIS:
		case POISONED:
		case MASTER_OF_RATS_POISONOUS:
		case POISON_IMMUNE:
		case SLOWNESS:
		case SPECIAL_ATTACK_COOLDOWN:
		case TELEPATHY:
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			return true;
		}
		throw Utils.newUnmatchedISE(kind);
	}

	private static boolean validProtection(IEffect e) {
		if (e instanceof ProtectionEffect) {
			final ProtectionEffect pe = (ProtectionEffect) e;
			return 0 < pe.getAbsorb();
		} else {
			Utils.logUnexpectedType(Tags.GAME, e, ProtectionEffect.class);
			return false;
		}
	}

	/**
	 * @author smelC
	 */
	private static class SPBarAction extends TemporalAction {

		protected final StatusPanelAnimation animation;
		protected float percent = 0;

		protected SPBarAction(float duration, StatusPanelAnimation animation) {
			super(duration);
			this.animation = animation;
		}

		@Override
		protected void update(float percent_) {
			this.percent = percent_;
		}

	}
}
