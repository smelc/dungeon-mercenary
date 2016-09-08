package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.DropSolver;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.messages.IMessages;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class DropPanel extends StuffPanel {

	private final IAnimateElement player;
	private final List<Item> toDrop;

	public DropPanel(GDXGame game, IAnimateElement player) {
		super(game, null);

		this.player = player;

		final IMessages messages = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(messages.drop() + ":");
		final List<InventoryItemDisplay<IColor>> iids = player.getInventory().present(game.getColorCenter(),
				messages);
		final int nbi = iids.size();
		this.toDrop = new ArrayList<Item>(nbi);
		for (int i = 0; i < nbi; i++) {
			final InventoryItemDisplay<IColor> iid = iids.get(i);
			toDrop.add(iid.item);
			buttonsText.add(hcc.translate(iid.display));
		}

		buttonsText.addTextOnNewLine(messages.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the
		 * latter does bindings
		 */
		/* So that drop panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getToggleDropPanel());
		InventoryPanel.addUnbindables(this);

		addButtons(buttonsText);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.DROP;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeDropMenu();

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
		new DropSolver<Color>(game, player, toDrop.get(jdx)).solve();
	}

}
