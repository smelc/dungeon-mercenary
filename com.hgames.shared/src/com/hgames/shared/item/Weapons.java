package com.hgames.shared.item;

/**
 * Class containing instances of weapons.
 * 
 * @author Clément Hurlin
 */
public class Weapons {

	public static final IWeapon SWORD = new IWeapon.Impl(new IWeaponDamage.Dices(0, 6, 1), 1);
	public static final IWeapon FALCHION = new IWeapon.Impl(new IWeaponDamage.Dices(1, 6, 1), 0);
	public static final IWeapon LONG_SWORD = new IWeapon.Impl(new IWeaponDamage.Dices(0, 6, 2), 1);
	public static final IWeapon AXE = new IWeapon.Impl(new IWeaponDamage.Dices(0, 4, 3), 0);
	public static final IWeapon GREAT_AXE = new IWeapon.Impl(new IWeaponDamage.Dices(0, 4, 4), 0);

}
