package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.solvers.GdxBombSolver;
import com.hgames.gdx.solvers.GdxPotionSolver;
import com.hgames.shared.Global;
import com.hgames.shared.IKeysInterpretation.Action;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bombs;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.item.ThrowableOrSpellItem;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.ui.ToggableMenu;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ThrowPanel extends StuffPanel {

	private final IAnimate player;
	/** Either {@link Potion} or {@link Bomb} */
	private final List<ThrowableOrSpellItem> items;

	public ThrowPanel(GDXGame game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages msgs = game.getGlobal().messages;

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.THROW, true) + ":");
		this.items = new ArrayList<ThrowableOrSpellItem>(8);

		addBombs(buttonsText);
		addPotions(buttonsText);

		buttonsText.addTextOnNewLine(msgs.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the
		 * latter does bindings.
		 */
		/* So that panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getShortcut(Action.TOGGLE_THROW_PANEL));
		InventoryPanel.addUnbindables(this);

		setButtons(buttonsText);
	}

	/* Implemented in this manner, to display in a stable order */
	private void addBombs(ColoredStringList<Color> buttonsText) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final HColorCenter<Color> hcc = game.getColorCenter();
		final IMessages msgs = game.getMessages();
		for (BombKind k : BombKind.values()) {
			if (inventory.hasAtLeastOne(k)) {
				final Bomb stub = Bombs.getReadOnly(k);
				this.items.add(stub);
				/* 1: Because a bomb is thrown one at a time */
				buttonsText.add(hcc.translate(stub.presentInInventory(hcc, msgs, 1)));
			}
		}
	}

	/* Implemented in this manner, to display in a stable order */
	private void addPotions(ColoredStringList<Color> buttonsText) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final HColorCenter<Color> hcc = game.getColorCenter();
		final IMessages msgs = game.getMessages();
		for (PotionKind k : PotionKind.values()) {
			if (inventory.hasAtLeastOne(k)) {
				final Potion stub = Potions.getReadOnly(k);
				this.items.add(stub);
				/* 1: Because a potion is thrown one at a time */
				buttonsText.add(hcc.translate(stub.presentInInventory(hcc, msgs, 1)));
			}
		}
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.THROW;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.THROW);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		return 1;
	}

	@Override
	protected void selectedButton(int index) {
		if (index == 0) {
			/* The header */
			return;
		}

		final int tsz = items.size();
		final int jdx = index - 1;
		if (jdx == tsz) {
			/* The cancel button */
			cancel();
			return;
		}

		if (jdx < 0) {
			Global.errLog(Tags.MENUS, "Unexpected index in throw menu: " + index);
			return;
		}

		assert jdx < tsz;
		final ThrowableOrSpellItem item = items.get(jdx);
		switch (item.getThrowableItemKind()) {
		case BOMB:
			goIntoCastingMode(((Bomb) item).getBombKind());
			break;
		case POTION:
			goIntoCastingMode(((Potion) item).getPotionKind());
			break;
		case SPELL:
			Global.errLog(Tags.MENUS, "Spells aren't supposed to appear in " + getClass().getSimpleName());
			return;
		}

		/* Close menu */
		cancel();
	}

	private void goIntoCastingMode(BombKind k) {
		game.toggleThrowMode(
				new GdxBombSolver<Color>(game, player, Bombs.getReadOnly(k), BombActionKind.THROW, false));
	}

	private void goIntoCastingMode(PotionKind k) {
		game.toggleThrowMode(new GdxPotionSolver<Color>(game, player, Potions.getReadOnly(k),
				PotionActionKind.THROW, false));
	}

}
