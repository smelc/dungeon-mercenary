package com.hgames.shared.item;

import java.util.Collection;

import squidpony.squidmath.RNG;

/**
 * @author Clément Hurlin
 */
public interface IItemGenerator {

	/**
	 * @param stable
	 *            The RNG whose stability matters.
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated items.
	 */
	public Collection<Item> getItems(RNG stable, int nb);

	/**
	 * @param stable
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated weapons.
	 */
	public Collection<IWeapon> getWeapons(RNG stable, int nb);

}
