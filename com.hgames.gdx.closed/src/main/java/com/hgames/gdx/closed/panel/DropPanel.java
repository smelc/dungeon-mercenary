package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation.Action;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.DropSolver;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemSolver;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.InventoryItemDisplay;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class DropPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	private final IAnimate player;
	private final List<Item> toDrop;

	public DropPanel(GDXGame<I> game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages msgs = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.DROP, true) + ":");
		final List<InventoryItemDisplay<IColor>> iids = player.getInventory()
				.present(game.getItemPresenter());
		final int nbi = iids.size();
		this.toDrop = new ArrayList<Item>(nbi);
		final boolean dead = player.isDead();
		for (int i = 0; i < nbi; i++) {
			final InventoryItemDisplay<IColor> iid = iids.get(i);
			final boolean cursed = iid.item instanceof ItemWithRunics
					&& ((ItemWithRunics) iid.item).isCursed();
			toDrop.add(iid.item);
			final boolean disabled = dead || cursed;
			if (disabled)
				iid.display.setColor(hcc.toIColor(hcc.getDisabledButtonColor()));
			buttonsText.add(hcc.translate(iid.display));
			if (disabled)
				// +1 to account for the header
				addDoNotBind(i + 1);
		}

		buttonsText.addTextOnNewLine(msgs.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'setButtons', as the
		 * latter does bindings
		 */
		/* So that panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_DROP_PANEL));
		InventoryPanel.addUnbindables_(this, iids);

		setButtons(buttonsText);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.DROP;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.DROP);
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

		final int tsz = toDrop.size();
		final int jdx = index - 1;
		if (jdx == tsz) {
			/* The cancel button */
			cancel();
			return;
		}

		if (jdx < 0) {
			Global.errLog(Tags.MENUS, "Unexpected index in drop menu: " + index);
			return;
		}

		if (player.isDead())
			/* Should not do */
			return;

		assert jdx < tsz;

		/* Do the drop */
		drop(jdx);
		/* Close menu */
		cancel();
	}

	/**
	 * @param jdx
	 *            The index in {@link #toDrop}.
	 */
	private void drop(int jdx) {
		final ItemSolver<?, ?, ?> solver = new DropSolver<I, Color>(game, player, toDrop.get(jdx), false);
		solver.solve();
		if (solver.isTurnConsumed())
			game.rightAfterPlayerTurn(player);
	}

}
