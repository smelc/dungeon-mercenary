package com.hgames.gdx.closed.panel.descriptions;

import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newLabel;
import static com.hgames.rhogue.text.IColoredStrings.typeset;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Colors;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.attack.BinaryAttackSolver;
import com.hgames.core.attack.LightningSolver;
import com.hgames.core.attack.force.ForceSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.item.ring.Ring;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.shield.Shield;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.weapon.IDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.WeaponKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.scheduling.BombOrBarrelEvent;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.text.IColoredStrings;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <I>
 *            The type of items
 */
public class ItemDescriptionPanel<I extends Item> extends HPanelTable implements IExplorePanel {

	/** The coordinate of the item being explored, if exploration is ON */
	protected final Coord explored;

	/**
	 * @param wielder The wielder of {@code item} or null if the item is lying on the floor
	 */
	public ItemDescriptionPanel(GDXGame<?> game,
			/*@Nullable*/ IAnimate wielder, I item, /* @Nullable */ Coord explored) {
		this(game, DescriptionPanelStyle.create(game), wielder, item, explored);
	}

	/**
	 * @param wielder The wielder of {@code item} or null if the item is lying on the floor
	 */
	private ItemDescriptionPanel(GDXGame<?> game, DescriptionPanelStyle sty,
			/*@Nullable*/ IAnimate wielder, I item, Coord explored) {
		this.explored = explored;

		setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.VANILLA));

		sty.enableMarkup();

		final IMarkup<Color> markup = game.gameScreen.getMarkup();

		final Actor titleText = createTitleCell(game, sty.titleFont, markup, item);
		final Actor title = Descriptions.newImageAndText(sty,
				game.getMapBackend().createStandaloneActor(sty.titleFont, item), titleText);

		final boolean doRunics = RunicsTableContributor.doRunics(item);
		final int colspan = 2 + (doRunics ? 1 : 0);

		add(title).colspan(colspan).align(Align.center);
		row();
		new ItemTableContributor(game, markup, sty, this, colspan).add(wielder, item);

		if (doRunics && item instanceof ItemWithRunics)
			new RunicsTableContributor(game, markup, sty, this, colspan).add((ItemWithRunics) item, true);

		setDebug(false);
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
	public boolean minimizeWidth(int strength) {
		return false;
	}

	@Override
	public HPanelTable minimizedVariant() {
		return null;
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

		protected Cell<Label> wrapAndAddLabel(Table table, Label label, int span) {
			label.setWrap(true);
			float prefWidth = getMaxWidth();
			if (span < colspan)
				prefWidth = prefWidth / span;
			label.setWidth(prefWidth);
			return table.add(label).colspan(span).prefWidth(prefWidth);
		}
	}

	static class ItemTableContributor extends TableContributor {

		protected ItemTableContributor(GDXGame<?> game, IMarkup<Color> markup, DescriptionPanelStyle sty, Table table,
				int colspan) {
			super(game, markup, sty, table, colspan);
		}

		void addDamage(/*@Nullable*/ IAnimate wielder, /*@Nullable*/ Weapon weapon, boolean addDamageLabel) {
			if (weapon == null) { /* Add empty cell */ table.add(); return; }
			final HColorCenter<Color> hcc = game.getColorCenter();
			final IMessages msgs = game.getMessages();
			final int vanillaLevel = weapon.getVanillaLevel();

			/* Damage */
			if (addDamageLabel) addLineFirstCell(newLabel(sty, msgs.bundle_get("Damage")));
			final IDamage damage = weapon.getDamage();
			final IColoredString<Color> text = textOfDamage(damage);
			final IInventory inventory = wielder == null ? null : wielder.getInventory();
			if (inventory != null) {
				final List<Ring> rings = inventory.getWornRings(RingKind.STRENGTH);
				if (rings != null) {
					final int nbr = rings.size();
					for (int i = 0; i < nbr; i++) {
						final Ring ring = rings.get(i);
						if (ring == null) { assert false; continue; }
						addLevel(hcc, text, ring.getVanillaLevel(), true);
					}
				}
			}
			addLevel(hcc, text, vanillaLevel, true);
			table.add(Descriptions.newLabel(sty, markup, text));
		}

		protected void add(/*@Nullable*/ IAnimate wielder, Item item) {
			switch (item.getItemKind()) {
			case ARMOR:  addArmor((Armor) item); return;
			case BOMB:   addBomb((Bomb) item); return;
			case MISC:   addMiscItem((MiscItem) item); return;
			case POTION: addPotion(wielder, (Potion) item); return;
			case RING:   addRing((Ring) item); return;
			case SHIELD: addShield((Shield) item); return;
			case SPELL:  addSpell((Spell) item); return;
			case RUNIC:  Global.errLog(Tags.DESCS, "Runics should not be available in RVE"); return;
			case WEAPON: addWeapon(wielder, (Weapon) item); return;
			}
			throw Utils.newUnmatchedISE(item.getItemKind());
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

		private void addBomb(Bomb bomb) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();
			final BombKind bombKind = bomb.getBombKind();

			final Color green = hcc.get(getLevelColor(1, true));
			final String key = "bomb_" + bombKind.name() + "_desc";
			final String text;

			switch (bombKind) {
			case DYNAMITE: {
				final String min = IColoredStrings.typeset(BombOrBarrelEvent.DYNAMITE_CENTER_DAMAGE, markup, green);
				final String max = IColoredStrings.typeset(BombOrBarrelEvent.DYNAMITE_NEIGHBOR_DAMAGE, markup, green);
				text = msgs.bundle_format(key, min, max);
				break;
			}
			case PARALYSIS: {
				final int idur = bombKind.getEffectDuration();
				final String duration = IColoredStrings.typeset(idur, markup, green);
				text = msgs.bundle_format(key, duration);
				break;
			}
			case POISON:
				final int idur = bombKind.getEffectDuration();
				final String duration = IColoredStrings.typeset(idur, markup, green);
				final int idamage = SpellKind.getPoisonCumulativeDamage(idur);
				final String damage = IColoredStrings.typeset(idamage, markup, green);
				text = msgs.bundle_format(key, damage, duration);
				break;
			default:
				text = "";
				break;
			}

			final Label label = Descriptions.newLabel(sty, text);
			wrapAndAddLabel(table, label, colspan).align(Align.left);
		}

		private void addMiscItem(MiscItem mi) {
			final IMessages msgs = game.getMessages();

			final StringBuilder text = new StringBuilder();

			switch (mi.getMiscItemKind()) {
			case KEY:
				final Key<?> key = (Key<?>) mi;
				text.append(msgs.bundle_format("key_desc", msgs.presentLevelIdentifier(key.getLevel())));
				break;
			}

			final Label label = Descriptions.newLabel(sty, text.toString());
			wrapAndAddLabel(table, label, colspan).align(Align.left);
		}

		private void addPotion(/* @Nullable */ IAnimate animate, Potion potion) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final StringBuilder text = new StringBuilder();

			{
				final String flavor = msgs.bundle_get("potion_kind_" + potion.name() + "_flavor");
				if (flavor != null && !flavor.startsWith("???"))
					text.append(flavor);
			}

			boolean showThrowEffect = true;

			{
				text.append("\n\n");
				final String key = "potion_kind_" + potion.name() + "_drink";
				final Color green = hcc.get(getLevelColor(1, true));
				switch (potion) {
				case LIFE:
					if (Animates.drankStoneHeart(animate)) {
						// Special case
						/* Stone heart drank already */
						text.append(msgs.bundle_get("potion_kind_LIFE_effectless"));
						showThrowEffect = false;
						break;
					}
					// Usual business
					//$FALL-THROUGH$
				case STONE_HEART:
					final String now;
					final String next;
					if (animate == null) {
						now = "?";
						next = now;
					} else {
						final int inext;
						if (potion == Potion.LIFE) inext = PotionSolver.getLifePotionNextFullHealth(animate);
						else { assert potion == Potion.STONE_HEART;
							   inext = PotionSolver.getStoneHeartPotionFullHealth(animate); }
						now = String.valueOf(animate.getFullHealth());
						next = String.valueOf(inext);
					}
					if (potion == Potion.LIFE || !Animates.drankStoneHeart(animate))  {
						text.append(msgs.bundle_format(key, IColoredStrings.typeset(now, markup, green),
								IColoredStrings.typeset(next, markup, green)));
					} else {
						/* Stone heart drank already */
						text.append(msgs.bundle_get("potion_kind_STONE_HEART_drank_already"));
						showThrowEffect = false;
					}
					break;
				case POISON_IMMUNITY:
					text.append(msgs.bundle_format(key,
							      IColoredStrings.typeset(String.valueOf(PotionSolver.POISON_IMMUNITY_DURATION), markup, green)));
					break;
				case TELEPATHY:
					text.append(msgs.bundle_format(key,
							      IColoredStrings.typeset(String.valueOf(EffectKind.TELEPATHY.getDuration()), markup, green)));
					break;
				case FURY:
				case HEALTH:
				case MANY_COLORS:
				case NEGATION:
					text.append(msgs.bundle_get(key));
					break;
				}
			}

			if (showThrowEffect) {
				text.append("\n\n");
				switch (potion) {
				case LIFE:
				case FURY:
				case HEALTH:
				case MANY_COLORS:
				case POISON_IMMUNITY:
				case STONE_HEART:
				case TELEPATHY:
					text.append(msgs.bundle_get("potion_throw_same_effect_as_drink"));
					break;
				case NEGATION:
					text.append(msgs.bundle_get("potion_kind_" + potion.name() + "_throw"));
					break;
				}
			}

			final Label label = Descriptions.newLabel(sty, text.toString());
			wrapAndAddLabel(table, label, colspan).align(Align.left);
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

		private void addSpell(Spell item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			final StringBuilder text = new StringBuilder();

			final SpellKind skind = item.getSpellKind();
			if (skind == null) {
				text.append(msgs.bundle_get("spell_BLANK_desc"));
			} else {
				final String kflavor = "spell_" + skind.name() +  "_flavor";
				final String flavor = msgs.bundle_get(kflavor);
				if (!kflavor.startsWith("???")) {
					text.append(flavor);
					text.append("\n\n");
				}

				final String desc = "spell_" + skind.name() +  "_desc";
				final int effectiveLevel = item.getEffectiveLevel();

				final Color green = hcc.get(0, 255, 0);

				switch (skind) {
				case BLOOD_LUST:
				case CRUMBLE_WALL:
				case INVOCATION:
				case FINGER_OF_DEATH:
				case LAY_EGG:
					text.append("Spell " + skind + " is not supposed to end up here. Please report this bug to " + Global.MAIL);
					break;
				case DRAGON_SLAYING:
				case ORC_N_GOBS_N_TROLLS_SLAYING:
				case UNDEAD_SLAYING:
				case DRAGON_BREATH:
				case FIREBOLT:
				case VAMPIRISM: {
					final int damage = SpellKind.getDamage(skind, effectiveLevel);
					text.append(msgs.bundle_format(desc, typeset(damage, markup, green)));
					break;
				}
				case LIGHTNING: {
					final IDamage damage = LightningSolver.getLightningDamage(effectiveLevel);
					final int min = damage.getMin();
					final int max = damage.getMax();
					text.append(msgs.bundle_format(desc,
								  typeset(min, markup, green), typeset(max, markup, green)));
					break;
				}
				case FORCE:
				case HEALTH:
				case MAGIC_DRAIN:
				case PARALYSIS:
				case PROTECTION:
				case RAISE_SKELETON:
				case SLOWNESS: {
					final int amount;
					if (skind == SpellKind.FORCE)
						amount = ForceSolver.getForceFlyingDistance(null, effectiveLevel);
					else if (skind == SpellKind.HEALTH)
						amount = SpellKind.getHealthAmount(effectiveLevel);
					else if (skind == SpellKind.PROTECTION)
						amount = SpellKind.getProtectionAmount(effectiveLevel);
					else if (skind == SpellKind.RAISE_SKELETON)
						amount = SpellKind.getMaxSkeletons(effectiveLevel);
					else if (skind == SpellKind.SLOWNESS)
						amount = item.getDuration();
					else {
						assert skind == SpellKind.MAGIC_DRAIN ||
							   skind == SpellKind.PARALYSIS;
						amount = effectiveLevel;
					}
					text.append(msgs.bundle_format(desc, typeset(amount, markup, green)));
					break;
				}
				case POISON: {
					final int damage = Spell.SpellKind.getDamage(skind, effectiveLevel);
					text.append(msgs.bundle_format(desc,
								  typeset(effectiveLevel, markup, green), typeset(damage, markup, green)));
					break;
				}
				case QUIETUS:
				case TELEPORTATION:
					text.append(msgs.bundle_get(desc));
					break;
				}
			}

			final Label label = Descriptions.newLabel(sty, text.toString());
			wrapAndAddLabel(table, label, colspan).align(Align.left).prefWidth(getMaxWidth());
		}

		private void addRing(Ring item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();
			final RingKind ringKind = item.getRingKind();

			final String key = "ring_" + ringKind.name() + "_desc";
			final int level = item.getVanillaLevel();

			final String text;

			switch (ringKind) {
			case AWARENESS: {
				final Color green = hcc.get(getLevelColor(1, true));
				final int distance = RingKind.getAwarenessIncrease(item);
				final String max = typeset(distance, markup, green);
				text = msgs.bundle_format(key, max);
				break;
			}
			case DEXTERITY: {
				final Color green = hcc.get(getLevelColor(1, true));
				final String min = typeset(20 - level, markup, green);
				final String max = typeset(20, markup, green);
				text = msgs.bundle_format(key, min, max, max);
				break;
			}
			case SIGHT:
				text = "";
				break;
			case STRENGTH:
			case TOUGHNESS:
				final IColoredString<Color> boost = getLevelString(hcc, false, level, true);
				text = msgs.bundle_format(key, boost.presentWithMarkup(markup));
				break;
			default: text = ""; assert false;
			}
			final Label label = Descriptions.newLabel(sty, text);
			wrapAndAddLabel(table, label, colspan).align(Align.left).prefWidth(getMaxWidth());
		}

		/**
		 * @param wielder
		 * 			The wielder of {@code item}
		 * @param item
		 */
		private void addWeapon(/*@Nullable*/ IAnimate wielder, Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			addDamage(wielder, item, true);

			final int align = Align.left;

			{
				final List<Pair<Short, String>> buf = Lists.newArrayList();
				/* Critical, right after damage */
				final short critical = Animates.critical(wielder, item, buf, msgs);
				final int mult = 2 + (item.getWeaponKind().critical());
				if (0 <= critical && critical < 20) {
					final Color green = hcc.get(getLevelColor(1, true));
					final String min = typeset(String.valueOf(critical), markup, green);
					final String twenty = String.valueOf(20);
					final String max = typeset(twenty, markup, green);
					final StringBuilder text = new StringBuilder();
					final String smult = String.valueOf(mult);
					text.append(msgs.bundle_format("weapon_critical_desc",
							mult <= 2 ? smult : IColoredStrings.typeset(smult, markup, green),
							min, max));
					final int bsz = buf.size();
					if (1 < bsz) {
						text.append(markup.getMarkup(Descriptions.getPropertyColor(hcc)));
						text.append(" (");
						text.append(String.valueOf(critical));
						text.append("=");
						for (int i = 0; i < bsz; i++) {
							final Pair<Short, String> pair = buf.get(i);
							if (0 < i) text.append("-");
							text.append(String.valueOf(pair.fst));
						}
						text.append(")");
						text.append(markup.closeMarkup());
					}
					table.row();
					final Label critLabel = Descriptions.newLabel(sty, text.toString());
					wrapAndAddLabel(table, critLabel, colspan).align(align);
				}
			}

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

			ringContribution(wielder, RingKind.DEXTERITY, align);
			ringContribution(wielder, RingKind.STRENGTH, align);

			{
				/* Specials */
				final Color propColor = Descriptions.getPropertyColor(hcc);
				if (item.getWeaponKind().isTwoHanded()) {
					table.row();
					table.add(Descriptions.newLabel(sty, msgs.twoHanded(true), propColor))
						.colspan(colspan).align(align);
				}
				if (item.getWeaponKind() == WeaponKind.SPEAR) {
					table.row();
					table.add(Descriptions.newLabel(sty, msgs.bundle_get("weapon_SPEAR_special"), propColor))
						.colspan(colspan).align(align);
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

		private void ringContribution(IAnimate wielder, RingKind ringKind, int align) {
			final IInventory inventory = wielder == null ? null : wielder.getInventory();
			if (inventory == null) return;

			final HColorCenter<Color> hcc = game.getColorCenter();
			final IMessages msgs = game.getMessages();

			final List<Ring> rings = inventory.getWornRings(ringKind);
			if (rings == null) return;

			final int nbr = rings.size();
			for (int i = 0; i < nbr; i++) {
				final Ring ring = rings.get(i);
				if (ring == null) { assert false; continue; }
				final int level = ring.getVanillaLevel();
				assert 0 < level;
				final IColoredString<Color> bonus = IColoredString.Impl.create();
				final Color green = hcc.get(getLevelColor(level, true));
				bonus.append("-", green);
				bonus.append(String.valueOf(level), green);
				final String text = msgs.bundle_get("ring_" + ringKind.name()) + 
						 			": " +
								    msgs.bundle_format("ring_" + ring.getRingKind().name() + "_contributes",
								    				   bonus.presentWithMarkup(markup));
				table.row();
				table.add(Descriptions.newLabel(sty, text)).colspan(colspan).align(align);
			}
		}

		private static /* @Nullable */ IColor getLevelColor(int level, boolean colorize) {
			return colorize ? (level < 0 ? Colors.DESCRIPTION_NEGATIVE : Colors.DESCRIPTION_POSITIVE) : null;
		}

		private static IColoredString<Color> getLevelString(
				HColorCenter<Color> hcc, boolean showPlus, int level, boolean colorize) {
			final Color color = hcc.get(getLevelColor(level, colorize));
			final IColoredString<Color> result = IColoredString.Impl.<Color> create();
			if (level != 0) {
				if (showPlus)
					result.append(level < 0 ? "-" : "+", color);
				result.append(String.valueOf(Math.abs(level)), color);
			}
			return result;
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
			assert 3 <= colspan;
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
			{
				final Label runicLabel = newLabel(sty, markup, left.toString(), hcc.get(rkind.getColor()));
				final float prefWidth = getMaxWidth() / 2;
				runicLabel.setWrap(true);
				runicLabel.setWidth(prefWidth);
				table.add(runicLabel).padRight(sty.textFont.getSpaceXadvance()).prefWidth(prefWidth);
			}
			final StringBuilder probaString = new StringBuilder();
			probaString.append(String.valueOf(proba));
			probaString.append('%');
			switch (item.getIWRKind()) {
			case SHIELD: { probaString.append(" ").append(msgs.bundle_get("at_shield_block")); break; }
			case ARMOR: case RING: case SPELL: case WEAPON: break;
			}
			table.add(newLabel(sty, probaString.toString())).padRight(sty.textFont.getSpaceXadvance());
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
			wrapAndAddLabel(table, label, 1).align(Align.left);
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
