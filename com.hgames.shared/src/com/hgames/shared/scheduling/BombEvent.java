package com.hgames.shared.scheduling;

import com.hgames.shared.Game;
import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IRace;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.IAttackSolver;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.level.Level;

import squidpony.squidgrid.Direction;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class BombEvent<T> implements IEvent {

	protected transient Game<T> game;
	protected final Bomb bomb;

	protected Boolean finished;

	protected static IColor[] DYNAMITE_TINTERS = new IColor[5];

	static {
		DYNAMITE_TINTERS[0] = new IColor.Impl(255, 0, 0);
		DYNAMITE_TINTERS[1] = new IColor.Impl(245, 164, 0);
		DYNAMITE_TINTERS[2] = new IColor.Impl(255, 130, 40);
		DYNAMITE_TINTERS[3] = new IColor.Impl(233, 214, 0);
		DYNAMITE_TINTERS[4] = new IColor.Impl(217, 36, 15);
	}

	private static final long serialVersionUID = -6468983844183761523L;

	public BombEvent(Game<T> game, Bomb bomb) {
		this.game = game;
		this.bomb = bomb;
	}

	@Override
	public boolean permanent() {
		return false;
	}

	@Override
	public int getDelay() {
		return IRace.BASE_DELAY;
	}

	@Override
	public boolean livesAcrossLevelChange() {
		return false;
	}

	@Override
	public void run() {
		assert bomb.isActivated();
		final int remaining = bomb.getRemaining();
		assert 0 < remaining;
		if (remaining == 1) {
			finished = true;
		} else {
			/* Tick the bomb. Hello NSA, don't freak out, this is a game. */
			bomb.tick();
			finished = false;
		}
	}

	@Override
	public IEvent next() {
		assert finished != null;
		if (!finished)
			return new BombEvent<T>(game, bomb);

		/* Here's what happens when a bomb triggers */
		switch (bomb.getBombKind()) {
		case DYNAMITE:
			final Global glo = game.getGlobal();
			final IAttackSolver<T> ias = new IAttackSolver.Skeleton<T, Bomb>(glo, bomb) {
				@Override
				public void solve() {
					final Coord source = attacker.toCoord();

					/* Describe */
					game.writeInInfoPanel(glo.messages.theBombGoesBOOM(bomb), null);

					/* Record animation */
					game.addAnimation(IAnimation.Sequence.createTenSparks(
							IAnimation.Sequence.DEFAULT_NINE_SPARKS_DURATION, source, glo.detailRNG,
							DYNAMITE_TINTERS));

					final Level<?> level = game.getCurrentLevel();
					final IStackedGridElements[][] map = level.grid.getMap();

					for (Direction d : Direction.values()) {
						final Coord close = source.translate(d);
						if (!DungeonUtility.inLevel(map, close))
							continue;
						final int damages = d == Direction.NONE ? 50 : 35;
						switch (map[close.x][close.y].getKind()) {
						case STACKABLE:
							final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) map[close.x][close.y];
							final IAnimateElement walker = stack.getWalker();
							if (walker != null)
								doDamages(bomb, walker, damages, false);
							final IAnimateElement rider = stack.getRider();
							if (rider != null)
								doDamages(bomb, rider, damages, false);
							continue;
						case WALL:
							continue;
						}
						throw Utils.newUnmatchedISE(map[close.x][close.y].getKind());
					}
				}
			};
			game.resolve(ias, true);
			break;
		case ICE:
			throw Utils.newImplementMeISE();
		}
		throw Utils.newUnmatchedISE(bomb.getBombKind());
	}

	@Override
	public boolean isPlayPlayerTurn() {
		return false;
	}

	@Override
	public boolean isMonsterTurn() {
		return false;
	}

	@Override
	public IEvent duplicate() {
		throw new IllegalStateException(
				this + " isn't a permanent event. duplicate() shouldn't be called on it");
	}

	@SuppressWarnings("unchecked")
	@Override
	public void setGame(Game<?> game) {
		this.game = (Game<T>) game;
	}

}
