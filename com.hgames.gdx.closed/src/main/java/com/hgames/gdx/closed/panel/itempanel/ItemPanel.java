package com.hgames.gdx.closed.panel.itempanel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemAction;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.CommonMenuAction;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.MenusManager;
import com.hgames.gdx.closed.panel.DescriptionPanel;
import com.hgames.gdx.closed.panel.StuffPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.ColoredStringList;
import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
/* New subclassers may want to override #isDisabled */
public abstract class ItemPanel<I extends ILevelIdentifier, T extends Item, U extends Enum<?> & ItemAction>
		extends StuffPanel<I> {

	protected final IAnimate player;
	protected final T item;
	/** This array may be a subset of U.values() */
	protected final U[] actions;
	protected final boolean reopenInventoryAtCancel;

	protected ItemPanel(GDXGame<I> game, IAnimate player, T item, U[] actions, boolean reopenInventoryAtCancel) {
		super(game, null);

		this.player = player;
		this.item = item;
		this.actions = actions;
		this.reopenInventoryAtCancel = reopenInventoryAtCancel;

		setButtons(computeButtonsText());
	}

	/* Call me exactly once */
	private final List<IColoredString<Color>> computeButtonsText() {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(4);

		final IMessages msgs = game.getMessages();

		/* Header */
		final HColorCenter<Color> hcc = game.getColorCenter();
		int idx = 0;
		result.add(game.getItemPresenter().present(item, 1, true));
		idx++;

		/* If this is changed, so should getDefaultFocusIndex */

		for (U action : actions) {
			final IColoredString<Color> text = hcc.translate(buttonText(msgs, action));
			if (isDisabled(action)) {
				addDoNotBind(idx);
				text.setColor(hcc.getDisabledButtonColor());
			}
			final CommonMenuAction cma = action.getCommonMenuAction();
			if (cma != null)
				addPredefinedShortcut(Integer.valueOf(idx), Character.valueOf(cma.getShortcut()));
			result.add(text);
			idx++;
		}

		result.add(IColoredString.Impl.<Color> create(msgs.description(), null));
		addPredefinedShortcut(Integer.valueOf(idx), Character.valueOf(CommonMenuAction.DESCRIBE.getShortcut()));
		idx++;
		result.add(IColoredString.Impl.<Color> create(msgs.cancel(), null));
		idx++;

		return result;
	}

	protected IColoredString<IColor> buttonText(IMessages msgs, U u) {
		return IColoredString.Impl.create(buttonString(msgs, u), null);
	}

	protected abstract String buttonString(IMessages msgs, U u);

	@Override
	protected final int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert 1 < text.size();
		if (text.size() <= 1)
			return -1;
		/* Skip header */
		int result = 1;
		/* Actions are at indexes 1, 2, 3, ... */
		while (0 <= result - 1 && result - 1 < actions.length) {
			final U u = actions[result - 1];
			if (!isDisabled(u))
				break;
			result++;
		}
		return result;
	}

	protected boolean isDisabled(U u) {
		if (player.isDead() && u.forbiddenWhenDead())
			return true;
		if (Animates.isParalyzed(player) && u.forbiddenWhenParalysed())
			return true;
		return false;
	}

	@Override
	protected final void selectedButton(int i) {
		Global.infoLog(Tags.MENUS, "Selected button: " + buttons.get(i) + " (" + i + ")");
		try {
			final int tsz = buttons.size();
			if (i == 0) {
				/* Selected the item's description O_o */
				Global.errLog(Tags.MENUS,
						"Unexpected button index in " + getClass().getSimpleName() + ": " + i);
				return;
			} else if (i == tsz - 2) {
				/* The description button */
				final IMessages msgs = game.getMessages();
				final IDescriptions descs = msgs.getDescriptions();
				final List<IColoredString<IColor>> desc = descs.describe(player, item);
				if (desc.isEmpty()) {
					desc.add(IColoredString.Impl.<IColor> create("", null));
					desc.add(IColoredString.Impl.<IColor> create("Sorry this item has no description yet :-(",
							null));
					desc.add(IColoredString.Impl.<IColor> create("", null));
				}
				DescriptionPanel.open(game, new DescriptionPanel(desc, game) {
					@Override
					protected void atClosing() {
						/* Reopen item action dialog */
						final MenusManager<?> mm = game.getMenusManager();
						mm.openItemActionPanel(player, item, reopenInventoryAtCancel);
					}
				});
			} else if (i == tsz - 1) {
				/* The cancel button */
				cancel();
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
		DescriptionPanel.openWarning(game, new DescriptionPanel(text, game) {
			@Override
			protected void atClosing() {
				final ItemPanel<I, T, U> fresh = ItemPanel.this.recreate();
				game.getMenusManager().openMenuAtMapTopWhat(fresh, true, false);
			}
		});
	}

	@Override
	protected final void cancel() {
		final MenusManager<I> mm = game.getMenusManager();
		mm.closeAnyMenu();
		if (reopenInventoryAtCancel)
			mm.openToggableMenu(ToggableMenu.INVENTORY, player);
	}

}
