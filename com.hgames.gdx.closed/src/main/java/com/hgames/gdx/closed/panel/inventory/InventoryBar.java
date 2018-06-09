package com.hgames.gdx.closed.panel.inventory;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.hgames.core.SizeManager;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.gdx.closed.GDXGame;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 *
 */
public final class InventoryBar extends AbstractInventoryPanel {

	/**
	 * Whether to show decorations on the left and right. Two cells wide to the left
	 * and two cells wide to the right.
	 */
	protected final boolean showDeco;

	protected final int slots;

	protected InventoryBar(GDXGame<?> game, boolean showDeco) {
		super(game);

		this.showDeco = showDeco;

		final SizeManager szm = game.getSizeManager();

		this.slots = szm.inventoryHorizontalCells;
		assert slots <= szm.mapMaximumVisibleHorizontalCells;
		assert szm.inventoryVerticalCells == 1;

		assert szm.inventoryPixelsWidth == (slots + (showDeco ? 4 : 0)) * szm.cellPixelsWidth;

		setSize(szm.inventoryPixelsWidth, szm.inventoryPixelsHeight);
	}

	@Override
	public void addRunicPopDown(RunicKind rk) {
		// TODO Auto-generated method stub

	}

	@Override
	public void addSpellCooldownEndAnimation(Spell spell) {
		// TODO Auto-generated method stub

	}

	@Override
	public void dispose() {
		// TODO Auto-generated method stub

	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		// TODO Auto-generated method stub
		super.draw(batch, parentAlpha);
	}

	@Override
	public float getGdxPosition(Item item, boolean xOrY) {
		// TODO Auto-generated method stub
		return -1f;
	}

	@Override
	public String getSpellBinding(Spell s) {
		return null;
	}

	@Override
	public Spell getSpellBoundBy(int nb) {
		return null;
	}

	@Override
	public void invalidateColoredText() {
		/* Nothing to do */
	}

	@Override
	public boolean isActing() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void queueRunicPopupAnimation(EnumMap<RunicKind, Integer> map) {
		// TODO Auto-generated method stub

	}

	@Override
	public Coord setPhantom(Item item) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean showsTitle() {
		return false;
	}

}
