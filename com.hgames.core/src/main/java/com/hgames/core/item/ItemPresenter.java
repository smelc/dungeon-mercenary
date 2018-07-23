package com.hgames.core.item;

import java.util.Iterator;

import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.IGame;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @param <T>
 *            The type of colors.
 */
public class ItemPresenter<T> {

	protected HColorCenter<T> hcc;
	protected final IMessages msgs;

	public ItemPresenter(IGame<?, T> game) {
		this(game.getColorCenter(), game.getMessages());
	}

	public ItemPresenter(HColorCenter<T> hcc, IMessages msgs) {
		this.hcc = hcc;
		this.msgs = msgs;
	}

	/**
	 * @param showSymbol
	 *            TODO
	 * @param showSymbol
	 *            Whether to show the item's symbol
	 */
	public IColoredString<IColor> presentIColor(Item item, int count, boolean showSymbol) {
		return present(item, count, 0, showSymbol);
	}

	public IColoredString<T> present(Item item, int count, boolean showSymbol) {
		return hcc.translate(presentIColor(item, count, showSymbol));
	}

	/**
	 * @param item
	 * @param count
	 *            The number of instances of {@code item} to consider (greater than
	 *            1 only for stackable items).
	 * @param verbosity
	 *            A flag indicating how much information much be displayed. 0 means
	 *            the shortest information, 1 means more, etc.
	 *            Implementation-dependent.
	 * @param showSymbol
	 *            Whether to show the item's symbol
	 * @return A description of {@code item}.
	 */
	public IColoredString<IColor> present(Item item, int count, int verbosity, boolean showSymbol) {
		final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
		if (showSymbol) {
			buf.append(item.toDraw(), hcc.toIColor(hcc.getFGColor(item)));
			buf.append(" ", null);
		}

		final boolean long_ = 0 < verbosity;

		switch (item.getItemKind()) {
		case ARMOR: {
			final Armor a = (Armor) item;
			buf.append(Utils.capitalizeFirst(
					msgs.someArmorKind(Item.Util.getLevel(a, RunicKind.VANILLA), RunicKind.VANILLA, a.getArmorKind())));
			presentNonVanillaRunics(msgs, buf, a.getRunics(), long_);
			break;
		}
		case BOMB: {
			final Bomb b = (Bomb) item;
			buf.append(msgs.xBombsOf(count, b.getBombKind()), null);
			break;
		}
		case MISC: {
			final MiscItem mi = (MiscItem) item;
			buf.append(Utils.capitalizeFirst(msgs.someMiscItem(mi)));
			break;
		}
		case POTION: {
			final Potion p = (Potion) item;
			buf.append(msgs.xpotionsOf(count, p));
			break;
		}
		case RING: {
			final Ring r = (Ring) item;
			buf.append(Utils
					.capitalizeFirst(msgs.someRingKind(Item.Util.getLevel(r, RunicKind.VANILLA), r.getRingKind())));
			break;
		}
		case RUNIC: {
			final IRunic r = (IRunic) item;
			final RunicKind k = r.getRunicKind();
			buf.append(msgs.someRunic(r.getLevel(), k));
			break;
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final int vanillaLevel = Item.Util.getLevel(item, RunicKind.VANILLA);
			buf.append(msgs.someShieldKind(vanillaLevel, RunicKind.VANILLA, s.getShieldKind()));
			presentNonVanillaRunics(msgs, buf, s.getRunics(), long_);
			break;
		}
		case SPELL:
			final Spell s = (Spell) item;
			buf.append(msgs.someSpell(s.getSpellKind(), s.getDisplayedLevel(), 0 < verbosity));
			break;
		case WEAPON:
			final Weapon w = (Weapon) item;
			buf.append(Utils.capitalizeFirst(msgs.someWeaponKind(Item.Util.getLevel(item, RunicKind.VANILLA),
					RunicKind.VANILLA, w.getWeaponKind())));
			presentNonVanillaRunics(msgs, buf, w.getRunics(), long_);
			break;
		}
		return buf;
	}

	/**
	 * Please call this method scarcely. It's solely here for historical reasons.
	 */
	public HColorCenter<T> getColorCenter() {
		return hcc;
	}

	public void setColorCenter(HColorCenter<T> hcc) {
		this.hcc = hcc;
	}

	/**
	 * Please call this method scarcely. It's solely here for historical reasons.
	 */
	public IMessages getMessages() {
		return msgs;
	}

	protected static void presentNonVanillaRunics(IMessages msgs, IColoredString<IColor> buf, IRunics runics,
			boolean long_) {
		if (runics == null)
			return;
		final Iterator<IRunic> it = runics.getNonVanillaRunics().iterator();
		boolean first = true;
		while (it.hasNext()) {
			if (first) {
				buf.append(" (", null);
				first = false;
			} else
				buf.append(" ", null);
			final IRunic r = it.next();
			final int level = r.getLevel();

			final RunicKind rk = r.getRunicKind();
			final IColor runicColor = rk.getColor();

			if (level < 0)
				buf.append('-', long_ ? null : runicColor);
			else if (0 < level)
				buf.append('+', long_ ? null : runicColor);

			if (level != 0)
				buf.appendInt(Math.abs(level), long_ ? null : runicColor);
			if (long_)
				buf.append(" " + msgs.presentRunicKind(rk), runicColor);
			if (!it.hasNext())
				buf.append(")", null);
		}
	}
}
