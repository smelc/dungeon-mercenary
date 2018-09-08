package com.hgames.core.panel;

import java.util.EnumMap;
import java.util.Map;

import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;

/**
 * @author smelC
 */
public interface InventoryPanel {

	public void addRunicPopDown(RunicKind rk);

	public void addSpellCooldownEndAnimation(Spell spell);

	public void dispose();

	/**
	 * @return The position of -1f if unavailable, relative to this widget's
	 *         position
	 */
	public float getGdxPosition(Item item, boolean xOrY);

	public float getHeight();

	public /* @Nullable */ String getSpellBinding(Spell s);

	public Spell getSpellBoundBy(int nb);

	public float getWidth();

	public float getX();

	public float getY();

	public void invalidateColoredText();

	public boolean isActing();

	public void addRunicPopupAnimation(EnumMap<RunicKind, Integer> map);

	public void removePhantom();

	public void setHighlight(/* @Nullable */Item item);

	public void setShortcutsSubscripts(/* @Nullable */ Map<Item, Character> map);

	public boolean showsTitle();

}
