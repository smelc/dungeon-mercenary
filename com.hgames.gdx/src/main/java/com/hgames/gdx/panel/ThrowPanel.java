package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.solvers.GdxPotionSolver;
import com.hgames.shared.Global;
import com.hgames.shared.IKeysInterpretation.Action;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.ui.ToggableMenu;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ThrowPanel extends StuffPanel {

	private final IAnimate player;
	private final List<PotionKind> potions;

	public ThrowPanel(GDXGame game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages msgs = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.THROW, true) + ":");
		final EnumMap<PotionKind, Integer> potions = player.getInventory().getPotions();
		this.potions = new ArrayList<PotionKind>(potions == null ? 0 : potions.size());
		for (PotionKind pk : PotionKind.values()) {
			final Integer count = potions == null ? null : potions.get(pk);
			if (count == null || count <= 0)
				continue;
			this.potions.add(pk);
			final Potion stub = Potions.getReadOnly(pk);
			buttonsText.add(hcc.translate(stub.presentInInventory(hcc, msgs)));
		}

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

		final int tsz = potions.size();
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
		final PotionKind spell = potions.get(jdx);

		/* Go into casting mode */
		goIntoCastingMode(spell);

		/* Close menu */
		cancel();
	}

	private void goIntoCastingMode(PotionKind pk) {
		game.toggleThrowMode(new GdxPotionSolver<Color>(game, player, Potions.getReadOnly(pk),
				PotionActionKind.THROW, false));
	}

}
