package com.hgames.core.backend.tiles;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public interface ITileMachine {

	public void push(Tile tile);

	public void pushAnimate(IAnimate animate);

	public void pushItem(Item item);

}
