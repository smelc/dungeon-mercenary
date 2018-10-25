package com.hgames.gdx.closed.panel.descriptions;

import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newLabel;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Colors;
import com.hgames.core.Utils;
import com.hgames.core.attack.BinaryAttackSolver;
import com.hgames.core.attack.LightningSolver;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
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

		sty.enableMarkup();

		final IMarkup<Color> markup = game.gameScreen.getMarkup();

		final Actor titleText = createTitleCell(game, sty.titleFont, markup, item);
		final Actor title = Descriptions.newImageAndText(sty,
				game.getMapBackend().createStandaloneActor(sty.titleFont, item), titleText);

		final boolean doRunics = RunicsTableContributor.doRunics(item);
		final int colspan = 2 + (doRunics ? 1 : 0);

		add(title).colspan(colspan).align(Align.center);
		row();
		new ItemTableContributor(game, markup, sty, this, colspan).add(item);

		if (doRunics)
			new RunicsTableContributor(game, markup, sty, this, colspan).add(item, true);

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

	private Actor createTitleCell(GDXGame<?> game, BitmapFont font, IMarkup<Color> markup, I item) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final LabelStyle sty = new LabelStyle(font, null);
		final IColoredString<Color> text = hcc
				.translate(game.getItemPresenter().presentIColor(item, 1, game.getTitle().showItemCharacter()));
		final Label result = new Label(text.presentWithMarkup(markup), sty);
		return result;
	}

	private static class TableContributor {

		protected final GDXGame<?> game;
		protected final IMarkup<Color> markup;
		protected final DescriptionPanelStyle sty;

		/** The table to add to */
		protected final Table table;
		/** The default padding to use */
		protected final float padding;
		protected final int colspan;

		protected TableContributor(GDXGame<?> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Table table,
				int colspan) {
			this.game = game;
			this.markup = markup;
			this.sty = sty;
			this.table = table;
			this.padding = Descriptions.getPadding(sty);
			this.colspan = colspan;
		}

		Cell<Actor> addLineFirstCell(Actor actor) {
			return table.add(actor).padRight(padding).align(Align.left);
		}

		protected Cell<Actor> addLineMiddleCell(Actor actor) {
			return table.add(actor).padLeft(padding).padRight(padding);
		}

		protected float getMaxWidth() {
			final GameMenusManager<?> menus = game.getMenusManager();
			return menus.getInGamePanelWidth();
		}

	}

	static class ItemTableContributor extends TableContributor {

		protected ItemTableContributor(GDXGame<?> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Table table,
				int colspan) {
			super(game, markup, sty, table, colspan);
		}

		void addDamage(/*@Nullable*/ Weapon weapon, boolean addDamageLabel) {
			if (weapon == null) return;
			final HColorCenter<Color> hcc = game.getColorCenter();
			final IMessages msgs = game.getMessages();
			final int vanillaLevel = weapon.getVanillaLevel();

			/* Damage */
			if (addDamageLabel)
				addLineFirstCell(newLabel(sty, msgs.bundle_get("Damage")));
			final IDamage damage = weapon.getDamage();
			final IColoredString<Color> text = textOfDamage(damage);
			addLevel(hcc, text, vanillaLevel, true);
			table.add(Descriptions.newLabel(sty, markup, text));
		}

		protected void add(ItemWithRunics item) {
			switch (item.getIWRKind()) {
			case ARMOR: addArmor((Armor) item); return;
			case RING: return;
			case SHIELD: addShield((Shield) item); return;
			case SPELL: return;
			case WEAPON: addWeapon((Weapon) item); return;
			}
			throw Utils.newUnmatchedISE(item.getIWRKind());
		}

		private void addArmor(Armor item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final IDamage reduction = item.getDamageReduction();
			{
				/* Protection */
				addLineFirstCell(newLabel(sty, msgs.bundle_get("Protection")));
				final IColoredString<Color> damageText = textOfDamage(reduction);
				final int vanillaLevel = item.getVanillaLevel();
				addLevel(hcc, damageText, vanillaLevel, true);
				table.add(Descriptions.newLabel(sty, markup, damageText));
			}

			{
				/* Evasion */
				final int evasionMalus = item.getArmorKind().getEvasionMalus();
				if (0 != evasionMalus) {
					table.row();
					addLineFirstCell(newLabel(sty, msgs.evasion(true)));
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(evasionMalus));
					table.add(Descriptions.newLabel(sty, markup, text));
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
					addLineFirstCell(Descriptions.newLabel(sty, markup, buf));
					buf.clear();
					buf.append(String.valueOf(meleeReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					table.add(Descriptions.newLabel(sty, markup, buf));
					buf.clear();
				}
				table.row();
				final int rangedReduction = item.getShieldKind().getRangedEvasion();
				if (rangedReduction != 0) {
					/* Ranged evasion */
					buf.append(msgs.evasion(true) + " (" + msgs.rangedAttacks() + ")");
					addLineFirstCell(Descriptions.newLabel(sty, markup, buf));
					buf.clear();
					buf.append(String.valueOf(rangedReduction));
					addLevel(hcc, buf, item.getVanillaLevel(), true);
					table.add(Descriptions.newLabel(sty, markup, buf));
					buf.clear();
				}
			}
		}

		private void addWeapon(Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			addDamage(item, true);

			{
				/* Evasion */
				final int parry = item.getParry();
				if (0 != parry) {
					table.row();
					addLineFirstCell(newLabel(sty, msgs.evasion(true)));
					final IColoredString<Color> text = IColoredString.Impl.<Color>create();
					/* Not a boost, not colorizing */
					text.append(String.valueOf(parry));
					final int vanillaLevel = item.getVanillaLevel();
					if (0 != vanillaLevel)
						addLevel(hcc, text, vanillaLevel, true);
					table.add(Descriptions.newLabel(sty, markup, text));
				}
			}

			{
				/* Specials */
				final Color propColor = Descriptions.getPropertyColor(hcc);
				if (item.getWeaponKind().isTwoHanded()) {
					table.row();
					table.add(Descriptions.newLabel(sty, msgs.twoHanded(true), propColor))
						.colspan(colspan).align(Align.left);
				}
				if (item.getWeaponKind() == WeaponKind.SPEAR) {
					table.row();
					table.add(Descriptions.newLabel(sty, msgs.bundle_get("weapon_SPEAR_special"), propColor))
						.colspan(colspan).align(Align.left);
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

		/** @return The text {@code +level} or {code -level} */
		@SuppressWarnings("unused")
		private static Actor newLevelLabel(HColorCenter<Color> hcc, DescriptionPanelStyle sty, int level,
				boolean colorize, IMarkup<Color> markup) {
			final IColoredString<Color> text = IColoredString.Impl.create();
			addLevel(hcc, text, level, colorize);
			return Descriptions.newLabel(sty, markup, text);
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

	static final class RunicsTableContributor extends TableContributor {

		RunicsTableContributor(GDXGame<?> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Table table,
				int colspan) {
			super(game, markup, sty, table, colspan);
		}

		void add(/* @Nullable */ ItemWithRunics item, boolean initialSeparator) {
			final IRunics runics = item == null ? null : item.getRunics();
			if (runics == null || !runics.hasBrandedKind())
				return;

			final Cell<?> separator = initialSeparator ? Descriptions.addSeparator(game, table, colspan, null)
					: /* empty cell */ table.add().colspan(colspan);
			separator.padTop(padding); // Put some space

			table.row();
			final IMessages msgs = game.getMessages();
			addLineFirstCell(newLabel(sty, msgs.bundle_get("Runic")));
			addLineMiddleCell(newLabel(sty, msgs.bundle_get("Probability")));
			addLineMiddleCell(newLabel(sty, msgs.bundle_get("Effect")));

			int done = 0;

			final HColorCenter<Color> hcc = game.getColorCenter();
			final Color sepColor = hcc.mean(Color.WHITE, hcc.getStageMarginColor());

			for (RunicKind rkind : RunicKind.values()) {
				if (rkind == RunicKind.VANILLA)
					continue;
				final IRunic runic = runics.getRunic(rkind);
				if (runic == null || runic.getLevel() == 0)
					continue;
				if (0 < done) {
					/* Put some separator */
					Descriptions.addSeparator(game, table, colspan, sepColor);
				}
				addRunic(item, runic);
				done++;
			}
		}

		private void addRunic(ItemWithRunics item, IRunic runic) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final RunicKind rkind = runic.getRunicKind();
			final int level = runic.getLevel();
			final int proba = IRunic.Util.probability(game.getTitle(), rkind, level, item.getIWRKind().toTrigger());

			StringBuilder left = new StringBuilder();
			left.append(level < 0 ? "-" : "+");
			left.append(String.valueOf(level));
			left.append(" ");
			left.append(msgs.presentRunicKind(rkind));

			table.row();
			table.add(newLabel(sty, markup, left.toString(), hcc.get(rkind.getColor())))
					.padRight(sty.textFont.getSpaceWidth());
			final StringBuilder probaString = new StringBuilder();
			probaString.append(String.valueOf(proba));
			probaString.append('%');
			switch (item.getIWRKind()) {
			case SHIELD: { probaString.append(" ").append(msgs.bundle_get("at_shield_block")); break; }
			case ARMOR: case RING: case SPELL: case WEAPON: break;
			}
			table.add(newLabel(sty, probaString.toString())).padRight(sty.textFont.getSpaceWidth());
			addRunicEffect(rkind, level);
			table.row();
		}

		private void addRunicEffect(RunicKind rkind, int level) {
			final IMessages msgs = game.getMessages();
			final String key = "runic_" + rkind.name() + "_effect";
			final int slaying = BinaryAttackSolver.getSlayingAttackOrDamageIncrease(level);

			String text = null;

			switch (rkind) {
			case DRAGON_SLAYING:
			case ORC_N_GOBS_N_TROLLS_SLAYING:
			case UNDEAD_SLAYING:
				text = msgs.bundle_format(key, String.valueOf(slaying));
				break;
			case FORCE:
				final HTitle<?> title = game.getTitle();
				text = msgs.bundle_format(key, Integer.valueOf(ForceSolver.getForceFlyingDistance(title, level)));
				break;
			case LIGHTNING:
				final IDamage ldamage = LightningSolver.getLightningDamage(level);
				text = msgs.bundle_format(key, Integer.valueOf(ldamage.getMin()), Integer.valueOf(ldamage.getMax()));
				break;
			case PARALYSIS:
				text = msgs.bundle_format(key, Integer.valueOf(SpellKind.getDuration(level)));
				break;
			case POISON:
				final int pduration = SpellKind.getDuration(level);
				final int pdamage = SpellKind.getPoisonCumulativeDamage(pduration);
				text = msgs.bundle_format(key, Integer.valueOf(pdamage), Integer.valueOf(pduration));
				break;
			case QUIETUS:
				text = msgs.bundle_get(key);
				break;
			case VAMPIRISM:
				text = msgs.bundle_format(key, String.valueOf(BinaryAttackSolver.getSuckedDamages(level, -1)));
				break;
			case VANILLA:
				assert false;
				return;
			}

			if (text == null) { assert false; return; }

			assert !text.isEmpty();
			final Label label = newLabel(sty, text);
			label.setWrap(true);
			final float prefWidth = getMaxWidth() / 2;
			label.setWidth(prefWidth);
			// final float prefHeight = label.getPrefHeight();
			// label.setHeight(prefHeight);
			table.add(label).align(Align.left).prefWidth(prefWidth);
			// label.validate();
		}

		static boolean doRunics(IAnimate animate, boolean fstOrSnd) {
			if (animate == null)
				return false;
			final IInventory inventory = animate.getInventory();
			if (inventory == null)
				return false;
			final Weapon weapon = fstOrSnd ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
			return doRunics(weapon);
		}

		static boolean doRunics(Item item) {
			return item != null && item.getRunics() != null && item.getRunics().hasBrandedKind();
		}
	}
}
