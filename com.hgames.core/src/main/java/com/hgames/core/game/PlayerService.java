package com.hgames.core.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.player.PlayerInput;
import com.hgames.core.player.PlayerState;
import com.hgames.core.player.Players;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IPlayerService;

/**
 * @author smelC
 */
public final class PlayerService implements IPlayerService<IAnimate> {

	protected final IGame.SkeletalGame<?, ?> game;
	protected final List<IAnimate> players;

	/** Keys in this map can be dead */
	private final Map<IAnimate, PlayerState> playersStates = new HashMap<IAnimate, PlayerState>();

	/**
	 * Constructor called when building the game
	 * 
	 * @param game
	 * @param players
	 */
	public PlayerService(IGame.SkeletalGame<?, ?> game, List<PlayerInput> players) {
		this.game = game;

		final Foundry foundry = game.getTitle().getFoundry();

		final int nbp = players.size();
		this.players = new ArrayList<IAnimate>(nbp);
		for (int i = 0; i < nbp; i++) {
			final PlayerInput pi = players.get(i);
			final com.hgames.core.player.Class clazz = pi.getClazz();
			final IAnimate player = Players.createPlayer(foundry, IRace.HUMAN, "tchoubitchou", 0, 0,
					clazz == null ? com.hgames.core.player.Class.getDefaultClass() : clazz);
			this.players.add(player);
			this.playersStates.put(player, new PlayerState(clazz));
		}
	}

	/**
	 * Constructor called when resuming a saved game.
	 * 
	 * @param game
	 * @param save
	 */
	public PlayerService(IGame.SkeletalGame<?, ?> game, Map<IAnimate, PlayerState> save) {
		this.game = game;
		this.players = new ArrayList<IAnimate>(save.size());
		this.players.addAll(save.keySet());
		this.playersStates.putAll(save);
	}

	@Override
	public IAnimate getFirstPlayer(boolean liveOnly) {
		final int bound = players.size();
		for (int i = 0; i < bound; i++) {
			final IAnimate player = players.get(i);
			if (!liveOnly || !player.isDead())
				return player;
		}
		return null;
	}

	/**
	 * This method is called at every gdx call to render(). It should be fast.
	 * 
	 * @param liveOnly
	 *            Whether to filter away dead players.
	 * @return The current players.
	 */
	@Override
	public List<IAnimate> getPlayers(boolean liveOnly) {
		if (liveOnly) {
			final int bound = players.size();
			int nbDead = 0;
			for (int i = 0; i < bound; i++) {
				if (players.get(i).isDead()) {
					nbDead++;
					break;
				}
			}

			if (nbDead == 0)
				/* No allocation, yay */
				return players;
			else {
				final List<IAnimate> result = new ArrayList<IAnimate>(bound - nbDead);
				for (IAnimate player : players) {
					if (!player.isDead())
						result.add(player);
				}
				return result;
			}
		} else {
			/*
			 * Do not allocate anything, this method is called at each call to render().
			 */
			return players;
		}
	}

	public /* @Nullable */ PlayerState getPlayerState(IAnimate player) {
		PlayerState ps = playersStates.get(player);
		if (ps == null) {
			Global.errLog(Tags.GAME, "Cannot find player: " + player);
			assert false;
			/* This is a workaround to avoid crashing. This is a very bad workaround. */
			ps = new PlayerState(com.hgames.core.player.Class.getDefaultClass());
			playersStates.put(player, ps);
		}
		return ps;
	}

	@Override
	public IAnimate getPlayerWhoseTurnItIs() {
		final Scheduler scheduler = game.getScheduler();
		return scheduler.isPlayerTurnNext() ? scheduler.getPlayerWhoseTurnIsNext() : null;
	}

	public Map<IAnimate, PlayerState> getStates() {
		return playersStates;
	}

	@Override
	public boolean isPlayerTurn() {
		return game.getScheduler().isPlayerTurnNext();
	}
}
