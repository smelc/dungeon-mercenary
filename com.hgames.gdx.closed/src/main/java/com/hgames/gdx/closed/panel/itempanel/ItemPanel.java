package com.hgames.gdx.closed.panel.itempanel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.CurseAffectedAction;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellActionKind;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.StuffPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * @author smelC
 */
/* New subclassers may want to amend #isDisabled */
public abstract class ItemPanel<I extends ILevelIdentifier, T extends Item, U extends Enum<?> & ItemAction>
		extends StuffPanel<I> {

	protected final IAnimate player;
	protected final T item;
	/** This array may be a subset of U.values() */
	protected final U[] actions;
	protected final boolean reopenInventoryAtCancel;

	protected ItemPanel(GDXGame<I> game, IAnimate player, T item, U[] actions, boolean reopenInventoryAtCancel,
			Map<U, IColoredString<IColor>> buttons) {
		this(game, player, item, actions, reopenInventoryAtCancel, buttons,
				new MenuShortcutsHelper(game.getColorCenter()));
	}

	private ItemPanel(GDXGame<I> game, IAnimate player, T item, U[] actions, boolean reopenInventoryAtCancel,
			Map<U, IColoredString<IColor>> buttons, MenuShortcutsHelper shelper) {
		super(game, computeButtonsText(game, player, item, actions, buttons, shelper), shelper);
		this.player = player;
		this.item = item;
		this.actions = actions;
		this.reopenInventoryAtCancel = reopenInventoryAtCancel;
	}

	private static <U extends Enum<?> & ItemAction> List<IColoredString<Color>> computeButtonsText(Game<?, Color> game,
			IAnimate player, Item item, U[] actions, Map<U, IColoredString<IColor>> buttons,
			MenuShortcutsHelper shelper) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(4);

		final IMessages msgs = game.getMessages();

		/* Header */
		final HColorCenter<Color> hcc = game.getColorCenter();
		final boolean showItemCharacter = game.getTitle().showItemCharacter();
		int idx = 0;
		result.add(game.getItemPresenter().present(item, 1, showItemCharacter));
		idx++;

		/* If this is changed, so should getDefaultFocusIndex */

		for (U action : actions) {
			final IColoredString<IColor> string = buttons.get(action);
			if (string == null) {
				Global.errLog(Tags.MENUS, "Action " + action + " has no associated text. Cannot create button");
				continue;
			}
			final IColoredString<Color> text = hcc.translate(string);
			if (isDisabled(player, action, item)) {
				shelper.addDoNotBind(idx);
				text.setColor(hcc.getDisabledButtonColor());
			}
			final CommonMenuAction cma = action.getCommonMenuAction();
			if (cma != null)
				shelper.addPredefinedShortcut(Integer.valueOf(idx), Character.valueOf(cma.getShortcut()));
			result.add(text);
			idx++;
		}

		result.add(IColoredString.Impl.<Color>create(msgs.description(), null));
		shelper.addPredefinedShortcut(Integer.valueOf(idx), Character.valueOf(CommonMenuAction.DESCRIBE.getShortcut()));
		idx++;
		result.add(IColoredString.Impl.<Color>create(msgs.cancel(), null));
		shelper.addPredefinedShortcut(Integer.valueOf(idx), Character.valueOf(CommonMenuAction.CANCEL.getShortcut()));
		idx++;

		if (result.size() <= 1)
			assert false;
		else {
			/* Skip header */
			int focusedIndex = 1;
			/* Actions are at indexes 1, 2, 3, ... */
			while (0 <= focusedIndex - 1 && focusedIndex - 1 < actions.length) {
				final U u = actions[focusedIndex - 1];
				if (!isDisabled(player, u, item))
					break;
				focusedIndex++;
			}
			final int nbb = result.size();
			shelper.setFocusedIndex(nbb, focusedIndex);
		}

		return result;
	}

	protected static <U extends ItemAction> boolean isDisabled(IAnimate player, U u, Item item) {
		/* Generic stuff */
		if (player.isDead() && u.forbiddenWhenDead())
			return true;
		if (item.isCursed() && (u instanceof CurseAffectedAction) && ((CurseAffectedAction) u).forbiddenWhenCursed())
			return true;
		if (Animates.isParalyzed(player) && u.forbiddenWhenParalysed())
			return true;
		/* Item specific stuff */
		switch (item.getItemKind()) {
		case ARMOR:
		case BOMB:
		case MISC:
		case POTION:
		case RING:
		case RUNIC:
		case SHIELD:
		case WEAPON:
			/* Nothing special */
			return false;
		case SPELL:
			final Spell spell = (Spell) item;
			if (u instanceof SpellActionKind) {
				final SpellActionKind sak = (SpellActionKind) u;
				switch (sak) {
				case CAST:
					if (spell.isBlank() || !spell.isReady())
						/* That was the point of this stuff */
						return true;
					break;
				case DROP:
					/* Usual treatment suffices */
					break;
				}
			} else {
				assert false;
			}
			return false;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	@Override
	protected final void selectedButton(int i) {
		Global.infoLog(Tags.MENUS, "Selected button #" + i);
		try {
			if (i == 0) {
				/* Selected the item's description O_o */
				Global.errLog(Tags.MENUS, "Unexpected button index in " + getClass().getSimpleName() + ": " + i);
				return;
			} else if (i == numberOfButtons - 2) {
				/* The description button */
				final IMessages msgs = game.getMessages();
				final IDescriptions descs = msgs.getDescriptions();
				if (descs == null) {
					Global.infoLog(Tags.UI, "Descriptions are unavailable. Not opening panel");
					return;
				}
				final List<IColoredString<IColor>> desc = descs.describe(player, item);
				if (desc == null || desc.isEmpty()) {
					desc.add(IColoredString.Impl.<IColor>create("", null));
					desc.add(IColoredString.Impl.<IColor>create("Sorry this item has no description yet :-(", null));
					desc.add(IColoredString.Impl.<IColor>create("", null));
				}
				final DescriptionPanel dp = new DescriptionPanel(desc, game);
				dp.atClosing = new Runnable() {
					@Override
					public void run() {
						/* Reopen item action dialog */
						final MenusManager<?> mm = game.getMenusManager();
						mm.openItemActionPanel(player, item, reopenInventoryAtCancel);
					}
				};
				DescriptionPanel.open(game, dp);
			} else if (i == numberOfButtons - 1) {
				/* The cancel button */
				back();
			} else {
				/* -1 to hide the header */
				final int actionIndex = i - 1;
				if (actionIndex < 0 || actions.length <= actionIndex) {
					Global.errLog(Tags.MENUS,
							"Unexpected action index in " + getClass().getSimpleName() + ": " + actionIndex);
				} else {
					final boolean consume = selectedButton(actions[actionIndex]);
					if (consume)
						game.rightAfterPlayerTurn(player);
				}
			}
		} finally {
			game.requestRendering();
		}
	}

	/** Whether {@link #player}'s turn should be consumed */
	protected abstract boolean selectedButton(U u);

	protected abstract ItemPanel<I, T, U> recreate();

	protected void openUnequidCursedDialog() {
		final ColoredStringList<IColor> text = ColoredStringList.create();
		text.add(IColoredString.Impl.<IColor>create(game.getMessages().youCannotUnequipNorDrop(player, item, true),
				null));
		final DescriptionPanel dp = new DescriptionPanel(text, game);
		dp.atClosing = new Runnable() {
			@Override
			public void run() {
				final ItemPanel<I, T, U> fresh = ItemPanel.this.recreate();
				game.getMenusManager().openPanelAtMapWhat(fresh, true, Direction.UP_RIGHT);
			}
		};
		DescriptionPanel.openWarning(game, dp);
	}

	@Override
	protected final void back() {
		final MenusManager<I> mm = game.getMenusManager();
		mm.closeAnyMenu();
		if (reopenInventoryAtCancel)
			mm.openToggableMenu(ToggableMenu.INVENTORY, player);
	}

}
