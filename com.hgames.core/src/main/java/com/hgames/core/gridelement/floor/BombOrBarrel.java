package com.hgames.core.gridelement.floor;

import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.item.bomb.Bomb.BombKind;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface BombOrBarrel extends IAttacker {

	public boolean isActivated();

	/**
	 * @return {@code true} if this is a bomb, {@code false} if this an
	 *         explosive barrel.
	 */
	public boolean isBombOrIsBarrel();

	public Coord getPlantPosition();

	public int getRemaining();

	public void tick();

	/** @return The kind of {@code this}, never null */
	public BombKind getBombKind();

	public Coord toCoord();

}
