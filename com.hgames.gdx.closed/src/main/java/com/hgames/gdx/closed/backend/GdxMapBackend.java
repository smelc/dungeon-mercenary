package com.hgames.gdx.closed.backend;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;

/**
 * @author smelC
 */
public interface GdxMapBackend {

	public void addAction(Action a);

	public void addInventoryPanelMoveAnimation(final /* @Nullable */ Stage toAddTo,
			final /* @Nullable */ Group orToAddTo, Item item, float srcx, float srcy, final float dstx,
			final float dsty, boolean destIsMapViewPortDependent, /* @Nullable */ final Level<?, ?> phantomHolder);

	/**
	 * It is the caller's responsibility to set the actor's size
	 * 
	 * @param item
	 * @param font
	 *            The font to use. May be null only in pixels backend.
	 * @return The actor to draw an item.
	 */
	public Actor createStandaloneActor(/* @Nullable */ BitmapFont font, Item item);

	/**
	 * It is the caller's responsibility to set the actor's size
	 * 
	 * @param item
	 * @param font
	 *            The font to use. May be null only in pixels backend.
	 * @return The actor to draw an item.
	 */
	public Actor createStandaloneActor(/* @Nullable */ BitmapFont font, IAnimate animate);

	public void setMapGroup(Group g);
}
