package com.hgames.gdx.panel;

import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.RedrawNeeds;
import com.hgames.shared.SizeManager;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.item.IWeapon;
import com.hgames.shared.item.IWeapon.WeaponActionKind;
import com.hgames.shared.item.InventoryItemDisplay;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.item.WeaponSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author Clément Hurlin
 */
public class InventoryPanel extends LessAbstractTextPanel<InventoryItemDisplay<Color>> {

	/**
	 * The sub panel actually opened from {@code this}, or {@code null} if none.
	 */
	protected @Nullable Actor sub;

	/**
	 * The index of the buttons to which {@link #sub} corresponds. Or {@code -1}
	 * if {@link #sub} is {@code null}.
	 */
	protected int subIndex = -1;

	public InventoryPanel(GDXGame game, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		super(game, maxWidth, maxHeight, content);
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
				System.out.println("Selected button: " + text.get(i) + " (" + i + ")");
				RedrawNeeds rNeeds = null;
				switch (item.getItemKind()) {
				case RUNIC:
					/*
					 * Should not happen, since runics should not make it to the
					 * inventory
					 */
					rNeeds = RedrawNeeds.NONE;
				case POTION:
					final PotionSolver ps = new PotionSolver(game, (Potion) item,
							PotionActionKind.values()[i]);
					rNeeds = ps.solve();
					break;
				case WEAPON:
					final WeaponSolver ws = new WeaponSolver(game, (IWeapon) item,
							WeaponActionKind.values()[i]);
					rNeeds = ws.solve();
					break;
				case ARMOR:
					throw Utils.newImplementMeISE();
				}

				if (rNeeds != null)
					game.apply(rNeeds);
				/* Bye bye */
				game.closeInventory();
			}

			@Override
			protected boolean y_gdxToSquid() {
				return true;
			}
		};

		final HColorCenter<Color> cc = game.getColorCenter();

		bp.setInterButtonMargin(1).setButtonMargin(0);

		bp.setBackgroundColor(cc.getActionPanelBackgroundColor());
		bp.setBorderMargin(cellWidth() / 4).setBorderColor(cc.getActionPanelBorderColor());

		bp.setShortcutCharacterColor(cc.getShortcutColor());

		stage.addActor(bp);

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

		game.getRenderingNeeds().inventory = true;
	}

	/**
	 * @param item
	 * @return The buttons for {@code item}.
	 */
	private List<IColoredString<Color>> getButtonsTextFor(Item item) {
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
				result.add(IColoredString.Impl.create(msgs.present(action), c));
			break;
		case WEAPON:
			for (WeaponActionKind action : WeaponActionKind.values())
				result.add(IColoredString.Impl.create(msgs.present(action), c));
			break;
		case ARMOR:
			throw Utils.newImplementMeISE();
		}
		return result;
	}

}
