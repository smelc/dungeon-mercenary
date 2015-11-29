package com.hgames.shared.item;

import java.util.Collection;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidmath.RNG;

/**
 * @author Clément Hurlin
 */
public interface IItemGenerator {

	/**
	 * @param stable
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated shields.
	 */
	public Collection<Shield> getShields(RNG stable, int nb);

	/**
	 * @param stable
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated weapons.
	 */
	public Collection<IWeapon> getWeapons(RNG stable, int nb);

	/**
	 * @param stable
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated potions.
	 */
	public Collection<Potion> getPotions(RNG stable, int nb);

	/**
	 * @param stable
	 * @param nb
	 *            The desired size of the returned collection. May not be
	 *            honored.
	 * @return Freshly generated runics.
	 */
	public Collection<IRunic> getRunics(RNG stable, int nb);

	public @Nullable Item getItemForChest(RNG stable);

}
