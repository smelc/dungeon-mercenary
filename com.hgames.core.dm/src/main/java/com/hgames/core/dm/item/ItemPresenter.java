package com.hgames.core.dm.item;

import java.util.Iterator;

import com.hgames.core.dm.IGame;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.attack.ISpell;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.color.IColor;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 * 
 * @param <C>
 *            The type of colors.
 */
public class ItemPresenter<C> implements com.hgames.rhogue.item.ItemPresenter<Item, C> {

	protected final HColorCenter<C> hcc;
	protected final IMessages msgs;

	public ItemPresenter(IGame<C> game) {
		this(game.getColorCenter(), game.getMessages());
	}

	public ItemPresenter(HColorCenter<C> hcc, IMessages msgs) {
		this.hcc = hcc;
		this.msgs = msgs;
	}

	public IColoredString<IColor> presentIColor(Item item, int count) {
		final IColoredString<IColor> buf = new IColoredString.Impl<IColor>();
		buf.append(item.toDraw(), hcc.toIColor(hcc.getFGColor(item)));
		buf.append(" ", null);

		switch (item.getItemKind()) {
		case ARMOR: {
			final IArmor a = (IArmor) item;
			buf.append(
					Utils.capitalizeFirst(
							msgs.someArmorKind(Item.Util.getLevel(a, RunicKind.VANILLA), a.getArmorKind())),
					null);
			presentNonVanillaRunics(msgs, buf, a.getRunics());
			break;
		}
		case BOMB: {
			final Bomb b = (Bomb) item;
			buf.append(msgs.xBombsOf(count, b.getBombKind()), null);
			break;
		}
		case POTION: {
			final Potion p = (Potion) item;
			buf.append(msgs.xpotionsOf(count, p.getPotionKind()), null);
			break;
		}
		case RUNIC: {
			final IRunic r = (IRunic) item;
			final RunicKind k = r.getRunicKind();
			buf.append(msgs.someRunic(r.getLevel(), k), null);
			break;
		}
		case SHIELD: {
			final Shield s = (Shield) item;
			final int vanillaLevel = Item.Util.getLevel(item, RunicKind.VANILLA);
			buf.append(msgs.someShieldKind(vanillaLevel, s.getShieldKind()), null);
			presentNonVanillaRunics(msgs, buf, s.getRunics());
			break;
		}
		case SPELL:
			final ISpell s = (ISpell) item;
			buf.append(msgs.someSpellKind(s.getSpellKind(), s.getDisplayedLevel()), null);
			break;
		case WEAPON:
			final IWeapon w = (IWeapon) item;
			buf.append(Utils.capitalizeFirst(
					msgs.someWeaponKind(Item.Util.getLevel(item, RunicKind.VANILLA), w.getWeaponKind())),
					null);
			presentNonVanillaRunics(msgs, buf, w.getRunics());
			break;
		}
		return buf;
	}

	@Override
	public IColoredString<C> present(Item item, int count) {
		return hcc.translate(presentIColor(item, count));
	}

	/**
	 * Please call this method scarcely. It's solely here for historical
	 * reasons.
	 */
	public HColorCenter<C> getColorCenter() {
		return hcc;
	}

	/**
	 * Please call this method scarcely. It's solely here for historical
	 * reasons.
	 */
	public IMessages getMessages() {
		return msgs;
	}

	protected static void presentNonVanillaRunics(IMessages msgs, IColoredString<IColor> buf,
			IRunics runics) {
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

			final IColor runicColor = r.getRunicKind().getColor();

			if (level < 0)
				buf.append('-', runicColor);
			else if (0 < level)
				buf.append('+', runicColor);

			if (level != 0)
				buf.appendInt(Math.abs(level), runicColor);
			if (!it.hasNext())
				buf.append(")", null);
		}
	}
}
