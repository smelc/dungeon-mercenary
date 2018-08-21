package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.SerifFontUser;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 * @param <I>
 *            The type of items
 */
public class ItemDescriptionPanel<I extends ItemWithRunics> extends Table implements HPanel {

	public /* @Nullable */ Runnable atClosing;

	public ItemDescriptionPanel(GDXGame<?> game, I item) {
		this(game, createStyle(game), item);
	}

	private ItemDescriptionPanel(GDXGame<?> game, ItemDescriptionPanelStyle sty, I item) {
		final Table title = new Table();
		final IMarkup<Color> markup = new GDXMarkup();

		final Actor sprite = game.getMapBackend().createStandaloneActor(sty.titleFont, item);
		final float lineHeight = sty.titleFont.getLineHeight();
		sprite.setSize(lineHeight, lineHeight);
		title.add(sprite).align(Align.left).padRight(ItemTable.LABEL_RIGHT_PAD);
		title.add(createTitleCell(game, sty.titleFont, markup, item)).align(Align.left);

		add(title);
		row();
		add(new ItemTable<I>(game, markup, sty, item));

		// setDebug(true);
	}

	@Override
	public void dispose() {
		/* Nothing done */
	}

	@Override
	public Runnable getAtClosing() {
		return atClosing;
	}

	@Override
	public Actor getKeyboardFocus() {
		return this;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INGAME;
	}

	@Override
	public boolean isInputCapturing() {
		return true;
	}

	@Override
	public boolean needsBorder() {
		return true;
	}

	private Actor createTitleCell(Game<?, Color> game, BitmapFont font, IMarkup<Color> markup, I item) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final IMessages msgs = game.getMessages();
		final LabelStyle sty = new LabelStyle(font, null);
		final IColoredString<Color> text = IColoredString.Impl.<Color>create();

		switch (item.getIWRKind()) {
		case ARMOR:
		case SHIELD:
		case WEAPON:
			final ItemWithRunics iwr = item;
			ItemTable.addLevel(hcc, text, iwr.getVanillaLevel(), true);
			if (!text.isEmpty())
				text.append(' ');
			break;
		case RING:
		case SPELL:
			break;
		}

		switch (item.getIWRKind()) {
		case ARMOR:
			final Armor armor = (Armor) item;
			text.append(msgs.presentArmorKind(armor.getArmorKind()));
			break;
		case RING:
			break;
		case SHIELD:
			final Shield shield = (Shield) item;
			text.append(msgs.presentShieldKind(shield.getShieldKind()));
			break;
		case SPELL:
			break;
		case WEAPON:
			final Weapon weapon = (Weapon) item;
			text.append(msgs.presentWeaponKind(weapon.getWeaponKind()));
			break;
		}

		if (text == null)
			throw Exceptions.newUnmatchedISE(item.getIWRKind());

