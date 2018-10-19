package com.hgames.core.backend.tiles;

import com.hgames.core.color.IBloodSpatterColorProvider;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.floor.IDoor;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.gridelement.wall.Bookshelf;
import com.hgames.core.gridelement.wall.Stair;
import com.hgames.core.item.Item;
import com.hgames.core.level.BarrelKind;
import com.hgames.core.persistent.BloodSpatterLevel;
import com.hgames.core.title.HTitle;

/**
 * @author smelC
 */
public interface ITileMachine {

	public HTitle<?> getTitle();

	public void push(Tile tile);

	public void pushAnimate(IAnimate animate);

	public void pushBarrel(BarrelKind barrelKind);

	/**
	 * @param level
	 *            The amount of blood spatter, valid w.r.t.
	 *            {@link IBloodSpatterColorProvider}
	 * @param prefLevel
	 * 			  The level set in the preferences
	 */
	public void pushBloodSpatter(int level, BloodSpatterLevel bloodSpatterLevel);

	public void pushBookshelf(Bookshelf bs);

	public void pushDoor(IDoor door);

	public void pushGrassNeighbors(int bits);

	public void pushItem(Item item);

	public void pushStair(Stair stair);

	public void pushTrap(Trap trap);

}
