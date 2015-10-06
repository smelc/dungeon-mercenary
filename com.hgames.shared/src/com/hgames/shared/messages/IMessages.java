package com.hgames.shared.messages;

import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;

/**
 * Text displayed to the user. Each implementation gives messages in a specific
 * language.
 * 
 * @author Clément Hurlin
 * 
 * @see EnglishMessages
 */
public interface IMessages {

	/**
	 * @return The noun denoting a goblin
	 */
	public String getGoblin();

	/**
	 * @return The noun denoting a goblin leader
	 */
	public String getGoblinLeader();

	/**
	 * @return The noun denoting a kobold
	 */
	public String getKobold();

	/**
	 * @return The noun denoting a large rat
	 */
	public String getBigRat();

	/**
	 * @return The noun denoting a rat
	 */
	public String getRat();

	/**
	 * @return A message telling that the player can't go to this location.
	 */
	public String cannotGoGeneric();

	/**
	 * @return Messages telling the user bumped into a wall.
	 */
	public String[] bumpIntoWall();

	/**
	 * @param you
	 *            Whether to say {@code You pick up blah...} or
	 *            {@code name pick up blah..}.
	 * @param name
	 *            The name of the player picking up. To use only if {@code you}
	 *            is {@code false}.
	 * @param item
	 * @return The message telling that {@code you/name} picks up {@code item}
	 *         on a rack.
	 */
	public String pickUpOnRack(boolean you, String name, Item item);

	public String inventoryIsFull();

	public String some(IWeapon.Kind wkind);

	public String present(IWeapon.Kind wkind);

	/**
	 * @param enchantLevel
	 *            A non-0 enchant level.
	 * @param wkind
	 * @return A string of the form "A +x axe"
	 */
	public String some(int enchantLevel, IWeapon.Kind wkind);

	public String present(IRunic.Kind rkind);

	public String of(IRunic.Kind kind);

}
