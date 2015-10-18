package com.hgames.gdx.panel;

import java.util.ArrayList;

import squidpony.panel.ISquidPanel;
import squidpony.squidgrid.gui.gdx.GroupCombinedPanel;
import squidpony.squidgrid.gui.gdx.SquidPanel;
import squidpony.squidmath.Coord;

import com.hgames.gdx.GDXColor;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.color.GradientCache;
import com.hgames.shared.SizeManager;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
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

	protected final GradientCache<T> gradients;

	public StatusPanel(HColorCenter<T> icc, SizeManager sizeManager, IAnimateElement player) {
		this.icc = icc;
		this.sizeManager = sizeManager;
		this.player = player;

		this.gradients = new GradientCache<T>(icc);

		this.low = icc.get(255, 0, 0);
		this.high = icc.get(85, 0, 255);

		final int w = sizeManager.getStatusPanelCellsWidth();
		final int h = sizeManager.getStatusPanelCellsHeight();

		this.gridWidth = w;
		this.gridHeight = h;

		final int wdiv2 = w / 2;
		if (wdiv2 * 2 == w) {
			this.playerWidth = wdiv2;
			this.monstersWidth = wdiv2;
		} else {
			this.playerWidth = wdiv2 + 1;
			this.monstersWidth = wdiv2;
		}

		assert this.gridWidth == this.playerWidth + this.monstersWidth;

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

	protected void putMonstersPart() {

	}

	private void putHealthBar(IAnimateElement ae, int x, int y, int nbCells) {
		if (nbCells <= 0)
			/* Should not happen */
			return;
		final int fullHealth = ae.getFullHealth();
		final int health = ae.getHealth();
		final int healthPerCell = fullHealth / nbCells;

		final ArrayList<T> gradient = gradients.get(low, high);
		final int colorsPerCell = gradient.size() / nbCells;
		assert Math.max(0, (colorsPerCell * nbCells) - 1) < gradient.size();

		/* Color if the last cell to be colored was at full health */
		final T most;
		int roll = 0;
		while (true) {
			final int i = roll * (healthPerCell + 1);
			if (health <= i) {
				most = gradient.get(colorsPerCell * roll);
				break;
			}
			roll++;
		}

		for (int i = 0; i < nbCells; i++) {
			T color;
			if ((i + 1) * healthPerCell <= health)
				color = most;
			else {
				/* The bit that is not at full health */
				final int start = colorsPerCell * i;
				final int colorIncrease = colorsPerCell / healthPerCell;
				int j = 0;
				/* default */
				color = most;
				while (j < 512 /* defense */) {
					if (health <= start + j)
						break;
					j++;
				}
				color = gradient.get(start + (j * colorIncrease));
			}
			putBG(x + i, y, color);
		}

		if (ae.isPlayer()) {
			final String healthString = getHealthString();
			final int l = healthString.length() + 2;
			if (l <= nbCells) {
				final int ldiv2 = l / 2;
				putFG(x + ldiv2, y, healthString, icc.getWhite());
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

	}

}
