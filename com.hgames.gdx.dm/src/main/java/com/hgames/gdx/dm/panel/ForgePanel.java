package com.hgames.gdx.dm.panel;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.grid.Constants;
import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.gridelement.wall.Forge;
import com.hgames.core.dm.item.ForgeMeltSolver;
import com.hgames.core.dm.item.IRunics;
import com.hgames.core.dm.item.Inventory;
import com.hgames.core.dm.item.ItemPresenter;
import com.hgames.core.dm.item.ItemWithRunics;
import com.hgames.core.dm.item.IRunic.RunicKind;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.GDXGame;
import com.hgames.gdx.dm.MenusManager;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public final class ForgePanel extends StuffPanel {

	protected final IAnimate player;
	protected final Forge forge;

	public ForgePanel(GDXGame game, IAnimate player, Forge forge) {
		super(game, null);
		this.player = player;
		this.forge = forge;

		final HColorCenter<Color> hcc = game.getColorCenter();

		final Color c = hcc.getInGameMenusDefaultTextColor();
		final Color disabled = hcc.getDisabledButtonColor();

		final IMessages messages = game.getGlobal().messages;

		/* Order must be consistent with 'selectedButton' */
		final ColoredStringList<Color> text = ColoredStringList.create();
		text.addColoredText(String.valueOf(Constants.FORGE), hcc.getFGColor(forge));
		text.addText(" ");
		text.addText(messages.aForge(forge.getForgeKind()));
		final int charges = forge.getMeltingCharges();
		text.addColoredTextOnNewLine(getMeltMessage(messages), 0 < charges ? c : disabled);
		if (charges < 1)
			addDoNotBind(1);
		text.addColoredTextOnNewLine(messages.transmute(), c);
		text.addColoredTextOnNewLine(messages.description(), c);
		text.addColoredTextOnNewLine(messages.cancel(), c);

		setButtons(text);

		this.alignments = Lists.uniformArrayList(Align.right, text.size());
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		return 0 < forge.getMeltingCharges() ? 1 : 2;
	}

	@Override
	protected void selectedButton(int index) {
		switch (index) {
		case 0:
			/* The header, should not happen */
			return;
		case 1:
			handleMeltRequest();
			return;
		case 2:
			/* Transmute */
			handleTransmuteRequest();
			return;
		case 3:
			/* Description */
			handleDescriptionRequest();
			return;
		case 4:
			/* Cancel */
			cancel();
			return;
		default:
			Global.log(Tags.MENUS, "Unrecognized index in forge menu: " + index, true);
			return;
		}
	}

	@Override
	protected void cancel() {
		game.getMenusManager().closeForgeMenu();
	}

	private void handleMeltRequest() {
		if (forge.getMeltingCharges() < 1)
			/* Melt, but no charge */
			return;
		final List<ItemWithRunics> meltable = getMeltableObjects();
		final IMessages messages = game.getGlobal().messages;
		final ColoredStringList<Color> text = ColoredStringList.create();
		final int nbm = meltable.size();
		if (nbm == 0) {
			text.addText(messages.noEligibleItemToMeltAtForge());
			final DescriptionPanel dp = new DescriptionPanel(game, text) {
				@Override
				protected void atClosing() {
					final MenusManager mm = game.getMenusManager();
					/* Reopen parent */
					mm.openForgeMenu(player, forge);
				}
			};
			DescriptionPanel.open(game, dp);
		} else {
			text.addText(messages.melt() + ":");
			final ItemPresenter<Color> ip = game.getItemPresenter();
			for (int i = 0; i < nbm; i++)
				text.add(ip.present(meltable.get(i), 1));
			text.addTextOnNewLine(messages.cancel());
			final StuffPanel sp = new StuffPanel(game, text) {
				@Override
				protected void cancel() {
					final MenusManager mm = game.getMenusManager();
					/* Close me, reopen parent */
					mm.closeAnyMenu();
					mm.openForgeMenu(player, forge);
				}

				@Override
				protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
					return 1;
				}

				@Override
				protected void selectedButton(int index) {
					if (index == 0)
						/* The header, should not happen */
						return;

					final int j = index - 1;
					final int msz = meltable.size();
					if (j < 0 || msz < j) {
						Global.log(Tags.MENUS, "Invalid item index in melt menu: " + index, true);
						return;
					}

					if (j == msz) {
						/* The last button: cancel */
						cancel();
						return;
					}

					final ForgeMeltSolver<Color> solver = new ForgeMeltSolver<Color>(game, player, forge,
							meltable.get(j));
					solver.solve();
					final EnumMap<RunicKind, Integer> melt = solver.getMelt();
					if (melt != null) {
						final PermanentInventoryPanel pip = game.getPermanentInventoryPanel();
						if (pip != null)
							pip.queueRunicPopupAnimation(melt);
						/* else should not happen */
					}

					final MenusManager mm = game.getMenusManager();
					mm.closeAnyMenu();
					mm.openForgeMenu(player, forge);
				}
			};

			final MenusManager mm = game.getMenusManager();
			/* Close me */
			mm.closeForgeMenu();
			/*
			 * Open new panel, on the right (to be close to inventory, to see
			 * the runic popup animation better)
			 */
			mm.openMenuAtMapTopWhat(sp, true, false);
		}
	}

	private void handleTransmuteRequest() {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final EnumMultiset<RunicKind> transmutableRunics = getTransmutableRunics(player);
		if (transmutableRunics == null || transmutableRunics.isEmpty()) {
			final ColoredStringList<Color> text = ColoredStringList.create();
			final IMessages messages = game.getGlobal().messages;
			text.addText(messages.noEligibleRunicToTransmuteAtForge(hcc, forge));
			final DescriptionPanel dp = new DescriptionPanel(game, text) {
				@Override
				protected void atClosing() {
					final MenusManager mm = game.getMenusManager();
					/* Reopen parent */
					mm.openForgeMenu(player, forge);
				}
			};
			DescriptionPanel.open(game, dp);
		} else {
			final StuffPanel sp = new TransmuteFirstPanel(game, player, forge, transmutableRunics);

			final MenusManager mm = game.getMenusManager();
			/* Close me */
			mm.closeForgeMenu();
			/*
			 * Open new panel, on the right (to be close to inventory, to see
			 * the runic popup animation better)
			 */
			mm.openMenuAtMapTopWhat(sp, true, false);
		}
	}

	private void handleDescriptionRequest() {
		DescriptionPanel.open(game, new DescriptionPanel(game,
				game.getGlobal().messages.getDescriptions().describe(game.getColorCenter(), forge)) {
			@Override
			protected void atClosing() {
				game.getMenusManager().openForgeMenu(player, forge);
			}
		});
	}

	private String getMeltMessage(IMessages messages) {
		return messages.melt() + " (x" + forge.getMeltingCharges() + ")";
	}

	private List<ItemWithRunics> getMeltableObjects() {
		final Inventory inventory = player.getInventory();
		/* A fresh list */
		final List<ItemWithRunics> iwrs = inventory.getEligibleToRunicsItems();
		final Iterator<ItemWithRunics> it = iwrs.listIterator();
		while (it.hasNext()) {
			final ItemWithRunics iwr = it.next();
			if (iwr.isCursed()) {
				/*
				 * CH December 19th: it seems to me that not removing is
				 * intended, because filtering is done later on. But I can't
				 * find where. FIXME CH TEST ME.
				 */
				continue;
			}
			switch (iwr.getIWRKind()) {
			case SPELL:
				/* Cannot be melted */
				it.remove();
				continue;
			case ARMOR:
			case RING:
			case SHIELD:
			case WEAPON:
				if (!iwr.isMetallic()) {
					/* Cannot be melted */
					it.remove();
					continue;
				}
				final IRunics runics = iwr.getRunics();
				if (!ForgeMeltSolver.meltable(runics)) {
					it.remove();
					continue;
				}
				continue;
			}
			throw Utils.newUnmatchedISE(iwr.getIWRKind());
		}
		return iwrs;
	}

	public static /* @Nullable */ EnumMultiset<RunicKind> getTransmutableRunics(IAnimate player) {
		EnumMultiset<RunicKind> result = null;
		final Inventory inventory = player.getInventory();
		final EnumMultiset<RunicKind> runics = inventory.getRunics();
		if (runics != null) {
			for (RunicKind key : runics.keySet()) {
				if (key == null || key == RunicKind.VANILLA)
					continue;
				final int level = runics.count(key);
				if (level <= 0)
					continue;
				if (result == null)
					result = EnumMultiset.noneOf(RunicKind.class);
				result.multiAdd(key, level);
			}
		}
		return result;
	}
}
