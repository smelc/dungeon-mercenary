package com.hgames.gdx.panel;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponActionKind;
import com.hgames.shared.item.Inventory;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.item.WeaponSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class InventoryPanel extends LessAbstractTextPanel<InventoryItemDisplay<Color>> {

	/** The player whose inventory is being open */
	protected final IAnimateElement player;

	/**
	 * The sub panel actually opened from {@code this}, or {@code null} if none.
	 */
	protected @Nullable Actor sub;

	/**
	 * The index of the buttons to which {@link #sub} corresponds. Or {@code -1}
	 * if {@link #sub} is {@code null}.
	 */
	protected int subIndex = -1;

	/**
	 * Non-{@code null} if a submenu for a weapon is opend. Then {@code true} if
	 * the menu proposes to wield a weapon, {@code false} if it proposes to
	 * unequip it.
	 */
	protected Boolean weaponWieldProposal;

	public InventoryPanel(GDXGame game, IAnimateElement player, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		super(game, maxWidth, maxHeight, content);
		this.player = player;
		final HColorCenter<Color> cc = game.getColorCenter();
		setBorderSize(game.getSizeManager().cellHeight / 2);
		setBorderColor(cc.getInventoryBorderColor());
	}

	/**
	 * @return The subpanel being displayed (the one listing actions) if any.
	 */
	public @Nullable Actor getSubPanel() {
		return sub;
	}

	@Override
	protected void selected(int i) {
		final Stage stage = game.getStage();

		if (sub != null) {
			assert 0 <= subIndex;
			if (subIndex == i)
				/* It is opened already */
				return;
			else {
				/* Dispose #sub, to create a new one */
				stage.getActors().removeValue(sub, true);
				sub = null;
				subIndex = -1;
				/* Otherwise old subpanel is not erased */
				// game.rNeeds.global |= true;
			}
		}

		final Item item = content.get(i).item;
		if (item == null)
			/* A placeholder */
			return;

		System.out.println("Selected " + content.get(i).display.toString());

		final List<IColoredString<Color>> text = getButtonsTextFor(item);

		final ButtonsPanel<Color> bp = new ConcreteButtonsPanel(game, text) {
			@Override
			protected void selectedButton(int i) {
				Global.log(Tags.MENUS, "Selected button: " + text.get(i) + " (" + i + ")");
				final IGameMenusManager mm = game.getMenusManager();

				switch (item.getItemKind()) {
				case RUNIC:
					/*
					 * Should not happen, since runics should not make it to the
					 * inventory
					 */
					mm.closeInventory();
					return;
				case POTION:
					final PotionSolver ps = new PotionSolver(game, (Potion) item,
							PotionActionKind.values()[i]);
					game.apply(ps.solve());
					mm.closeInventory();
					return;
				case WEAPON:
					final WeaponActionKind wak;
					assert weaponWieldProposal != null;
					if (i == 0) {
						wak = weaponWieldProposal ? WeaponActionKind.WIELD : WeaponActionKind.UNEQUIP;
					} else {
						assert i == 1;
						wak = WeaponActionKind.DROP;
					}
					final WeaponSolver ws = new WeaponSolver(game, (IWeapon) item, wak) {
						@Override
						protected RedrawNeeds wield() {
							/* What happens when 'wield' is chosen */
							/*
							 * If the rogue has no hand free, we open a menu to
							 * propose to unequip something.
							 */
							final Inventory inventory = player.getInventory();
							if (inventory == null) {
								Gdx.app.log(Tags.GAME,
										"Unexpected state: player has no inventory, yet inventory is being shown");
								/* In doubt */
								return RedrawNeeds.NONE;
							}
							final boolean rightHand = inventory.getFirstHand() == null;
							final boolean leftHand = inventory.getSecondHand() == null;
							if (rightHand || leftHand) {
								/* No need to unequip anything */
								game.writeInInfoPanel(
										game.getGlobal().messages.youWield((IWeapon) item, rightHand), null);
								inventory.equip(item);
								return new RedrawNeeds(true, false, false, false);
							}

							/* Need to unequip something */
							final IGameMenusManager mm = game.getMenusManager();
							mm.closeInventory();
							InventoryPanel.this.game.rNeeds.global |= true;
							/* Effectively clear the InventoryPanel */
							InventoryPanel.this.game.render(Gdx.app.getGraphics().getDeltaTime());
							mm.openUnequipMenu(player, item);
							return new RedrawNeeds(false, false, false, true);
						}
					};
					game.apply(ws.solve());
					if (mm.isInventoryOpen())
						mm.closeInventory();
					/* else maybe the inventory was closed by the solver */
					return;
				case ARMOR:
					throw Utils.newImplementMeISE();
				}
				throw Utils.newUnmatchedISE(item.getItemKind());
			}

			@Override
			protected boolean y_gdxToSquid() {
				return true;
			}
		};

		bp.interButtonMargin = 1;
		bp.buttonMargin = 0;

		final int nbb = text.size();
		bp.buttonsAlignment = new int[nbb];
		for (int k = 0; k < nbb; k++)
			/* Align right */
			bp.buttonsAlignment[k] = 1;

		stage.addActor(bp);
		stage.setKeyboardFocus(bp);

		/*
		 * Do not put margins yet, because 'bp' position isn't set (see call to
		 * setPosition below)
		 */
		bp.putAll(true, false);

		/* These calls MUST be done after #putAll */
		final int width = bp.getHCells();
		final int height = bp.getVCells();

		/* We align the panel to the top right of the map */

		final SizeManager szm = game.getSizeManager();
		final Coord mapBotLeft = szm.getMapBottomLeft();

		int x = mapBotLeft.x + ((szm.getVisibleHorizontalCellsOfMap() - 1) * szm.cellWidth);
		int y = mapBotLeft.y + ((szm.getVisibleVerticallCellsOfMap() - 1) * szm.cellHeight);

		/* (x,y) is the top right, let's shift it to the left */

		// /* +1 for the margin w.r.t. to the screen's edge */
		x -= width * szm.cellWidth;
		/* the same */
		y -= height * szm.cellHeight;

		bp.setPosition(x, y);

		/* Must be done after 'setPosition' */
		bp.putButtonsMarginsAndBorder();

		sub = bp;
		subIndex = i;

		game.rNeeds.extraPanel |= true;
	}

	/**
	 * @param item
	 * @return The buttons for {@code item}.
	 */
	private List<IColoredString<Color>> getButtonsTextFor(Item item) {
		/* Reset */
		weaponWieldProposal = null;

		final IMessages msgs = game.getGlobal().messages;
		final Color c = game.getColorCenter().getDefaultTextColor();
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(4);
		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, because runics should not make it to the
			 * inventory
			 */
			break;
		case POTION:
			for (PotionActionKind action : PotionActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentPotionActionKind(action), c));
			break;
		case WEAPON:
			if (player.getInventory().isWielded(item)) {
				result.add(IColoredString.Impl.create(msgs.presentWeaponActionKind(WeaponActionKind.UNEQUIP),
						c));
				weaponWieldProposal = false;
			} else {
				result.add(
						IColoredString.Impl.create(msgs.presentWeaponActionKind(WeaponActionKind.WIELD), c));
				weaponWieldProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentWeaponActionKind(WeaponActionKind.DROP), c));
			break;
		case ARMOR:
			throw Utils.newImplementMeISE();
		}
		return result;
	}

}
