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

	/** @param awareAware Whether {@code tile} should be drawn as being aware visible (red) */
	public void push(Tile tile, boolean awareAffected);

	public void pushAnimate(IAnimate animate, boolean aware);

	public void pushBarrel(BarrelKind barrelKind, boolean drawAware);

	/**
	 * @param level
	 *            The amount of blood spatter, valid w.r.t.
	 *            {@link IBloodSpatterColorProvider}
	 * @param prefLevel
	 * 			  The level set in the preferences
	 */
	public void pushBloodSpatter(int level, BloodSpatterLevel bloodSpatterLevel);

	public void pushBookshelf(Bookshelf bs, boolean drawAware);

	public void pushDoor(IDoor door, boolean drawAware);

	public void pushGrassNeighbors(int bits);

	public void pushItem(Item item, boolean drawAware);

	public void pushStair(Stair stair, boolean drawAware);

	public void pushTrap(Trap trap, boolean drawAware);

}
