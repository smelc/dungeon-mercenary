package com.hgames.gdx.solvers;

import com.hgames.gdx.GDXGame;
import com.hgames.shared.Game;
import com.hgames.shared.MustRunnable;
import com.hgames.shared.animations.IAnimation;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.BombSolver;
import com.hgames.shared.level.Level;
import com.hgames.shared.scheduling.BombOrBarrelEvent;
import com.hgames.shared.scheduling.Scheduler;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class GdxBombSolver<U> extends BombSolver<U> {

	public GdxBombSolver(Game<U> game, IAnimate planter, Bomb item, BombActionKind bak) {
		super(game, planter, item, bak);
	}

	@Override
	public void doThrow(Coord where) {
		item.activate(where, true);
		removeFromInventory();
		final HColorCenter<U> hcc = game.getColorCenter();
		final float slideDuration = 0.25f;
		final IAnimation animation = new IAnimation.Slide(planter.getLevel(), planter.toCoord(),
				Constants.BOMB, hcc.toIColor(hcc.getFGColor(item)), where, false, slideDuration);
		final GDXGame gdxGame = (GDXGame) game;
		final Runnable r = new MustRunnable() {
			@Override
			public void run0() {
				@SuppressWarnings("unchecked")
				final Level<U> level = (Level<U>) planter.getLevel();
				final Scheduler scheduler = game.getScheduler();
				/*
				 * Required, because doThrow's caller doesn't do that, but we
				 * need to do it before giving control back to the player.
				 */
				scheduler.popAndReschedulePlayerTurn();
				scheduler.execute(new BombOrBarrelEvent<U>(game, level, item));
				/*
				 * This executes the events the the BombOrBarrelEvent could have
				 * created, as well as ticking the player's turn.
				 */
				game.playUntilPlayerTurn(planter);
				/* When we leave, it's the player's turn, as expected */
				game.locked = false;
			}
		};
		animation.setPost(r);
		game.addAnimation(animation);
		gdxGame.locked |= true;
	}

}
