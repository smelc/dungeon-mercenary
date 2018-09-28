package com.hgames.gdx.closed.panel.descriptions;

import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newStringLabel;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Colors;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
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

		final IRunics runics = item.getRunics();
		final boolean doRunics = runics != null && runics.hasBrandedKind();
		final int colspan = 2 + (doRunics ? 1 : 0);

		add(title).colspan(colspan).align(Align.center);
		row();
		new ItemTableContributor(game, markup, sty, this, colspan).add(item);

		if (doRunics) {
			row();
			new RunicsTableContributor(game, markup, sty, this, colspan).add(item);
		}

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
		final Label result = new Label(text.presentWithMarkup(markup), sty);
		return result;
	}

	private static class TableContributor {

		protected final Game<?, Color> game;
		protected final IMarkup<Color> markup;
		protected final DescriptionPanelStyle sty;

		/** The table to add to */
		protected final Table table;
		/** The default padding to use */
		protected final float padding;
		protected final int colspan;

		protected TableContributor(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Table table,
				int colspan) {
			this.game = game;
			this.markup = markup;
			this.sty = sty;
			this.table = table;
			this.padding = Descriptions.getPadding(sty);
			this.colspan = colspan;
		}

		protected Cell<Actor> addLineFirstCell(Actor actor) {
			return table.add(actor).padRight(padding).align(Align.left);
		}

		protected Cell<Actor> addLineMiddleCell(Actor actor) {
			return table.add(actor).padLeft(padding).padRight(padding);
		}

	}

	private static class ItemTableContributor extends TableContributor {

		protected ItemTableContributor(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty,
				Table table, int colspan) {
			super(game, markup, sty, table, colspan);
		}

		protected void add(ItemWithRunics item) {
			switch (item.getIWRKind()) {
			case ARMOR:
				addArmor((Armor) item);
				return;
			case RING:
				return;
			case SHIELD:
				addShield((Shield) item);
				return;
			case SPELL:
				return;
			case WEAPON:
				addWeapon((Weapon) item);
				return;
			}
		}

		private void addArmor(Armor item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final IDamage reduction = item.getDamageReduction();
			{
				/* Protection */
				addLineFirstCell(newStringLabel(sty, msgs.bundle_get("Protection")));
				final IColoredString<Color> damageText = textOfDamage(reduction);
				final int vanillaLevel = item.getVanillaLevel();
				addLevel(hcc, damageText, vanillaLevel, true);
				table.add(newICSLabel(sty, damageText, markup));
			}

			{
				/* Evasion */
				final int evasionMalus = item.getArmorKind().getEvasionMalus();
				if (0 != evasionMalus) {
					table.row();
					addLineFirstCell(newStringLabel(sty, msgs.evasion(true)));
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(evasionMalus));
					table.add(newICSLabel(sty, text, markup));
				}
			}
		}

		private void addShield(Shield item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			{
				final IColoredString<Color> buf = IColoredString.Impl.create();
				final int meleeReduction = item.getShieldKind().getDefense();
				if (meleeReduction != 0) {
					/* Melee evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.melee(false) + ")");
					addLineFirstCell(newICSLabel(sty, buf, markup));
					buf.clear();
					buf.append(String.valueOf(meleeReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					table.add(newICSLabel(sty, buf, markup));
					buf.clear();
				}
				table.row();
				final int rangedReduction = item.getShieldKind().getRangedEvasion();
				if (rangedReduction != 0) {
					/* Ranged evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.rangedAttacks() + ")");
					addLineFirstCell(newICSLabel(sty, buf, markup));
					buf.clear();
					buf.append(String.valueOf(rangedReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					table.add(newICSLabel(sty, buf, markup));
					buf.clear();
				}
			}
		}

		private void addWeapon(Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final int vanillaLevel = item.getVanillaLevel();
			{
				/* Damage */
				addLineFirstCell(newStringLabel(sty, msgs.damage(true)));
				final IDamage damage = item.getDamage();
				final IColoredString<Color> text = textOfDamage(damage);
				addLevel(hcc, text, vanillaLevel, true);
				table.add(newICSLabel(sty, text, markup));
			}

			{
				/* Evasion */
				final int parry = item.getParry();
				if (0 != parry) {
					table.row();
					addLineFirstCell(newStringLabel(sty, msgs.evasion(true)));
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(parry));
					if (0 != vanillaLevel)
						addLevel(hcc, text, vanillaLevel, true);
					table.add(newICSLabel(sty, text, markup));
				}
			}

			{
				/* Specials */
				if (item.getWeaponKind().isTwoHanded()) {
					table.row();
					final Label label = Descriptions.newStringLabel(sty, msgs.twoHanded(true));
					label.setColor(Descriptions.getPropertyColor(hcc));
					table.add(label).colspan(colspan);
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

	private static final class RunicsTableContributor extends TableContributor {

		protected RunicsTableContributor(Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty,
				Table table, int colspan) {
			super(game, markup, sty, table, colspan);
		}

		protected void add(Item item) {
			final IRunics runics = item.getRunics();
			if (runics == null) {
				assert false;
				return;
			}

			final IMessages msgs = game.getMessages();
			table.add(); // Empty cell
			addLineMiddleCell(newStringLabel(sty, msgs.bundle_get("Probability")));
			addLineMiddleCell(newStringLabel(sty, msgs.bundle_get("Effect")));
			table.row();

			for (RunicKind rkind : RunicKind.values()) {
				if (rkind == RunicKind.VANILLA)
					continue;
				final IRunic runic = runics.getRunic(rkind);
				if (runic == null || runic.getLevel() == 0)
					continue;
				addRunic(table, game, markup, sty, runic);
			}
		}

		private static void addRunic(Table table, Game<?, Color> game, IMarkup<Color> markup, DescriptionPanelStyle sty,
				IRunic runic) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final RunicKind rkind = runic.getRunicKind();
			final int level = runic.getLevel();
			final int proba = IRunic.Util.probability(game.getTitle(), rkind, level);

			StringBuilder left = new StringBuilder();
			left.append(level < 0 ? "-" : "+");
			left.append(String.valueOf(level));
			left.append(" ");
			left.append(msgs.presentRunicKind(rkind));

			table.add(newStringLabel(sty, markup, left.toString(), hcc.get(rkind.getColor())))
					.padRight(sty.textFont.getSpaceWidth());
			table.add(newStringLabel(sty, String.valueOf(proba) + '%')).padRight(sty.textFont.getSpaceWidth());
			table.add(); // No effect description for the moment
			table.row();
		}
	}
}
