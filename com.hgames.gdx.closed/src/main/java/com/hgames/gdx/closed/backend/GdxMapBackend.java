package com.hgames.gdx.closed.backend;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public interface GdxMapBackend {

	public void addAction(Action a);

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

}
