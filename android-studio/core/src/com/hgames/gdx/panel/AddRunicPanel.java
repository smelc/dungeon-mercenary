package com.hgames.gdx.panel;

import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.IAnimation;
import com.hgames.shared.ItemOrTrap;
import com.hgames.shared.Tags;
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
	/** Where {@link #toPut} is */
	protected final Coord where;

	protected final List<Item> applicable;

	/**
	 * @param game
	 * @param player
	 *            The player picking up {@code toPut}.
	 * @param toPut
	 * @param c
	 *            Where the runic is.
	 */
	public AddRunicPanel(GDXGame game, IAnimateElement player, IRunic toPut, Coord c) {
		super(game, null);

		this.player = player;
		this.toPut = toPut;
		this.where = c;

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
			final Grid grid = game.getCurrentLevel().grid;
			final IStackedGridElements[][] map = grid.getMap();
			final IStackedGridElements sge = map[where.x][where.y];
			final boolean rmed;
			final IStackedGridElements new_;
			if (sge.isWall()) {
				/* In a chest */
				final IStackedGridElements.Wall w = (IStackedGridElements.Wall) sge;
				w.ge.removeItemFromChest();
				rmed = true;
				new_ = w;
			} else {
				/* On the floor */
				final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
				final ItemOrTrap onFloor = stack.getOnFloor();
				if (onFloor.isItem() && onFloor == toPut) {
					new_ = stack.remove(false, false, false, true, false);
					rmed = true;
				} else {
					rmed = false;
					new_ = null;
				}
			}

			if (rmed) {
				grid.set(where.x, where.y, new_);
				game.writeInInfoPanel(
						game.getGlobal().messages.aHazeCoalescesAround(item, toPut.getRunicKind()), null);
				game.addAnimation(new IAnimation.Nine(player.toCoord(), toPut.getRunicKind().getColor()));
			} else
				System.err.println(
						"Cannot remove runic being consumed. This a bug that is nice for the player.");
		}
		/* else weird */

		game.getMenusManager().closeRunicsMenu();
		/* Required when runics is in chest, as the chest's icon changes. */
		game.putMapsForPlayers(false);
		game.rNeeds.global |= true;
	}

}
