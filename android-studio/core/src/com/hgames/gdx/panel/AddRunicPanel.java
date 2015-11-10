package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.Item;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author Clément Hurlin
 */
public class AddRunicPanel extends ConcreteButtonsPanel {

	protected final List<Item> applicable;
	protected final IRunic toPut;

	public AddRunicPanel(GDXGame game, IRunic toPut, List<Item> applicable) {
		super(game, null);
		final int sz = applicable.size();
		this.toPut = toPut;
		this.applicable = new ArrayList<Item>(applicable);

		final HColorCenter<Color> cc = game.getColorCenter();

		final int nbb = sz + 1;

		final List<IColoredString<Color>> text = Utils.newArrayListWithCapacity(nbb);

		{
			final IMessages msgs = game.getGlobal().messages;

			/* Add header */
			text.add(cc.translate(msgs.putRunicOfOn(toPut.getRunicKind())));

			for (Item i : applicable)
				/* Add eligible item */
				text.add(cc.translate(i.presentInInventory(cc, msgs, false)));

			assert text.size() == nbb;
		}

		this.buttonsAlignment = new int[nbb];
		for (int i = 0; i < nbb; i++)
			/* Align header to left (-1) and other buttons to right (1) */
			this.buttonsAlignment[i] = i == 0 ? -1 : 1;

		this.doNotBind = new HashSet<Integer>();
		/* Do not bind header */
		this.doNotBind.add(0);

		init(text);
	}

	@Override
	protected boolean y_gdxToSquid() {
		return true;
	}

	@Override
	protected void selectedButton(int i) {
		if (i == 0)
			/* The header has been selected. Do nothing */
			return;
		final int j = i - 1;
		if (j < 0 || applicable.size() <= j)
			/* Weird */
			return;

		System.out.println(String.format("Selected (%d/%d): %s", i, j, applicable.get(j)));

		game.closeRunicsMenu();
		game.rNeeds.global |= true;
	}

}
