package com.hgames.core.backend.tiles;

import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public interface ITileMachine {

	public void push(Tile tile);

	public void pushAnimate(IAnimate animate);

	/**
	 * @param level
	 *            The amount of blood spatter, valid w.r.t.
	 *            {@link IBloodSpatterColorProvider}
	 */
	public void pushBloodSpatter(int level);

	public void pushGrassNeighbors(int bits);

	public void pushItem(Item item);

}
