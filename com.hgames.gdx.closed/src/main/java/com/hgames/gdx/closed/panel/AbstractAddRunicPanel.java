package com.hgames.gdx.closed.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * Code that is shared among the two "add runics" panel (see subtypes).
 * 
 * @author smelC
 */
public abstract class AbstractAddRunicPanel<I extends ILevelIdentifier> extends InGameMenu<I> {

	protected final IAnimate player;
	protected final IRunic toPut;

	protected AbstractAddRunicPanel(GDXGame<I> game, List<IColoredString<Color>> text, MenuShortcutsHelper shelper, IAnimate player,
			IRunic toPut) {
		super(game, text, shelper);

		this.player = player;
		this.toPut = toPut;
	}

	/**
	 * @param anim
	 *            The runic whose animation and text must be shown.
	 * @param toRemove
	 *            The runic to remove from {@link #player}'s inventory. May not be
	 *            {@code anim} when a boost runics is used to boost a non-boost
	 *            runic.
	 */
	protected void addRunics(ItemWithRunics item, ItemWithRunics updated, RunicKind anim, RunicKind toRemove) {
		Spell spell = null;
		switch (item.getIWRKind()) {
		case ARMOR:
		case RING:
		case SHIELD:
		case WEAPON:
			break;
		case SPELL:
			spell = (Spell) item;
			break;
		}
		final boolean unready = spell == null || spell.isBlank() ? false : !spell.isReady();
		assert !unready || ((Spell) updated).isReady();

		/* Do the change */
		player.getInventory().replace(item, updated);
		/* Then remove runic from the player's inventory */
		final boolean rmed = player.getInventory().removeOne(toRemove);
		if (rmed) {
			final IMessages msgs = game.getMessages();
			final Coord where = player.toCoord();
			game.getMessageService().write(msgs.aHazeCoalescesAround(where, item, anim));
			game.getAnimationsPerformer().enqueueAnimation(IAnimation.Sequence.createNineSparks(player.getLevel(),
					where, anim.getColor(), game.getDetailRNG(), false));
			if (game.hasInventoryPanel())
				game.getInventoryPanel().addRunicPopDown(toRemove);
		} else
			Global.log(Tags.GAME, "Cannot remove runic being consumed. This a bug that is nice for the player.", true);

		/* Record an animation if a spell's cooldown was reset by boosting it */
		if (unready) {
			assert spell != null;
			final com.hgames.core.panel.InventoryPanel pip = game.getInventoryPanel();
			assert game.hasInventoryPanel() == (pip != null);
			if (pip != null)
				/*
				 * We use the 'before' item, coz PermanentInventoryPanel hasn't been updated yet
				 */
				pip.addSpellCooldownEndAnimation(spell);
		}
	}
}
