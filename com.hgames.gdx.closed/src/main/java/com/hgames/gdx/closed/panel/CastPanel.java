package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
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

	private CastPanel(GDXGame<I> game, IAnimate player, List<IColoredString<Color>> buttons, List<Spell> spells,
			MenuShortcutsHelper shelper) {
		super(game, buttons, shelper);
		this.player = player;
		this.spells = spells;
	}

	public static <I extends ILevelIdentifier> CastPanel<I> create(GDXGame<I> game, IAnimate player) {
		final IMessages msgs = game.getMessages();
		final boolean showItemCharacter = game.getTitle().showItemCharacter();

		final HColorCenter<Color> hcc = game.getColorCenter();
		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		final Set<Integer> doNotBind = new HashSet<Integer>();
		final Set<Character> unbindable = new HashSet<Character>();

		buttonsText.addText(msgs.getMenuName(ToggableMenu.CAST, true) + ":");
		final List<Spell> spellsInInventory = player.getInventory().getSpells();
		final int nbp = spellsInInventory == null ? 0 : spellsInInventory.size();
		final List<Spell> spells = new ArrayList<Spell>(nbp);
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
				spells.add(spell);
				unbindable.add(Character.valueOf(spell.toDraw()));
				final IColoredString<IColor> ics = ip.presentIColor(spell, 1, showItemCharacter);
				if (spell.isReady()) {
					if (dead)
						ics.setColor(hcc.toIColor(hcc.getDisabledButtonColor()));
					buttonsText.add(hcc.translate(ics));
					if (dead)
						doNotBind.add(Integer.valueOf(j));
				} else {
					assert !spell.isBlank() && !spell.isReady();
					final String toShow = ics.present();
					final IColoredString<Color> buf = IColoredString.Impl.create();
					PermanentInventoryPanel.appendCooldowningSpell(hcc, buf, spell, toShow);
					buttonsText.add(buf);
					doNotBind.add(Integer.valueOf(j));
				}
				j++;
			}
		}

		final int nbb = buttonsText.size();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		for (Integer i : doNotBind)
			shelper.addDoNotBind(i.intValue());
		for (Character c : unbindable)
			shelper.addUnbindable(c.charValue());
		/* So that panel can be toggled */
		for (char c : game.getKeysInterpretation().getShortcuts(Action.TOGGLE_CAST_PANEL))
			shelper.addUnbindable(c);

		int focusIndex = -1;
		final int sz = spells.size();
		for (int i = 0; i < sz; i++) {
			final Spell spell = spells.get(i);
			if (spell != null && spell.isReady()) {
				/* +1: skip header */
				focusIndex = i + 1;
				break;
			}
		}
		if (focusIndex < 0)
			/* Cancel */
			focusIndex = nbb - 1;
		if (0 <= focusIndex)
			shelper.setFocusedIndex(nbb, focusIndex);

		return new CastPanel<I>(game, player, buttonsText, spells, shelper);
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.CAST;
	}

	@Override
	protected void back() {
		game.getMenusManager().closeToggableMenu(ToggableMenu.CAST);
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
			back();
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
		back();
	}

	private void goIntoCastingMode(Spell spell) {
		game.togglePathChoosingMode(new SpellCastingSolver<I, Color>(game, player, spell, false));
	}

}
