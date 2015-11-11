package com.hgames.gdx.panel;

import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.Tags;
import com.hgames.shared.IAnimation;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Grid;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunics;
import com.hgames.shared.item.Item;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class AddRunicPanel extends ConcreteButtonsPanel {

	protected final IAnimateElement player;
	protected final IRunic toPut;

	protected final List<Item> applicable;

	/**
	 * @param game
	 * @param player
	 *            The player picking up {@code toPut}.
	 * @param toPut
	 */
	public AddRunicPanel(GDXGame game, IAnimateElement player, IRunic toPut) {
		super(game, null);

		this.player = player;
		this.toPut = toPut;

		this.applicable = player.getInventory().getEligibleToRunicsItems();

		final HColorCenter<Color> cc = game.getColorCenter();

		/* The number of buttons */
		final int nbb = applicable.size() + 1;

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

		Gdx.app.log(Tags.GAME, String.format("Selected (%d/%d): %s", i, j, applicable.get(j)));

		final Item item = applicable.get(j);
		if (item.eligibleToReceiveRunics()) {
			/* Craft new item */
			final Item updated = item.addRunics(new IRunics.Impl(toPut));
			/* Do the change */
			player.getInventory().replace(item, updated);
			/* Then remove runic from grid */
			final Grid grid = game.getCurrentLevel().getGrid();
			final IStackedGridElements[][] map = grid.getMap();
			final Coord c = player.toCoord();
			final IStackedGridElements sge = map[c.x][c.y];
			final boolean rmed;
			if (!sge.isWall()) {
				final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
				final ItemOrTrap onFloor = stack.getOnFloor();
				if (onFloor.isItem() && onFloor == toPut) {
					final IStackedGridElements.Stackable new_ = stack.remove(false, false, false, true,
							false);
					grid.set(c.x, c.y, new_);
					game.writeInInfoPanel(
							game.getGlobal().messages.aHazeCoalescesAround(item, toPut.getRunicKind()), null);
					game.addAnimation(new IAnimation.Nine(c, toPut.getRunicKind().getColor()));
					rmed = true;
				} else
					rmed = false;
			} else
				rmed = false;

			if (!rmed)
				System.err.println(
						"Cannot remove runic being consumed. This a bug that is nice for the player.");
		}
		/* else weird */

		game.closeRunicsMenu();
		/*
		 * No need to reput the map, as the display did not change (because
		 * player is sitting on runic). To make the panel disappear though (and
		 * redraw the info one):
		 */
		game.rNeeds.global |= true;
	}

}