		final Label result = new Label(text.presentWithMarkup(markup) + ":", sty);
		return result;
	}

	private static ItemDescriptionPanelStyle createStyle(GDXGame<?> game) {
		final BitmapFont textFont = game.getSerifFont(SerifFontUser.TEXT_PANEL);
		return new ItemDescriptionPanelStyle(textFont, textFont);
	}

	public static class ItemDescriptionPanelStyle {

		public final BitmapFont textFont;
		public final BitmapFont titleFont;

		public ItemDescriptionPanelStyle(BitmapFont titleFont, BitmapFont textFont) {
			this.titleFont = titleFont;
			this.textFont = textFont;
		}

	}

	private static final class ItemTable<I extends ItemWithRunics> extends Table {

		private static final int ALIGN_ELEMENT = Align.left;
		private static final int ALIGN_LABEL = Align.left;
		protected static final float LABEL_RIGHT_PAD = 10;

		protected ItemTable(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty, I item) {
			switch (item.getIWRKind()) {
			case ARMOR:
				fillWithArmor(game, markup, sty, (Armor) item);
				return;
			case RING:
				return;
			case SHIELD:
				fillWithShield(game, markup, sty, (Shield) item);
				return;
			case SPELL:
				return;
			case WEAPON:
				fillWithWeapon(game, markup, sty, (Weapon) item);
				return;
			}
			throw Exceptions.newUnmatchedISE(item.getIWRKind());
		}

		private void fillWithArmor(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty,
				Armor item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final IDamage reduction = item.getDamageReduction();
			{
				/* Protection */
				add(newStringLabel(sty, msgs.protection(true))).align(ALIGN_LABEL).padRight(LABEL_RIGHT_PAD);
				final IColoredString<Color> damageText = textOfDamage(reduction);
				final int vanillaLevel = item.getVanillaLevel();
				addLevel(hcc, damageText, vanillaLevel, true);
				add(newICSLabel(sty, damageText, markup));
			}
		}

		private void fillWithShield(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty,
				Shield item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			{
				final IColoredString<Color> buf = IColoredString.Impl.create();
				final int meleeReduction = item.getShieldKind().getDefense();
				if (meleeReduction != 0) {
					/* Melee evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.melee(false) + ")");
					add(newICSLabel(sty, buf, markup)).align(ALIGN_LABEL).padRight(LABEL_RIGHT_PAD);
					buf.clear();
					buf.append(String.valueOf(meleeReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					add(newICSLabel(sty, buf, markup)).align(ALIGN_LABEL);
					buf.clear();
				}
				row();
				final int rangedReduction = item.getShieldKind().getRangedEvasion();
				if (rangedReduction != 0) {
					/* Ranged evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.rangedAttacks() + ")");
					add(newICSLabel(sty, buf, markup)).align(ALIGN_LABEL).padRight(LABEL_RIGHT_PAD);
					buf.clear();
					buf.append(String.valueOf(rangedReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					add(newICSLabel(sty, buf, markup)).align(ALIGN_LABEL);
					buf.clear();
				}
			}
		}

		private void fillWithWeapon(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty,
				Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final int vanillaLevel = item.getVanillaLevel();
			{
				/* Damage */
				add(newStringLabel(sty, msgs.damage(true))).align(ALIGN_LABEL).padRight(LABEL_RIGHT_PAD);
				final IDamage damage = item.getDamage();
				final IColoredString<Color> text = textOfDamage(damage);
				addLevel(hcc, text, vanillaLevel, true);
				add(newICSLabel(sty, text, markup)).align(ALIGN_ELEMENT);
			}

			{
				/* Evasion */
				final int parry = item.getParry();
				if (0 != parry) {
					row();
					add(newStringLabel(sty, msgs.evasion(true))).align(ALIGN_LABEL).padRight(LABEL_RIGHT_PAD);
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(parry));
					if (0 != vanillaLevel)
						addLevel(hcc, text, vanillaLevel, true);
					add(newICSLabel(sty, text, markup)).align(ALIGN_ELEMENT);
				}
			}
		}

		protected static void addLevel(HColorCenter<Color> hcc, IColoredString<Color> builder, int level,
				boolean colorize) {
			if (level == 0)
				return;
			final Color color = hcc.get(getLevelColor(level, colorize));
			builder.append(level < 0 ? "-" : "+", color);
			builder.append(String.valueOf(Math.abs(level)), color);
		}

		private static /* @Nullable */ IColor getLevelColor(int level, boolean colorize) {
			return colorize ? (level < 0 ? IDescriptions.Skeleton.NEGATIVE : IDescriptions.Skeleton.POSITIVE) : null;
		}

		private static Actor newICSLabel(ItemDescriptionPanelStyle sty, IColoredString<Color> string,
				IMarkup<Color> markup) {
			final LabelStyle lsty = new LabelStyle(sty.textFont, null);
			return new Label(string.presentWithMarkup(markup), lsty);
		}

		/** @return The text {@code +level} or {code -level} */
		private static Actor newLevelLabel(HColorCenter<Color> hcc, ItemDescriptionPanelStyle sty, int level,
				boolean colorize, IMarkup<Color> markup) {
			final IColoredString<Color> text = IColoredString.Impl.create();
			addLevel(hcc, text, level, colorize);
			return newICSLabel(sty, text, markup);
		}

		private static Actor newStringLabel(ItemDescriptionPanelStyle sty, String string) {
			final LabelStyle lsty = new LabelStyle(sty.textFont, null);
			return new Label(string, lsty);
		}

		private static IColoredString<Color> textOfDamage(IDamage damage) {
			final IColoredString<Color> text = IColoredString.Impl.create();
			{
				final StringBuilder dices = new StringBuilder();
				damage.describe(dices);
				text.append(dices.toString());
			}
			return text;
		}

	}
}
