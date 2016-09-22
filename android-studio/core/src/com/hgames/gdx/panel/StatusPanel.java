package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Pools;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.InRightPartElement;
import com.hgames.shared.InRightPartElement.BarrelRPE;
import com.hgames.shared.InRightPartElement.DoorRPE;
import com.hgames.shared.Pair;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.BarrelColorProvider;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.AltarOrChestOrForge;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes.Effect;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithCoord;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.panel.IStatusPanel;
import com.hgames.shared.team.Team;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidmath.Coord;

/**
 * The panel that is below the map, that displays the player's information on
 * the left, and the monsters/items on the right. At the very left, it has the
 * ON/OFF button that brings the {@link ResumeSaveQuitScreen}.
 * 
 * @author smelC
 */
public class StatusPanel extends Actor implements IStatusPanel {

	protected final GDXGame game;
	protected final IAnimateElement player;
	protected final BitmapFont font;
	/** The number of (map) cells that this panel spans */
	protected final int cellsHeight;
	protected final int cellsWidth;

	protected final Texture texture;

	protected /* @Nullable */ List<? extends InRightPartElement> rightPart;

	private final GDXMarkup markup = new GDXMarkup();

	public StatusPanel(GDXGame game, IAnimateElement player) {
		this.game = game;
		this.player = player;

		final SizeManager szm = game.getSizeManager();

		this.cellsWidth = szm.getStatusPanelHorizontalCells();
		this.cellsHeight = szm.getStatusPanelVerticalCells();

		setSize(cellsWidth * szm.cellWidth, cellsHeight * szm.cellHeight);

		this.font = game.getPanelBuilder().serifFontForCellSize(szm.cellWidth);

		final Pixmap tmp = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
		tmp.setColor(Color.WHITE);
		tmp.fill();
		this.texture = new Texture(1, 1, Pixmap.Format.RGBA8888);
		texture.draw(tmp, 0, 0);
		tmp.dispose();
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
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

	public void dispose() {
		texture.dispose();
	}

	private void drawPlayerPart(Batch batch) {
		final float width = getPlayerPartWidth();
		if (width == 0)
			/* Defense */
			return;
		final int cellHeight = game.getSizeManager().cellHeight;
		float y = getStartingY();
		final float x = getX();
		putHealthBar(batch, player, x, y, width);
		y -= cellHeight;

		if (cellsHeight == 1)
			return;

		final List<Effect> effects = player.getAttributes().toEffects();
		final int bound = effects.size();

		for (int i = 0; i < bound && i + 1 < cellsHeight && 0 <= y; i++, y -= cellHeight)
			putPlayerEffect(batch, effects.get(i), x, y, width);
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
			columnWidth = (rightPartWidth
					- (1 < currentNumberOfColums ? ((currentNumberOfColums - 1) * margin) : 0))
					/ currentNumberOfColums;
		}

		if (currentNumberOfColums == 0) {
			Global.log(SquidTags.LAYOUT, "I ended up with 0 columns for the right part", true);
			return;
		}

		int j = 0;
		float x = getX() + getPlayerPartWidth() + getMarginBetweenParts();
		final float lastPossibleX = getX() + getWidth() - getMinimumColumnWidth();
		final int marginBetweenColumns = getMarginBetweenColumns();
		for (int i = 0; i < currentNumberOfColums && j < nb && x <= lastPossibleX; i++) {
			putElementsVertically(batch, x, columnWidth, rightPart, j, Math.min(j + cellsHeight, nb));
			x += columnWidth;
			x += marginBetweenColumns;
			j += cellsHeight;
		}
	}

