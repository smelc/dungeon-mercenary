package com.hgames.gdx.panel;

import java.util.ArrayList;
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
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.panel.IStatusPanel;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public abstract class StatusPanel<T> extends GroupCombinedPanel<T> implements IStatusPanel {

	protected final IAnimateElement player;
	protected final HColorCenter<T> icc;
	protected final SizeManager sizeManager;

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

	protected StatusPanel(HColorCenter<T> icc, SizeManager sizeManager, IAnimateElement player) {
		this.icc = icc;
		this.sizeManager = sizeManager;
		this.player = player;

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
	public void putMonsters(Collection<? extends IAnimateElement> monsters) {
		final int nb = monsters.size();
		if (nb <= gridHeight) {
			/* Display them vertically */
			putMonstersVertically(0, monstersWidth, monsters);
		} else {
			/* Display in multiple columns */
			final int minColumnWidth = 6;
			if (monstersWidth <= minColumnWidth) {
				/* We're doomed, display them vertically */
				putMonstersVertically(0, monstersWidth, monsters);
			} else {
				int nbColumns = 2;
				final List<IAnimateElement> monstersList = new ArrayList<IAnimateElement>(monsters);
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
								putMonsterHealthBar(c * columnWidth, y, columnWidth - margin,
										monstersList.get(j));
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
	public void clearMonsters() {
		final T black = icc.getBlack();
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
	protected abstract @Nullable Coord getLastBotLeftMapCellDrawn();

	/**
	 * @param x
	 *            The offset at which to put {@code monsters}, relative to the
	 *            monsters-part.
	 * @param width
	 *            The width for the display
	 * @param monsters
	 */
	private void putMonstersVertically(int x, int width, Collection<? extends IAnimateElement> monsters) {
		final Iterator<? extends IAnimateElement> it = monsters.iterator();
		int y = 0;
		while (it.hasNext() && y < gridHeight) {
			/* +1 for the player/monster margin */
			putHealthBar(it.next(), playerWidth + x + 1, y, width);
			y++;
		}
	}

	/**
	 * @param x
	 *            The offset at which to put {@code monster}, relative to the
	 *            monsters-part.
	 * @param width
	 *            The width for the display
	 * @param monster
	 */
	private void putMonsterHealthBar(int x, int y, int width, IAnimateElement monster) {
		/* +1 for the player/monster margin */
		putHealthBar(monster, playerWidth + x + 1, y, width);
	}

	private void putHealthBar(IAnimateElement ae, int x, int y, int nbCells) {
		if (nbCells <= 0)
			/* Should not happen */
			return;

		final @Nullable ILevelColors<T> levelColors = icc.getLevelColors();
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

		if (ae.isPlayer()) {
			final String healthString = getHealthString();
			final int hl = healthString.length();
			final int l = hl + 2;
			if (l <= nbCells || 3 <= nbCells)
				putFG(x + (l <= nbCells ? ((nbCells - hl) / 2) : 1), y,
						l <= nbCells ? healthString : String.valueOf(ae.getSymbol()), icc.getWhite());
		} else {
			/* A monster */
			final String name = getLabel(ae.getMonsterKind());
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

	protected abstract String getHealthString();

	protected abstract String getLabel(MKind m);

	/**
	 * @author Clément Hurlin
	 */
	public static class Concrete extends StatusPanel<Color> {

		protected final GDXGame game;

		public Concrete(GDXGame game, IAnimateElement player) {
			super(game.getColorCenter(), game.getSizeManager(), player);
			this.game = game;

			putPlayerPart();
		}

		@Override
		protected ISquidPanel<Color> buildPanel(int width, int height) {
			return game.buildSquidPanel(width, height, game.getAlreadyAllocatedTCF());
		}

		@Override
		protected String getHealthString() {
			return game.getGlobal().messages.health();
		}

		@Override
		protected String getLabel(MKind m) {
			return game.getGlobal().messages.presentMonsterKind(m);
		}

		@Override
		protected @Nullable Coord getLastBotLeftMapCellDrawn() {
			final Level<?> l = game.getCurrentLevel();
			return l == null ? null : l.getLastBotCellMapDrawn();
		}

	}

}
