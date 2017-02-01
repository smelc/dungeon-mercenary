package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.panel.itempanel.SpellCastingSolver;
import com.hgames.shared.Global;
import com.hgames.shared.IKeysInterpretation.Action;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.ui.ToggableMenu;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class CastPanel extends StuffPanel {

	private final IAnimate player;
	private final List<ISpell> spells;

	public CastPanel(GDXGame game, IAnimate player) {
		super(game, null);

		this.player = player;

		final IMessages messages = game.getGlobal().messages;
		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> buttonsText = ColoredStringList.create();

		buttonsText.addText(messages.cast() + ":");
		final List<InventoryItemDisplay<IColor>> iids = player.getInventory().present(game.getColorCenter(),
				messages);
		final int nbi = iids.size();
		this.spells = new ArrayList<ISpell>();
		for (int i = 0, j = 1; i < nbi; i++) {
			final InventoryItemDisplay<IColor> iid = iids.get(i);
			switch (iid.item.getItemKind()) {
			case ARMOR:
			case BOMB:
			case POTION:
			case RUNIC:
			case SHIELD:
			case WEAPON:
				continue;
			case SPELL:
				final ISpell spell = (ISpell) iid.item;
				spells.add(spell);
				if (spell.isReady())
					buttonsText.add(hcc.translate(iid.display));
				else {
					final String toShow = iid.display.present();
					final IColoredString<Color> buf = IColoredString.Impl.create();
					PermanentInventoryPanel.appendCooldowningSpell(hcc, buf, spell, toShow);
					buttonsText.add(buf);
					addDoNotBind(j);
				}
				j++;
				continue;
			}
			throw Utils.newUnmatchedISE(iid.item.getItemKind());
		}

		buttonsText.addTextOnNewLine(messages.cancel());

		/*
		 * Calls to 'addUnbindable' must be done before 'addButtons', as the
		 * latter does bindings.
		 */
		/* So that panel can be toggled */
		addUnbindable(game.getKeysInterpretation().getShortcut(Action.TOGGLE_CAST_PANEL));
		InventoryPanel.addUnbindables(this);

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
		return 1;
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
		final ISpell spell = spells.get(jdx);
		if (!spell.isReady()) {
			Global.errLog(Tags.MENUS, "Non-ready spell (" + spell + ") should not be bound");
			return;
		}

		/* Go into casting mode */
		goIntoCastingMode(spell);

		/* Close menu */
		cancel();
	}

	private void goIntoCastingMode(ISpell spell) {
		game.toggleThrowMode(new SpellCastingSolver<>(game, player, spell));
	}

}
