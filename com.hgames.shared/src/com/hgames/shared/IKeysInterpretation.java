package com.hgames.shared;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.Direction;

/**
 * Implementors should program against this interface instead of concrete,
 * UI-dependent classes. Implementors should use {@link KeysInterpretation} to
 * build their implementations.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of events to interpret.
 */
public interface IKeysInterpretation<T> {

	/**
	 * @param t
	 * @return The direction to which {@code t} corresponds, or {@code null} if
	 *         none.
	 */
	public @Nullable Direction getDirection(T t);

	/**
	 * @param t
	 * @return {@code true} if {@code t} is a request to toggle omniscience.
	 */
	public boolean isOmniscienceToggle(T t);

	/**
	 * @param t
	 * @return {@code true} if {@code t} is a request to wait.
	 */
	public boolean isWaiting(T t);

	/**
	 * @param t
	 * @return {@code true} if {@code t} is a request to open the inventory.
	 */
	public boolean isOpenInventory(T t);

}
