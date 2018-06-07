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
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.panel.inventory.PermanentInventoryPanel;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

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

	protected TransmuteSecondPanel(GDXGame<I> game, IAnimate player, Forge forge, RunicKind toTransmute) {
		super(game, null);
		this.player = player;
		this.forge = forge;
		this.src = toTransmute;

		addUnbindable(Constants.RUNIC);

		final HColorCenter<Color> hcc = game.getColorCenter();

		final ColoredStringList<Color> text = ColoredStringList.create();

		final ForgeKind fk = forge.getForgeKind();

		final IMessages messages = game.getGlobal().messages;
		text.addText(messages.transmuteInto(hcc, toTransmute));
		images = transmutableTo(fk, toTransmute);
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
				addDoNotBind(text.size());
			}
			text.addTextOnNewLine(textAtom);
		}
		text.addTextOnNewLine(messages.cancel());

		setButtons(text);
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		return 1;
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
			cancel();
			return;
		} else if (jdx < isz) {
			/* Do it */
			final RunicKind image = images.get(jdx);
			final ForgeTransmuteSolver<I, Color> fts = new ForgeTransmuteSolver<I, Color>(game, player, src, image);
			fts.solve();

			final PermanentInventoryPanel pip = game.getPermanentInventoryPanel();
			if (pip != null) {
				pip.addRunicPopDown(src);
				final EnumMap<RunicKind, Integer> popup = new EnumMap<RunicKind, Integer>(RunicKind.class);
				popup.put(image, Integer.valueOf(1));
				pip.queueRunicPopupAnimation(popup);
			}

			final MenusManager<I> mm = game.getMenusManager();
			mm.closeAnyMenu();
		} else {
			Global.errLog(Tags.MENUS, "Unexpected index in " + getClass().getSimpleName() + ": " + index);
		}
	}

	@Override
	protected void cancel() {
		final MenusManager<I> mm = game.getMenusManager();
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
		final MenusManager<I> mm = game.getMenusManager();
		mm.openMenuAtMapTopWhat(
				new TransmuteFirstPanel<I>(game, player, forge, ForgePanel.getTransmutableRunics(player)), true,
				leftOrRight);
	}
}
