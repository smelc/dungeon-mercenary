package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation.Action;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.potion.Potion.PotionActionKind;
import com.hgames.core.item.potion.PotionSolver;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.solvers.GdxPotionSolver;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class QuaffPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	private final IAnimate player;
	private final List<Potion> potions;

	private QuaffPanel(GDXGame<I> game, IAnimate player, List<Potion> potions, List<IColoredString<Color>> buttons,
			MenuShortcutsHelper shelper) {
		super(game, buttons, shelper);

		this.player = player;
		this.potions = potions;
	}

	public static <I extends ILevelIdentifier> QuaffPanel<I> create(GDXGame<I> game, IAnimate player) {
		final IMessages msgs = game.getMessages();

		final List<IColoredString<Color>> buttonsText = new ArrayList<IColoredString<Color>>();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(game.getColorCenter());
		final boolean showItemCharacter = game.getTitle().showItemCharacter();

		buttonsText.add(IColoredString.Impl.<Color>create(msgs.getMenuName(ToggableMenu.QUAFF, true) + ":"));
		final /* @Nullable */ EnumMultiset<Potion> potionsInInventory = player.getInventory().getPotions();
		final List<Potion> potions = new ArrayList<Potion>(potionsInInventory == null ? 0 : potionsInInventory.size());
		final ItemPresenter<Color> ip = game.getItemPresenter();
		final boolean dead = player.isDead();
		final HColorCenter<Color> hcc = game.getColorCenter();
		for (Potion pk : Potion.values()) {
			final Integer count_ = potionsInInventory == null ? null : Integer.valueOf(potionsInInventory.count(pk));
			if (count_ == null)
				continue;
			final int count = count_.intValue();
			if (count <= 0)
				continue;
			potions.add(pk);
			/* 1: Because a potion is quaffed one at a time */
			final IColoredString<Color> text = ip.present(pk, 1, showItemCharacter);
			if (dead) {
				/*
				 * Normally this is useless because this panel cannot be opened when dead, but
				 * being safe.
				 */
				shelper.addDoNotBind(buttonsText.size());
				text.setColor(hcc.getDisabledButtonColor());
			}
			buttonsText.add(text);
			shelper.addUnbindable(pk.toDraw());
		}

		buttonsText.add(IColoredString.Impl.<Color>create(msgs.cancel()));

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the latter does
		 * bindings.
		 */
		/* So that panel can be toggled */
		shelper.addUnbindables(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_QUAFF_PANEL));

		shelper.setFocusedIndex(buttonsText.size(), 1);

		return new QuaffPanel<I>(game, player, potions, buttonsText, shelper);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.QUAFF;
	}

	@Override
	protected void back() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.QUAFF);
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
			back();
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

		final Potion pk = potions.get(jdx);
		final PotionSolver<I, Color> solver = new GdxPotionSolver<I, Color>(game, player, pk, PotionActionKind.DRINK,
				false);
		solver.solve();
		if (solver.isTurnConsumed())
			game.rightAfterPlayerTurn(player);

		/* Close menu */
		back();
	}

}
