package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * Panel that presents all runics of the inventory that can be transmuted.
 * 
 * @author smelC
 * 
 * @see ForgePanel The panel opening this panel
 * @see TransmuteSecondPanel The panel that this panel opens
 */
public final class TransmuteFirstPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	protected final Forge forge;
	protected final IAnimate player;
	protected final List<RunicKind> transmutable;

	private TransmuteFirstPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, MenuShortcutsHelper shelper,
			IAnimate player, Forge forge, List<RunicKind> transmutable) {
		super(game, buttons, shelper);
		this.forge = forge;
		this.player = player;
		this.transmutable = transmutable;
	}

	public static <I extends ILevelIdentifier> TransmuteFirstPanel<I> create(GDXGame<I> game, IAnimate player,
			Forge forge, EnumMultiset<RunicKind> transmutableRunics) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final List<RunicKind> transmutable = new ArrayList<>();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		shelper.addUnbindable(Constants.RUNIC);

		final IMessages messages = game.getMessages();
		final ColoredStringList<Color> text = ColoredStringList.create();
		final EnumSet<RunicKind> added = EnumSet.noneOf(RunicKind.class);
		text.addText(messages.transmute() + ":");
		final ItemPresenter<Color> ip = game.getItemPresenter();
		/*
		 * Normally this is useless because this panel cannot be opened when dead, but
		 * being safe.
		 */
		final boolean dead = player.isDead();
		for (RunicKind rk : transmutableRunics.keySet()) {
			int level = transmutableRunics.count(rk);
			if (level < 1)
				continue;
			final Item i = IRunic.Util.getReadOnlyLevel1(rk);
			while (1 <= level) {
				if (added.add(rk)) {
					final IColoredString<Color> atom = ip.present(i, 1, true);
					if (dead) {
						atom.setColor(hcc.getDisabledButtonColor());
						shelper.addDoNotBind(text.size());
					}
					text.addTextOnNewLine(atom);
					transmutable.add(rk);
				}
				level--;
			}
		}

		text.addTextOnNewLine(messages.bundle_get("Cancel"));
		final int nbb = text.size();

		shelper.setFocusedIndex(nbb, 1);

		return new TransmuteFirstPanel<I>(game, text, shelper, player, forge, transmutable);
	}

	@Override
	protected void back() {
		final GameMenusManager<?> mm = game.getMenusManager();
		/* Close me, reopen parent */
		mm.closeAnyMenu();
		mm.openForgeMenu(player, forge);
	}

	@Override
	protected void selectedButton(int index) {
		if (index == 0)
			/* The header, should not happen */
			return;

		final int j = index - 1;
		final int tsz = transmutable.size();
		if (j < 0 || tsz < j) {
			Global.log(Tags.MENUS, "Invalid item index in transmute menu: " + index, true);
			return;
		}

		if (j == tsz) {
			/* The last button: cancel */
			back();
			return;
		}

		if (player.isDead())
			return;

		final RunicKind toTransmute = transmutable.get(j);
		final GameMenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();

		final TransmuteSecondPanel<I> tsp = TransmuteSecondPanel.create(game, player, forge, toTransmute);

		mm.openPanelAtMapWhat(tsp, true, Direction.UP_LEFT);
	}
}