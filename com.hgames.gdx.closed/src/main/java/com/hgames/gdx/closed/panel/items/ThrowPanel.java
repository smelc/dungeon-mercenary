package com.hgames.gdx.closed.panel.items;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation.Action;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DistanceItem;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombActionKind;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.bomb.Bombs;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.InventoryPanel;
import com.hgames.gdx.closed.solvers.GdxBombSolver;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ThrowPanel<I extends ILevelIdentifier> extends ItemsInInventoryPanel<I, DistanceItem> {

	private final IAnimate player;

	private ThrowPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, MenuShortcutsHelper shelper,
			IAnimate player, List<DistanceItem> items) {
		super(game, buttons, shelper, items);
		this.player = player;
	}

	public static <I extends ILevelIdentifier> ThrowPanel<I> create(GDXGame<I> game, IAnimate player) {
		final IMessages msgs = game.getMessages();

		final List<IColoredString<Color>> buttons = new ArrayList<IColoredString<Color>>();

		buttons.add(IColoredString.Impl.<Color>create(msgs.getMenuName(ToggableMenu.THROW, true) + ":"));
		final List<DistanceItem> items = new ArrayList<DistanceItem>(8);

		addBombs(game, player, buttons, items);
		addPotions(game, player, buttons, items);

		buttons.add(IColoredString.Impl.<Color>create(msgs.cancel()));

		final int nbb = buttons.size();

		final HColorCenter<Color> hcc = game.getColorCenter();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the latter does
		 * bindings.
		 */
		/* So that panel can be toggled */
		for (char c : game.getKeysInterpretation().getShortcuts(Action.TOGGLE_THROW_PANEL))
			shelper.addUnbindable(c);
		InventoryPanel.addUnbindables(shelper, items);

		shelper.setFocusedIndex(nbb, 1);

		return new ThrowPanel<I>(game, buttons, shelper, player, items);
	}

	/* Implemented in this manner, to display in a stable order */
	private static void addBombs(Game<?, Color> game, IAnimate player, List<IColoredString<Color>> buttons,
			List<DistanceItem> items) {
		final IInventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final boolean showItemCharacter = game.getTitle().showItemCharacter();
		for (BombKind k : BombKind.values()) {
			if (inventory.hasAtLeastOne(k)) {
				final Bomb stub = Bombs.getReadOnly(k);
				items.add(stub);
				/* 1: Because a bomb is thrown one at a time */
				final IColoredString<Color> text = ip.present(stub, 1, showItemCharacter);
				buttons.add(text);
			}
		}
	}

	/* Implemented in this manner, to display in a stable order */
	private static void addPotions(Game<?, Color> game, IAnimate player, List<IColoredString<Color>> buttons,
			List<DistanceItem> items) {
		final IInventory inventory = player.getInventory();
		if (inventory == null)
			return;
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final boolean showItemCharacter = game.getTitle().showItemCharacter();
		for (Potion k : Potion.values()) {
			if (inventory.hasAtLeastOne(k)) {
				items.add(k);
				/* 1: Because a potion is thrown one at a time */
				final IColoredString<Color> text = ip.present(k, 1, showItemCharacter);
				buttons.add(text);
			}
		}
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.THROW;
	}

	@Override
	protected void back() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.THROW);
	}

	@Override
	protected void selectedButton(int index) {
		final int jdx = toItemIndex(index);
		switch (jdx) {
		case -2:
			return;
		case -1:
			/* The cancel button */
			back();
			return;
		default:
			if (player.isDead())
				return;

			final DistanceItem item = items.get(jdx);
			switch (item.getDistanceItemKind()) {
			case BOMB:
				goIntoCastingMode(((Bomb) item).getBombKind());
				break;
			case POTION:
				goIntoCastingMode((Potion) item);
				break;
			case SPELL:
				Global.errLog(Tags.MENUS, "Spells aren't supposed to appear in " + getClass().getSimpleName());
				return;
			}

			/* Close menu */
			back();
			return;
		}
	}

	private void goIntoCastingMode(BombKind k) {
		game.togglePathChoosingMode(
				new GdxBombSolver<I, Color>(game, player, Bombs.getReadOnly(k), BombActionKind.THROW, false));
	}

	private void goIntoCastingMode(Potion k) {
		game.togglePathChoosingMode(new GdxPotionSolver<I, Color>(game, player, k, PotionActionKind.THROW, false));
	}

}
