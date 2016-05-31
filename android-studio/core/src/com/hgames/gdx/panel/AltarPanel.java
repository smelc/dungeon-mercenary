package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.item.GDXAltarSolver;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.grid.Constants;
import com.hgames.shared.gridelement.Altar;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class AltarPanel extends StuffPanel {

	protected final IAnimateElement player;
	protected final Altar altar;

	public AltarPanel(GDXGame game, IAnimateElement player, Altar altar) {
		super(game, null);

		this.player = player;
		this.altar = altar;

		final HColorCenter<Color> hcc = game.getColorCenter();

		final Color c = hcc.getInGameMenusDefaultTextColor();

		final IMessages messages = game.getGlobal().messages;

		/* Order must be consistent with 'selectedButton' */
		final List<IColoredString<Color>> text = new ArrayList<>(3);
		final IColoredString<Color> first = IColoredString.Impl.create();
		first.append(Constants.ALTAR, hcc.get(altar.ak.toColor()));
		first.append(' ', c);
		first.append(messages.anAltar(altar.ak), c);
		text.add(first);
		text.add(IColoredString.Impl.create(messages.activate(), c));
		text.add(IColoredString.Impl.create(messages.description(), c));
		text.add(IColoredString.Impl.create(messages.cancel(), c));

		addButtons(text);

		this.alignments = Utils.uniformArrayList(Align.right, text.size());
	}

	@Override
	protected void selectedButton(int i) {
		switch (i) {
		case 0:
			/* The altar's text, weird */
			Global.errLog(Tags.MENUS, "Unexpected but harmless state in " + getClass().getSimpleName());
			return;
		case 1:
			/* On the way to activation */
			new GDXAltarSolver(game, player, altar).solve();
			break;
		case 2:
			/* Description */
			DescriptionPanel.openDescriptionPanel(game, new DescriptionPanel(
					game.getGlobal().messages.getDescriptions().describe(player, altar.ak), game) {
				@Override
				protected void atClosing() {
					final IGameMenusManager mm = game.getMenusManager();
					/*
					 * Reopen an instance of AltarPanel when closing description
					 */
					mm.openAltarMenu(player, altar);
				}
			});
			break;
		case 3:
			/* Cancel */
			cancel();
			break;
		default:
			Global.errLog(Tags.GAME, "Unexpected button index in " + getClass().getSimpleName() + ": " + i);
			return;
		}
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert !text.isEmpty();
		return text.isEmpty() ? -1 : 1;
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeAltarMenu();
	}
}
