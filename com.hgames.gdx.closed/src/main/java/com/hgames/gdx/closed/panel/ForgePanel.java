package com.hgames.gdx.closed.panel;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.grid.Constants;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Forge;
import com.hgames.core.item.ForgeMeltSolver;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
public final class ForgePanel<I extends ILevelIdentifier> extends StuffPanel<I> {

	protected final IAnimate player;
	protected final Forge forge;

	private ForgePanel(GDXGame<I> game, List<IColoredString<Color>> buttons, IAnimate player, Forge forge,
			MenuShortcutsHelper shelper) {
		super(game, buttons, shelper);
		this.player = player;
		this.forge = forge;
	}

	@Override
	protected void selectedButton(int index) {
		switch (index) {
		case 0:
			/* The header, should not happen */
			return;
		case 1:
			if (!player.isDead())
				handleMeltRequest();
			return;
		case 2:
			/* Transmute */
			if (!player.isDead())
				handleTransmuteRequest();
			return;
		case 3:
			/* Description */
			handleDescriptionRequest();
			return;
		case 4:
			/* Cancel */
			back();
			return;
		default:
			Global.log(Tags.MENUS, "Unrecognized index in forge menu: " + index, true);
			return;
		}
	}

	@Override
	protected void back() {
		game.getMenusManager().closeForgeMenu();
	}

