package com.hgames.gdx.panel;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.gdx.GDXColor;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.grid.ILevelColors;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.panel.IStatusPanel;

/**
 * @author Clément Hurlin
 */
public abstract class StatusPanel<T extends IColor> extends GroupCombinedPanel<T> implements IStatusPanel {

	protected final IAnimateElement player;
	protected final HColorCenter<T> icc;
	protected final SizeManager sizeManager;

	/** The width of the panel for the player */
	protected final int playerWidth;
	/** The width of the panel for the monsters */
	protected final int monstersWidth;

	protected final T low;
	protected final T high;

	// protected final GradientCache<T> gradients;

	public StatusPanel(HColorCenter<T> icc, SizeManager sizeManager, IAnimateElement player) {
		this.icc = icc;
		this.sizeManager = sizeManager;
		this.player = player;

		// this.gradients = new GradientCache<T>(icc);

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
	public void putMonsters(List<IAnimateElement> monsters) {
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
								putMonsterHealthBar(c * columnWidth, y, columnWidth - margin, monsters.get(j));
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
	 * @param x
	 *            The offset at which to put {@code monsters}, relative to the
	 *            monsters-part.
	 * @param width
	 *            The width for the display
	 * @param monsters
	 */
	private void putMonstersVertically(int x, int width, List<IAnimateElement> monsters) {
		final int bound = monsters.size();
		for (int y = 0; y < gridHeight && y < bound; y++) {
			final IAnimateElement monster = monsters.get(y);
			/* +1 for the player/monster margin */
			putHealthBar(monster, playerWidth + x + 1, y, width);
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
			final int l = healthString.length() + 2;
			final int ldiv2 = l / 2;
			if (l <= nbCells)
				putFG(x + ((nbCells / 2) - ldiv2), y, healthString, icc.getWhite());
		} else {
			/* A monster */
			final String name = getLabel(ae.getMonsterKind());
			final int l = name.length() + 2;
			final int ldiv2 = l / 2;
			if (l <= nbCells) {
				/* Display name of monster */
				putFG(x + ((nbCells / 2) - ldiv2), y, name, icc.getWhite());
			} else if (1 < nbCells) {
				/* Display character */
				putFG(x + 1, y, ae.getSymbol(), icc.getWhite());
			}
		}
	}

	private void initPanels() {
		setPanels(buildPanel(gridWidth, gridHeight), buildPanel(gridWidth, gridHeight));
		final Coord bl = sizeManager.getStatusPanelBottomLeft();
		setPosition(bl.x, bl.y);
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
	public static class Concrete extends StatusPanel<GDXColor> {

		protected final GDXGame game;

		public Concrete(GDXGame game, IAnimateElement player) {
			super(game.getColorCenter(), game.getSizeManager(), player);
			this.game = game;

			putPlayerPart();
		}

		@Override
		protected ISquidPanel<GDXColor> buildPanel(int width, int height) {
			final SquidPanel backer = game.buildSquidPanel(width, height);
			return new ForwardingGDXPanel(backer, game.getColorCenter());
		}

		@Override
		protected String getHealthString() {
			return game.getGlobal().messages.health();
		}

		@Override
		protected String getLabel(MKind m) {
			return game.getGlobal().messages.present(m);
		}

	}

}
