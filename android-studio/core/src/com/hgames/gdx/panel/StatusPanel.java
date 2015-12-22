package com.hgames.gdx.panel;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.input.MapInputListener;
import com.hgames.shared.Game;
import com.hgames.shared.InRightPartElement;
import com.hgames.shared.InRightPartElement.DoorRPE;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;
import com.hgames.shared.gridelement.IInanimateElement.ChestStateWithCoord;
import com.hgames.shared.gridelement.IInanimateElement.StairOrSpecialWithCoord;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.ItemWithCoord;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.panel.IStatusPanel;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;
import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidmath.Coord;

/**
 * The panel that is below the map, that displays the player's information on
 * the left, and the monsters/items on the right.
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
	protected int gridWidth;

	/** The height of this panel. */
	protected int gridHeight;

	protected StatusPanel(Game<T> game, IAnimateElement player) {
		this.game = game;
		this.player = player;

		final IColorCenter<T> icc = game.getColorCenter();
		final SizeManager sizeManager = game.getSizeManager();

		this.low = icc.get(255, 0, 0);
		this.high = icc.get(85, 0, 255);

		final int w = sizeManager.getStatusPanelCellsWidth();
		final int h = sizeManager.getStatusPanelCellsHeight();

		this.gridWidth = w;
		this.gridHeight = h;

		final int wdiv2 = w / 2;
		if (wdiv2 * 2 == w) {
			this.playerWidth = wdiv2;
			/* -1 for the center margin */
			this.monstersWidth = wdiv2 - 1;
		} else {
			this.playerWidth = wdiv2;
			this.monstersWidth = wdiv2;
		}

		assert this.gridWidth == this.playerWidth + this.monstersWidth + 1;

		/*
		 * Cannot call put() yet, because panels aren't built. Panels cannot be
		 * built, because the #game field hasn't been set in the subclass yet.
		 */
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

		putHealthBar(player, 0, 0, playerWidth);
	}

	@Override
	public void putRightPart(List<? extends InRightPartElement> elements) {
		final int nb = elements.size();
		if (nb <= gridHeight) {
			/* Display them vertically */
			putRightPartVertically(0, monstersWidth, elements);
		} else {
			/* Display in multiple columns */
			final int minColumnWidth = 6;
			if (monstersWidth <= minColumnWidth) {
				/* We're doomed, display them vertically */
				putRightPartVertically(0, monstersWidth, elements);
			} else {
				int nbColumns = 2;
				while (nbColumns < monstersWidth) {
					final int columnWidth = monstersWidth / nbColumns;
					if (nb <= nbColumns * gridHeight) {
						/* The column's index */
						int c = 0;
						/* The index of the monster to display */
						int j = 0;
						while (c < nbColumns && j < nb) {
							for (int y = 0; y < gridHeight && j < nb; y++) {
								/*
								 * -1 to leave margin between columns (except
								 * for the last one)
								 */
								final int margin = c == nbColumns - 1 ? 0 : 1;
								final InRightPartElement e = elements.get(j);
								final int pwidth = columnWidth - margin;
								/* +1 for the player/monster margin */
								final int px = playerWidth + c * columnWidth + 1;
								putElement(e, px, y, pwidth);
								j++;
							}
							c++;
						}
						return;
					}
					nbColumns++;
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
				/* Because we want to receive 'touchUp' */
				return true;
			}

			@Override
			public void touchUp(InputEvent event, float gdxx, float gdxy, int pointer, int button) {
				/*
				 * We wanna forward to the map input listener, exactly as if it
				 * was larger and the player clicked in its low area.
				 */
				final Coord last = getLastBotLeftMapCellDrawn();
				if (last == null)
					/* Cannot do */
					return;
				final SizeManager sizeManager = game.getSizeManager();
				/* (gdxx,gdxy) is in libgdx coordinates, let's convert it */
				final int x = MathUtils.round(gdxx / sizeManager.cellWidth);
				final int y = MathUtils.round(gdxy / sizeManager.cellHeight);
				/* last.y + y: in Squid coordinates, a lower y is larger */
				mil.touchUp(event, last.x + x, last.y + y, pointer, button);
			}
		});
	}

	/**
	 * @return The last cell (most bottomleft) that got drawn on the map.
	 */
	protected @Nullable Coord getLastBotLeftMapCellDrawn() {
		final Level<?> l = game.getCurrentLevel();
		return l == null ? null : l.getLastBotCellMapDrawn();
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
		/* +1 for the player/monster margin */
		final int px = playerWidth + x + 1;
		int y = 0;
		while (it.hasNext() && y < gridHeight) {
			putElement(it.next(), px, y, width);
			y++;
		}
	}

	private void putElement(InRightPartElement e, int x, int y, int width) {
		if (width == 0)
			/* Should not happen */
			return;

		switch (e.getRightPartKind()) {
		case ANIMATE_ELEMENT:
			putHealthBar((IAnimateElement) e, x, y, width);
			return;
		case DOOR: {
			final IColoredString<T> buf = IColoredString.Impl.create();
			final DoorRPE drpe = (DoorRPE) e;
			buf.append(Constants.DOOR, game.getColorCenter().getColor(drpe.stack.getFGColorProvider()));
			buf.append(' ', null);
			buf.append(game.getGlobal().messages.aDoor(), null);
			genericPut(null, x, y, width, buf);
			return;
		}
		case CHEST_WITH_COORD:
			putChest(((ChestStateWithCoord) e).chest, x, y, width);
			return;
		case ITEM_WITH_COORD:
			putItem(((ItemWithCoord) e).item, x, y, width);
			return;
		case STAIR_OR_SPECIAL_WITH_COORD: {
			final IColoredString<T> buf = IColoredString.Impl.create();
			final HColorCenter<T> hcc = game.getColorCenter();
			final StairOrSpecialWithCoord stairOrSpecial = ((StairOrSpecialWithCoord) e);
			buf.append(stairOrSpecial.kind.toChar(), hcc.getArchOrEscapeOrStairColor());
			buf.append(' ', null);
			String str = null;
			final IMessages msgs = game.getGlobal().messages;
			switch (stairOrSpecial.kind) {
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
				throw Utils.newUnmatchedISE(stairOrSpecial.kind);
			buf.append(str, hcc.getWhite());
			genericPut(null, x, y, width, buf);
			return;
		}
		}
		throw Utils.newUnmatchedISE(e.getRightPartKind());
	}

	private void putItem(Item item, int x, int y, int nbCells) {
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
		if (dlen + 2 <= nbCells) {
			/* Can display the longest form */
			putFG(x + ((nbCells - dlen) / 2), y, hcc.translate(display));
			return;
		}

		/* Try medium-length form */
		final IRunics runics = item.getRunics();
		String s = messages.presentItemUsingType(item) + (runics == null || runics.isEmpty() ? "" : "…");
		final int slen = s.length();
		if (slen + 2 <= nbCells) {
			/* Can display the medium-length form */
			putFG(x + ((nbCells - slen) / 2), y, s, hcc.getWhite());
			return;
		}

		/* Only possibility: display the shortest form */
		if (3 <= nbCells) {
			final IColoredString<T> buf = new IColoredString.Impl<T>();
			buf.append(' ', null);
			buf.append(item.prettyDraw(hcc));
			buf.append(' ', null);
			putFG(x + ((nbCells - 3) / 2), y, buf);
			return;
		}
		/* else cannot display anything :-( */
	}

	private void putChest(ChestState chest, int x, int y, int nbCells) {
		final HColorCenter<T> hcc = game.getColorCenter();

		final T white = hcc.getWhite();
		IMessages messages = game.getGlobal().messages;

		final List<IColoredString<T>> displays = Utils.newArrayListWithCapacity(2);

		/* The chest's symbol */
		final IColoredString<T> short_ = IColoredString.Impl.create();
		short_.append(chest.getSymbol(), hcc.getColor(chest));
		displays.add(short_);

		{
			final IColoredString<T> long_ = IColoredString.Impl.create();
			/* The chest's symbol */
			long_.append(short_);
			long_.append(' ', null);
			/* Some text */
			long_.append(messages.aChest(chest.openedByPlayer()), white);
			displays.add(long_);
		}

		genericPutList(hcc.getBlack(), x, y, nbCells, displays);
	}

	/**
	 * @param bg
	 *            The background color to use, or {@code null} for black.
	 */
	private void genericPut(@Nullable T bg, int x, int y, int nbCells, IColoredString<T> display) {
		if (nbCells == 0)
			/* Should not happen */
			return;

		{
			final T bg_ = bg == null ? game.getColorCenter().getBlack() : bg;

			/* Paint the background */
			for (int i = 0; i < nbCells; i++)
				putBG(x + i, y, bg_);
		}

		final int len = display.length();
		if (len + 2 <= nbCells) {
			/*
			 * x+1, to have a whitespace first (hence the +2 when checking the
			 * length, to have a space on every side)
			 */
			putFG(x + ((nbCells - len) / 2) + 1, y, display);
		}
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
	 */
	private void genericPutList(@Nullable T bg, int x, int y, int nbCells,
			Iterable<? extends IColoredString<T>> displays) {
		if (nbCells == 0)
			/* Should not happen */
			return;

		{
			final T bg_ = bg == null ? game.getColorCenter().getBlack() : bg;

			/* Paint the background */
			for (int i = 0; i < nbCells; i++)
				putBG(x + i, y, bg_);
		}

		for (IColoredString<T> display : displays) {
			final int len = display.length();
			if (len + 2 <= nbCells) {
				/*
				 * x+1, to have a whitespace first (hence the +2 when checking
				 * the length, to have a space on every side)
				 */
				putFG(x + ((nbCells - len) / 2) + 1, y, display);
			}
		}
	}

	private void putHealthBar(IAnimateElement ae, int x, int y, int nbCells) {
		if (nbCells <= 0)
			/* Should not happen */
			return;

		final @Nullable ILevelColors<T> levelColors = game.getColorCenter().getLevelColors();
		if (levelColors == null)
			/* We're initializing */
			return;

		final List<T> colors = levelColors.getHealths();

		final int fullHealth;
		final int health;
		{
			int fh = ae.getFullHealth();
			int h = ae.getHealth();
			while (fh < nbCells) {
				fh *= 10;
				h *= 10;
			}

			fullHealth = fh;
			health = h;
		}

		final int healthPerCell;
		{
			final int d = fullHealth / nbCells;
			healthPerCell = d == 0 ? 1 : d;
		}

		for (int i = 0; i < nbCells; i++) {
			final int min = i * healthPerCell;
			final int max = (i + 1) * healthPerCell;
			final T color;
			if (health < min) {
				/* lifeless color */
				color = colors.get(colors.size() - 1);
			} else if (min <= health && health <= max) {
				if (health == max)
					/* lifefull color */
					color = colors.get(0);
				else {
					int h = min;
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
				assert max < health;
				/* lifefull color */
				color = colors.get(0);
			}
			putBG(x + i, y, color);
		}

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
			final String name = game.getGlobal().messages.presentMonsterKind(ae.getMonsterKind());
			final int nl = name.length();
			final int l = nl + 2;
			if (l <= nbCells) {
				/* Display name of monster */
				putFG(x + ((nbCells - nl) / 2), y, name, icc.getWhite());
			} else if (1 < nbCells) {
				/* Display character */
				putFG(x + 1, y, ae.getSymbol(), icc.getWhite());
			}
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

	}

}