	private void handleMeltRequest() {
		if (forge.getMeltingCharges() < 1)
			/* Melt, but no charge */
			return;
		final List<ItemWithRunics> meltable = getMeltableObjects();
		final IMessages messages = game.getMessages();
		final ColoredStringList<Color> text = ColoredStringList.create();
		final int nbm = meltable.size();
		if (nbm == 0) {
			text.addText(messages.noEligibleItemToMeltAtForge());
			final DescriptionPanel dp = new DescriptionPanel(game, text);
			dp.atClosing = new Runnable() {
				@Override
				public void run() {
					/* Reopen parent */
					game.getMenusManager().openForgeMenu(player, forge);
				}
			};
			DescriptionPanel.open(game, dp);
		} else {
			text.addText(messages.melt() + ":");
			final ItemPresenter<Color> ip = game.getItemPresenter();
			for (int i = 0; i < nbm; i++)
				text.add(ip.present(meltable.get(i), 1, true));
			text.addTextOnNewLine(messages.bundle_get("Cancel"));
			final MenuShortcutsHelper shelper = new MenuShortcutsHelper(game.getColorCenter());
			shelper.setFocusedIndex(text.size(), 1);
			final StuffPanel<I> sp = new StuffPanel<I>(game, text, shelper) {
				@Override
				protected void back() {
					final GameMenusManager<I> mm = game.getMenusManager();
					/* Close me, reopen parent */
					mm.closeAnyMenu();
					mm.openForgeMenu(player, forge);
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
						back();
						return;
					}

					final ForgeMeltSolver<?, ?> solver = new ForgeMeltSolver<I, Color>(game, player, forge,
							meltable.get(j));
					solver.solve();
					final EnumMap<RunicKind, Integer> melt = solver.getMelt();
					if (melt != null && game.hasInventoryPanel())
						game.getInventoryPanel().addRunicPopupAnimation(melt);

					final GameMenusManager<I> mm = game.getMenusManager();
					mm.closeAnyMenu();
					mm.openForgeMenu(player, forge);
				}
			};

			final GameMenusManager<I> mm = game.getMenusManager();
			/* Close me */
			mm.closeForgeMenu();
			/*
			 * Open new panel, on the right (to be close to inventory, to see the runic
			 * popup animation better)
			 */
			mm.openPanelAtMapWhat(sp, true, Direction.UP_RIGHT);
		}
	}

	private void handleTransmuteRequest() {
		final HColorCenter<Color> hcc = game.getColorCenter();
		final EnumMultiset<RunicKind> transmutableRunics = getTransmutableRunics(player);
		if (transmutableRunics == null || transmutableRunics.isEmpty()) {
			final ColoredStringList<Color> text = ColoredStringList.create();
			final IMessages messages = game.getMessages();
			text.addText(messages.noEligibleRunicToTransmuteAtForge(hcc, forge));
			final DescriptionPanel dp = new DescriptionPanel(game, text);
			dp.atClosing = new Runnable() {
				@Override
				public void run() {
					/* Reopen parent */
					game.getMenusManager().openForgeMenu(player, forge);
				}
			};
			DescriptionPanel.open(game, dp);
		} else {
			final StuffPanel<I> sp = TransmuteFirstPanel.create(game, player, forge, transmutableRunics);

			final GameMenusManager<I> mm = game.getMenusManager();
			/* Close me */
			mm.closeForgeMenu();
			/*
			 * Open new panel, on the right (to be close to inventory, to see the runic
			 * popup animation better)
			 */
			mm.openPanelAtMapWhat(sp, true, Direction.UP_RIGHT);
		}
	}

	private void handleDescriptionRequest() {
		final IDescriptions descs = game.getMessages().getDescriptions();
		if (descs == null) {
			Global.infoLog(Tags.DESCS, "Descriptions unavailable. Not opening panel.");
			return;
		}
		final DescriptionPanel dp = new DescriptionPanel(game, descs.describe(game.getColorCenter(), forge));
		dp.atClosing = new Runnable() {
			@Override
			public void run() {
				game.getMenusManager().openForgeMenu(player, forge);
			}
		};
		DescriptionPanel.open(game, dp);
	}

	private List<ItemWithRunics> getMeltableObjects() {
		final IInventory inventory = player.getInventory();
		/* A fresh list */
		final List<ItemWithRunics> iwrs = inventory.getItemsEligibleToRunes();
		final Iterator<ItemWithRunics> it = iwrs.listIterator();
		while (it.hasNext()) {
			final ItemWithRunics iwr = it.next();
			if (iwr.isCursed() || !iwr.isMeltable()) {
				it.remove();
				continue;
			}
			/* Holds by isMeltable() */
			assert iwr.isMetallic();
			final IRunics runics = iwr.getRunics();
			if (!ForgeMeltSolver.meltable(runics)) {
				it.remove();
				continue;
			}
		}
		return iwrs;
	}

	public static <I extends ILevelIdentifier> ForgePanel<I> create(GDXGame<I> game, IAnimate player, Forge forge) {
		final HColorCenter<Color> hcc = game.getColorCenter();

		final Color c = hcc.getInGameMenusDefaultTextColor();
		final Color disabled = hcc.getDisabledButtonColor();

		final IMessages messages = game.getMessages();

		/* Order must be consistent with 'selectedButton' */
		final ColoredStringList<Color> text = ColoredStringList.create();
		text.addColoredText(String.valueOf(Constants.FORGE), hcc.getFGColor(forge));
		text.addText(" ");
		text.addText(messages.aForge(forge.getForgeKind()));
		final int charges = forge.getMeltingCharges();
		/*
		 * Normally this is useless because this panel cannot be opened when dead, but
		 * being safe.
		 */
		final boolean dead = player.isDead();
		final Color defaultc = dead ? disabled : c;
		final String meltMessage = messages.melt() + " (x" + forge.getMeltingCharges() + ")";
		text.addColoredTextOnNewLine(meltMessage, 0 < charges ? defaultc : disabled);
		text.addColoredTextOnNewLine(messages.transmute(), defaultc);
		text.addColoredTextOnNewLine(messages.description(), defaultc);
		text.addColoredTextOnNewLine(messages.bundle_get("Cancel"), defaultc);

		final MenuShortcutsHelper shelper = new MenuShortcutsHelper(hcc);
		if (charges < 1)
			shelper.addDoNotBind(1);
		shelper.addPredefinedShortcut(Integer.valueOf(text.size()),
				Character.valueOf(CommonMenuAction.DESCRIBE.getShortcut()));

		shelper.setFocusedIndex(text.size(), 0 < forge.getMeltingCharges() ? 1 : 2);

		return new ForgePanel<I>(game, text, player, forge, shelper);
	}

	public static /* @Nullable */ EnumMultiset<RunicKind> getTransmutableRunics(IAnimate player) {
		EnumMultiset<RunicKind> result = null;
		final IInventory inventory = player.getInventory();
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
