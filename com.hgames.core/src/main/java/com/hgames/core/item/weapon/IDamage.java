package com.hgames.core.item.weapon;

import java.io.Serializable;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public interface IDamage extends Serializable {

	/**
	 * @param r
	 * @return The damages that this weapon dealt.
	 */
	public int deal(IRNG r);

	public void describe(StringBuilder builder);

	/**
	 * @return The minimum that {@link #deal(IRNG)} can return.
	 */
	public int getMin();

	/**
	 * @return The maximum that {@link #deal(IRNG)} can return.
	 */
	public int getMax();

	/** @return A variant of {@code this} whose damages have been multiplied */
	public IDamage multiply(int m);

	@Override
	public int hashCode();

	@Override
	public boolean equals(Object obj);
}
