package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Colors;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <I>
 *            The type of items
 */
public class ItemDescriptionPanel<I extends ItemWithRunics> extends HPanelTable implements IExplorePanel {

	/** The coordinate of the item being explored, if exploration is ON */
	protected final Coord explored;

	public ItemDescriptionPanel(GDXGame<?> game, I item, /* @Nullable */ Coord explored) {
		this(game, DescriptionPanelStyle.create(game), item, explored);
	}

	private ItemDescriptionPanel(GDXGame<?> game, DescriptionPanelStyle sty, I item, Coord explored) {
		this.explored = explored;

		final IMarkup<Color> markup = new GDXMarkup();

		final Actor titleText = createTitleCell(game, sty.titleFont, markup, item);
		final Actor title = Descriptions.newImageAndText(sty,
				game.getMapBackend().createStandaloneActor(sty.titleFont, item), titleText);

		add(title);
		row();
		add(new ItemTable<I>(game, markup, sty, item));

		// setDebug(true);
	}

	@Override
	public boolean closeUponExploreCoordChange() {
		return explored != null;
	}

	@Override
	public void dispose() {
		/* Nothing done */
	}

	@Override
	public Coord getExplored() {
		return explored;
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
		final LabelStyle sty = new LabelStyle(font, null);
		final IColoredString<Color> text = hcc
				.translate(game.getItemPresenter().presentIColor(item, 1, game.getTitle().showItemCharacter()));
		final Label result = new Label(text.presentWithMarkup(markup) + ":", sty);
		return result;
	}

	private static final class ItemTable<I extends ItemWithRunics> extends Table {

		protected ItemTable(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty, I item) {
			defaults().align(Align.left);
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

		private void fillWithArmor(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Armor item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final IDamage reduction = item.getDamageReduction();
			{
				/* Protection */
				add(Descriptions.newStringLabel(sty, msgs.protection(true))).padRight(Descriptions.LABEL_RIGHT_PAD);
				final IColoredString<Color> damageText = textOfDamage(reduction);
				final int vanillaLevel = item.getVanillaLevel();
				addLevel(hcc, damageText, vanillaLevel, true);
				add(newICSLabel(sty, damageText, markup));
			}

			{
				/* Evasion */
				final int evasionMalus = item.getArmorKind().getEvasionMalus();
				if (0 != evasionMalus) {
					row();
					add(Descriptions.newStringLabel(sty, msgs.evasion(true))).padRight(Descriptions.LABEL_RIGHT_PAD);
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(evasionMalus));
					add(newICSLabel(sty, text, markup));
				}
			}
		}

		private void fillWithShield(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty,
				Shield item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			{
				final IColoredString<Color> buf = IColoredString.Impl.create();
				final int meleeReduction = item.getShieldKind().getDefense();
				if (meleeReduction != 0) {
					/* Melee evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.melee(false) + ")");
					add(newICSLabel(sty, buf, markup)).padRight(Descriptions.LABEL_RIGHT_PAD);
					buf.clear();
					buf.append(String.valueOf(meleeReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					add(newICSLabel(sty, buf, markup));
					buf.clear();
				}
				row();
				final int rangedReduction = item.getShieldKind().getRangedEvasion();
				if (rangedReduction != 0) {
					/* Ranged evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.rangedAttacks() + ")");
					add(newICSLabel(sty, buf, markup)).padRight(Descriptions.LABEL_RIGHT_PAD);
					buf.clear();
					buf.append(String.valueOf(rangedReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					add(newICSLabel(sty, buf, markup));
					buf.clear();
				}
			}
		}

		private void fillWithWeapon(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty,
				Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final int maxcol = 2;

			final int vanillaLevel = item.getVanillaLevel();
			{
				/* Damage */
				add(Descriptions.newStringLabel(sty, msgs.damage(true))).padRight(Descriptions.LABEL_RIGHT_PAD);
				final IDamage damage = item.getDamage();
				final IColoredString<Color> text = textOfDamage(damage);
				addLevel(hcc, text, vanillaLevel, true);
				add(newICSLabel(sty, text, markup));
			}

			{
				/* Evasion */
				final int parry = item.getParry();
				if (0 != parry) {
					row();
					add(Descriptions.newStringLabel(sty, msgs.evasion(true))).padRight(Descriptions.LABEL_RIGHT_PAD);
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(parry));
					if (0 != vanillaLevel)
						addLevel(hcc, text, vanillaLevel, true);
					add(newICSLabel(sty, text, markup));
				}
			}

			{
				/* Specials */
				if (item.getWeaponKind().isTwoHanded()) {
					row();
					final Label label = Descriptions.newStringLabel(sty, msgs.twoHanded(true));
					label.setColor(Descriptions.getPropertyColor(hcc));
					add(label).colspan(maxcol);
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
			return colorize ? (level < 0 ? Colors.DESCRIPTION_NEGATIVE : Colors.DESCRIPTION_POSITIVE) : null;
		}

		private static Actor newICSLabel(DescriptionPanelStyle sty, IColoredString<Color> string,
				IMarkup<Color> markup) {
			final LabelStyle lsty = new LabelStyle(sty.textFont, null);
			return new Label(string.presentWithMarkup(markup), lsty);
		}

		/** @return The text {@code +level} or {code -level} */
		@SuppressWarnings("unused")
		private static Actor newLevelLabel(HColorCenter<Color> hcc, DescriptionPanelStyle sty, int level,
				boolean colorize, IMarkup<Color> markup) {
			final IColoredString<Color> text = IColoredString.Impl.create();
			addLevel(hcc, text, level, colorize);
			return newICSLabel(sty, text, markup);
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
