package com.hgames.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

import com.hgames.shared.color.GreyCastleGridColors;
import com.hgames.shared.color.IColor;
import com.hgames.shared.color.IColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.level.Level.Layers;
import com.hgames.shared.level.LevelGenerator;
import com.hgames.shared.panel.InfoPanel;
import com.hgames.shared.player.IPlayerInput;
import com.hgames.shared.player.Players;
import com.hgames.shared.scheduling.IEvent;
import com.hgames.shared.scheduling.MonsterTurnEvent;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.ITeam;

/**
 * The part of the game that doesn't depend on the UI.
 * 
 * @author Clément Hurlin
 */
public abstract class Game<T extends IColor> implements IGame<T> {

	protected final String title;

	protected final IColorCenter<T> colorCenter;

	/**
	 * The important RNG, the one that matters for stability of generation,
	 * seed-wise.
	 */
	protected final RNG rng;

	/** The RNG that doesn't matter for stability. */
	protected final RNG detail;

	protected final Scheduler scheduler = new Scheduler();

	protected final LevelGenerator lg;

	/**
	 * The width of the whole frame (i.e. both the map and the monsters panel
	 * and the info panel)
	 */
	protected int width = 60;

	/**
	 * The height of the whole frame (i.e. both the map and the monsters panel
	 * and the info panel)
	 */
	protected int height = 30;

	/** The height of the map */
	protected int mapHeight;

	protected final InfoPanel<T> infoPanel;

	protected final List<Level<T>> levels;

	/**
	 * The players. For the moment, they all belong to {@link #thisTeam}, but
	 * this may change in the future (players VS players). Members of this list
	 * are mutable. Members of this list can be {@link IAnimateElement#isDead()
	 * dead}.
	 */
	protected final List<IAnimateElement> players;

	/** The member of {@link #levels} currently being displayed */
	protected Level<T> current;

	/**
	 * The team of the players of this instance. In players VS players, there
	 * can be multiple teams of players.
	 */
	protected final ITeam thisTeam;

	protected final Global global;

	protected Game(String title, Global global, Coord widthAndHeight, IColorCenter<T> icf, LevelGenerator lg,
			List<IPlayerInput> players) {
		this.title = title;
		if (global == null || widthAndHeight == null || icf == null || lg == null)
			throw new NullPointerException();
		this.width = widthAndHeight.x;
		this.height = widthAndHeight.y;
		this.global = global;
		this.colorCenter = icf;
		this.lg = lg;

		final int infoPanelHeight = getInfoPanelHeight();
		this.mapHeight = height - infoPanelHeight;

		this.infoPanel = buildInfoPanel(width, infoPanelHeight);

		if (players.isEmpty())
			throw new IllegalStateException("There must be at least one player");

		this.levels = new ArrayList<>();
		this.rng = new RNG();
		this.detail = new RNG();

		this.players = new ArrayList<>();
		this.thisTeam = new ITeam.Impl("player's team", false);

		this.current = generateDeeperLevel();
		{
			final Coord arch = this.current.getStartingArch();

			for (IPlayerInput playerInput : players) {
				final Coord p = this.current.placePlayer(arch.x, arch.y - 1);
				final IAnimateElement player = Players.createPlayer(playerInput, Constants.AT, p.x, p.y, 30,
						thisTeam);
				this.players.add(player);
				this.current.setWalking(player);
			}
		}
	}

	/**
	 * Launches the game.
	 */
	public void go() {
		for (IAnimateElement player : players)
			scheduler.schedule(buildPlayerTurnEvent(player));

		for (IAnimateElement monster : current.getMonsters())
			scheduler.schedule(new MonsterTurnEvent(this, monster));

		/* Roulez jeunesse! */
		scheduler.run();

		// new CellsPerpetualDecorator(this).start();
	}

	@Override
	public IColorCenter<T> getColorCenter() {
		return colorCenter;
	}

	/* We don't care if it's a view or a copy. Documentation doesn't specify it. */
	@Override
	public List<IAnimateElement> getPlayers(boolean liveOnly) {
		if (liveOnly) {
			final List<IAnimateElement> result = new ArrayList<>();
			for (IAnimateElement player : players) {
				if (!player.isDead())
					result.add(player);
			}
			return result;
		} else {
			return Collections.unmodifiableList(players);
		}
	}

	/**
	 * @return The generator to generate levels.
	 */
	public final LevelGenerator getLevelGenerator() {
		return lg;
	}

	@Override
	public final @Nullable Level<?> getCurrentLevel() {
		return current;
	}

	/**
	 * @param s
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	@Override
	public void writeInInfoPanel(final String s, final @Nullable T color) {
		if (s == null || s.isEmpty())
			return;

		UIRun(new Runnable() {
			@Override
			public void run() {
				infoPanel.write(s, color);
			}
		});
	}

	protected Level<T> generateDeeperLevel() {
		int maxDepth = Level.STARTING_DEPTH - 1;

		for (Level<T> l : levels)
			maxDepth = Math.max(l.getDepth(), maxDepth);

		final Level.LevelInput<T> levelInput = new Level.LevelInput<T>(colorCenter, buildFreshLayers(width,
				height), buildFreshColorArray(width, height));

		final int depth = maxDepth + 1;

		preChangeLevel(maxDepth, depth);

		final Level<T> novel = new Level<T>(levelInput, lg, rng, detail, depth, width, mapHeight);
		levels.add(novel);

		return novel;
	}

	protected void refreshInfoPanel() {
		UIRun(new Runnable() {
			@Override
			public void run() {
				infoPanel.refresh();
			}
		});
	}

	/**
	 * @param fow
	 *            Whether to refresh the fog of war panel.
	 */
	protected abstract void refresh(final boolean fow);

	/**
	 * Callback done when the level changes from depth {@code previous} to
	 * {@code next}.
	 * 
	 * @param previous
	 * @param next
	 */
	protected void preChangeLevel(int previous, int next) {
		colorCenter.setGridColors(new GreyCastleGridColors());
	}

	/**
	 * This method is called during construction
	 */
	protected abstract InfoPanel<T> buildInfoPanel(int width, int height);

	protected abstract IEvent buildPlayerTurnEvent(IAnimateElement player);

	protected abstract T[][] buildFreshColorArray(int width, int height);

	/**
	 * A {@link Runnable} to run immediately, possibly delegating to the
	 * appropriate thread.
	 * 
	 * @param r
	 */
	protected abstract void UIRun(Runnable r);

	protected int getInfoPanelHeight() {
		return 3;
	}

	protected Coord getInventoryDisplaySize() {
		/* A cell of margin on every corner */
		return Coord.get(width - 2, mapHeight - 2);
	}

	private Layers<T> buildFreshLayers(int width, int height) {
		return new Layers<T>(width, height, buildFreshColorArray(width, height), buildFreshColorArray(width,
				height), buildFreshColorArray(width, height));
	}
}
