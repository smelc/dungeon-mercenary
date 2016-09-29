package com.hgames.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.hgames.shared.attack.IAttacker;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.level.Level;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * A class to weightwatcher {@link Game}.
 * 
 * @author smelC
 */
public final class GameExtras<T> {

	protected final Game<T> game;

	private int score;

	/** A map keeping track of the manners in which the players were killed */

	private Map<IAnimateElement, IAttacker> killers;
	private /* @Nullable */ List<InRightPartElement> statusRightBuffer;

	GameExtras(Game<T> game, int score, Map<IAnimateElement, IAttacker> killers) {
		this.game = game;
		this.score = score;
		this.killers = killers;
	}

	/**
	 * @param c
	 * @return The coordinate corresponding to {@code c}, according to the
	 *         portion of the map being shown now; in SquidLib's coordinates
	 *         ((0,0) is top left). It may be negative if it is not being shown
	 *         now.
	 * 
	 *         <p>
	 *         Or {@code null} if unavailable.
	 *         <p>
	 */
	public/* @Nullable */Coord absoluteToSquidMapViewPort(Coord c) {
		final Level<?> current = game.getCurrentLevel();
		return current == null ? null : current.absoluteToSquidMapViewPort(c);
	}

	public boolean isLost() {
		/*
		 * We avoid allocating an Iterator. This method is called quite often.
		 */
		final int bound = game.players.size();
		for (int i = 0; i < bound; ++i) {
			final IAnimateElement player = game.players.get(i);
			if (!player.isDead())
				return false;
		}
		return true;
	}

	public boolean isInThrowMode() {
		return game.throwMode != null;
	}

	public void turnThrowModeOFF() {
		game.toggleThrowMode(null);
	}

	public void resolveThrowMode() {
		final ThrowMode throwMode = game.getThrowMode();
		if (throwMode == null) {
			Global.log(Tags.GAME, "Requesting to end the 'throw' mode, but it isn't ON", true);
			return;
		}

		if (throwMode.solver == null) {
			assert false;
			Global.log(Tags.GAME, "Avoiding an NPE on an empty solver when resolving the 'throw' mode", true);
			return;
		}

		if (throwMode.throwEndPoint != null) {
			throwMode.solver.doThrow(throwMode.throwEndPoint);
		}

		turnThrowModeOFF();
	}

	public int getScore() {
		return score;
	}

	public void incrementScore(int i) {
		this.score += i;
	}

	public void setKiller(IAnimateElement ae, IAttacker killer) {
		if (ae.isPlayer())
			this.killers.put(ae, killer);
		else
			Global.log(Tags.COMBAT, "Not recording killer of non-monster. This is a harmless bug.", false);
	}

	public Map<IAnimateElement, IAttacker> getKillers() {
		return killers;
	}

	public void makeMonsterFallToNextLevel(IAnimateElement animate) {
		final Level<?> current = animate.getLevel();
		if (current == null) {
			Global.errLog(Tags.GAME, "Element is levelless: " + animate + ". Cannot fall to next level");
			return;
		}

		if (current.depth < Level.MAX_DEPTH) {
			Global.infoLog(Tags.GAME, animate + " is falling from depth " + current.depth);
			final Global global = game.getGlobal();
			final IMessages messages = global.messages;
			current.remove(animate, false, null);
			final int targetDepth = current.depth + 1;
			final Level<?> levelAtDepth = game.getLevelAtDepth(targetDepth);
			if (levelAtDepth == null) {
				Global.infoLog(Tags.GAME,
						"As level " + targetDepth + " doesn't exist, recording it for the level's creation");
				/* Need to record for future addition */
				final Map<Integer, List<IAnimateElement>> map = game.moveResolutioner.getToAddToNewDepth();
				if (map == null)
					Global.errLog(Tags.GAME, "MoveResolutioner's map is null");
				else {
					List<IAnimateElement> list = map.get(targetDepth);
					if (list == null) {
						list = new ArrayList<IAnimateElement>(8);
						map.put(targetDepth, list);
					}
					list.add(animate);
				}
				game.getScheduler().strip(animate);
				/* Maybe write a message */
				if (visibleFromAPlayer(current, animate.toCoord()))
					game.writeInInfoPanel(messages.theFooFallsIntoTheChasm(animate), null);
			} else {
				final Coord start = animate.toCoord();
				final boolean added = levelAtDepth.addAnimateElementAtOrFallback(animate, start,
						global.detailRNG, Direction.OUTWARDS, false);
				final Coord end = animate.toCoord();
				if (added) {
					Global.infoLog(Tags.GAME, "Added " + animate + " to level " + targetDepth);
					animate.setHealth(animate.getHealth() - fallDamages());
					final boolean dies = animate.isDead();
					if (dies)
						levelAtDepth.remove(animate, true, null);
					/* Maybe write a message */
					if (visibleFromAPlayer(levelAtDepth, end)) {
						/* Player sees it appearing */
						game.writeInInfoPanel(messages.aFooFallsFromTheRoof(animate, dies), null);
					} else if (visibleFromAPlayer(current, start)) {
						/* Player sees it falling */
						game.writeInInfoPanel(messages.theFooFallsIntoTheChasm(animate), null);
					}
				} else {
					if (Global.DEBUG)
						Global.errLog(Tags.GAME, "Could not add falling monster to next level (" + targetDepth
								+ "): " + animate + ". Just removed it.");
				}
			}
		} else {
			/* else: falling from the last level: dying */
			current.remove(animate, true, null);
		}
	}

	List<InRightPartElement> getStatusRightBuffer() {
		if (statusRightBuffer == null)
			statusRightBuffer = new ArrayList<InRightPartElement>();
		else
			statusRightBuffer.clear();
		return statusRightBuffer;
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setMeanColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		final T in = layer[vp.x][vp.y];
		layer[vp.x][vp.y] = (in == null) ? new_ : game.colorCenter.mean(in, new_);
	}

	/**
	 * @param layer
	 * @param where
	 * @param new_
	 *            An absolute coordinate
	 */
	void setColorInLayer(T[][] layer, Coord where, T new_) {
		final Coord vp = absoluteToSquidMapViewPort(where);
		if (!DungeonUtility.inLevel(layer, vp))
			/* Not in the viewport */
			return;
		layer[vp.x][vp.y] = new_;
	}

	/**
	 * @param where
	 * @param wherec
	 * @return true if {@code wherec} is visible in {@code where}, by a player
	 */
	private boolean visibleFromAPlayer(Level<?> where, Coord wherec) {
		for (IAnimateElement livingPlayer : game.getPlayers(true)) {
			final Level<?> current = livingPlayer.getLevel();
			if (current != where)
				continue;
			if (current.visibleByPlayersFOV(wherec))
				return true;
		}
		return false;
	}

	private static int fallDamages() {
		return 10;
	}
}
