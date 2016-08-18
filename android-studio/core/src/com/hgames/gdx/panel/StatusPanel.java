package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.gdx.screen.ResumeSaveQuitScreen;
import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.InRightPartElement;
import com.hgames.shared.InRightPartElement.BarrelRPE;
import com.hgames.shared.InRightPartElement.DoorRPE;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.BarrelColorProvider;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IAnimateElement.Attributes.Effect;
import com.hgames.shared.gridelement.IInanimateElement.ChestStateWithCoord;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithCoord;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.panel.IStatusPanel;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.Direction;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidmath.Coord;

/**
 * The panel that is below the map, that displays the player's information on
 * the left, and the monsters/items on the right. At the very left, it has the
 * ON/OFF button that brings the {@link ResumeSaveQuitScreen}.
 * 
 * @author smelC
 */
public abstract class StatusPanel<T> extends GroupCombinedPanel<T> implements IStatusPanel {

	protected final Game<T> game;

	protected final IAnimateElement player;

	/** The width of the panel for the player */
	protected final int playerWidth;
	/** The width of the panel for the monsters */
	protected final int monstersWidth;

	protected final T low;
	protected final T high;

	/** The width of this panel. */
	protected final int gridWidth;

	/** The height of this panel. */
	protected final int gridHeight;

	protected final boolean upb;

	/* Otherwise it means 'align center' */
	protected static final boolean ALIGN_LEFT = true;

	protected StatusPanel(Game<T> game, IAnimateElement player) {
		this.game = game;
		this.player = player;

		final IColorCenter<T> icc = game.getColorCenter();
		final SizeManager sizeManager = game.getSizeManager();

		this.low = icc.get(255, 0, 0);
		this.high = icc.get(85, 0, 255);

		final int w = sizeManager.getStatusPanelHorizontalCells();
		final int h = sizeManager.getStatusPanelVerticalCells();

		this.gridWidth = w;
		this.gridHeight = h;

		this.upb = usePowerButton();

		final int wdiv2 = w / 2;
		if (wdiv2 * 2 == w) {
			/* -2 for the ON/OFF area */
			this.playerWidth = wdiv2 - (upb ? 2 : 0);
			/* -1 for the center margin */
			this.monstersWidth = wdiv2 - 1;
		} else {
			/* -2 for the ON/OFF area */
			this.playerWidth = wdiv2 - (upb ? 2 : 0);
			this.monstersWidth = wdiv2;
		}

		assert this.gridWidth == (upb ? 2 : 0) + this.playerWidth + 1 + this.monstersWidth;

		/*
		 * Cannot call put() yet, because panels aren't built. Panels cannot be
		 * built, because the #game field hasn't been set in the subclass yet.
		 */
	}

	public void drawPowerButton(Batch batch) {
		/* Do not use SquidPanel facility for images. This is simpler. */
		if (upb) {
			batch.begin();
			batch.draw(getPowerTextureRegion(), getX(), getY(), fg.cellWidth(), fg.cellWidth());
			batch.end();
			return;
		}
	}

	/**
	 * Put on the display the part of the player.
	 */
	@Override
	public final void putPlayerPart() {
		if (bg == null) {
			assert fg == null;
			initPanels();
		}

		final int offset = usePowerButton() ? 2 : 0;

		int y = 0;
		putHealthBar(player, offset, y, playerWidth);
		y++;

		if (gridHeight == 1)
			return;

		final Iterator<Effect> effects = player.getAttributes().toEffects().iterator();
		final T black = game.getColorCenter().getBlack();

		while (y < gridHeight) {
			if (effects.hasNext()) {
				final boolean put = putPlayerEffect(effects.next(), offset, y, playerWidth);
				if (put)
					y++;
			} else {
				/* Clear, in case there was an effect before */
				for (int i = 0; offset + i < playerWidth; i++)
					put(offset + i, y, ' ', black, black);
				y++;
			}
		}
	}

