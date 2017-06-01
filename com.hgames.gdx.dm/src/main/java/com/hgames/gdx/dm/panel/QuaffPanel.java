package com.hgames.gdx.dm.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.IKeysInterpretation.Action;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.potion.Potion;
import com.hgames.core.dm.item.potion.Potion.PotionActionKind;
import com.hgames.core.dm.item.potion.Potion.PotionKind;
import com.hgames.core.dm.item.potion.PotionSolver;
import com.hgames.core.dm.item.potion.Potions;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.core.dm.ui.ToggableMenu;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.solvers.GdxPotionSolver;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class QuaffPanel extends StuffPanel {

	private final IAnimate player;
	private final List<PotionKind> potions;

	public QuaffPanel(GDXGame game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages msgs = game.getGlobal().messages;

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.QUAFF, true) + ":");
		final /* @Nullable */ EnumMultiset<PotionKind> potionsInInventory = player.getInventory()
				.getPotions();
		this.potions = new ArrayList<PotionKind>(potionsInInventory == null ? 0 : potionsInInventory.size());
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final boolean dead = player.isDead();
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (PotionKind pk : PotionKind.values()) {
			final int count = potionsInInventory == null ? null : potionsInInventory.count(pk);
			if (count <= 0)
				continue;
			this.potions.add(pk);
			final Potion stub = Potions.getReadOnly(pk);
			/* 1: Because a potion is quaffed one at a time */
			final IColoredString<Color> text = ip.present(stub, 1);
			if (dead) {
				/*
				 * Normally this is useless because this panel cannot be opened
				 * when dead, but being safe.
				 */
				addDoNotBind(buttonsText.size());
				text.setColor(hcc.getDisabledButtonColor());
			}
			buttonsText.add(text);
			addUnbindable(stub.toDraw());
		}

		buttonsText.addTextOnNewLine(msgs.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the
		 * latter does bindings.
		 */
		/* So that panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_QUAFF_PANEL));

		setButtons(buttonsText);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.QUAFF;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.QUAFF);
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
			Global.errLog(Tags.MENUS, "Unexpected index in quaff menu: " + index);
			return;
		}

		if (player.isDead())
			/* Cannot quaff when dead */
			return;

		assert jdx < tsz;

		final PotionKind pk = potions.get(jdx);
		final PotionSolver<Color> solver = new GdxPotionSolver<Color>(game, player, Potions.getReadOnly(pk),
				PotionActionKind.DRINK, false);
		solver.solve();
		if (solver.isTurnConsumed())
			game.rightAfterPlayerTurn(player);

		/* Close menu */
		cancel();
	}

}
