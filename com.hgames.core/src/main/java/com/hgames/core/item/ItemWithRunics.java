package com.hgames.core.item;

import java.util.Collection;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.IAttackSolver.Trigger;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;

/**
 * Interface for objets whose {@link Item#eligibleToReceiveRunics()} returns
 * {@code true}.
 * 
 * @author smelC
 */
public interface ItemWithRunics extends Item {

	/**
	 * Adds positive runics of {@code this} (if any) to {@code acc}.
	 * 
	 * @param acc
	 */
	public void addPositiveRunicsTo(Collection<RunicKind> acc);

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
	 * @return A variant of this item that is cursed.
	 */
	public ItemWithRunics curse();

	/**
	 * @return Whether this item is cursed.
	 */
	@Override
	public boolean isCursed();

	/**
	 * @return The number of runics on {@code this}. Does not count the vanilla
	 *         runic.
	 */
	public int nbBrandedRunics();

	public ItemWithRunicKind getIWRKind();

	@Override
	/* Because we merge similar objects in EnglishRunicsDescription */
	public int hashCode();

	@Override
	/* Because we merge similar objects in EnglishRunicsDescription */
	public boolean equals(Object obj);

	/**
	 * @author smelC
	 */
	public static enum ItemWithRunicKind {
		ARMOR, RING, SHIELD, SPELL, WEAPON;

		public ItemKind toItemKind() {
			switch (this) {
			case ARMOR:
				return ItemKind.ARMOR;
			case SHIELD:
				return ItemKind.SHIELD;
			case RING:
				return ItemKind.RING;
			case SPELL:
				return ItemKind.SPELL;
			case WEAPON:
				return ItemKind.WEAPON;

			}
			throw Utils.newUnmatchedISE(this);
		}
		
		public /*@Nullable*/ Trigger toTrigger() {
			switch (this) {
			case ARMOR:
				return Trigger.ARMOR;
			case RING:
			case SPELL:
				return null;
			case SHIELD:
				return Trigger.SHIELD;
			case WEAPON:
				return Trigger.WEAPON;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		public static /* @Nullable */ ItemWithRunicKind ofItemKind(ItemKind k) {
			switch (k) {
			case ARMOR:
				return ItemWithRunicKind.ARMOR;
			case RING:
				return ItemWithRunicKind.RING;
			case SHIELD:
				return SHIELD;
			case SPELL:
				return ItemWithRunicKind.SPELL;
			case WEAPON:
				return ItemWithRunicKind.WEAPON;
			case BOMB:
			case MISC:
			case POTION:
			case RUNIC:
				return null;
			}
			throw Utils.newUnmatchedISE(k);
		}

		public boolean isAttack(RunicKind nonBoost) {
			switch (this) {
			case RING:
				Global.errLog(Tags.GAME, "isAttack should not be called on a " + this);
				return false;
			case ARMOR:
			case SHIELD:
				return false;
			case SPELL:
				switch (nonBoost) {
				case DRAGON_SLAYING:
				case FORCE:
				case LIGHTNING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case PARALYSIS:
				case POISON:
				case QUIETUS:
				case UNDEAD_SLAYING:
					return true;
				case VAMPIRISM:
				case VANILLA:
					return false;
				}
				throw Utils.newUnmatchedISE(nonBoost);
			case WEAPON:
				return true;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}
}