	@Override
	public void putRightPart(List<? extends InRightPartElement> elements) {
		if (bg == null) {
			assert fg == null;
			initPanels();
		}

		final int nb = elements.size();
		final int minColumnWidth = 4;

		if (nb <= gridHeight) {
			/* Display them vertically */
			putRightPartVertically(0, monstersWidth, elements);
		} else {
			/* Display in multiple columns */
			if (monstersWidth <= minColumnWidth) {
				/* We're doomed, display them vertically */
				putRightPartVertically(0, monstersWidth, elements);
			} else {
				int chosenColumnWidth = monstersWidth / 2;
				while (minColumnWidth <= chosenColumnWidth) {
					final int nbColumns = monstersWidth / chosenColumnWidth;
					/*
					 * The width required for this number of columns, taking the
					 * margin between columns into accoumt.
					 */
					final int neededWidth = /* first column */ chosenColumnWidth
							+ /* next columns */ Math.max(1, (nbColumns - 1)) * (chosenColumnWidth + 1);
					if (monstersWidth < neededWidth) {
						chosenColumnWidth--;
						continue;
					}
					final int nbDisplayed = nbColumns * gridHeight;
					final boolean fitAll = nb <= nbDisplayed;
					if (fitAll)
						break;
					else {
						/* Reduce column width */
						chosenColumnWidth--;
						continue;
					}
				}
				if (chosenColumnWidth < minColumnWidth)
					/* Loop before never breaked */
					chosenColumnWidth = minColumnWidth;
				/* +2 for the ON/OFF area +1 for the player/monster margin */
				int x = playerWidth + (upb ? 2 : 0) + 1;
				final Iterator<? extends InRightPartElement> it = elements.iterator();
				int y = 0;
				/*
				 * We need to check there's still space for this column, because
				 * we do not account for the margin between columns in our
				 * computations.
				 */
				while (it.hasNext() && (/*
										 * still space for this column
										 */ (x + chosenColumnWidth) <= gridWidth)) {
					assert 0 <= y && y < gridHeight;
					final InRightPartElement rpe = it.next();
					final boolean put = putElement(rpe, x, y, chosenColumnWidth);
					if (put) {
						if (y == gridHeight - 1) {
							/* Go to next column */
							x += chosenColumnWidth
									+ /* margin between columns */ 1;
							y = 0;
						} else
							/* Go lower */
							y++;
					}
				}
			}
		}
	}

