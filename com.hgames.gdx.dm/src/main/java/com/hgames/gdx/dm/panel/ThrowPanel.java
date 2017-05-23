package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.IKeysInterpretation.Action;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.ThrowableOrSpellItem;
import com.hgames.core.dm.item.bomb.Bomb;
import com.hgames.core.dm.item.bomb.Bombs;
import com.hgames.core.dm.item.bomb.Bomb.BombActionKind;
import com.hgames.core.dm.item.bomb.Bomb.BombKind;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.item.potion.Potion.PotionActionKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.ui.ToggableMenu;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.solvers.GdxBombSolver;
import com.hgames.gdx.dm.solvers.GdxPotionSolver;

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
		addUnbindable(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_THROW_PANEL));
		InventoryPanel.addUnbindables(this, items);

		setButtons(buttonsText);
	}

	/* Implemented in this manner, to display in a stable order */
	private void addBombs(ColoredStringList<Color> buttonsText) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final HColorCenter<Color> hcc = game.getColorCenter();
		/*
		 * Should be useless, since this panel cannot be opened when dead; but
		 * being safe
		 */
		final boolean dead = player.isDead();
		for (BombKind k : BombKind.values()) {
			if (inventory.hasAtLeastOne(k)) {
				final Bomb stub = Bombs.getReadOnly(k);
				this.items.add(stub);
				/* 1: Because a bomb is thrown one at a time */
				final IColoredString<Color> text = ip.present(stub, 1);
				if (dead) {
					text.setColor(hcc.getDisabledButtonColor());
					addDoNotBind(buttonsText.size());
				}
				buttonsText.add(text);
			}
		}
	}

	/* Implemented in this manner, to display in a stable order */
	private void addPotions(ColoredStringList<Color> buttonsText) {
		final Inventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final HColorCenter<Color> hcc = game.getColorCenter();
		/*
		 * Should be useless, since this panel cannot be opened when dead; but
		 * being safe
		 */
		final boolean dead = player.isDead();
		for (PotionKind k : PotionKind.values()) {
			if (inventory.hasAtLeastOne(k)) {
				final Potion stub = Potions.getReadOnly(k);
				this.items.add(stub);
				/* 1: Because a potion is thrown one at a time */
				final IColoredString<Color> text = ip.present(stub, 1);
				if (dead) {
					text.setColor(hcc.getDisabledButtonColor());
					addDoNotBind(buttonsText.size());
				}
				buttonsText.add(text);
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

		if (player.isDead())
			return;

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
		game.togglePathChoosingMode(
				new GdxBombSolver<Color>(game, player, Bombs.getReadOnly(k), BombActionKind.THROW, false));
	}

	private void goIntoCastingMode(PotionKind k) {
		game.togglePathChoosingMode(new GdxPotionSolver<Color>(game, player, Potions.getReadOnly(k),
				PotionActionKind.THROW, false));
	}

}
