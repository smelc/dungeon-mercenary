package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IKeysInterpretation.Action;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.panel.inventory.PermanentInventoryPanel;
import com.hgames.gdx.closed.panel.itempanel.SpellCastingSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class CastPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	private final IAnimate player;
	private final List<Spell> spells;

	public CastPanel(GDXGame<I> game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages msgs = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.CAST, true) + ":");
		final List<Spell> spellsInInventory = player.getInventory().getSpells();
		final int nbp = spellsInInventory == null ? 0 : spellsInInventory.size();
		this.spells = new ArrayList<Spell>(nbp);
		final ItemPresenter<Color> ip = game.getItemPresenter();
		if (spellsInInventory != null) {
			final boolean dead = player.isDead();
			for (int i = 0, j = 1; i < nbp; i++) {
				final Spell spell = spellsInInventory.get(i);
				if (spell == null) {
					assert false;
					continue;
				}
				if (spell.isBlank())
					continue;
				this.spells.add(spell);
				addUnbindable(spell.toDraw());
				final IColoredString<IColor> ics = ip.presentIColor(spell, 1, true);
				if (spell.isReady()) {
					if (dead)
						ics.setColor(hcc.toIColor(hcc.getDisabledButtonColor()));
					buttonsText.add(hcc.translate(ics));
					if (dead)
						addDoNotBind(j);
				} else {
					assert !spell.isBlank() && !spell.isReady();
					final String toShow = ics.present();
					final IColoredString<Color> buf = IColoredString.Impl.create();
					PermanentInventoryPanel.appendCooldowningSpell(hcc, buf, spell, toShow);
					buttonsText.add(buf);
					addDoNotBind(j);
				}
				j++;
			}
		}

		buttonsText.addTextOnNewLine(msgs.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the latter does
		 * bindings.
		 */
		/* So that panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getShortcuts(Action.TOGGLE_CAST_PANEL));

		setButtons(buttonsText);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.CAST;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.CAST);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		final int sz = spells.size();
		for (int i = 0; i < sz; i++) {
			final Spell spell = spells.get(i);
			if (spell != null && spell.isReady())
				/* +1: skip header */
				return i + 1;
		}
		/* Cancel */
		return text.size() - 1;
	}

	@Override
	protected void selectedButton(int index) {
		if (index == 0) {
			/* The header */
			return;
		}

		final int tsz = spells.size();
		final int jdx = index - 1;
		if (jdx == tsz) {
			/* The cancel button */
			cancel();
			return;
		}

		if (jdx < 0) {
			Global.errLog(Tags.MENUS, "Unexpected index in cast menu: " + index);
			return;
		}

		assert jdx < tsz;
		final Spell spell = spells.get(jdx);
		if (!spell.isReady() || player.isDead())
			return;

		/* Go into casting mode */
		goIntoCastingMode(spell);

		/* Close menu */
		cancel();
	}

	private void goIntoCastingMode(Spell spell) {
		game.togglePathChoosingMode(new SpellCastingSolver<I, Color>(game, player, spell, false));
	}

}
