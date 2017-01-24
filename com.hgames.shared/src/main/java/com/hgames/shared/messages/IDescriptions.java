package com.hgames.shared.messages;

import java.util.ArrayList;
import java.util.List;

import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.wall.Forge;
import com.hgames.shared.gridelement.wall.Altar.AltarKind;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Shield;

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
	 * @author smelC
	 */
	public static abstract class Skeleton implements IDescriptions {

		private int nextDifferentColorIndex = 0;

		/**
		 * A redish color. It is used, among other things for all +X runics
		 * levels and foo% (percents).
		 */
		public static final IColor DAMAGE = new IColor.Impl(252, 38, 35);

		/** A redish color */
		public static final IColor NEGATIVE = DAMAGE;

		/** Some greenish color. */
		public static final IColor POSITIVE = new IColor.Impl(40, 198, 26);

		/** Some blueish color */
		public static final IColor DURATION = new IColor.Impl(65, 84, 248);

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
		public final List<IColoredString<IColor>> describe(IAnimate ae, Item i) {
			/* This implementation, to force subclassers to split their code */
			switch (i.getItemKind()) {
			case ARMOR:
				return describeArmor(ae, (IArmor) i);
			case BOMB:
				return describeBomb(ae, (Bomb) i);
			case POTION:
				return describePotion(ae, (Potion) i);
			case RUNIC:
				return describeRunic(ae, (IRunic) i);
			case SHIELD:
				return describeShield(ae, (Shield) i);
			case SPELL:
				return describeSpell(ae, (ISpell) i);
			case WEAPON:
				return describeWeapon(ae, (IWeapon) i);
			}
			throw Utils.newUnmatchedISE(i.getItemKind());
		}

		protected abstract List<IColoredString<IColor>> describeArmor(IAnimate ae, IArmor a);

		protected abstract List<IColoredString<IColor>> describeBomb(IAnimate ae, Bomb b);

		protected abstract List<IColoredString<IColor>> describePotion(IAnimate ae, Potion p);

		protected abstract List<IColoredString<IColor>> describeRunic(IAnimate ae, IRunic r);

		protected abstract List<IColoredString<IColor>> describeShield(IAnimate ae, Shield s);

		protected abstract List<IColoredString<IColor>> describeSpell(IAnimate ae, ISpell s);

		protected abstract List<IColoredString<IColor>> describeWeapon(IAnimate ae, IWeapon w);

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
