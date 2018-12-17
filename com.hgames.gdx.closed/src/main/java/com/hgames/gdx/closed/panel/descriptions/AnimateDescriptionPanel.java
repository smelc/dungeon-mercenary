package com.hgames.gdx.closed.panel.descriptions;

import static com.hgames.core.attack.BinaryAttackSolver.getEvasion;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.LABEL_RIGHT_PAD;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.addSeparator;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newImageAndText;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newLabel;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.parenthesize;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.attack.BinaryAttackSolver;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellColorClient;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.core.monster.MKind;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.panel.descriptions.ItemDescriptionPanel.ItemTableContributor;
import com.hgames.gdx.closed.panel.descriptions.ItemDescriptionPanel.RunicsTableContributor;
import com.hgames.gdx.closed.screen.GameScreen;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.lib.color.Colors;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class AnimateDescriptionPanel extends HPanelTable implements IExplorePanel {

	private final Coord explored;
	private final GDXGame<?> game;
	private /* @Nullable */ final IAnimate other;
	private final IAnimate player;
	private final boolean showPlayer;

	private final short colspan;
	private final boolean orunics;
	private final Label monsterName;
	private final DescriptionPanelStyle sty;
	private final IMarkup<Color> markup;
	/** A map from {@link Label} to shorter and shorter texts, for {@link #minimizeWidth} */
	private final Map<Label, List<String>> labelToTexts;
	/** The index in values of {@link #labelToTexts} that should be used at next width minimizing */
	private int nextLabelAltText = 1;

	public AnimateDescriptionPanel(GDXGame<?> game, IAnimate player, /* @Nullable */ IAnimate other, Coord explored) {
		this(game, player, other, explored, true);
	}

	private AnimateDescriptionPanel(GDXGame<?> game, IAnimate player, /* @Nullable */ IAnimate other,
			Coord explored, boolean showPlayer) {
		this.game = game;
		this.player = player;
		assert player.isPlayer();
		this.other = other;
		this.explored = explored;
		assert other == null || !other.isPlayer();
		assert showPlayer || other != null;
		this.showPlayer = showPlayer;
		this.labelToTexts = new HashMap<Label, List<String>>();

		setBackground(game.gameScreen.getAssetManager().getButtonNinePatch(NinePatchFlavor.VANILLA));

		this.sty = DescriptionPanelStyle.create(game);
		sty.enableMarkup();
		final FullMapBackend<Color> backend = game.getMapBackend();
		final HColorCenter<Color> hcc = game.getColorCenter();
		this.orunics = RunicsTableContributor.doRunics(other, true)
				|| RunicsTableContributor.doRunics(other, false);
		this.colspan = (short) (2 + (showPlayer || orunics ? 1 : 0));
		this.markup = game.gameScreen.getMarkup();

		final float padding = Descriptions.getPadding(sty);
		final Table root = this;

		final Weapon ofstw; final Weapon osndw;

		final boolean ranged;
		if (other == null) {
			ranged = false;
			ofstw = null; osndw = null;
		} else {
			boolean ranged_ = false;
			final IInventory oinventory = other.getInventory();
			ofstw = oinventory.getFirstWieldedWeapon();
			ranged_ |= ofstw != null && ofstw.getWeaponKind().isRangedWeapon();
			osndw = oinventory.getSecondWieldedWeapon();
			ranged_ |= osndw != null && osndw.getWeaponKind().isRangedWeapon();
			ranged = ranged_;
		}

		final IMessages msgs = game.getMessages();
		root.add();
		final String you = msgs.bundle_get("You");
		if (other == null)
			monsterName = null;
		else {
			final Actor image = backend.createStandaloneActor(sty.textFont, other);
			final String monsterText = parenthesize(msgs.presentMonsterKind(other.getMonsterKind()));
			this.monsterName = newLabel(sty, monsterText);
			root.add(newImageAndText(sty, image, monsterName)).padRight(Descriptions.LABEL_RIGHT_PAD);
		}
		if (showPlayer)
			root.add(newImageAndText(sty, backend.createStandaloneActor(sty.textFont, player),
					newLabel(sty, parenthesize(you))));
		root.row();

		final List<Pair<Short, String>> buf = new ArrayList<Pair<Short, String>>();
		addEvasions(root, ranged, buf);

		final IInventory pinventory = player.getInventory();
		final boolean twoWeapons = (showPlayer && hasTwoWeapons(player)) || hasTwoWeapons(other);

		final ItemTableContributor icontributor = new ItemTableContributor(
				game, markup, sty, root, colspan);

		final String attackLabelBase = msgs.attack(true);
		{
			/* First attack */
			final String tail = (twoWeapons ? " #1" : "");
			String attackLabel = attackLabelBase + tail;
			addLineFirstCell(root, newLabel(sty, attackLabel));
			if (other != null)
				addAttack(root, other, player, true, buf);
			if (showPlayer)
				addAttack(root, player, other, true, buf);
			if (ofstw != null || (showPlayer && pinventory.hasFirstWieldedWeapon())) {
				/* Damage */
				row();
				addLineFirstCell(root, newLabel(sty, msgs.bundle_get("Damage") + tail));
				icontributor.addDamage(other, ofstw, false);
				if (showPlayer)
					icontributor.addDamage(player, pinventory.getFirstWieldedWeapon(), false);
			}
		}
		if (twoWeapons) {
			/* Second attack */
			root.row();
			final String attackLabel = attackLabelBase + " #2";
			addLineFirstCell(root, newLabel(sty, attackLabel));
			if (other != null)
				addAttack(root, other, player, false, buf);
			if (showPlayer)
				addAttack(root, player, other, false, buf);

			/* Damage */
			row();
			addLineFirstCell(root, newLabel(sty, msgs.bundle_get("Damage") + " #2"));
			icontributor.addDamage(other, osndw, false);
			if (showPlayer)
				icontributor.addDamage(player, pinventory.getSecondWieldedWeapon(), false);
		}

		addHealths(root);

		final boolean animatePurelyByMagic = other != null && other.getMonsterKind().isAnimatedPurelyByMagic;
		final boolean laysEggs = Animates.layEggs(other);
		final boolean regenerates = other != null && 0 < other.getMonsterKind().regeneration;
		final boolean immunities = other != null && Animates.isImmuneToSomething(other, true);
		final boolean weakness = other != null && other.getRace().getWeakness() != null;
		final boolean more = orunics || animatePurelyByMagic || laysEggs || regenerates
				|| immunities || weakness;

		if (more) {
			addSeparator(game, root, colspan, null).padTop(padding * 2);
			{
				/* Header */
				row();
				final Actor image = backend.createStandaloneActor(sty.textFont, other);
				final String monsterText = parenthesize(msgs.presentMonsterKind(other.getMonsterKind()));
				root.add(newImageAndText(sty, image, newLabel(sty, monsterText)))
						.padRight(Descriptions.LABEL_RIGHT_PAD).colspan(colspan);
			}
		}

		if (animatePurelyByMagic) {
			final Color color = hcc.get(MKind.ANIMATED_PURELY_BY_MAGIC_COLOR);
			final String text = msgs.bundle_get("Animated_purely_by_magic");
			addSpecial(root, text, color);
		}

		if (laysEggs) {
			final Color color = hcc.get(SpellKind.LAY_EGG.getIColor(SpellColorClient.TEXT));
			final String text = msgs.bundle_get("Lays_eggs");
			addSpecial(root, text, color);
		}

		if (weakness) {
			final IColoredString<Color> text = IColoredString.Impl.<Color>create();
			text.append(msgs.bundle_get("Weakness"));
			text.append(":");
			final RunicKind rkind = other.getRace().getWeakness();
			assert rkind != null;
			text.append(" ");
			text.append(msgs.presentRunicKind(rkind), hcc.get(rkind.getColor()));
			addSpecial(root, text);
		}

		if (immunities) {
			final IColoredString<Color> text = IColoredString.Impl.<Color>create();
			text.append(msgs.bundle_get("Immunities"));
			text.append(":");
			boolean some = false;
			for (RunicKind rkind : RunicKind.values()) {
				if (other.isImmuneTo(rkind, true)) {
					text.append(" ");
					text.append(msgs.presentRunicKind(rkind), hcc.get(rkind.getColor()));
					some |= true;
				}
			}
			assert some;
			addSpecial(root, text);
		}

		if (orunics) {
			final IInventory oinventory = other.getInventory();
			final RunicsTableContributor rcontrib = new RunicsTableContributor(game, markup, sty, root, colspan);
			rcontrib.add(oinventory.getFirstWieldedWeapon(), false);
			rcontrib.add(oinventory.getSecondWieldedWeapon(), false);
		}
	}

	@Override
	public boolean closeUponExploreCoordChange() {
		return true;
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
		Global.infoLog(Tags.LAYOUT, "Table is too wide, trying minimizing it, strength " + strength);
		if (strength == 0 && monsterName != null) {
			monsterName.setText("");
			return true;
		} else {
			boolean result = false;
			for (Label label : labelToTexts.keySet()) {
				final List<String> alts = labelToTexts.get(label);
				if (nextLabelAltText < alts.size()) {
					/* Change label */
					label.setText(alts.get(nextLabelAltText));
					result |= true;
				}
			}
			if (result)
				nextLabelAltText++;
			return result;
		}
	}

	@Override
	public HPanelTable minimizedVariant() {
		/* Cannot do or minimized already or need 3 columns anyway */
		if (other == null || !showPlayer || orunics) return null;
		Global.infoLog(Tags.LAYOUT, "Minimized panel without player is being tried");
		/* Do not show player */
		return new AnimateDescriptionPanel(game, player, other, explored, false);
	}

	@Override
	public boolean needsBorder() {
		return true;
	}

	protected void addHealths(Table root) {
		row();
		addLineFirstCell(root, newLabel(sty, game.getMessages().bundle_get("Health")));
		addHealth(root, other);
		if (showPlayer)
			addHealth(root, player);
	}

	/** @return Whether there's such a weapon in {@code attacker } */
	private boolean addAttack(Table root, IAnimate attacker, /* @Nullable */ IAnimate defender,
			boolean fstOrSecondWeapon, List<Pair<Short, String>> buf) {
		assert attacker != null;
		final /* @Nullable */ Weapon weapon = getWeapon(attacker, fstOrSecondWeapon);
		if (weapon == null) {
			root.add(newLabel(sty, String.valueOf(0)));
			return false;
		} else {
			assert buf.isEmpty();
			BinaryAttackSolver.getAttack(attacker, defender, weapon, buf, game.getMessages());
			final /* @Nullable */ Label label = getSumLabel(game.gameScreen, buf);
			buf.clear();
			if (label == null)
				root.add(newLabel(sty, String.valueOf(0)));
			else
				root.add(label);
			return true;
		}
	}

	private void addEvasion(Table root, boolean ranged, List<Pair<Short, String>> buf) {
		if (other != null)
			addEvasion(root, ranged, other, buf);
		if (showPlayer)
			addEvasion(root, ranged, player, buf);
	}

	private void addEvasions(Table root, boolean ranged, List<Pair<Short, String>> buf) {
		final IMessages msgs = game.getMessages();
		if (ranged) {
			root.add(newLabel(sty, msgs.EvasionRanged())).padRight(LABEL_RIGHT_PAD).align(Align.left);
			addEvasion(root, true, buf);
			root.row();
		}
		root.add(newLabel(sty, msgs.evasion(true))).padRight(LABEL_RIGHT_PAD).align(Align.left);
		addEvasion(root, false, buf);
		root.row();
	}

	private void addHealth(Table table, /*@Nullable*/ IAnimate animate) {
		if (animate == null) { table.add(); /* empty cell */ return; }
		final int health = animate.getHealth();
		final int full = animate.getFullHealth();
		final Color color;
		final HColorCenter<Color> hcc = game.getColorCenter();
		if ((full / 2) < health)
			color = hcc.get(Colors.WHITE);
		else if ((full / 4) < health)
			/* Orange */
			color = hcc.get(255, 143, 0);
		else
			color = hcc.get(Colors.RED);
		final IColoredString<Color> text = IColoredString.Impl.create();
		text.append(String.valueOf(health), color);
		text.append("/");
		text.append(String.valueOf(full));
		table.add(Descriptions.newLabel(sty, text.presentWithMarkup(markup)));
	}

	private Cell<Actor> addLineFirstCell(Table table, Actor actor) {
		final float padding = Descriptions.getPadding(sty);
		return table.add(actor).padRight(padding).align(Align.left);
	}

	private void addSpecial(Table root, String text, Color color) {
		row();
		root.add(newLabel(sty, markup, text, color)).colspan(colspan).align(Align.left);
	}

	private void addSpecial(Table root, IColoredString<Color> text) {
		row();
		root.add(newLabel(sty, markup, text)).colspan(colspan).align(Align.left);
	}

	private /* @Nullable */ Weapon getWeapon(/* @Nullable */ IAnimate animate, boolean fstOrSecond) {
		if (animate == null)
			return null;
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return null;
		return fstOrSecond ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
	}

	private void addEvasion(Table root, boolean ranged, IAnimate animate, List<Pair<Short, String>> buf) {
		if (animate == null)
			return;
		assert buf.isEmpty();
		getEvasion(animate, ranged, true, buf, game.getMessages());
		final Label label = getSumLabel(game.gameScreen, buf);
		buf.clear();
		root.add(label);
	}

	/**
	 * Interface over {@link #getSum} that takes care of filling {@link #labelToTexts}
	 * @return The label created, or null
	 */
	private Label getSumLabel(GameScreen<?> screen, List<? extends Pair<Short, String>> buf) {
		final List<String> alts = getSum(screen, buf);
		assert !alts.isEmpty();
		final Label label = newLabel(sty, alts.isEmpty() ? "" : alts.get(0));
		labelToTexts.put(label, alts);
		return label;
	}

	/**
	 * @param screen
	 * @param buf
	 * @return The alternative texts, by decreasing length (for minimizing consumed width)
	 */
	static List<String> getSum(GameScreen<?> screen, List<? extends Pair<Short, String>> buf) {
		final int sz = buf.size();
		final List<String> result = new ArrayList<String>(3);
		switch (sz) {
		case 0:
			result.add(String.valueOf(0));
			break;
		case 1:
			result.add(String.valueOf(buf.get(0).fst));
			break;
		default:
			final StringBuilder builder = new StringBuilder();
			int sum = 0;
			for (int i = 0; i < sz; i++) {
				final Short mod = buf.get(i).fst;
				assert mod.intValue() != 0;
				if (0 < i)
					builder.append("+");
				builder.append(mod.toString());
				sum += mod.intValue();
			}
			builder.append("=");
			final String total = String.valueOf(sum);
			builder.append(total);
			final String short_ = builder.toString();

			final IMarkup<Color> markup = screen.getMarkup();

			builder.append(markup.getMarkup(Descriptions.getPropertyColor(screen.getColorCenter())));
			builder.append(" (");
			// Add explanation
			for (int i = 0; i < sz; i++) {
				if (0 < i)
					builder.append("+");
				builder.append(buf.get(i).snd);
			}
			builder.append(")");
			builder.append(markup.closeMarkup());
			/* Long version sum+...+sum=total (explanation) */
			result.add(builder.toString());
			/* Short version: sum+...+sum=total */
			result.add(short_);
			/* Shortest version: only the total */
			result.add(total);
			break;
		}
		return result;
	}

	private static boolean hasTwoWeapons(/* @Nullable */ IAnimate animate) {
		if (animate == null)
			return false;
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return false;
		return inventory.getFirstWieldedWeapon() != null && inventory.getSecondWieldedWeapon() != null;
	}

}
