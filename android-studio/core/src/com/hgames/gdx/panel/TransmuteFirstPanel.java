package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.Forge;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.messages.IMessages;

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
public final class TransmuteFirstPanel extends StuffPanel {

	protected final Forge forge;
	protected final IAnimateElement player;
	protected final List<RunicKind> transmutable;

	public TransmuteFirstPanel(GDXGame game, IAnimateElement player, Forge forge,
			EnumMap<RunicKind, Integer> transmutableRunics) {
		super(game, null);
		this.forge = forge;
		this.player = player;
		this.transmutable = new ArrayList<RunicKind>();

		addUnbindable(Constants.RUNIC);

		final HColorCenter<Color> hcc = game.getColorCenter();

		final IMessages messages = game.getGlobal().messages;
		final ColoredStringList<Color> text = ColoredStringList.create();
		final EnumSet<RunicKind> added = EnumSet.noneOf(RunicKind.class);
		text.addText(messages.transmute() + ":");
		for (RunicKind rk : transmutableRunics.keySet()) {
			Integer level = transmutableRunics.get(rk);
			if (level == null || level < 1)
				continue;
			final Item i = IRunic.Util.getReadOnlyLevel1(rk);
			while (1 <= level) {
				if (added.add(rk)) {
					text.addTextOnNewLine(hcc.translate(i.presentInInventory(hcc, messages)));
					transmutable.add(rk);
				}
				level--;
			}
		}

		text.addTextOnNewLine(messages.cancel());
		addButtons(text);
	}

	@Override
	protected void cancel() {
		final MenusManager mm = game.getMenusManager();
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

		final RunicKind toTransmute = transmutable.get(j);
		final MenusManager mm = game.getMenusManager();
		mm.closeAnyMenu();

		final TransmuteSecondPanel tsp = new TransmuteSecondPanel(game, player, forge, toTransmute);

		mm.openMenuAtMapTopWhat(tsp, true, true);
	}
}