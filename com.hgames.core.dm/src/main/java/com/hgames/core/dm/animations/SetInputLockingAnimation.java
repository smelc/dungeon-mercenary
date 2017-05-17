package com.hgames.core.dm.animations;

import com.hgames.core.dm.MustRunnable;
import com.hgames.core.dm.game.IGame;
import com.hgames.core.dm.level.Level;

/**
 * @author smelC
 */
public final class SetInputLockingAnimation extends IAnimation.Nop {

	public SetInputLockingAnimation(final IGame<?> game, Level<?> level, float duration, boolean lockOrUnlock,
			final boolean putMaps) {
		super(level, duration);

		final Runnable r;
		if (lockOrUnlock) {
			r = new Runnable() {

				@Override
				public void run() {
					game.getInputService().ignoreInput();
					if (putMaps)
						game.putMapsForPlayers(true);
				}
			};
		} else {
			r = new MustRunnable() {
				@Override
				protected void run0() {
					game.getInputService().considerInput();
					if (putMaps)
						game.putMapsForPlayers(true);
				}
			};
		}

		setPost(r);
	}

}
