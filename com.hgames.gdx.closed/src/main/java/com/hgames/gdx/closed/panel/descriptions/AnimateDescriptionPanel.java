package com.hgames.gdx.closed.panel.descriptions;

import static com.hgames.core.attack.BinaryAttackSolver.getEvasion;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.LABEL_RIGHT_PAD;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.addSeparator;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newImageAndText;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.newStringLabel;
import static com.hgames.gdx.closed.panel.descriptions.Descriptions.parenthesize;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.attack.BinaryAttackSolver;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.backend.FullMapBackend;
import com.hgames.gdx.closed.panel.descriptions.ItemDescriptionPanel.RunicsTableContributor;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class AnimateDescriptionPanel extends HPanelTable implements IExplorePanel {

	private final Coord explored;
	private final GDXGame<?> game;
	private /* @Nullable */ final IAnimate other;
	private final IAnimate player;

	public AnimateDescriptionPanel(GDXGame<?> game, IAnimate player, /* @Nullable */ IAnimate other, Coord explored) {
		this.game = game;
		this.player = player;
		assert player.isPlayer();
		this.other = other;
		this.explored = explored;
		assert other == null | !other.isPlayer();

		final DescriptionPanelStyle sty = DescriptionPanelStyle.create(game);
		sty.enableMarkup();
		final FullMapBackend<Color> backend = game.getMapBackend();
		final boolean orunics = RunicsTableContributor.doRunics(other, true)
				|| RunicsTableContributor.doRunics(other, false);
		final int colspan = 2 + (orunics ? 1 : 0);

		final Table root = this;

		final boolean ranged;
		if (other == null)
			ranged = false;
		else {
			boolean ranged_ = false;
			final IInventory inventory = other.getInventory();
			final Weapon fstw = inventory.getFirstWieldedWeapon();
			ranged_ |= fstw != null && fstw.getWeaponKind().isRangedWeapon();
			final Weapon sndw = inventory.getSecondWieldedWeapon();
			ranged_ |= sndw != null && sndw.getWeaponKind().isRangedWeapon();
			ranged = ranged_;
		}

		final IMessages msgs = game.getMessages();
		root.add();
		final String you = msgs.bundle_get("You");
		if (other != null) {
			final Actor image = backend.createStandaloneActor(sty.textFont, other);
			final String monsterText = parenthesize(msgs.presentMonsterKind(other.getMonsterKind()));
			root.add(newImageAndText(sty, image, newStringLabel(sty, monsterText)))
					.padRight(Descriptions.LABEL_RIGHT_PAD);
		}
		root.add(newImageAndText(sty, backend.createStandaloneActor(sty.textFont, player),
				newStringLabel(sty, parenthesize(you))));
		root.row();

		final List<Short> buf = new ArrayList<Short>();
		addEvasions(root, sty, ranged, buf);

		final boolean twoWeapons = hasTwoWeapons(player) || hasTwoWeapons(other);

		final String attackLabelBase = ranged ? msgs.AttackRanged() : msgs.attack(true);
		{
			String attackLabel = attackLabelBase + (twoWeapons ? " #1" : "");
			root.add(newStringLabel(sty, attackLabel)).padRight(LABEL_RIGHT_PAD).align(Align.left);
			if (other != null)
				addAttack(root, sty, other, ranged, player, true, buf);
			addAttack(root, sty, player, ranged, other, true, buf);
		}
		if (twoWeapons) {
			root.row();
			final String attackLabel = attackLabelBase + " #2";
			root.add(newStringLabel(sty, attackLabel)).padRight(LABEL_RIGHT_PAD).align(Align.left);
			if (other != null)
				addAttack(root, sty, other, ranged, player, false, buf);
			addAttack(root, sty, player, ranged, other, false, buf);
		}

		if (orunics) {
			row();
			addSeparator(game, root, colspan, null);
			{
				/* Header */
				row();
				final Actor image = backend.createStandaloneActor(sty.textFont, other);
				final String monsterText = parenthesize(msgs.presentMonsterKind(other.getMonsterKind()));
				root.add(newImageAndText(sty, image, newStringLabel(sty, monsterText)))
						.padRight(Descriptions.LABEL_RIGHT_PAD).colspan(colspan);
			}
			final IInventory oinventory = other.getInventory();
			final IMarkup<Color> markup = new GDXMarkup();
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
	public boolean needsBorder() {
		return true;
	}

	private void addAttack(Table root, DescriptionPanelStyle sty, IAnimate attacker, boolean ranged,
			/* @Nullable */ IAnimate defender, boolean fstOrSecondWeapon, List<Short> buf) {
		assert attacker != null;
		final /* @Nullable */ Weapon weapon = getWeapon(attacker, fstOrSecondWeapon);
		if (weapon == null) {
			/* Empty cell */
			root.add();
			return;
		} else {
			assert buf.isEmpty();
			BinaryAttackSolver.getAttack(attacker, defender, weapon, ranged, buf);
			final /* @Nullable */ String sum = getSum(buf);
			buf.clear();
			if (sum == null)
				/* Empty cell */
				root.add();
			else
				root.add(newStringLabel(sty, sum));
		}
	}

	private void addEvasion(Table root, DescriptionPanelStyle sty, boolean ranged, List<Short> buf) {
		if (other != null)
			addEvasion(root, sty, ranged, other, buf);
		addEvasion(root, sty, ranged, player, buf);
	}

	private void addEvasions(Table root, DescriptionPanelStyle sty, boolean ranged, List<Short> buf) {
		final IMessages msgs = game.getMessages();
		if (ranged) {
			root.add(newStringLabel(sty, msgs.EvasionRanged())).padRight(LABEL_RIGHT_PAD).align(Align.left);
			addEvasion(root, sty, true, buf);
			root.row();
		}
		root.add(newStringLabel(sty, msgs.evasion(true))).padRight(LABEL_RIGHT_PAD).align(Align.left);
		addEvasion(root, sty, false, buf);
		root.row();
	}

	private /* @Nullable */ Weapon getWeapon(/* @Nullable */ IAnimate animate, boolean fstOrSecond) {
		if (animate == null)
			return null;
		final IInventory inventory = animate.getInventory();
		if (inventory == null)
			return null;
		return fstOrSecond ? inventory.getFirstWieldedWeapon() : inventory.getSecondWieldedWeapon();
	}

	private static void addEvasion(Table root, DescriptionPanelStyle sty, boolean ranged, IAnimate animate,
			List<Short> buf) {
		if (animate == null)
			return;
		assert buf.isEmpty();
		getEvasion(animate, ranged, buf);
		final /* @Nullable */ String sum = getSum(buf);
		buf.clear();
		if (sum == null)
			root.add();
		else
			root.add(newStringLabel(sty, sum));
	}

	private static /* @Nullable */ String getSum(List<Short> buf) {
		final int sz = buf.size();
		switch (sz) {
		case 0:
			return String.valueOf(0);
		case 1:
			return String.valueOf(buf.get(0));
		default:
			final StringBuilder builder = new StringBuilder();
			int sum = 0;
			for (int i = 0; i < sz; i++) {
				final Short mod = buf.get(i);
				assert mod.intValue() != 0;
				if (0 < i)
					builder.append("+");
				builder.append(mod.toString());
				sum += mod.intValue();
			}
			builder.append("=");
			builder.append(String.valueOf(sum));
			return builder.toString();
		}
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
