package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.Global;
import com.hgames.shared.IGame.RenderingNeeds;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.ArmorSolver;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.ButtonsPanel;
import squidpony.squidmath.Coord;

/**
 * The panel displaying the inventory.
 * 
 * @author smelC
 */
public class InventoryPanel extends ConcreteButtonsPanel {

	/** The player whose inventory is being open */
	protected final IAnimateElement player;

	protected final List<InventoryItemDisplay<Color>> content;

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
	 * Non-{@code null} if a submenu for a weapon or shield is opened (i.e. it
	 * only makes sense when an item has been selected already). Then
	 * {@code true} if the menu proposes to wield a weapon or shield,
	 * {@code false} if it proposes to unequip it.
	 */
	protected Boolean weaponOrShieldWieldProposal;

	/**
	 * Non-{@code null} if a submenu for an armor is opened (i.e. it only makes
	 * sense when an item has been selected already). Then {@code true} if the
	 * menu proposes to equip an armor, {@code false} if it proposes to unequip
	 * it.
	 */
	protected Boolean armorEquipProposal;

	public InventoryPanel(GDXGame game, IAnimateElement player, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		super(game, null);

		this.content = new ArrayList<InventoryItemDisplay<Color>>(content);
		this.player = player;

		final List<IColoredString<Color>> buttonTexts = Utils.newArrayListWithCapacity(content.size());
		for (InventoryItemDisplay<Color> c : this.content)
			buttonTexts.add(c.toColoredString());
		final int nbb = buttonTexts.size();

		init(buttonTexts);

		final HColorCenter<Color> cc = game.getColorCenter();
		this.bgColor = cc.getInventoryBackgroundColor();
		this.borderMargin = game.getSizeManager().cellWidth / 2;
		this.borderColor = cc.getInventoryBorderColor();

		this.buttonsAlignment = new int[nbb];
		for (int i = 0; i < nbb; i++)
			/* Align to the left */
			this.buttonsAlignment[i] = -1;
	}

	/**
	 * @return The subpanel being displayed (the one listing actions) if any.
	 */
	public @Nullable Actor getSubPanel() {
		return sub;
	}

	@Override
	protected void selectedButton(int i) {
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
				game.rNeeds.stage |= true;
			}
		}

		final Item item = content.get(i).item;
		if (item == null)
			/* A placeholder */
			return;

		Global.log(Tags.MENUS, "Selected " + content.get(i).display.toString());

		final List<IColoredString<Color>> text = getButtonsTextFor(item);

		final ButtonsPanel<Color> bp = new ConcreteButtonsPanel(game, text) {
			@Override
			protected void selectedButton(int i) {
				try {
					selectedButton0(i);
				} finally {
					final RenderingNeeds rn = game.getRenderingNeeds();
					rn.stage |= true;
					rn.infoPanel |= true;
				}
			}

			private void selectedButton0(int i) {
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
				case POTION: {
					new PotionSolver(game, (Potion) item, PotionActionKind.values()[i]).solve();
					mm.closeInventory();
					return;
				}
				case SHIELD:
				case WEAPON: {
					final WeaponOrShieldActionKind wak;
					assert weaponOrShieldWieldProposal != null;
					if (i == 0) {
						wak = weaponOrShieldWieldProposal ? WeaponOrShieldActionKind.WIELD
								: WeaponOrShieldActionKind.UNEQUIP;
					} else {
						assert i == 1;
						wak = WeaponOrShieldActionKind.DROP;
					}
					new WeaponOrShieldSolver(InventoryPanel.this, game, item, wak).solve();
					if (mm.isInventoryOpen())
						mm.closeInventory();
					/* else maybe the inventory was closed by the solver */
					return;
				}
				case ARMOR:
					final ArmorActionKind aak;
					assert armorEquipProposal != null;
					if (i == 0)
						aak = armorEquipProposal ? ArmorActionKind.EQUIP : ArmorActionKind.UNEQUIP;
					else {
						assert i == 1;
						aak = ArmorActionKind.DROP;
					}
					new ArmorSolver(game, player, (IArmor) item, aak).solve();
					if (mm.isInventoryOpen())
						mm.closeInventory();
					/* else maybe the inventory was closed by the solver */
					return;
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
		int y = mapBotLeft.y + ((szm.getVisibleVerticalCellsOfMap() - 1) * szm.cellHeight);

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

		game.rNeeds.stage |= true;
	}

	@Override
	protected boolean y_gdxToSquid() {
		return true;
	}

	/**
	 * @param item
	 * @return The buttons for {@code item}.
	 */
	private List<IColoredString<Color>> getButtonsTextFor(Item item) {
		/* Reset */
		weaponOrShieldWieldProposal = null;

		final IMessages msgs = game.getGlobal().messages;
		final Color c = game.getColorCenter().getDefaultTextColor();
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(4);
		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, because runics should not make it to the
			 * inventory
			 */
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			break;
		case POTION:
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (PotionActionKind action : PotionActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentPotionActionKind(action), c));
			break;
		case SHIELD:
		case WEAPON: {
			armorEquipProposal = null;
			final WeaponOrShieldActionKind first;
			if (player.getInventory().isInHand(item)) {
				first = WeaponOrShieldActionKind.UNEQUIP;
				weaponOrShieldWieldProposal = false;
			} else {
				first = WeaponOrShieldActionKind.WIELD;
				weaponOrShieldWieldProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentWeaponOrShieldActionKind(first), c));
			result.add(IColoredString.Impl
					.create(msgs.presentWeaponOrShieldActionKind(WeaponOrShieldActionKind.DROP), c));
			break;
		}
		case ARMOR: {
			weaponOrShieldWieldProposal = null;
			final IArmor a = (IArmor) item;
			final ArmorActionKind first;
			if (player.getInventory().wears(a)) {
				first = ArmorActionKind.UNEQUIP;
				armorEquipProposal = false;
			} else {
				first = ArmorActionKind.EQUIP;
				armorEquipProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(first), c));
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(ArmorActionKind.DROP), c));
			break;
		}
		}
		return result;
	}

}
