package com.hgames.shared.item;

import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.item.IRunic.RunicKind;

/**
 * Interface for objets whose {@link Item#eligibleToReceiveRunics()} returns
 * {@code true}.
 * 
 * @author smelC
 */
public interface ItemWithRunics extends Item {

	/**
	 * @return The level of the vanilla (i.e. boost) runic.
	 */
	public int getVanillaLevel();

	public int getLevel(RunicKind rk);

	/**
	 * @param includeVanilla
	 *            Whether to include the vanilla runic.
	 * @return The runics that {@code this} contains in a stable order.
	 */
	public List<IRunic> getOrderedRunics(boolean includeVanilla);

	/**
	 * @param rk
	 * @return A variant of {@code this} where the runic with kind {@code rk}
	 *         (if any) has seen its level changed, by adding {@code variation}
	 *         to it.
	 */
	public ItemWithRunics addToRunicKindLevel(RunicKind rk, int variation);

	/**
	 * @return A variant of {@code this} where {@code runics} has been added. It
	 *         is of the same item kind as {@code this}.
	 * @throws IllegalStateException
	 *             If this item cannot receive runics (i.e. if
	 *             {@link #eligibleToReceiveRunics()} doesn't hold.
	 */
	public ItemWithRunics addRunics(IRunics runics);

	/**
	 * @param runics
	 * @return A variant of {@code this} where {@code runics} have been set.
	 *         Give null to remove all runics.
	 */
	public ItemWithRunics setRunics(/* @Nullable */ IRunics runics);

	/**
	 * @return A variant of this item that is cursed.
	 */
	public ItemWithRunics curse();

	/**
	 * @return Whether this item is cursed.
	 */
	public boolean isCursed();

	/**
	 * @return The number of runics on {@code this}. Does not count the vanilla
	 *         runic.
	 */
	public int nbRunics();

	public ItemWithRunicKind getIWRKind();

	/**
	 * @author smelC
	 */
	public static enum ItemWithRunicKind {
		ARMOR, SHIELD, WEAPON;

		public ItemKind toItemKind() {
			switch (this) {
			case ARMOR:
				return ItemKind.ARMOR;
			case SHIELD:
				return ItemKind.SHIELD;
			case WEAPON:
				return ItemKind.WEAPON;

			}
			throw Utils.newUnmatchedISE(this);
		}

		public boolean isAttack() {
			switch (this) {
			case ARMOR:
			case SHIELD:
				return false;
			case WEAPON:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
