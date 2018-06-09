package com.hgames.core.panel;

import java.util.EnumMap;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface InventoryPanel {

	public void addRunicPopDown(RunicKind rk);

	public void addSpellCooldownEndAnimation(Spell spell);

	public void dispose();

	/** @return The position of -1f if unavailable */
	public float getGdxPosition(Item item, boolean xOrY);

	public float getHeight();

	public /* @Nullable */ String getSpellBinding(Spell s);

	public Spell getSpellBoundBy(int nb);

	public float getWidth();

	public float getX();

	public float getY();

	public void invalidateColoredText();

	public boolean isActing();

	public void queueRunicPopupAnimation(EnumMap<RunicKind, Integer> map);

	public void removePhantom();

	public Coord setPhantom(Item item);

	public boolean showsTitle();

}
