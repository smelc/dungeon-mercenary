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
import com.hgames.gdx.closed.MenusManager;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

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

	public TransmuteFirstPanel(GDXGame<I> game, IAnimate player, Forge forge,
			EnumMultiset<RunicKind> transmutableRunics) {
		super(game, null);
		this.forge = forge;
		this.player = player;
		this.transmutable = new ArrayList<RunicKind>();

		addUnbindable(Constants.RUNIC);

		final IMessages messages = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();
		final ColoredStringList<Color> text = ColoredStringList.create();
		final EnumSet<RunicKind> added = EnumSet.noneOf(RunicKind.class);
		text.addText(messages.transmute() + ":");
		final ItemPresenter<Color> ip = game.getItemPresenter();
		/*
		 * Normally this is useless because this panel cannot be opened when
		 * dead, but being safe.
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
						addDoNotBind(text.size());
					}
					text.addTextOnNewLine(atom);
					transmutable.add(rk);
				}
				level--;
			}
		}

		text.addTextOnNewLine(messages.cancel());
		setButtons(text);
	}

	@Override
	protected void cancel() {
		final MenusManager<?> mm = game.getMenusManager();
		/* Close me, reopen parent */
		mm.closeAnyMenu();
		mm.openForgeMenu(player, forge);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		return 1;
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
			cancel();
			return;
		}

		if (player.isDead())
			return;

		final RunicKind toTransmute = transmutable.get(j);
		final MenusManager<?> mm = game.getMenusManager();
		mm.closeAnyMenu();

		final TransmuteSecondPanel<I> tsp = new TransmuteSecondPanel<I>(game, player, forge, toTransmute);

		mm.openMenuAtMapTopWhat(tsp, true, true);
	}
}