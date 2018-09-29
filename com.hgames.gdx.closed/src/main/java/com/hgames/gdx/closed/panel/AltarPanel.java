package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.IGameMenusManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.item.GDXAltarSolver;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class AltarPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	protected final IAnimate player;
	protected final Altar altar;

	public AltarPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, IAnimate player, Altar altar,
			MenuShortcutsHelper shelper) {
		super(game, buttons, shelper);
		this.player = player;
		this.altar = altar;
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
			if (!player.isDead())
				new GDXAltarSolver<I>(game, player, altar).solve();
			break;
		case 2:
			/* Description */
			final IDescriptions descs = game.getMessages().getDescriptions();
			final List<IColoredString<IColor>> describe;
			if (descs == null) {
				Global.infoLog(Tags.DESCS, "Descriptions unavailable. Not opening panel.");
				describe = new ArrayList<IColoredString<IColor>>();
				describe.add(IColoredString.Impl.<IColor>create("test"));
			} else
				describe = descs.describe(altar.ak);
			final DescriptionPanel dp = new DescriptionPanel(describe, game);
			dp.atClosing = new Runnable() {
				@Override
				public void run() {
					final IGameMenusManager mm = game.getMenusManager();
					/* Reopen an instance of AltarPanel when closing description */
					mm.openAltarMenu(player, altar);
				}
			};
			DescriptionPanel.open(game, dp);
			break;
		case 3:
			/* Cancel */
			back();
			break;
		default:
			Global.errLog(Tags.GAME, "Unexpected button index in " + getClass().getSimpleName() + ": " + i);
			return;
		}
	}

	@Override
	protected void back() {
		game.getMenusManager().closeAltarMenu();
	}

	public static <I extends ILevelIdentifier> AltarPanel<I> create(GDXGame<I> game, IAnimate player, Altar altar) {
		final HColorCenter<Color> hcc = game.getColorCenter();

		final Color c = hcc.getInGameMenusDefaultTextColor();

		final IMessages messages = game.getMessages();

		/* Order must be consistent with 'selectedButton' */
		final List<IColoredString<Color>> text = new ArrayList<>(3);
		final IColoredString<Color> first = IColoredString.Impl.create();
		first.append(Constants.ALTAR, hcc.get(altar.ak.toColor()));
		first.append(' ', c);
		first.append(messages.anAltar(altar.ak), c);
		text.add(first);
		text.add(IColoredString.Impl.create(messages.bundle_get("Activate"), c));
		/*
		 * Normally this is useless because this panel cannot be opened when dead, but
		 * being safe.
		 */
		final boolean dead = player.isDead();
		text.add(IColoredString.Impl.create(messages.description(), dead ? hcc.getDisabledButtonColor() : c));
		text.add(IColoredString.Impl.create(messages.bundle_get("Cancel"), c));

		final int nbb = text.size();

		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);
		shelper.addPredefinedShortcut(Integer.valueOf(nbb), Character.valueOf(CommonMenuAction.DESCRIBE.getShortcut()));

		shelper.setFocusedIndex(nbb, 1);

		return new AltarPanel<I>(game, text, player, altar, shelper);
	}

}