	/**
	 * Use this method to forward events from this panel to the map.
	 * 
	 * @param mil
	 *            The {@link MapInputListener} in use.
	 */
	public void setMapListener(final InputListener mil) {
		addListener(new InputListener() {

			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				return mil.touchDown(event, x, y, pointer, button);
			}

			@Override
			public void touchUp(InputEvent event, float gdxx, float gdxy, int pointer, int button) {
				/*
				 * We wanna forward to the map input listener, exactly as if it
				 * was larger and the player clicked in its low area. Except for
				 * the ON/OFF button.
				 */
				final Coord last = getLastBotLeftMapCellDrawn();
				if (last == null)
					/* Cannot do */
					return;
				final IGameMenusManager mm = game.getMenusManager();
				if (mm.isSomeMenuOpen()) {
					/* Like unrecognized stuff in GameInputProcessor */
					mm.closeAnyMenu();
					return;
				}
				final SizeManager sizeManager = game.getSizeManager();
				/* (gdxx,gdxy) is in libgdx coordinates, let's convert it */
				final int x = MathUtils.floor(gdxx / sizeManager.cellWidth);
				final int y = MathUtils.floor(gdxy / sizeManager.cellHeight);
				/* last.y + y: in Squid coordinates, a lower y is larger */
				mil.touchUp(event, last.x + x, last.y + y, pointer, button);
			}
		});
	}

	/**
	 * @return The last cell (most bottomleft) that got drawn on the map.
	 */
	protected/* @Nullable */Coord getLastBotLeftMapCellDrawn() {
		final Level<?> l = game.getCurrentLevel();
		return l == null ? null : l.getLastBotLeftCellMapDrawn();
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
	 */
	private void putElementsVertically(Batch batch, float x, float width,
			List<? extends InRightPartElement> monsters, int start, int end) {
		assert start <= end;
		final SizeManager szm = game.getSizeManager();
		final int cellHeight = szm.cellHeight;
		float y = getStartingY();
		for (int i = start; i < end && 0 <= y; i++, y -= cellHeight) {
			final InRightPartElement next = monsters.get(i);
			if (next != null)
				putElement(batch, next, x, y, width);
		}
	}

	private float getRightPartWidth() {
		/* Math.max is a defense */
		return Math.max(0, getWidth() - (getMarginBetweenParts() + getPlayerPartWidth()));
	}

	private float getStartingY() {
		return getY() + getHeight() - game.getSizeManager().cellHeight;
	}

	private int getMinimumColumnWidth() {
		return game.getSizeManager().cellWidth * 3;
	}

	private int getMarginBetweenParts() {
		return Math.max(getMarginBetweenColumns() * 2, game.getSizeManager().cellWidth / 2);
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
	private void putPlayerEffect(Batch batch, Effect next, float x, float y, float width) {
		final IColor light = IColor.Impl.setAlpha(next.tek.toColor(1), 255);
		final IColor heavy = IColor.Impl.blackify(light, 50);
		final HColorCenter<Color> hcc = game.getColorCenter();
		final Color fg = hcc.get(light);
		final Color bg = hcc.get(heavy);
		toDisplay.clear();
		toDisplay.append(game.getGlobal().messages.presentEffectKind(next.tek), null);
		putBar(batch, x, y, fg, bg, next.remaining, next.duration, toDisplay, width);
	}

	private void putElement(Batch batch, InRightPartElement e, float x, float y, float width) {
		if (width <= 0 || e == null) {
			Global.errLog(Tags.STATUS, "Unexpected width when putting status panel: " + width);
			return;
		}

		switch (e.getRightPartKind()) {
		case ALTAR:
		case CHEST:
		case FORGE:
			putACF(batch, (AltarOrChestOrForge) e, null, x, y, width);
			return;
		case ANIMATE_ELEMENT:
			final IAnimateElement ae = (IAnimateElement) e;
			if (IAnimateElement.Util.isHidden(ae))
				Global.errLog(Tags.GAME,
						"Showing an undiscovered (ninja I guess?) in the status panel. There's a bug.");
			putHealthBar(batch, ae, x, y, width);
			return;
		case BARREL: {
			final HColorCenter<Color> hcc = game.getColorCenter();

			toDisplay.clear();
			final BarrelRPE brpe = (BarrelRPE) e;
			/* The barrels's symbol */
			toDisplay.append(Constants.BARREL, hcc.getFGColor(BarrelColorProvider.of(brpe.t)));
			toDisplay.append(' ', null);
			/* Some text */
			toDisplay.append(game.getGlobal().messages.aBarrel(brpe.t), hcc.getWhite());

			genericPut(batch, null, x, y, width, toDisplay);
			return;
		}
		case DOOR: {
			final DoorRPE drpe = (DoorRPE) e;
			final HColorCenter<Color> hcc = game.getColorCenter();
			toDisplay.clear();
			toDisplay.append(Constants.DOOR, drpe.closed ? hcc.get(drpe.bgColor)
					: hcc.getFGColor(drpe.stack.getFGColorProvider(null)));
			toDisplay.append(' ', null);
			toDisplay.append(game.getGlobal().messages.aDoor(drpe.closed), null);
			genericPut(batch, null, x, y, width, toDisplay);
			return;
		}
		case ITEM_WITH_COORD:
			putItem(batch, ((ItemWithCoord) e).t, x, y, width);
			return;
		case STAIR_OR_SPECIAL_WITH_COORD: {
			final HColorCenter<Color> hcc = game.getColorCenter();
			final StairOrSpecialWithCoord stairOrSpecial = ((StairOrSpecialWithCoord) e);
			toDisplay.clear();
			toDisplay.append(stairOrSpecial.t.toChar(), hcc.getArchOrEscapeOrStairColor());
			toDisplay.append(' ', null);
			String str = null;
			final IMessages msgs = game.getGlobal().messages;
			switch (stairOrSpecial.t) {
			case ARCH:
				str = msgs.aSpecialStair(true);
				break;
			case ESCAPE:
				str = msgs.aSpecialStair(false);
				break;
			case STAIR_DOWN:
				str = msgs.aStair(true);
				break;
			case STAIR_UP:
				str = msgs.aStair(false);
				break;
			}
			if (str == null)
				throw Utils.newUnmatchedISE(stairOrSpecial.t);
			toDisplay.append(str, hcc.getWhite());
			genericPut(batch, null, x, y, width, toDisplay);
			return;
		}
		}
		throw Utils.newUnmatchedISE(e.getRightPartKind());
	}

	private void putItem(Batch batch, Item item, float x, float y, float width) {
		if (width <= 0)
			return;

		final HColorCenter<Color> hcc = game.getColorCenter();

		final int cellHeight = game.getSizeManager().cellHeight;
		drawRectangle(batch, hcc.getBlack(), x, y, width, cellHeight);

		final IMessages messages = game.getGlobal().messages;

		final IColoredString<IColor> display = item.presentInInventory(hcc, messages);
		genericPut(batch, null, x, y, width, hcc.translate(display));
	}

	private void putACF(Batch batch, AltarOrChestOrForge acf, /* @Nullable */Color bg, float x, float y,
			float width) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		toDisplay.clear();
		final Color white = hcc.getWhite();

		switch (acf.getACFKind()) {
		case ALTAR:
			final Altar.AltarKind ak = ((Altar) acf).ak;
			toDisplay.append(Constants.ALTAR, hcc.get(ak.toColor()));
			toDisplay.append(' ', null);
			toDisplay.append(game.getGlobal().messages.anAltar(ak), white);
			break;
		case CHEST:
			final ChestState cs = (ChestState) acf;
			toDisplay.append(cs.getSymbol(), hcc.getFGColor(cs));
			toDisplay.append(' ', null);
			toDisplay.append(game.getGlobal().messages.aChest(cs.openedByPlayer()), white);
			break;
		case FORGE:
			final Forge forge = (Forge) acf;
			toDisplay.append(Constants.FORGE, hcc.getFGColor(forge));
			toDisplay.append(' ', null);
			toDisplay.append(game.getGlobal().messages.aForge(forge.getForgeKind()), white);
			break;
		}

		genericPut(batch, null, x, y, width, toDisplay);
	}

	/**
	 * @param bg
	 *            The background color to use, or {@code null} for black.
	 */
	private void genericPut(Batch batch, /* @Nullable */Color bg, float x, float y, float width,
			IColoredString<Color> display) {
		if (width <= 0)
			/* Should not happen */
			return;

		/* Paint the background */
		drawRectangle(batch, bg == null ? game.getColorCenter().getBlack() : bg, x, y, width,
				game.getSizeManager().cellHeight);

		drawText(batch, x, y, width, display);
	}

	/** A shared buffer */
	private final IColoredString<Color> toDisplay = IColoredString.Impl.create();

	private void putHealthBar(Batch batch, IAnimateElement ae, float x, float y, float width) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final/* @Nullable */ILevelColors<Color> levelColors = hcc.getLevelColors();
		if (levelColors == null)
			/* We're initializing, should not happen */
			return;

		final Pair<Color, Color> healths = levelColors.getHealths();
		final Color bg = healths.fst;
		final Color fg = healths.snd;

		toDisplay.clear();
		toDisplay.append(ae.getSymbol(), hcc.getFGColor(ae));
		final Color white = hcc.getWhite();
		toDisplay.append(':', white);

		final IMessages msgs = game.getGlobal().messages;
		if (ae.isPlayer())
			toDisplay.append(msgs.health(), white);
		else {
			toDisplay.append(msgs.presentMonsterKind(ae.getMonsterKind()), white);
			if (ae.getTeam() == Team.NEUTRAL)
				toDisplay.append(" (" + msgs.neutral() + ")", hcc.get(0, 0, 255));
		}

		putBar(batch, x, y, fg, bg, Math.max(0, ae.getHealth()), ae.getFullHealth(), toDisplay, width);
	}

	private void putBar(Batch batch, float x, float y, Color fg, Color bg, float current, float full,
			IColoredString<Color> display, float width) {
		putBarBG(batch, x, y, fg, bg, current, full, width);
		drawText(batch, x, y, width, display);
	}

	/**
	 * @param x
	 *            The x-position to start.
	 * @param y
	 *            The y-position.
	 * @param fg
	 * @param bg
	 * @param current
	 *            The value of the effect being considered, now.
	 * @param full
	 *            The maximum that {@code current} could be.
	 * @param width
	 *            The number of pixels that the bar should span.
	 */
	private void putBarBG(Batch batch, float x, float y, Color fg, Color bg, float current, float full,
			float width) {
		final SizeManager szm = game.getSizeManager();

		/* foreground color (left) */
		drawRectangle(batch, fg, x, y, width, szm.cellHeight);

		assert current <= full;

		if (current != full) {
			final float f = width / full;
			final float fgEnd = f * current;
			assert fgEnd <= width;
			if (fgEnd < width) {
				/* Background (right) */
				drawRectangle(batch, bg, x + fgEnd + 1, y, width - fgEnd, szm.cellHeight);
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
	private void drawText(Batch batch, float x, float y, float width, IColoredString<Color> string) {
		final int cellHeight = game.getSizeManager().cellHeight;
		final GlyphLayout glyph = Pools.obtain(GlyphLayout.class);
		final String toDisplay = string.presentWithMarkup(markup);
		glyph.setText(font, toDisplay, 0, toDisplay.length(), game.getColorCenter().getWhite(), width,
				Align.center, /* do not wrap */ false, "…");
		final float finaly = y + cellHeight - font.getDescent();
		// System.out.println("Drawing " + string + " at " + x + "," + finaly);
		font.draw(batch, glyph, x, finaly);
		Pools.free(glyph);
	}

	private void drawRectangle(Batch batch, Color color, float x, float y, float width, float height) {
		final Color save = batch.getColor();
		batch.setColor(color);
		// System.out.println("Drawing a rectangle at " + x + "," + y + ": " +
		// width + "," + height);
		batch.draw(texture, x, y, width, height);
		batch.setColor(save);
	}
}
