package com.hgames.gdx.closed.panel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.gridelement.wall.ForgeKind;
import com.hgames.core.item.ForgeTransmuteSolver;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * Panel which, given a runic, lists the runics to which this runic can be
 * transmuted to.
 * 
 * @author smelC
 * 
 * @see TransmuteFirstPanel The panel opening this panel
 */
public class TransmuteSecondPanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	protected final IAnimate player;
	protected final Forge forge;
	protected final RunicKind src;
	protected final List<RunicKind> images;

	private TransmuteSecondPanel(GDXGame<I> game, List<IColoredString<Color>> buttons, MenuShortcutsHelper shelper,
			IAnimate player, Forge forge, RunicKind toTransmute, List<RunicKind> images) {
		super(game, buttons, shelper);
		this.player = player;
		this.forge = forge;
		this.src = toTransmute;
		this.images = images;
	}

	public static <I extends ILevelIdentifier> TransmuteSecondPanel<I> create(GDXGame<I> game, IAnimate player,
			Forge forge, RunicKind toTransmute) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);

		shelper.addUnbindable(Constants.RUNIC);

		final ColoredStringList<Color> text = ColoredStringList.create();

		final ForgeKind fk = forge.getForgeKind();

		final IMessages messages = game.getMessages();
		text.addText(messages.transmuteInto(hcc, toTransmute) + ":");
		final List<RunicKind> images = transmutableTo(fk, toTransmute);
		final ItemPresenter<Color> ip = game.getItemPresenter();
		/*
		 * Normally this is useless because this panel cannot be opened when dead, but
		 * being safe.
		 */
		final boolean dead = player.isDead();
		for (RunicKind image : images) {
			if (image == null)
				/* Should not happen */
				continue;
			final IRunic item = IRunic.Util.getReadOnlyLevel1(image);
			final IColoredString<Color> textAtom = ip.present(item, 1, true);
			if (dead) {
				textAtom.setColor(hcc.getDisabledButtonColor());
				shelper.addDoNotBind(text.size());
			}
			text.addTextOnNewLine(textAtom);
		}
		text.addTextOnNewLine(messages.bundle_get("Cancel"));

		final int nbb = text.size();

		shelper.setFocusedIndex(nbb, 1);

		return new TransmuteSecondPanel<>(game, text, shelper, player, forge, toTransmute, images);
	}

	@Override
	protected void selectedButton(int index) {
		if (index == 0) {
			/* The header, should not happen */
			return;
		}
		final int isz = images.size();
		final int jdx = index - 1;
		if (jdx == isz) {
			/* The cancel button */
			back();
			return;
		} else if (jdx < isz) {
			/* Do it */
			final RunicKind image = images.get(jdx);
			final ForgeTransmuteSolver<I, Color> fts = new ForgeTransmuteSolver<I, Color>(game, player, src, image);
			fts.solve();

			final com.hgames.core.panel.InventoryPanel pip = game.getInventoryPanel();
			if (pip != null) {
				pip.addRunicPopDown(src);
				final EnumMap<RunicKind, Integer> popup = new EnumMap<RunicKind, Integer>(RunicKind.class);
				popup.put(image, Integer.valueOf(1));
				pip.addRunicPopupAnimation(popup);
			}

			final GameMenusManager<I> mm = game.getMenusManager();
			mm.closeAnyMenu();
		} else {
			Global.errLog(Tags.MENUS, "Unexpected index in " + getClass().getSimpleName() + ": " + index);
		}
	}

	@Override
	protected void back() {
		final GameMenusManager<I> mm = game.getMenusManager();
		mm.closeAnyMenu();
		openPrevious(false);
	}

	public static List<RunicKind> transmutableTo(ForgeKind fk, RunicKind in) {
		final List<RunicKind> result = new ArrayList<RunicKind>();
		if (in == RunicKind.VANILLA) {
			Global.log(Tags.GAME,
					"The boost runic should not be in the domain of transmutable runics (TransmuteSecondPanel::transmutableTo)",
					true);
			return result;
		} else
			/* Any runic can be transformed into a boost runic */
			result.add(RunicKind.VANILLA);
		final EnumSet<RunicKind> domain = ForgeKind.getDomain(fk);
		if (domain.contains(in)) {
			result.addAll(domain);
			result.remove(in);
		}
		return result;
	}

	private void openPrevious(boolean leftOrRight) {
		final GameMenusManager<I> mm = game.getMenusManager();
		mm.openPanelAtMapWhat(
				TransmuteFirstPanel.create(game, player, forge, ForgePanel.getTransmutableRunics(player)), true,
				leftOrRight ? Direction.UP_LEFT : Direction.UP_RIGHT);
	}
}
