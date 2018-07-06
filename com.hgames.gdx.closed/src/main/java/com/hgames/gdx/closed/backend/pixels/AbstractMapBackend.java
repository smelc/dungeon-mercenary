package com.hgames.gdx.closed.backend.pixels;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.backend.ascii.AsciiMapBackend;

/**
 * @author smelC
 *
 * @param <T>
 * 
 * @see AsciiMapBackend
 * @see PixelsMapBackend
 */
public abstract class AbstractMapBackend<T> implements FullMapBackend<T> {

	protected final GDXGame<?> game;

	protected AbstractMapBackend(GDXGame<?> game) {
		this.game = game;
	}

	@Override
	public final void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder) {
		assert toAddTo == null != (orToAddTo == null);
		final Actor a = createActor(item);
		if (a == null)
			return;
		a.setPosition(srcx, srcy);
		final float duration = IAnimation.AtomicAnimation.DEFAULT_DURATION;
		if (toAddTo == null)
			orToAddTo.addActor(a);
		else
			toAddTo.addActor(a);
		final MoveToAction moveTo = new MoveToAction() {
			@Override
			protected void end() {
				if (toAddTo == null)
					orToAddTo.removeActor(a);
				else
					toAddTo.getActors().removeValue(a, true);
				if (game.hasInventoryPanel())
					game.getInventoryPanel().removePhantom();
				if (phantomHolder != null) {
					phantomHolder.phantom = null;
					/* So that the phantom reappears */
					game.putMapsForPlayersOnScreen();
				}
				super.end();
				if (actor instanceof StandaloneTileActor) {
					final StandaloneTileActor sta = (StandaloneTileActor) actor;
					/* (STM-createActor-free) */
					game.getPool().freeSTM(sta.getTileMachine());
				}
				/* So that the actor disappears */
				Gdx.graphics.requestRendering();
			}
		};
		moveTo.setPosition(dstx, dsty);
		moveTo.setDuration(duration);
		final Action recall = game.getAnimationsPerformer().addGdxAnimatedActor(a,
				destIsMapViewPortDependent ? moveTo : null);
		a.addAction(Actions.sequence(moveTo, recall));
	}

	/**
	 * @param item
	 * @return The actor to draw a flying item
	 */
	protected /* @Nullable */ abstract Actor createActor(Item item);

}