	@Override
	public void clearRightPart() {
		final T black = game.getColorCenter().getBlack();
		for (int x = playerWidth + 1; x < gridWidth; x++) {
			for (int y = 0; y < gridHeight; y++) {
				putBG(x, y, black);
				putFG(x, y, ' ', black);
			}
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
				if (x <= 1 && y <= 1 && upb) {
					Global.infoLog(Tags.MENUS, "Receiving touch up on Power button");
					/* The ON/OFF button */
					mm.closeAnyMenu();
					mm.openResumeSaveQuitMenu(Direction.NONE);
				} else {
					/* last.y + y: in Squid coordinates, a lower y is larger */
					mil.touchUp(event, last.x + x, last.y + y, pointer, button);
				}
			}
		});
	}

	public boolean isActing() {
		return (bg != null && bg.hasActiveAnimations()) || (fg != null && fg.hasActiveAnimations());
	}

	/**
	 * @return The last cell (most bottomleft) that got drawn on the map.
	 */
	protected/* @Nullable */Coord getLastBotLeftMapCellDrawn() {
		final Level<?> l = game.getCurrentLevel();
		return l == null ? null : l.getLastBotLeftCellMapDrawn();
	}

	/* Don't call this method, use this.upb instead */
	protected static boolean usePowerButton() {
		switch (Gdx.app.getType()) {
		case Applet:
		case Desktop:
		case HeadlessDesktop:
		case WebGL:
			return false;
		case Android:
		case iOS:
			/* Do that on phones, where the screen is small */
			return true;
		}
		throw Utils.newUnmatchedISE(Gdx.app.getType());
	}

	/**
	 * @param x
	 *            The offset at which to put {@code monsters}, relative to the
	 *            monsters-part.
	 * @param width
	 *            The width for the display
	 * @param monsters
	 */
	private void putRightPartVertically(int x, int width, Collection<? extends InRightPartElement> monsters) {
		final Iterator<? extends InRightPartElement> it = monsters.iterator();
		/* +2 for the ON/OFF area +1 for the player/monster margin */
		final int px = (upb ? 2 : 0) + playerWidth + x + 1;
		int y = 0;
		while (it.hasNext() && y < gridHeight) {
			final InRightPartElement next = it.next();
			final boolean put = putElement(next, px, y, width);
			if (put)
				y++;
			else
				Global.infoLog(Tags.STATUS, "Cannot display " + next
						+ " in status panel, its text is too wide. This is not a bug.");
		}
	}

	private boolean putPlayerEffect(Effect next, int x, int y, int nbCells) {
		if (next.remaining <= 0)
			return false;
		final List<T> colors = new ArrayList<T>(2);
		{
			final IColor light = IColor.Impl.setAlpha(next.tek.toColor(1), 255);
			final IColor heavy = IColor.Impl.blackify(light, 50);
			final HColorCenter<T> hcc = game.getColorCenter();
			colors.add(hcc.get(light));
			colors.add(hcc.get(heavy));
		}
		return putBar(x, y, colors, next.remaining, next.duration,
				IColoredString.Impl.<T> create(game.getGlobal().messages.presentEffectKind(next.tek), null),
				nbCells);
	}

	/**
	 * @return Whether the element was put
	 */
	private boolean putElement(InRightPartElement e, int x, int y, int width) {
		if (width == 0 || gridWidth <= x) {
			Global.errLog(Tags.STATUS, "Unexpected width when putting status panel: " + width);
			return false;
		}
		if (gridWidth <= x) {
			Global.errLog(Tags.STATUS, "Unexpected x-value when putting status panel: " + x);
			return false;
		}

		switch (e.getRightPartKind()) {
		case ALTAR: {
			final Altar.AltarKind ak = ((Altar) e).ak;
			final IColoredString<T> buf = IColoredString.Impl.create();
			final HColorCenter<T> hcc = game.getColorCenter();
			buf.append(Constants.ALTAR, hcc.get(ak.toColor()));
			buf.append(' ', null);
			buf.append(game.getGlobal().messages.anAltar(ak), null);
			return genericPut(null, x, y, width, buf);
		}
		case ANIMATE_ELEMENT:
			final IAnimateElement ae = (IAnimateElement) e;
			if (IAnimateElement.Util.isHidden(ae))
				Global.errLog(Tags.GAME,
						"Showing an undiscovered (ninja I guess?) in the status panel. There's a bug.");
			putHealthBar(ae, x, y, width);
			return true;
		case BARREL: {
			final HColorCenter<T> hcc = game.getColorCenter();

			final IColoredString<T> buf = IColoredString.Impl.create();
			final BarrelRPE brpe = (BarrelRPE) e;
			/* The barrels's symbol */
			buf.append(Constants.BARREL, hcc.getColor(BarrelColorProvider.of(brpe.t)));
			buf.append(' ', null);
			/* Some text */
			buf.append(game.getGlobal().messages.aBarrel(brpe.t), hcc.getWhite());

			return genericPut(null, x, y, width, buf);
		}
		case DOOR: {
			final IColoredString<T> buf = IColoredString.Impl.create();
			final DoorRPE drpe = (DoorRPE) e;
			final HColorCenter<T> hcc = game.getColorCenter();
			buf.append(Constants.DOOR,
					drpe.closed ? hcc.get(drpe.bgColor) : hcc.getColor(drpe.stack.getFGColorProvider()));
			buf.append(' ', null);
			buf.append(game.getGlobal().messages.aDoor(drpe.closed), null);
			return genericPut(null, x, y, width, buf);
		}
		case CHEST_WITH_COORD: {
			final HColorCenter<T> hcc = game.getColorCenter();

			final IColoredString<T> buf = IColoredString.Impl.create();
			final ChestStateWithCoord cswc = (ChestStateWithCoord) e;
			/* The chest's symbol */
			buf.append(cswc.t.getSymbol(), hcc.getColor(cswc.t));
			buf.append(' ', null);
			/* Some text */
			buf.append(game.getGlobal().messages.aChest(cswc.t.openedByPlayer()), hcc.getWhite());

			return genericPut(null, x, y, width, buf);
		}
		case ITEM_WITH_COORD:
			return putItem(((ItemWithCoord) e).t, x, y, width);
		case STAIR_OR_SPECIAL_WITH_COORD: {
			final IColoredString<T> buf = IColoredString.Impl.create();
			final HColorCenter<T> hcc = game.getColorCenter();
			final StairOrSpecialWithCoord stairOrSpecial = ((StairOrSpecialWithCoord) e);
			buf.append(stairOrSpecial.t.toChar(), hcc.getArchOrEscapeOrStairColor());
			buf.append(' ', null);
			String str = null;
			final IMessages msgs = game.getGlobal().messages;
			switch (stairOrSpecial.t) {
			case ARCH:
				str = msgs.aSpecialStair(width, true);
				break;
			case ESCAPE:
				str = msgs.aSpecialStair(width, false);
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
			buf.append(str, hcc.getWhite());
			return genericPut(null, x, y, width, buf);
		}
		}
		throw Utils.newUnmatchedISE(e.getRightPartKind());
	}

	/**
	 * @return Whether something was written.
	 */
	private boolean putItem(Item item, int x, int y, int nbCells) {
		if (nbCells <= 1)
			return false;

		final HColorCenter<T> hcc = game.getColorCenter();

		{
			/* Paint the background */
			final T bg = hcc.getBlack();
			for (int i = 0; i < nbCells; i++)
				putBG(x + i, y, bg);
		}

		/*
		 * We have three lengths of display. The shortest one only shows the
		 * item's icon. The second one shows the item's kind, but not its
		 * runics, and MUST end with "..." to disambiguate from the third kind,
		 * that is similar to the inventory's display.
		 */

		final IMessages messages = game.getGlobal().messages;

		IColoredString<IColor> display = item.presentInInventory(hcc, messages);
		final int dlen = display.length();
		if (nbCells < dlen) {
			/* Shorten the display */
			display.setLength(nbCells - 1);
			display.append('…', null);
		}

		final int elen = display.length();
		if (4 <= elen) {
			putFG(ALIGN_LEFT ? x : x + ((nbCells - elen) / 2), y, hcc.translate(display));
			return true;
		} else
			return false;
	}

	/**
	 * This method cuts {@code display} if necessary, and appends '…' if that's
	 * the case.
	 * 
	 * @param bg
	 *            The background color to use, or {@code null} for black.
	 * @return Whether something was put
	 */
	private boolean genericPut(/* @Nullable */T bg, int x, int y, int nbCells, IColoredString<T> display) {
		if (nbCells == 0)
			/* Should not happen */
			return false;
		if (nbCells <= 1)
			return false;

		{
			final T bg_ = bg == null ? game.getColorCenter().getBlack() : bg;

			/* Paint the background */
			for (int i = 0; i < nbCells; i++)
				putBG(x + i, y, bg_);
		}

		final int len = display.length();
		final int flen;
		if (nbCells < len) {
			/* Valid, by test on nbCells above */
			display.setLength(nbCells - 1);
			display.append('…', null);
			flen = nbCells;
		} else
			flen = len;
		if (4 <= flen) {
			putFG(ALIGN_LEFT ? x : x + ((nbCells - flen) / 2), y, display);
			return true;
		} else
			return false;
	}

	/**
	 * Puts the first member of {@code displays} that fits in {@code nbCells}.
	 * As a consequence it should be ordered by decreasing length (i.e. longest
	 * display first).
	 * 
	 * @param bg
	 *            The background color to use, or {@code null} for black.
	 * @param x
	 *            Where to put.
	 * @param y
	 *            Where to put.
	 * @param nbCells
	 *            The maximum width of the display
	 * @param displays
	 *            The possible displays.
	 * @return Whether something was written.
	 */
	@SuppressWarnings("unused")
	private boolean genericPutList(/* @Nullable */T bg, int x, int y, int nbCells,
			Iterable<? extends IColoredString<T>> displays) {
		if (nbCells == 0)
			/* Should not happen */
			return false;

		{
			final T bg_ = bg == null ? game.getColorCenter().getBlack() : bg;

			/* Paint the background */
			for (int i = 0; i < nbCells; i++)
				putBG(x + i, y, bg_);
		}

		for (IColoredString<T> display : displays) {
			final int len = display.length();
			if (len <= nbCells) {
				putFG(ALIGN_LEFT ? x : x + ((nbCells - len) / 2), y, display);
				return true;
			}
		}

		return false;
	}

	private void putHealthBar(IAnimateElement ae, int x, int y, int nbCells) {
		if (nbCells <= 0)
			/* Should not happen */
			return;
		if (nbCells <= 1)
			return;

		final/* @Nullable */ILevelColors<T> levelColors = game.getColorCenter().getLevelColors();
		if (levelColors == null)
			/* We're initializing */
			return;

		putBarBG(x, y, levelColors.getHealths(), ae.getHealth(), ae.getFullHealth(), nbCells);

		final IColorCenter<T> icc = game.getColorCenter();

		if (ae.isPlayer()) {
			final String healthString = game.getGlobal().messages.health();
			final int hl = healthString.length();
			final int l = hl + 2;
			if (l <= nbCells || 3 <= nbCells)
				putFG(x + (l <= nbCells ? ((nbCells - hl) / 2) : 1), y,
						l <= nbCells ? healthString : String.valueOf(ae.getSymbol()), icc.getWhite());
		} else {
			/* A monster */
			String name = game.getGlobal().messages.presentMonsterKind(ae.getMonsterKind());
			if (nbCells < name.length()) {
				name = name.substring(0, nbCells - 1);
				name += '…';
			}
			putFG(x + ((nbCells - name.length()) / 2), y, name, icc.getWhite());
		}
	}

	private boolean putBar(int x, int y, List<T> colors, float current, float full, IColoredString<T> display,
			int nbCells) {
		if (colors.size() < 2)
			return false;

		putBarBG(x, y, colors, current, full, nbCells);
		final int len = display.length();
		if (len == 0)
			/* kind of */
			return true;

		final int len_;
		final IColoredString<T> cs;
		if (len <= nbCells) {
			len_ = len;
			cs = display;
		} else {
			/* Test is too long, we need to cut it */
			len_ = nbCells;
			/* valid because of test on 'len == 0' above */
			final IColoredString<T> clone = IColoredString.Impl.create();
			clone.append(display);
			clone.setLength(nbCells - 1);
			clone.append("…", display.lastColor());
			cs = clone;
		}
		assert len_ <= len && len_ <= nbCells;
		final int start = x + ((nbCells - len_) / 2);
		putFG(start, y, cs);
		if (len < nbCells) {
			/*
			 * We need to put extra spaces, to avoid glitches when longer text
			 * was being shown before.
			 */
			/* Putting before */
			for (int i = x; i < start; i++)
				putFG(i, y, ' ');
			/* Putting after */
			for (int i = start + len_; i < nbCells; i++)
				putFG(i, y, ' ');
		}
		return true;
	}

	/**
	 * @param x
	 *            The x-position to start.
	 * @param y
	 *            The y-position.
	 * @param colors
	 *            The colors to use. Must NOT be empty. First color is the
	 *            'full' one, usually the lightest one.
	 * @param current
	 *            The value of the effect being considered, now.
	 * @param full
	 *            The maximum that {@code current} could be.
	 * @param nbCells
	 *            The number of cells that the bar can span, X-wise.
	 */
	private void putBarBG(int x, int y, List<T> colors, float current, float full, int nbCells) {
		final float healthPerCell = full / nbCells;

		for (int i = 0; i < nbCells; i++) {
			final float min = i * healthPerCell;
			final float max = min + healthPerCell;
			final T color;
			if (current < min) {
				/* lifeless color */
				color = colors.get(colors.size() - 1);
			} else if (min <= current && current <= max) {
				if (current == max)
					/* lifefull color */
					color = colors.get(0);
				else {
					float h = min;
					int rolls = 0;
					while (h < max) {
						h += healthPerCell;
						rolls++;
					}
					{
						/* Defense */
						if (rolls < 0)
							/* Should not happen */
							rolls = 0;
						else if (colors.size() <= rolls)
							/* Should not happen */
							rolls = colors.size() - 1;
					}
					assert 0 <= rolls && rolls < colors.size();
					color = colors.get(rolls);
				}
			} else {
				assert max < current;
				/* lifefull color */
				color = colors.get(0);
			}
			putBG(x + i, y, color);
		}
	}

	private void initPanels() {
		setPanels(buildPanel(gridWidth, gridHeight), buildPanel(gridWidth, gridHeight));
	}

	/**
	 * @param width
	 * @param height
	 * @return A panel of the given size.
	 */
	protected abstract ISquidPanel<T> buildPanel(int width, int height);

	protected abstract TextureRegion getPowerTextureRegion();

	/**
	 * @author smelC
	 */
	public static class Concrete extends StatusPanel<Color> {

		protected final GDXGame gdxGame;

		public Concrete(GDXGame game, IAnimateElement player) {
			super(game, player);
			this.gdxGame = game;
		}

		@Override
		protected ISquidPanel<Color> buildPanel(int width, int height) {
			return gdxGame.buildSquidPanel(width, height, gdxGame.getAlreadyAllocatedTCF());
		}

		@Override
		protected TextureRegion getPowerTextureRegion() {
			final AssetManager assetManager = gdxGame.gameScreen.getPanelBuilder().assetManager;
			final AssetDescriptor<Texture> ad = new AssetDescriptor<Texture>("power.png", Texture.class);
			assetManager.load(ad);
			assetManager.finishLoading();
			return new TextureRegion(assetManager.get(ad));
		}

	}

}
