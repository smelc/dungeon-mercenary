package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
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
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class DropPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	private final IAnimate player;
	private final List<Item> toDrop;

	private DropPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, MenuShortcutsHelper shelper,
			IAnimate player, List<Item> toDrop) {
		super(game, buttons, shelper);
		this.player = player;
		this.toDrop = toDrop;

		addListener(new ChangeListener() {
			@Override
			public void changed(ChangeEvent event, Actor actor) {
				if (!(actor instanceof TextButton))
					return;
				final int idx = getChildren().indexOf(actor, true);
				if (idx == 0)
					/* The header */
					return;
				final int tsz = DropPanel.this.toDrop.size();
				final int jdx = idx - 1;
				if (jdx == tsz) {
					/* The cancel button */
					highlight(null);
					return;
				}
				if (jdx < 0) {
					assert false;
					return;
				}
				highlight(DropPanel.this.toDrop.get(jdx));
			}
		});
	}

	@Override
	public void dispose() {
		final com.hgames.core.panel.InventoryPanel inv = game.getInventoryPanel();
		if (inv != null)
			inv.setHighlight(null);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.DROP;
	}

	@Override
	protected void back() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.DROP);
	}

	protected void highlight(/* @Nullable */ Item item) {
		final com.hgames.core.panel.InventoryPanel inv = game.getInventoryPanel();
		if (inv != null)
			inv.setHighlight(item);
	}

	@Override
	protected void selectedButton(int index) {
		final int idx = toItemIndex(index);
		switch (idx) {
		case -2:
			return;
		case -1:
			back();
			return;
		default:
			if (!player.isDead()) {
				/* Do the drop */
				drop(idx);
				back();
			}
			return;
		}
	}

	/**
	 * @return -2 if invalid, -1 for the cancel button, otherwise an index in
	 *         {@link #toDrop}.
	 */
	protected int toItemIndex(int index) {
		if (index == 0) {
			/* The header */
			return -2;
		}

		final int tsz = toDrop.size();
		final int jdx = index - 1;
		if (jdx == tsz)
			/* The cancel button */
			return -1;

		if (jdx < 0) {
			Global.errLog(Tags.MENUS, "Unexpected index in menu: " + index + "(" + getClass().getSimpleName() + ")");
			return -2;
		}

		return jdx;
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

	public static <I extends ILevelIdentifier> DropPanel<I> create(GDXGame<I> game, IAnimate player) {
		final IMessages msgs = game.getMessages();
		final boolean showItemCharacter = game.getTitle().showItemCharacter();
		final HColorCenter<Color> hcc = game.getColorCenter();

		final List<IColoredString<Color>> buttonsText = new ArrayList<IColoredString<Color>>();
		buttonsText.add(IColoredString.Impl.<Color>create(msgs.getMenuName(ToggableMenu.DROP, true) + ":"));
		final List<InventoryItemDisplay<IColor>> iids = player.getInventory().present(game.getItemPresenter(),
				showItemCharacter);
		final int nbi = iids.size();
		final List<Item> toDrop = new ArrayList<Item>(nbi);

		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		final boolean dead = player.isDead();
		for (int i = 0; i < nbi; i++) {
			final InventoryItemDisplay<IColor> iid = iids.get(i);
			if (iid.item == null)
				/* The header, skip it */
				continue;
			final boolean cursed = iid.item instanceof ItemWithRunics && ((ItemWithRunics) iid.item).isCursed();
			toDrop.add(iid.item);
			final boolean disabled = dead || cursed;
			if (disabled)
				iid.display.setColor(hcc.toIColor(hcc.getDisabledButtonColor()));
			buttonsText.add(hcc.translate(iid.display));
			if (disabled)
				// +1 to account for the header
				shelper.addDoNotBind(i + 1);
		}

		buttonsText.add(IColoredString.Impl.<Color>create(msgs.cancel()));
		final int nbb = buttonsText.size();

		/* So that panel can be toggled */
		shelper.addUnbindables(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_DROP_PANEL));
		InventoryPanel.addUnbindables_(shelper, iids);

		shelper.setFocusedIndex(nbb, 1);

		return new DropPanel<I>(game, buttonsText, shelper, player, toDrop);
	}

}
