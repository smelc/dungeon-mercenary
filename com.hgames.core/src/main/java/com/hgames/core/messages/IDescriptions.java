package com.hgames.core.messages;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.lib.color.IColor;
import com.hgames.lib.color.ImmutableIColor;

import squidpony.panel.IColoredString;

/**
 * The descriptions of items. All implementation should extend {@link Skeleton}.
 * 
 * <p>
 * In methods of this interface, the returned lists give the lines of the
 * descriptions. Hence if you want to insert a new line, add an empty
 * {@link IColoredString} into the result. You do not need to worry about
 * wrapping/justifying, the caller does it (obviously).
 * </p>
 * 
 * @author smelC
 */
public interface IDescriptions {

	/**
	 * @param ak
	 * @return The description of {@code ak}.
	 */
	public List<IColoredString<IColor>> describe(AltarKind ak);

	/**
	 * @param forge
	 * @return The descriptions of {@code forge}.
	 */
	public <T> List<IColoredString<T>> describe(HColorCenter<T> hcc, Forge forge);

	/**
	 * @param ae
	 * @param i
	 * @return The description of {@code i}
	 */
	public List<IColoredString<IColor>> describe(IAnimate ae, Item i);

	/**
	 * @param animate
	 * @param observer
	 *            The animate observing {@code animate} (a player)
	 * @return The description of {@code animate}, which is guaranteed not to be a
	 *         player.
	 */
	public List<IColoredString<IColor>> describe(IAnimate animate, IAnimate observer);

	/**
	 * @param statue
	 * @return The description of {@code statue}.
	 */
	public List<IColoredString<IColor>> describe(Statue statue);

	/**
	 * @author smelC
	 */
	public static abstract class Skeleton implements IDescriptions {

		private int nextDifferentColorIndex = 0;

		/**
		 * A redish color. It is used, among other things for all +X runics levels and
		 * foo% (percents).
		 */
		public static final IColor DAMAGE = new ImmutableIColor(252, 38, 35);

		/** A redish color */
		public static final IColor NEGATIVE = DAMAGE;

		/** Some greenish color. */
		public static final IColor POSITIVE = new ImmutableIColor(40, 198, 26);

		/** Some blueish color */
		public static final IColor DURATION = new ImmutableIColor(65, 84, 248);

		/**
		 * Used when displaying an armor amount.
		 */
		public static final IColor PROTECTION = DURATION;

		public static final List<IColor> DIFFERENT_COLORS;

		static {
			DIFFERENT_COLORS = new ArrayList<>();
			DIFFERENT_COLORS.add(DAMAGE);
			DIFFERENT_COLORS.add(PROTECTION);
			DIFFERENT_COLORS.add(POSITIVE);
			DIFFERENT_COLORS.add(RunicKind.DRAGON_SLAYING.getColor());
		}

		@Override
		public final List<IColoredString<IColor>> describe(IAnimate viewer, Item i) {
			/* This implementation, to force subclassers to split their code */
			switch (i.getItemKind()) {
			case ARMOR:
				return describeArmor(viewer, (Armor) i);
			case BOMB:
				return describeBomb(viewer, (Bomb) i);
			case MISC:
				return describeMisc(viewer, (MiscItem) i);
			case POTION:
				return describePotion(viewer, (Potion) i);
			case RING:
				return describeRing(viewer, (Ring) i);
			case RUNIC:
				return describeRunic(viewer, (IRunic) i);
			case SHIELD:
				return describeShield(viewer, (Shield) i);
			case SPELL:
				return describeSpell(viewer, (Spell) i);
			case WEAPON:
				return describeWeapon(viewer, (Weapon) i);
			}
			throw Utils.newUnmatchedISE(i.getItemKind());
		}

		protected abstract List<IColoredString<IColor>> describeArmor(IAnimate viewer, Armor a);

		protected abstract List<IColoredString<IColor>> describeBomb(IAnimate viewer, Bomb b);

		protected abstract List<IColoredString<IColor>> describeMisc(IAnimate viewer, MiscItem mi);

		protected abstract List<IColoredString<IColor>> describePotion(IAnimate viewer, Potion p);

		protected abstract List<IColoredString<IColor>> describeRing(IAnimate viewer, Ring r);

		protected abstract List<IColoredString<IColor>> describeRunic(IAnimate viewer, IRunic r);

		protected abstract List<IColoredString<IColor>> describeShield(IAnimate viewer, Shield s);

		protected abstract List<IColoredString<IColor>> describeSpell(IAnimate viewer, Spell s);

		protected abstract List<IColoredString<IColor>> describeWeapon(IAnimate viewer, Weapon w);

		public IColor getNextDifferentColor() {
			if (nextDifferentColorIndex == DIFFERENT_COLORS.size() - 1)
				/* Cycle */
				nextDifferentColorIndex = 0;
			else
				nextDifferentColorIndex++;
			return DIFFERENT_COLORS.get(nextDifferentColorIndex);
		}

	}

}
